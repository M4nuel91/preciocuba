package com.preciocuba.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.preciocuba.app.data.Frescura
import com.preciocuba.app.data.PuntoPrecio
import com.preciocuba.app.data.PrecioRepository
import com.preciocuba.app.data.Producto
import com.preciocuba.app.data.ProductosCatalogo
import com.preciocuba.app.data.frescuraDe
import com.preciocuba.app.data.formatoPrecio
import com.preciocuba.app.data.horaRelativa
import com.preciocuba.app.ui.components.EmptyState
import com.preciocuba.app.ui.components.FrescuraChip
import com.preciocuba.app.ui.components.PaywallDialog
import com.preciocuba.app.ui.components.PrecioTexto
import com.preciocuba.app.ui.components.SelectField
import com.preciocuba.app.ui.components.TrendChart
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Busqueda de producto: precio mas bajo, promedio, mas alto y tendencia. */
@Composable
fun SearchScreen(repo: PrecioRepository, onPuntoClick: (PuntoPrecio) -> Unit) {
    val context = LocalContext.current
    var productoId by remember { mutableStateOf(repo.productos.first().id) }
    var dias by remember { mutableStateOf(7) }
    var mostrarPaywall by remember { mutableStateOf(false) }
    var mostrarAlerta by remember { mutableStateOf(false) }

    val producto = ProductosCatalogo.porId(productoId)
    val stats = repo.estadisticas(productoId)
    val puntos = repo.puntosVisibles(productoId).sortedBy { it.precio }
    val valores = repo.tendencia(productoId, dias)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Buscar producto", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.padding(vertical = 8.dp))
        SelectField(
            label = "Producto",
            value = producto.nombre,
            options = repo.productos.map { it.nombre },
            onSelect = { nombre -> productoId = repo.productos.first { it.nombre == nombre }.id }
        )
        Spacer(Modifier.padding(vertical = 8.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard("Más bajo hoy", stats.minimo, producto.unidadDefault, Modifier.weight(1f))
            StatCard("Promedio", stats.promedio, producto.unidadDefault, Modifier.weight(1f))
            StatCard("Más alto", stats.maximo, producto.unidadDefault, Modifier.weight(1f))
        }
        if (stats.conteo == 0) {
            Text(
                "Sin reportes en las últimas 24 h para este producto.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.padding(vertical = 12.dp))
        Text("Tendencia de precios", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(7 to "7 días", 30 to "30 días", 90 to "90 días").forEach { (d, etiqueta) ->
                val premium = d > 7 && !repo.premium
                FilterChip(
                    selected = dias == d,
                    onClick = {
                        if (premium) mostrarPaywall = true else dias = d
                    },
                    label = { Text(if (premium) "$etiqueta (Premium)" else etiqueta) }
                )
            }
        }
        Spacer(Modifier.padding(vertical = 8.dp))
        if (valores.any { it != null }) {
            TrendChart(valores = valores, etiquetas = etiquetasTendencia(dias))
        } else {
            EmptyState("Aún no hay historial suficiente. Reporta precios para ver la tendencia.")
        }

        Spacer(Modifier.padding(vertical = 12.dp))
        Button(
            onClick = { if (repo.premium) mostrarAlerta = true else mostrarPaywall = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Notifications, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Crear alerta de precio (Premium)")
        }

        Spacer(Modifier.padding(vertical = 12.dp))
        Text("Puntos de precio (${puntos.size})", style = MaterialTheme.typography.titleLarge)
        if (puntos.isEmpty()) {
            EmptyState("No hay puntos de precio recientes para este producto.")
        }
        puntos.forEach { p ->
            Card(
                onClick = { onPuntoClick(p) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(p.nombrePunto, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${p.municipio} · ${horaRelativa(p.timestamp)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FrescuraChip(frescuraDe(p.timestamp))
                    }
                    PrecioTexto(p.precio, p.unidad)
                }
            }
        }
    }

    if (mostrarPaywall) {
        PaywallDialog(
            onDismiss = { mostrarPaywall = false },
            onActivar = {
                repo.setPremium(true)
                mostrarPaywall = false
                Toast.makeText(context, "Premium activado (demo)", Toast.LENGTH_SHORT).show()
            }
        )
    }
    if (mostrarAlerta) {
        AlertaDialog(
            producto = producto,
            onDismiss = { mostrarAlerta = false },
            onGuardar = { umbral ->
                repo.guardarAlerta(productoId, umbral)
                mostrarAlerta = false
                Toast.makeText(context, "Alerta guardada en este dispositivo", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    valor: Double?,
    unidad: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(
                valor?.let { formatoPrecio(it) } ?: "—",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text("CUP / $unidad", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun AlertaDialog(
    producto: Producto,
    onDismiss: () -> Unit,
    onGuardar: (Double) -> Unit
) {
    var umbral by remember { mutableStateOf("") }
    val valido = umbral.toDoubleOrNull() != null
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Alerta de ${producto.nombre}") },
        text = {
            OutlinedTextField(
                value = umbral,
                onValueChange = { umbral = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Precio umbral (CUP)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        },
        confirmButton = {
            TextButton(onClick = { valido.let { if (it) onGuardar(umbral.toDouble()) } }, enabled = valido) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

private fun etiquetasTendencia(dias: Int): List<String> {
    val formato = SimpleDateFormat("d MMM", Locale("es", "ES"))
    val ahora = System.currentTimeMillis()
    val paso = if (dias <= 7) 1 else (dias / 5).coerceAtLeast(1)
    return (dias - 1 downTo 0).map { i ->
        val indiceDesdeInicio = dias - 1 - i
        if (indiceDesdeInicio % paso == 0 || i == 0) {
            formato.format(Date(ahora - i * 86400000L))
        } else ""
    }
}
