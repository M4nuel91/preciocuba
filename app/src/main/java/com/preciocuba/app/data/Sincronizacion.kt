package com.preciocuba.app.data

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Fusion local-first de puntos de precio: por id, el punto remoto reemplaza al
 * local y las confirmaciones se quedan con el maximo. Los puntos locales que no
 * existen en la nube se conservan.
 */
fun mergePuntos(locales: List<PuntoPrecio>, remotos: List<PuntoPrecio>): List<PuntoPrecio> {
    val mapa = linkedMapOf<String, PuntoPrecio>()
    for (p in locales) mapa[p.id] = p
    for (r in remotos) {
        val local = mapa[r.id]
        mapa[r.id] = if (local == null) r
        else r.copy(confirmaciones = maxOf(local.confirmaciones, r.confirmaciones))
    }
    return mapa.values.toList()
}

/**
 * Sincronizacion en la nube de Solo lectura via GitHub: descarga
 * datos/precios_compartidos.json y lo fusiona con los puntos locales.
 * Si no hay conexcion, no pasa nada: la app sigue funcionando offline con lo
 * ultimo sincronizado. La escritura bidireccional requiere un backend (ver README).
 */
object Sincronizador {

    const val URL_DATOS =
        "https://raw.githubusercontent.com/M4nuel91/preciocuba/refs/heads/vibe/preciocuba-8ec6f9/datos/precios_compartidos.json"

    data class ResultadoSync(val nuevos: Int, val total: Int, val fecha: Long)

    fun sincronizar(repo: PrecioRepository, url: String = URL_DATOS): ResultadoSync? = try {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        val json = conn.inputStream.bufferedReader().use { it.readText() }
        val o = JSONObject(json)
        val array = o.getJSONArray("puntos")
        val fecha = o.optLong("actualizado", System.currentTimeMillis())
        val idsLocales = repo.puntos.map { it.id }.toSet()
        val idsRemotos = (0 until array.length()).map { array.getJSONObject(it).getString("id") }.toSet()
        val nuevos = idsRemotos.count { it !in idsLocales }
        repo.integrarRemotosJson(array.toString(), fecha)
        ResultadoSync(nuevos, repo.puntos.size, fecha)
    } catch (e: Exception) {
        null
    }
}
