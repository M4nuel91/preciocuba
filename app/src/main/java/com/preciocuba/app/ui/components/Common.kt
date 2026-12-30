package com.preciocuba.app.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.preciocuba.app.R
import com.google.android.gms.location.Priority
import com.preciocuba.app.data.Frescura
import com.preciocuba.app.data.Producto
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

/** Cabecera de marca con degradado verde: da identidad premium a cada seccion. */
@Composable
fun HeaderMarca(titulo: String, subtitulo: String? = null, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = androidx.compose.ui.res.painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = Color.Unspecified
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                "PrecioCuba",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            titulo,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        if (subtitulo != null) {
            Text(
                subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Color de identidad por categoria del producto (para el avatar). */
fun colorCategoria(categoria: String): Color = when (categoria) {
    "Granos" -> Color(0xFF6D4C41)
    "Abarrotes" -> Color(0xFF1565C0)
    "Lácteos" -> Color(0xFF00838F)
    "Proteínas" -> Color(0xFFAD1457)
    "Carnes" -> Color(0xFFB71C1C)
    "Horneados" -> Color(0xFFE65100)
    "Personalizado" -> Color(0xFF6A1B9A)
    else -> Color(0xFF1B5E20)
}

/** Tarjeta visual de producto con avatar de color e inicial. */
@Composable
fun ProductCard(
    producto: Producto,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionada) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        ),
        border = if (seleccionada) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colorCategoria(producto.categoria)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    producto.nombre.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    producto.nombre,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${producto.categoria} · ${producto.unidadDefault}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (seleccionada) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Seleccionado",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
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
            Text("$label: $value", modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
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
 * la ultima ubicacion conocida; si no existe, pide una actualizacion unica.
 */
@Composable
fun BotonMiUbicacion(
    onUbicacion: (Double, Double) -> Unit,
    modifier: Modifier = Modifier,
    activo: Boolean = false
) {
    val context = LocalContext.current
    var cargando by remember { mutableStateOf(false) }
    fun buscar() {
        cargando = true
        obtenerUltimaUbicacion(context) { geo ->
            cargando = false
            if (geo != null) {
                onUbicacion(geo.latitude, geo.longitude)
                Toast.makeText(context, "Ubicación actualizada", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(
                    context,
                    "No se pudo obtener tu ubicación. Activa los servicios de ubicación e inténtalo de nuevo.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido -> if (concedido) buscar() }
    FloatingActionButton(
        onClick = {
            val permiso = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            )
            if (permiso == PackageManager.PERMISSION_GRANTED) buscar()
            else launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        },
        modifier = modifier,
        containerColor = if (activo) MaterialTheme.colorScheme.secondary
        else MaterialTheme.colorScheme.primaryContainer,
        contentColor = if (activo) MaterialTheme.colorScheme.onSecondary
        else MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        if (cargando) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        } else {
            Icon(Icons.Filled.LocationOn, contentDescription = "Usar mi ubicación actual")
        }
    }
}

@SuppressLint("MissingPermission")
internal fun obtenerUltimaUbicacion(context: Context, onResult: (GeoPoint?) -> Unit) {
    try {
        // Play Services Location: obtencion actual de ubicacion (mas fiable).
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { loc ->
                if (loc != null) onResult(GeoPoint(loc.latitude, loc.longitude))
                else ultimoConocido(context, onResult)
            }
            .addOnFailureListener { ultimoConocido(context, onResult) }
    } catch (e: Exception) {
        ultimoConocido(context, onResult)
    }
}

@SuppressLint("MissingPermission")
private fun ultimoConocido(context: Context, onResult: (GeoPoint?) -> Unit) {
    try {
        val manager = context.getSystemService(LocationManager::class.java)
        val loc = manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?: manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        onResult(loc?.let { GeoPoint(it.latitude, it.longitude) })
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

/** Linea compacta de carga para procesos en segundo plano (sincronizar, buscar). */
@Composable
fun LineaCargando(mensaje: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(8.dp))
        Text(
            mensaje,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Indicador de carga grande con el logo de la app, acorde al estilo visual. */
@Composable
fun CargandoBonito(mensaje: String = "Cargando…", modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                modifier = Modifier.size(64.dp),
                strokeWidth = 4.dp,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer
            )
            Icon(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = Color.Unspecified
            )
        }
        Spacer(Modifier.padding(vertical = 8.dp))
        Text(
            mensaje,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
