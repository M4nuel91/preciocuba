package com.preciocuba.app.data

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Accion que debe tomar la sincronizacion bidireccional del JSON unico en la nube. */
enum class AccionSync { DESCARGAR, SUBIR, FUSIONAR, NADA }

/**
 * Decision pura de sincronizacion (facil de probar):
 * - timestamps iguales -> NADA
 * - ambos lados cambiaron desde la ultima sync -> FUSIONAR (fusiona y sube)
 * - la nube es mas nueva -> DESCARGAR (actualiza el local)
 * - el local es mas nuevo -> SUBIR (actualiza la nube)
 */
fun decidirAccion(localTs: Long, cloudTs: Long, ultimaSync: Long): AccionSync = when {
    localTs == cloudTs -> AccionSync.NADA
    localTs > ultimaSync && cloudTs > ultimaSync -> AccionSync.FUSIONAR
    cloudTs > localTs -> AccionSync.DESCARGAR
    else -> AccionSync.SUBIR
}

/**
 * Sincronizacion bidireccional del JSON unico en la nube usando Supabase.
 * El JSON vive en una sola fila (tabla precios_cuba, columna doc jsonb).
 * La URL y la anon key se configuran en Configuracion > Nube; la anon key es
 * publica por diseno y las reglas RLS se definen del lado del servidor (ver README).
 */
object SupabaseNube {

    data class Config(val url: String, val anonKey: String)

    data class Resultado(val accion: AccionSync, val mensaje: String)

    private const val TABLA = "precios_cuba"

    fun sincronizar(repo: PrecioRepository, config: Config): Resultado = try {
        val cloud = descargarDoc(config)
        val localTs = repo.ultimaModificacion
        val cloudTs = cloud?.optLong("actualizado", 0L) ?: 0L
        val ultimaSync = repo.ultimaSincronizacion
        when (decidirAccion(localTs, cloudTs, ultimaSync)) {
            AccionSync.NADA -> {
                repo.registrarSincronizacion(cloudTs)
                Resultado(AccionSync.NADA, "Todo sincronizado")
            }
            AccionSync.DESCARGAR -> {
                val puntos = parsePuntosCloud(cloud!!)
                repo.reemplazarPuntos(puntos, cloudTs)
                Resultado(AccionSync.DESCARGAR, "Precios actualizados desde la nube (${puntos.size})")
            }
            AccionSync.SUBIR -> {
                subirDoc(config, docConPuntos(repo.puntos, localTs))
                repo.registrarSincronizacion(localTs)
                Resultado(AccionSync.SUBIR, "Cambios enviados a la nube")
            }
            AccionSync.FUSIONAR -> {
                val remotos = parsePuntosCloud(cloud!!)
                val fusionados = mergePuntos(repo.puntos, remotos)
                val nuevoTs = System.currentTimeMillis()
                subirDoc(config, docConPuntos(fusionados, nuevoTs))
                repo.reemplazarPuntos(fusionados, nuevoTs)
                Resultado(AccionSync.FUSIONAR, "Cambios fusionados y enviados a la nube")
            }
        }
    } catch (e: Exception) {
        Resultado(AccionSync.NADA, "Error de sync: ${e.message}")
    }

    private fun docConPuntos(puntos: List<PuntoPrecio>, ts: Long): JSONObject {
        val array = JSONArray()
        for (p in puntos) {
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
        return JSONObject().put("actualizado", ts).put("puntos", array)
    }

    private fun parsePuntosCloud(doc: JSONObject): List<PuntoPrecio> {
        val lista = ArrayList<PuntoPrecio>()
        val array = doc.getJSONArray("puntos")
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

    private fun descargarDoc(config: Config): JSONObject? {
        val url = config.url.trimEnd('/') + "/rest/v1/$TABLA?id=eq.1&select=doc"
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        conn.setRequestProperty("apikey", config.anonKey)
        conn.setRequestProperty("Authorization", "Bearer ${config.anonKey}")
        val codigo = conn.responseCode
        if (codigo != 200) throw Exception("HTTP $codigo al leer la nube")
        val texto = conn.inputStream.bufferedReader().use { it.readText() }
        val arr = JSONArray(texto)
        if (arr.length() == 0) return null
        return arr.getJSONObject(0).getJSONObject("doc")
    }

    private fun subirDoc(config: Config, doc: JSONObject) {
        val url = config.url.trimEnd('/') + "/rest/v1/$TABLA"
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        conn.requestMethod = "POST"
        conn.doOutput = true
        conn.setRequestProperty("apikey", config.anonKey)
        conn.setRequestProperty("Authorization", "Bearer ${config.anonKey}")
        conn.setRequestProperty("Content-Type", "application/json")
        conn.setRequestProperty("Prefer", "resolution=merge-duplicates,return=minimal")
        val body = JSONObject().put("id", 1).put("doc", doc).toString()
        conn.outputStream.use { it.write(body.toByteArray()) }
        val codigo = conn.responseCode
        if (codigo !in 200..299) throw Exception("HTTP $codigo al guardar en la nube")
    }
}
