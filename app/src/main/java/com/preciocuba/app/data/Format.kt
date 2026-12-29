package com.preciocuba.app.data

import java.util.Locale
import kotlin.math.abs

/** Nivel de actualidad de un reporte de precio. */
enum class Frescura { FRESCA, MEDIA }

private const val HORA_MS = 3600_000L
private const val DIA_MS = 24L * HORA_MS

/** Reportes de mas de 3 dias se eliminan automaticamente del mapa. */
fun esAntiguo(timestamp: Long, ahora: Long = System.currentTimeMillis()): Boolean =
    timestamp < ahora - 3 * DIA_MS

/**
 * Frescura: menos de 24 h se muestra al 100%; desde 24 h hasta 3 dias se marca
 * en gris con "puede estar desactualizado". Se priorizan los datos frescos.
 */
fun frescuraDe(timestamp: Long, ahora: Long = System.currentTimeMillis()): Frescura =
    if (timestamp >= ahora - DIA_MS) Frescura.FRESCA else Frescura.MEDIA

/** Precio legible: sin decimales cuando el valor es entero. */
fun formatoPrecio(precio: Double): String =
    if (precio % 1.0 == 0.0) precio.toLong().toString()
    else String.format(Locale.US, "%.2f", precio)

/** Hora relativa en espanol de Cuba: "hace 5 min", "hace 3 h", "ayer", "hace 2 días". */
fun horaRelativa(timestamp: Long, ahora: Long = System.currentTimeMillis()): String {
    val diff = ahora - timestamp
    val minutos = diff / 60_000
    val horas = diff / HORA_MS
    val dias = diff / DIA_MS
    return when {
        minutos < 1 -> "ahora mismo"
        minutos < 60 -> "hace $minutos min"
        horas < 24 -> "hace $horas h"
        dias <= 1 -> "ayer"
        else -> "hace $dias días"
    }
}

/**
 * Texto de variacion entre dos reportes: muestra flecha de sube/baja,
 * la diferencia en CUP en valor absoluto y el porcentaje.
 */
fun formatoVariacion(diferencia: Double, porcentaje: Double?): String {
    val flecha = when {
        diferencia > 0 -> "▲"
        diferencia < 0 -> "▼"
        else -> "＝"
    }
    val pct = porcentaje?.let { String.format(Locale.US, "%.1f%%", abs(it)) } ?: "—"
    return "$flecha ${formatoPrecio(abs(diferencia))} CUP ($pct)"
}
