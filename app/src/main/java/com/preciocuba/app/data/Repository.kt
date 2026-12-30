package com.preciocuba.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Repositorio local-first: todos los datos viven en el dispositivo
 * (SharedPreferences + JSON, sin dependencias externas). La app es 100% funcional
 * sin backend; la sincronizacion via API REST es opcional y configurable.
 *
 * Ademmas de los puntos de precio, guarda los productos creados por el usuario.
 */
class PrecioRepository(context: Context) {

    private val prefs = context.getSharedPreferences("preciocuba", Context.MODE_PRIVATE)

    /** Catalogo base + productos creados por el usuario (persistidos). */
    var productos: List<Producto> = ProductosCatalogo.lista + cargarPersonalizados()
        private set

    var puntos: List<PuntoPrecio> = emptyList()
        private set

    var alertas: List<Alerta> = emptyList()
        private set

    var premium: Boolean = prefs.getBoolean("premium", false)
        private set

    var municipioPreferido: String = prefs.getString("municipio", "Vedado") ?: "Vedado"
        private set

    /** Timestamp de la ultima sincronizacion en la nube (0 = nunca). */
    var ultimaSincronizacion: Long = prefs.getLong("ultima_sync", 0L)
        private set

    fun registrarSincronizacion(fecha: Long) {
        ultimaSincronizacion = fecha
        prefs.edit().putLong("ultima_sync", fecha).apply()
    }

    /** Ultima vez que la app consulto GitHub por una version nueva. */
    var ultimaRevisionActualizacion: Long = prefs.getLong("rev_actualizacion", 0L)
        private set

    fun marcarRevisionActualizacion() {
        ultimaRevisionActualizacion = System.currentTimeMillis()
        prefs.edit().putLong("rev_actualizacion", ultimaRevisionActualizacion).apply()
    }

    /** Evita consultar GitHub en segundo plano en cada cambio de seccion. */
    fun puedeRevisarActualizacion(intervaloMs: Long = 5 * 60 * 1000L): Boolean =
        System.currentTimeMillis() - ultimaRevisionActualizacion >= intervaloMs

    /** CUP por 1 USD (precio de la calle); editable en Configuracion. */
    var tasaCambio: Double = prefs.getFloat("tasa_cambio", 970f).toDouble()
        private set

    fun setTasaCambio(valor: Double) {
        tasaCambio = valor
        prefs.edit().putFloat("tasa_cambio", valor.toFloat()).apply()
    }

    /** Timestamp de la ultima modificacion local (reportes, confirmaciones, sync). */
    var ultimaModificacion: Long = prefs.getLong("ultima_mod", 0L)
        private set

    var supabaseUrl: String = prefs.getString("supabase_url", "") ?: ""
        private set

    var supabaseKey: String = prefs.getString("supabase_key", "") ?: ""
        private set

    fun setSupabaseConfig(url: String, key: String) {
        supabaseUrl = url.trim()
        supabaseKey = key.trim()
        prefs.edit()
            .putString("supabase_url", supabaseUrl)
            .putString("supabase_key", supabaseKey)
            .apply()
    }

    private fun tocar() {
        ultimaModificacion = System.currentTimeMillis()
        prefs.edit().putLong("ultima_mod", ultimaModificacion).apply()
    }

    /** "sistema" | "claro" | "oscuro" */
    var modoOscuro: String = prefs.getString("modo_oscuro", "sistema") ?: "sistema"
        private set

    init {
        cargar()
    }

    private fun cargar() {
        val json = prefs.getString("puntos", null)
        puntos = if (json.isNullOrEmpty()) datosSemilla() else parsePuntos(json)
        if (prefs.getInt("seed_version", 0) < SEED_VERSION) {
            // Al actualizar la app, refresca los puntos semilla sin perder
            // los reportes que haya hecho el usuario.
            puntos = puntos.filter { !it.id.startsWith("semilla_") } + datosSemilla()
            prefs.edit().putInt("seed_version", SEED_VERSION).apply()
            tocar()
        }
        purgarAntiguos()
        guardarPuntos()
        alertas = parseAlertas(prefs.getString("alertas", null))
    }

    /** Busca un producto en el catalogo base o en los personalizados. */
    fun productoPorId(id: String): Producto = productos.firstOrNull { it.id == id }
        ?: Producto(id = id, nombre = id, categoria = "Personalizado", unidadDefault = "unidad")

