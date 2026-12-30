package com.preciocuba.app.data

import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Informacion de una version nueva publicada en GitHub (actualizacion.json). */
data class ActualizacionInfo(
    val versionName: String,
    val versionCode: Int,
    val apkUrl: String,
    val notas: String
)

/** Parser puro del manifest de actualizacion; facil de probar sin Android. */
fun parseActualizacion(json: String): ActualizacionInfo {
    val o = org.json.JSONObject(json)
    return ActualizacionInfo(
        versionName = o.getString("versionName"),
        versionCode = o.getInt("versionCode"),
        apkUrl = o.getString("apkUrl"),
        notas = o.optString("notas", "")
    )
}

/**
 * Motor de actualizaciones: consulta el manifest publicado en el repositorio
 * de GitHub y descarga la APK nueva. Toda la red se ejecuta en Dispatchers.IO
 * desde las pantallas que lo usan.
 */
object Actualizador {

    /** Manifest publicado en el repositorio (cambiar a main tras fusionar el PR). */
    const val URL_MANIFEST =
        "https://raw.githubusercontent.com/M4nuel91/preciocuba/refs/heads/vibe/preciocuba-8ec6f9/actualizacion.json"

    /** Devuelve el manifest o null si no hay red / el archivo no existe. */
    fun consultarManifest(url: String = URL_MANIFEST): ActualizacionInfo? = try {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        val json = conn.inputStream.bufferedReader().use { it.readText() }
        parseActualizacion(json)
    } catch (e: Exception) {
        null
    }

    /** Descarga la APK con callback de progreso (0.0 a 1.0). */
    fun descargarApk(url: String, destino: File, onProgress: (Float) -> Unit) {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 10000
        conn.readTimeout = 15000
        val total = conn.contentLengthLong
        var descargados = 0L
        conn.inputStream.use { input ->
            destino.outputStream().use { output ->
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val leidos = input.read(buffer)
                    if (leidos == -1) break
                    output.write(buffer, 0, leidos)
                    descargados += leidos
                    if (total > 0) onProgress(descargados.toFloat() / total.toFloat())
                }
            }
        }
        onProgress(1f)
    }
}
