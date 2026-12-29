package com.preciocuba.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.preciocuba.app.data.PuntoPrecio
import com.preciocuba.app.data.PrecioRepository
import com.preciocuba.app.data.ProductosCatalogo
import com.preciocuba.app.data.frescuraDe
import com.preciocuba.app.data.horaRelativa
import com.preciocuba.app.ui.components.FrescuraChip
import com.preciocuba.app.ui.components.PrecioTexto

/** Detalle de un punto de precio: datos, como llegar y reporte actualizado. */
@Composable
fun DetalleScreen(
    repo: PrecioRepository,
    punto: PuntoPrecio,
    onBack: () -> Unit,
    onActualizar: (PuntoPrecio) -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var confirmaciones by remember { mutableIntStateOf(punto.confirmaciones) }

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
                    "${ProductosCatalogo.porId(punto.productoId).nombre} · " +
                        "${punto.municipio}, ${punto.provincia}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.padding(vertical = 8.dp))
                PrecioTexto(punto.precio, punto.unidad)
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
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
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
            onClick = {
                val uri = Uri.parse(
                    "geo:${punto.latitud},${punto.longitud}?q=" +
                        "${punto.latitud},${punto.longitud}(${punto.nombrePunto})"
                )
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "No hay una aplicación de mapas disponible",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.LocationOn, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Cómo llegar")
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
