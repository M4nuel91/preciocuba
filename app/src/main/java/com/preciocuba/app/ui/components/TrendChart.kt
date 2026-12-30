package com.preciocuba.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Grafico de lineas simple dibujado con Canvas (sin dependencias externas).
 * Los valores nulos (dias sin reportes) interrumpen la linea.
 */
@Composable
fun TrendChart(valores: List<Double?>, etiquetas: List<String>, modifier: Modifier = Modifier) {
    val colorLinea = MaterialTheme.colorScheme.primary
    val colorPunto = MaterialTheme.colorScheme.secondary

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .padding(8.dp)
        ) {
            val validos = valores.filterNotNull()
            if (validos.isEmpty() || valores.size < 2) return@Canvas

            val minimo = validos.minOrNull() ?: 0.0
            val maximo = validos.maxOrNull() ?: 1.0
            val rango = if (maximo == minimo) 1.0 else maximo - minimo
            val pasoX = size.width / (valores.size - 1)

            fun x(indice: Int): Float = indice * pasoX
            fun y(valor: Double): Float =
                size.height - (((valor - minimo) / rango) * (size.height * 0.8)).toFloat() - 8.dp.toPx()

            for (i in 0 until valores.size - 1) {
                val a = valores[i]
                val b = valores[i + 1]
                if (a != null && b != null) {
                    drawLine(
                        color = colorLinea,
                        start = Offset(x(i), y(a)),
                        end = Offset(x(i + 1), y(b)),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
            valores.forEachIndexed { i, valor ->
                if (valor != null) {
                    drawCircle(
                        color = colorPunto,
                        radius = 7.dp.toPx(),
                        center = Offset(x(i), y(valor))
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            etiquetas.forEach { etiqueta ->
                Text(
                    text = etiqueta,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
