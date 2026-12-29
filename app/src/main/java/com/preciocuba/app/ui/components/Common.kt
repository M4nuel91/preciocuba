package com.preciocuba.app.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.preciocuba.app.data.Frescura
import com.preciocuba.app.data.formatoPrecio
import org.osmdroid.util.GeoPoint

/** Texto de precio con unidad, por ejemplo "450 CUP / libra". */
@Composable
fun PrecioTexto(precio: Double, unidad: String, modifier: Modifier = Modifier) {
    Text(
        text = "${formatoPrecio(precio)} CUP / $unidad",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
    )
}

/** Etiqueta de actualidad del reporte. */
@Composable
fun FrescuraChip(frescura: Frescura, modifier: Modifier = Modifier) {
    val fresca = frescura == Frescura.FRESCA
    Card(modifier = modifier.padding(vertical = 2.dp)) {
        Text(
            text = if (fresca) "Actualizado" else "Puede estar desactualizado",
            style = MaterialTheme.typography.labelSmall,
            color = if (fresca) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

/** Estado vacio ilustrado con vector simple. */
@Composable
fun EmptyState(texto: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.ShoppingCart,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(8.dp))
        Text(
            texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Campo selector desplegable reutilizable (sin texto libre). */
@Composable
fun SelectField(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        OutlinedButton(
            onClick = { expandido = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("$label: $value", modifier = Modifier.weight(1f))
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            options.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onSelect(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}

/** Paywall simulado de las funciones Premium. */
@Composable
fun PaywallDialog(onDismiss: () -> Unit, onActivar: () -> Unit) {
    val beneficios = listOf(
        "Alertas de reducción de precio",
        "Tendencias históricas de 30/90 días",
        "Seguir múltiples ubicaciones",
        "Sin anuncios"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("PrecioCuba Premium") },
        text = {
            Column {
                Text("Desbloquea estas funciones:")
                Spacer(Modifier.padding(vertical = 4.dp))
                beneficios.forEach { beneficio ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(beneficio, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.padding(vertical = 4.dp))
                Text(
                    "El pago es simulado: la activación es local de demostración.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onActivar) { Text("Activar demo") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Ahora no") }
        }
    )
}

/**
 * Boton de GPS opcional. Solicita el permiso solo si el usuario lo pide y usa
 * la ultima ubicacion conocida, sin peticiones continuas (ahorra bateria y datos).
 */
@Composable
fun BotonMiUbicacion(onUbicacion: (Double, Double) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) obtenerUltimaUbicacion(context) { geo ->
            geo?.let { onUbicacion(it.latitude, it.longitude) }
        }
    }
    IconButton(
        onClick = {
            val permiso = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            )
            if (permiso == PackageManager.PERMISSION_GRANTED) {
                obtenerUltimaUbicacion(context) { geo ->
                    geo?.let { onUbicacion(it.latitude, it.longitude) }
                }
            } else {
                launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        },
        modifier = modifier
    ) {
        Icon(Icons.Filled.LocationOn, contentDescription = "Usar mi ubicación actual")
    }
}

@SuppressLint("MissingPermission")
private fun obtenerUltimaUbicacion(context: Context, onResult: (GeoPoint?) -> Unit) {
    try {
        val manager = context.getSystemService(LocationManager::class.java)
        val ubicacion = manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?: manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        onResult(ubicacion?.let { GeoPoint(it.latitude, it.longitude) })
    } catch (e: Exception) {
        onResult(null)
    }
}

/** Fila de menu con icono y texto, para las opciones del perfil. */
@Composable
fun MenuFila(
    texto: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icono,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(12.dp))
        Text(texto, style = MaterialTheme.typography.bodyLarge)
    }
}