    /** Agrega un producto nuevo creado por el usuario y lo persiste. */
    fun agregarProducto(nombre: String, categoria: String, unidad: String): Producto {
        val nuevo = Producto(
            id = "custom_${System.currentTimeMillis()}",
            nombre = nombre.trim(),
            categoria = categoria,
            unidadDefault = unidad
        )
        productos = productos + nuevo
        guardarPersonalizados()
        return nuevo
    }

    private fun cargarPersonalizados(): List<Producto> {
        val json = prefs.getString("productos_custom", null) ?: return emptyList()
        val lista = ArrayList<Producto>()
        val array = JSONArray(json)
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            lista.add(
                Producto(
                    id = o.getString("id"),
                    nombre = o.getString("nombre"),
                    categoria = o.getString("categoria"),
                    unidadDefault = o.getString("unidadDefault")
                )
            )
        }
        return lista
    }

    private fun guardarPersonalizados() {
        val array = JSONArray()
        for (p in productos.filter { it.id.startsWith("custom_") }) {
            array.put(JSONObject().apply {
                put("id", p.id)
                put("nombre", p.nombre)
                put("categoria", p.categoria)
                put("unidadDefault", p.unidadDefault)
            })
        }
        prefs.edit().putString("productos_custom", array.toString()).apply()
    }

    fun reportar(punto: PuntoPrecio) {
        puntos = puntos + punto
        guardarPuntos()
        tocar()
    }

    /** Reemplaza los puntos locales por los de la nube (descarga o fusion). */
    fun reemplazarPuntos(remotos: List<PuntoPrecio>, fecha: Long) {
        puntos = remotos
        purgarAntiguos()
        guardarPuntos()
        registrarSincronizacion(fecha)
        ultimaModificacion = fecha
        prefs.edit().putLong("ultima_mod", fecha).apply()
    }

    /** Fusiona puntos de la nube con los locales (local-first). */
    fun integrarRemotos(remotos: List<PuntoPrecio>, fechaSync: Long = System.currentTimeMillis()) {
        puntos = mergePuntos(puntos, remotos)
        purgarAntiguos()
        guardarPuntos()
        registrarSincronizacion(fechaSync)
    }

    fun integrarRemotosJson(jsonArray: String, fechaSync: Long = System.currentTimeMillis()) {
        integrarRemotos(parsePuntos(jsonArray), fechaSync)
    }

    fun confirmar(puntoId: String) {
        puntos = puntos.map {
            if (it.id == puntoId) it.copy(confirmaciones = it.confirmaciones + 1) else it
        }
        guardarPuntos()
        tocar()
    }

    /** Puntos visibles en el mapa: producto opcional y maximo 3 dias de actualidad. */
    fun puntosVisibles(productoId: String? = null): List<PuntoPrecio> {
        val ahora = System.currentTimeMillis()
        return puntos.filter { !esAntiguo(it.timestamp, ahora) && (productoId == null || it.productoId == productoId) }
            .sortedByDescending { it.timestamp }
    }

    /** Historial de un producto (opcionalmente por municipio), ordenado asc. */
    fun historial(productoId: String, municipio: String? = null): List<PuntoPrecio> =
        puntos.filter { it.productoId == productoId && (municipio == null || it.municipio == municipio) }
            .sortedBy { it.timestamp }

    /** Variacion (sube/baja) entre el ultimo y el penultimo reporte; null si no hay dos. */
    fun variacionActual(productoId: String, municipio: String? = null): Pair<Double, Double?>? =
        variacionPrecio(historial(productoId, municipio))

    /** Precio mas bajo, promedio y mas alto de las ultimas 24 horas. */
    fun estadisticas(productoId: String): StatsResumen {
        val limite = System.currentTimeMillis() - DIA_REPO
        val valores = puntos.filter { it.productoId == productoId && it.timestamp >= limite }.map { it.precio }
        return calcularStats(valores)
    }

    /** Promedio por dia para los ultimos [dias] dias; null cuando no hay reportes. */
    fun tendencia(productoId: String, dias: Int = 7): List<Double?> =
        promediosPorDia(puntos, productoId, dias, System.currentTimeMillis())

    fun guardarAlerta(productoId: String, umbral: Double) {
        alertas = alertas + Alerta(
            id = "alerta_${System.currentTimeMillis()}",
            productoId = productoId,
            umbralPrecio = umbral,
            municipio = municipioPreferido
        )
        prefs.edit().putString("alertas", alertasJson(alertas).toString()).apply()
    }

    fun setPremium(valor: Boolean) {
        premium = valor
        prefs.edit().putBoolean("premium", valor).apply()
    }

    fun setMunicipioPreferido(municipio: String) {
        municipioPreferido = municipio
        prefs.edit().putString("municipio", municipio).apply()
    }

    /** Ubicacion preferida elegida en el perfil, con coordenadas para el mapa. */
    var ubicacionLatitud: Double? =
        prefs.getString("ubicacion_lat", null)?.toDoubleOrNull()
        private set

    var ubicacionLongitud: Double? =
        prefs.getString("ubicacion_lng", null)?.toDoubleOrNull()
        private set

    var provinciaPreferida: String? = prefs.getString("provincia", null)
        private set

    fun setUbicacionPreferida(localidad: Localidad) {
        municipioPreferido = localidad.nombre
        provinciaPreferida = localidad.provincia
        ubicacionLatitud = localidad.lat
        ubicacionLongitud = localidad.lng
        prefs.edit()
            .putString("municipio", localidad.nombre)
            .putString("provincia", localidad.provincia)
            .putString("ubicacion_lat", localidad.lat.toString())
            .putString("ubicacion_lng", localidad.lng.toString())
            .apply()
    }

    fun setModoOscuro(modo: String) {
        modoOscuro = modo
        prefs.edit().putString("modo_oscuro", modo).apply()
    }

    /** Borra los reportes guardados y restaura los datos semilla actualizados. */
    fun borrarCache() {
        prefs.edit().remove("puntos").apply()
        puntos = datosSemilla()
        guardarPuntos()
    }

    private fun purgarAntiguos() {
        val ahora = System.currentTimeMillis()
        puntos = puntos.filter { !esAntiguo(it.timestamp, ahora) }
    }

    private fun guardarPuntos() {
        prefs.edit().putString("puntos", puntosJson(puntos).toString()).apply()
    }

    private fun puntosJson(lista: List<PuntoPrecio>): JSONArray {
        val array = JSONArray()
        for (p in lista) {
            array.put(JSONObject().apply {
                put("id", p.id)
                put("productoId", p.productoId)
                put("precio", p.precio)
                put("unidad", p.unidad)
                put("latitud", p.latitud)
                put("longitud", p.longitud)
                put("nombrePunto", p.nombrePunto)
                put("provincia", p.provincia)
                put("municipio", p.municipio)
                put("comunidad", p.comunidad)
                put("timestamp", p.timestamp)
                put("confirmaciones", p.confirmaciones)
                if (p.usuarioId != null) put("usuarioId", p.usuarioId)
                if (p.monedaOriginal != null) put("monedaOriginal", p.monedaOriginal)
                if (p.precioOriginal != null) put("precioOriginal", p.precioOriginal)
            })
        }
        return array
    }

    private fun parsePuntos(json: String): List<PuntoPrecio> {
        val lista = ArrayList<PuntoPrecio>()
        val array = JSONArray(json)
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            lista.add(
                PuntoPrecio(
                    id = o.getString("id"),
                    productoId = o.getString("productoId"),
                    precio = o.getDouble("precio"),
                    unidad = o.getString("unidad"),
                    latitud = o.getDouble("latitud"),
                    longitud = o.getDouble("longitud"),
                    nombrePunto = o.getString("nombrePunto"),
                    provincia = o.getString("provincia"),
                    municipio = o.getString("municipio"),
                    comunidad = o.getString("comunidad"),
                    timestamp = o.getLong("timestamp"),
                    confirmaciones = o.optInt("confirmaciones", 1),
                    usuarioId = o.optString("usuarioId").ifEmpty { null },
                    monedaOriginal = o.optString("monedaOriginal").ifEmpty { null },
                    precioOriginal = o.optDouble("precioOriginal", Double.NaN).let { if (it.isNaN()) null else it }
                )
            )
        }
        return lista
    }

    private fun alertasJson(lista: List<Alerta>): JSONArray {
        val array = JSONArray()
        for (a in lista) {
            array.put(JSONObject().apply {
                put("id", a.id)
                put("productoId", a.productoId)
                put("umbralPrecio", a.umbralPrecio)
                put("municipio", a.municipio)
            })
        }
        return array
    }

    private fun parseAlertas(json: String?): List<Alerta> {
        if (json.isNullOrEmpty()) return emptyList()
        val lista = ArrayList<Alerta>()
        val array = JSONArray(json)
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            lista.add(
                Alerta(
                    id = o.getString("id"),
                    productoId = o.getString("productoId"),
                    umbralPrecio = o.getDouble("umbralPrecio"),
                    municipio = o.getString("municipio")
                )
            )
        }
        return lista
    }

    private companion object {
        const val DIA_REPO = 24L * 3600_000L
        const val SEED_VERSION = 2
    }
}
