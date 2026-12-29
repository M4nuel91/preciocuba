package com.preciocuba.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Repositorio local-first: todos los datos viven en el dispositivo
 * (SharedPreferences + JSON, sin dependencias externas). La app es 100% funcional
 * sin backend; la sincronizacion via API REST es opcional y configurable.
 */
class PrecioRepository(context: Context) {

    private val prefs = context.getSharedPreferences("preciocuba", Context.MODE_PRIVATE)

    val productos: List<Producto> = ProductosCatalogo.lista

    var puntos: List<PuntoPrecio> = emptyList()
        private set

    var alertas: List<Alerta> = emptyList()
        private set

    var premium: Boolean = prefs.getBoolean("premium", false)
        private set

    var municipioPreferido: String = prefs.getString("municipio", "Vedado") ?: "Vedado"
        private set

    /** "sistema" | "claro" | "oscuro" */
    var modoOscuro: String = prefs.getString("modo_oscuro", "sistema") ?: "sistema"
        private set

    init {
        cargar()
    }

    private fun cargar() {
        val json = prefs.getString("puntos", null)
        puntos = if (json.isNullOrEmpty()) datosSemilla() else parsePuntos(json)
        purgarAntiguos()
        guardarPuntos()
        alertas = parseAlertas(prefs.getString("alertas", null))
    }

    fun reportar(punto: PuntoPrecio) {
        puntos = puntos + punto
        guardarPuntos()
    }

    fun confirmar(puntoId: String) {
        puntos = puntos.map {
            if (it.id == puntoId) it.copy(confirmaciones = it.confirmaciones + 1) else it
        }
        guardarPuntos()
    }

    /** Puntos visibles en el mapa: producto opcional y maximo 3 dias de actualidad. */
    fun puntosVisibles(productoId: String? = null): List<PuntoPrecio> {
        val ahora = System.currentTimeMillis()
        return puntos.filter { !esAntiguo(it.timestamp, ahora) && (productoId == null || it.productoId == productoId) }
            .sortedByDescending { it.timestamp }
    }

    data class Stats(val minimo: Double?, val promedio: Double?, val maximo: Double?, val conteo: Int)

    /** Precio mas bajo, promedio y mas alto de las ultimas 24 horas. */
    fun estadisticas(productoId: String): Stats {
        val limite = System.currentTimeMillis() - DIA_REPO
        val valores = puntos.filter { it.productoId == productoId && it.timestamp >= limite }.map { it.precio }
        return if (valores.isEmpty()) Stats(null, null, null, 0)
        else Stats(valores.min(), valores.average(), valores.max(), valores.size)
    }

    /** Promedio por dia para los ultimos [dias] dias; null cuando no hay reportes. */
    fun tendencia(productoId: String, dias: Int = 7): List<Double?> {
        val ahora = System.currentTimeMillis()
        val resultado = ArrayList<Double?>(dias)
        for (i in dias - 1 downTo 0) {
            val inicio = ahora - (i + 1) * DIA_REPO
            val fin = ahora - i * DIA_REPO
            val valores = puntos
                .filter { it.productoId == productoId && it.timestamp >= inicio && it.timestamp < fin }
                .map { it.precio }
            resultado.add(if (valores.isEmpty()) null else valores.average())
        }
        return resultado
    }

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

    fun setModoOscuro(modo: String) {
        modoOscuro = modo
        prefs.edit().putString("modo_oscuro", modo).apply()
    }

    /** Borra los reportes guardados y restaura los datos semilla. */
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
                    usuarioId = o.optString("usuarioId").ifEmpty { null }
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
    }
}
