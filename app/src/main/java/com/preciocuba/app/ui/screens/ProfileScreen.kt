package com.preciocuba.app.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.preciocuba.app.data.PrecioRepository
import com.preciocuba.app.data.ProductosCatalogo
import com.preciocuba.app.data.Sincronizador
import com.preciocuba.app.data.SupabaseNube
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.preciocuba.app.data.formatoPrecio
import com.preciocuba.app.data.horaRelativa
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.preciocuba.app.ui.components.HeaderMarca
import com.preciocuba.app.ui.components.LineaCargando
import com.preciocuba.app.ui.components.MenuFila
import com.preciocuba.app.ui.components.PaywallDialog
import com.preciocuba.app.ui.components.SelectorUbicacion

/** Perfil local (sin registro obligatorio) con funciones Premium simuladas. */
@Composable
fun PerfilScreen(
    repo: PrecioRepository,
    onAyuda: () -> Unit,
    onConfig: () -> Unit,
    onAcerca: () -> Unit
) {
    val context = LocalContext.current
    var municipio by remember { mutableStateOf(repo.municipioPreferido) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        HeaderMarca("Perfil", "Tu municipio y tus preferencias")
        Spacer(Modifier.padding(vertical = 8.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Perfil local", style = MaterialTheme.typography.titleLarge)
                Text(
                    "No necesitas registrarte para reportar precios.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.padding(vertical = 8.dp))
                SelectorUbicacion(
                    valor = municipio,
                    onSelect = { localidad ->
                        municipio = localidad.nombre
                        repo.setUbicacionPreferida(localidad)
                    }
                )
            }
        }
        Spacer(Modifier.padding(vertical = 12.dp))
        PremiumCard(repo)
        Spacer(Modifier.padding(vertical = 12.dp))
        MenuFila("Ayuda", Icons.Filled.List, onAyuda)
        MenuFila("Configuración", Icons.Filled.Settings, onConfig)
        MenuFila("Acerca de", Icons.Filled.Info, onAcerca)
        MenuFila(
            "Compartir",
            Icons.Filled.Share,
            onClick = {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Descubre PrecioCuba: reporta y consulta precios de productos " +
                            "básicos en Cuba con un mapa de precios cercano. ¡Comparte la información!"
                    )
                }
                context.startActivity(Intent.createChooser(intent, "Compartir PrecioCuba"))
            }
        )
        if (repo.alertas.isNotEmpty()) {
            Spacer(Modifier.padding(vertical = 12.dp))
            Text("Mis alertas", style = MaterialTheme.typography.titleLarge)
            repo.alertas.forEach { alerta ->
                Text(
                    "${ProductosCatalogo.porId(alerta.productoId).nombre} baja de " +
                        "${formatoPrecio(alerta.umbralPrecio)} CUP · ${alerta.municipio}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

/** Tarjeta Premium con paywall simulado (activacion local de demostracion). */
@Composable
private fun PremiumCard(repo: PrecioRepository) {
    val context = LocalContext.current
    var premium by remember { mutableStateOf(repo.premium) }
    var mostrarPaywall by remember { mutableStateOf(false) }
    val beneficios = listOf(
        "Alertas de reducción de precio",
        "Tendencias históricas de 30/90 días",
        "Seguir múltiples ubicaciones",
        "Sin anuncios"
    )

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.width(8.dp))
                Text("PrecioCuba Premium", style = MaterialTheme.typography.titleLarge)
            }
            if (premium) {
                Text(
                    "Premium activo (demo)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(onClick = {
                    repo.setPremium(false)
                    premium = false
                }) {
                    Text("Desactivar")
                }
            } else {
                beneficios.forEach { beneficio ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(beneficio, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Button(
                    onClick = { mostrarPaywall = true },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text("Activar Premium (demo)")
                }
                Text(
                    "Paywall simulado: la activación es local de demostración.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (mostrarPaywall) {
        PaywallDialog(
            onDismiss = { mostrarPaywall = false },
            onActivar = {
                repo.setPremium(true)
                premium = true
                mostrarPaywall = false
                Toast.makeText(context, "Premium activado (demo)", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

/** Configuracion: modo oscuro manual y borrado de cache. */
@Composable
fun ConfigScreen(
    repo: PrecioRepository,
    modoOscuro: MutableState<String>,
    onBack: () -> Unit,
    onRevisarActualizacion: () -> Unit,
    onBorrarCache: () -> Unit
) {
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
            Text("Configuración", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.padding(vertical = 8.dp))
        Text("Apariencia", style = MaterialTheme.typography.titleLarge)
        listOf(
            "sistema" to "Seguir el sistema",
            "claro" to "Modo claro",
            "oscuro" to "Modo oscuro"
        ).forEach { (valor, etiqueta) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        repo.setModoOscuro(valor)
                        modoOscuro.value = valor
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = modoOscuro.value == valor,
                    onClick = {
                        repo.setModoOscuro(valor)
                        modoOscuro.value = valor
                    }
                )
                Text(etiqueta)
            }
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp))
        Text("Ubicación", style = MaterialTheme.typography.titleLarge)
        val context = LocalContext.current
        var permisoConcedido by remember {
            mutableStateOf(
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED
            )
        }
        val launcherPermiso = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { concedido -> permisoConcedido = concedido }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (permisoConcedido) "Permiso de ubicación: concedido"
                else "Permiso de ubicación: no concedido",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            if (!permisoConcedido) {
                Button(onClick = { launcherPermiso.launch(Manifest.permission.ACCESS_FINE_LOCATION) }) {
                    Text("Conceder")
                }
            }
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp))
        Text("Datos", style = MaterialTheme.typography.titleLarge)
        Text(
            "Los precios se guardan solo en este dispositivo (caché offline).",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            if (repo.ultimaSincronizacion > 0) "Última sincronización en la nube: ${horaRelativa(repo.ultimaSincronizacion)}"
            else "Sin sincronización en la nube todavía",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = onBorrarCache,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("Borrar caché y restaurar datos semilla")
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp))
        Text("Tasa de cambio", style = MaterialTheme.typography.titleLarge)
        Text(
            "CUP por 1 USD (precio de la calle). Se usa para convertir precios en USD a CUP.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        var tasaTexto by remember { mutableStateOf(repo.tasaCambio.toString()) }
        OutlinedTextField(
            value = tasaTexto,
            onValueChange = { tasaTexto = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text("CUP por USD") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { repo.setTasaCambio(tasaTexto.toDoubleOrNull() ?: repo.tasaCambio) },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("Guardar tasa de cambio")
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp))
        Text("Nube (sincronización bidireccional)", style = MaterialTheme.typography.titleLarge)
        Text(
            "Opcional: para compartir tus precios con otros usuarios usa un JSON único en la nube (Supabase). Si lo dejas vacío, la app usa la nube de GitHub automáticamente, sin configuración.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        var nubeUrl by remember { mutableStateOf(repo.supabaseUrl) }
        var nubeKey by remember { mutableStateOf(repo.supabaseKey) }
        var estadoSync by remember { mutableStateOf("") }
        var sincronizandoSync by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        OutlinedTextField(
            value = nubeUrl,
            onValueChange = { nubeUrl = it },
            label = { Text("URL del proyecto (ej. https://xxxx.supabase.co)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = nubeKey,
            onValueChange = { nubeKey = it },
            label = { Text("Anon key (clave pública)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(Modifier.padding(top = 8.dp)) {
            Button(onClick = {
                repo.setSupabaseConfig(nubeUrl, nubeKey)
                estadoSync = "Configuración guardada"
            }) {
                Text("Guardar")
            }
            Button(onClick = {
                scope.launch {
                    sincronizandoSync = true
                    estadoSync = withContext(Dispatchers.IO) {
                        if (nubeUrl.isBlank() || nubeKey.isBlank()) {
                            val r = Sincronizador.sincronizar(repo)
                            r?.let { "GitHub: +${it.nuevos} precios nuevos" } ?: "Sin conexión"
                        } else {
                            SupabaseNube.sincronizar(repo, SupabaseNube.Config(nubeUrl, nubeKey)).mensaje
                        }
                    }
                    sincronizandoSync = false
                }
            }) {
                Text("Sincronizar ahora")
            }
        }
        if (sincronizandoSync) LineaCargando("Sincronizando…")
        if (estadoSync.isNotEmpty()) {
            Text(
                estadoSync,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp))
        Text("Actualizaciones", style = MaterialTheme.typography.titleLarge)
        Text(
            "La app busca versiones nuevas en GitHub al abrirla y al cambiar de sección. También puedes buscarlas manualmente.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = onRevisarActualizacion,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("Buscar actualizaciones ahora")
        }
    }
}

/** Acerca de la aplicacion. */
@Composable
fun AcercaScreen(onBack: () -> Unit) {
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
            Text("Acerca de", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.padding(vertical = 8.dp))
        Text("PrecioCuba", style = MaterialTheme.typography.headlineMedium)
        Text("Versión 1.10 (MVP)", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.padding(vertical = 8.dp))
        Text(
            "Aplicación para reportar y consultar precios de productos alimentarios " +
                "básicos en Cuba, con mapa interactivo de OpenStreetMap y " +
                "funcionamiento offline.",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.padding(vertical = 8.dp))
        Text(
            "Hecho con Kotlin, Jetpack Compose y osmdroid.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
