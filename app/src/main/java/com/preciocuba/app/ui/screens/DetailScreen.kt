package com.preciocuba.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.preciocuba.app.data.PuntoPrecio
import com.preciocuba.app.data.PrecioRepository
import com.preciocuba.app.data.frescuraDe
import com.preciocuba.app.data.formatoVariacion
import com.preciocuba.app.data.horaRelativa
import com.preciocuba.app.data.formatoPrecio
import com.preciocuba.app.ui.components.FrescuraChip
import com.preciocuba.app.ui.components.PrecioTexto

/**
 * Detalle de un punto de precio: datos, variacion sube/baja, ruta DENTRO de la
 * app (sin abrir Google Maps) y reporte de precio actualizado.
 */
@Composable
fun DetalleScreen(
    repo: PrecioRepository,
    punto: PuntoPrecio,
    onBack: () -> Unit,
    onActualizar: (PuntoPrecio) -> Unit,
    onVerRuta: () -> Unit
) {
    var confirmaciones by remember { mutableIntStateOf(punto.confirmaciones) }
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val variacion = repo.variacionActual(punto.productoId, punto.municipio)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text("Detalle del punto", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.padding(vertical = 8.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(punto.nombrePunto, style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${repo.productoPorId(punto.productoId).nombre} · " +
                        "${punto.municipio}, ${punto.provincia}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.padding(vertical = 8.dp))
                PrecioTexto(punto.precio, punto.unidad)
                if (punto.monedaOriginal == "USD" && punto.precioOriginal != null) {
                    Text(
                        "Original: ${formatoPrecio(punto.precioOriginal!!)} USD · tasa " +
                            "${formatoPrecio(repo.tasaCambio)} CUP/USD",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                variacion?.let { (diferencia, porcentaje) ->
                    Text(
                        "Desde el reporte anterior: ${formatoVariacion(diferencia, porcentaje)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = when {
                            diferencia > 0 -> MaterialTheme.colorScheme.error
                            diferencia < 0 -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                Text(
                    "Última actualización: ${horaRelativa(punto.timestamp)}",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.padding(vertical = 4.dp))
                FrescuraChip(frescuraDe(punto.timestamp))
                Text(
                    "Comunidad / zona: ${punto.comunidad}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Confirmaciones de la comunidad: $confirmaciones",
                    style = MaterialTheme.typography.bodySmall
                )
                Button(
                    onClick = {
                        repo.confirmar(punto.id)
                        confirmaciones += 1
                        haptics.performHapticFeedback(
                            androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress
                        )
                    },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Icon(Icons.Filled.ThumbUp, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Confirmar precio")
                }
            }
        }
        Spacer(Modifier.padding(vertical = 12.dp))
        Button(
            onClick = onVerRuta,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.LocationOn, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Cómo llegar en el mapa")
        }
        Spacer(Modifier.padding(vertical = 8.dp))
        OutlinedButton(
            onClick = { onActualizar(punto) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Edit, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Reportar precio actualizado")
        }
    }
}
