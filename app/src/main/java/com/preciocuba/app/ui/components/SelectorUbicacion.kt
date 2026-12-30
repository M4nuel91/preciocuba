package com.preciocuba.app.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.preciocuba.app.data.LocalidadesCuba
import com.preciocuba.app.data.Localidad
import com.preciocuba.app.ui.components.CargandoBonito

/**
 * Selector de ubicacion del perfil. En vez de un desplegable limitado, abre un
 * dialogo con buscador de texto sobre TODAS las localidades de Cuba (municipios,
 * ciudades, pueblos y barrios) y un boton GPS que escoge la localidad mas
 * cercana a ti sin que tengas que escribir nada.
 */
@Composable
fun SelectorUbicacion(
    valor: String,
    onSelect: (Localidad) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var abierto by remember { mutableStateOf(false) }
    var texto by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var resultados by remember { mutableStateOf<List<Localidad>>(emptyList()) }
    var buscando by remember { mutableStateOf(false) }

    // La busqueda grande (16,000 localidades) va en segundo plano con un pequeño
    // debounce, para que escribir no congele la pantalla.
    LaunchedEffect(texto) {
        buscando = true
        val res = withContext(Dispatchers.IO) {
            delay(150)
            LocalidadesCuba.buscar(texto)
        }
        resultados = res
        buscando = false
    }

    fun seleccionar(localidad: Localidad) {
        onSelect(localidad)
        abierto = false
        texto = ""
        mensaje = null
        Toast.makeText(context, "Ubicación guardada: ${localidad.nombre}", Toast.LENGTH_SHORT).show()
    }

    fun buscarGps() {
        mensaje = null
        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            client.lastLocation
                .addOnSuccessListener { loc ->
                    if (loc == null) {
                        mensaje = "No pudimos obtener tu GPS. Escribe tu municipio o barrio."
                        return@addOnSuccessListener
                    }
                    val cercana = LocalidadesCuba.masCercana(loc.latitude, loc.longitude)
                    val distancia = cercana?.let {
                        LocalidadesCuba.distanciaMetros(
                            loc.latitude, loc.longitude, it.lat, it.lng
                        )
                    }
                    if (cercana != null && distancia != null && distancia <= 40000) {
                        seleccionar(cercana)
                    } else {
                        mensaje = "No hay ninguna localidad a menos de 40 km de ti. " +
                            "Escribe el nombre de tu barrio."
                    }
                }
                .addOnFailureListener {
                    mensaje = "No pudimos obtener tu GPS. Escribe tu municipio o barrio."
                }
        } catch (e: Exception) {
            mensaje = "GPS no disponible. Escribe tu municipio o barrio."
        }
    }

    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) buscarGps()
        else mensaje = "Necesitas dar permiso de ubicación para usar el GPS."
    }

    fun usarGps() {
        val permiso = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (permiso == PackageManager.PERMISSION_GRANTED) buscarGps()
        else permisoLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    OutlinedButton(
        onClick = { abierto = true; texto = ""; mensaje = null },
        modifier = modifier.fillMaxWidth()
    ) {
        Icon(Icons.Filled.LocationOn, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Column {
            Text("Mi ubicación: $valor", style = MaterialTheme.typography.bodyLarge)
            Text(
                "Toca para buscar municipio o barrio, o usa el GPS",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (abierto) {
        AlertDialog(
            onDismissRequest = { abierto = false },
            title = { Text("¿Dónde vives?") },
            text = {
                Column {
                    OutlinedTextField(
                        value = texto,
                        onValueChange = { texto = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Escribe municipio, ciudad o barrio") },
                        singleLine = true,
                        trailingIcon = {
                            if (texto.isNotEmpty()) {
                                IconButton(onClick = { texto = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Borrar búsqueda")
                                }
                            }
                        }
                    )
                    Button(
                        onClick = ::usarGps,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Usar mi GPS")
                    }
                    mensaje?.let {
                        Text(
                            it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Text(
                        if (texto.isBlank()) {
                            "Empieza por las más pobladas; escribe para filtrar las localidades de Cuba."
                        } else if (resultados.size >= 60) {
                            "Mostrando las 60 primeras: refina tu búsqueda."
                        } else {
                            "${resultados.size} resultado(s)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    if (buscando) {
                        CargandoBonito("Buscando localidades…")
                    } else LazyColumn(Modifier.fillMaxWidth().heightIn(max = 300.dp)) {
                        items(
                            resultados,
                            key = { "${it.nombre}|${it.provincia}|${it.lat}|${it.lng}" }
                        ) { loc ->
                            TextButton(
                                onClick = { seleccionar(loc) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text(loc.nombre, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        loc.provincia,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { abierto = false; texto = "" }) { Text("Cerrar") }
            }
        )
    }
}
