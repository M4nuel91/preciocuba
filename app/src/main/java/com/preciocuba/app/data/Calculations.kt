package com.preciocuba.app.data

/** Resumen de precios: minimo, promedio, maximo y cantidad de reportes. */
data class StatsResumen(
    val minimo: Double?,
    val promedio: Double?,
    val maximo: Double?,
    val conteo: Int
)

/** Calculo puro de estadisticas; facil de probar sin Android. */
fun calcularStats(valores: List<Double>): StatsResumen =
    if (valores.isEmpty()) StatsResumen(null, null, null, 0)
    else StatsResumen(valores.min(), valores.average(), valores.max(), valores.size)

/**
 * Promedio por dia de los ultimos [dias] dias; null cuando no hay reportes ese dia.
 * Function pura: [ahora] se inyecta para poder probarla.
 */
fun promediosPorDia(
    puntos: List<PuntoPrecio>,
    productoId: String,
    dias: Int,
    ahora: Long
): List<Double?> {
    val diaMs = 24L * 3600_000L
    return (dias - 1 downTo 0).map { i ->
        val inicio = ahora - (i + 1) * diaMs
        val fin = ahora - i * diaMs
        val valores = puntos
            .filter { it.productoId == productoId && it.timestamp >= inicio && it.timestamp < fin }
            .map { it.precio }
        if (valores.isEmpty()) null else valores.average()
    }
}

/**
 * Aplica una variacion aleatoria a una coordenada. Si variacion == 0 no cambia
 * nada y NO llama al generador (Random.nextDouble con origen == bound lanzaria
 * IllegalArgumentException, que cerraba la app al publicar con GPS).
 */
fun aplicarJitter(base: Double, variacion: Double, aleatorio: (Double, Double) -> Double): Double =
    if (variacion > 0) base + aleatorio(-variacion, variacion) else base

/**
 * Variacion entre el ultimo y el penultimo precio de un historial ordenado
 * ascendentemente por fecha. Devuelve (diferencia CUP, porcentaje) o null si
 * no hay dos reportes para comparar (sube/baja del precio).
 */
fun variacionPrecio(historial: List<PuntoPrecio>): Pair<Double, Double?>? {
    if (historial.size < 2) return null
    val anterior = historial[historial.size - 2].precio
    val diff = historial.last().precio - anterior
    return diff to (if (anterior == 0.0) null else diff / anterior * 100.0)
}

/**
 * Convierte un precio a CUP. Si la moneda es USD lo multiplica por la tasa de
 * cambio (precio de la calle) y devuelve la moneda original para mostrarla.
 */
fun convertirAPesos(precio: Double, moneda: String, tasaCambio: Double): Pair<Double, String?> =
    if (moneda == "USD") precio * tasaCambio to "USD" else precio to null
