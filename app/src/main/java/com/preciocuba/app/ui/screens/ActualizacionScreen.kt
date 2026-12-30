package com.preciocuba.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.preciocuba.app.data.ActualizacionInfo
import com.preciocuba.app.data.Actualizador
import com.preciocuba.app.data.FirmasApk
import com.preciocuba.app.ui.components.CargandoBonito
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** Banner automatico que aparece en el mapa cuando hay una version nueva. */
@Composable
fun ActualizacionBanner(info: ActualizacionInfo, onActualizar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Nueva versión ${info.versionName} disponible",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    info.notas.lineSequence().firstOrNull().orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button(onClick = onActualizar) {
                Text("Actualizar")
            }
        }
    }
}

/** Barra de progreso redondeada con degradado verde -> ambar. */
@Composable
fun ProgressBarBonita(fraccion: Float, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraccion.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF1B5E20), Color(0xFFFFB300))
                        )
                    )
            )
        }
        Spacer(Modifier.padding(vertical = 4.dp))
        Text(
            "${(fraccion * 100).toInt()}%",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * Pantalla de actualizacion: muestra las mejoras de la version nueva, descarga
 * la APK con barra de progreso (inicia sola al abrir) y abre el instalador de
 * Android. Antes de instalar compara las firmas: si la app instalada viene de
 * otra llave, Android rechazaria la actualizacion y se le explica al usuario.
 */
@Composable
fun ActualizacionScreen(info: ActualizacionInfo, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var fraccion by remember { mutableFloatStateOf(0f) }
    var descargando by remember { mutableStateOf(false) }
    var archivoListo by remember { mutableStateOf<File?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var conflictoFirma by remember { mutableStateOf(false) }

    fun abrirInstalador(archivo: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context, "${context.packageName}.fileprovider", archivo
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            error = "No se pudo abrir el instalador de Android."
        }
    }

    fun iniciarDescarga() {
        descargando = true
        error = null
        conflictoFirma = false
        scope.launch {
            val archivo = File(context.filesDir, "actualizaciones/PrecioCuba-update.apk")
            archivo.parentFile.mkdirs()
            try {
                withContext(Dispatchers.IO) {
                    Actualizador.descargarApk(info.apkUrl, archivo) { f ->
                        scope.launch { fraccion = f }
                    }
                }
                descargando = false
                archivoListo = archivo
            } catch (e: Exception) {
                descargando = false
                error = "No se pudo descargar. Revisa tu conexión e inténtalo de nuevo."
            }
        }
    }

    // La descarga inicia automaticamente al entrar a esta pantalla.
    LaunchedEffect(Unit) {
        iniciarDescarga()
    }

    // Al terminar la descarga se compara la firma de la APK con la de la app
    // instalada: si son distintas, Android rechazaria la actualizacion, asi que
    // se explica el problema y los pasos a seguir antes de abrir el instalador.
    LaunchedEffect(archivoListo) {
        archivoListo?.let { archivo ->
            if (FirmasApk.mismaFirma(context, archivo) == false) {
                conflictoFirma = true
            } else {
                abrirInstalador(archivo)
            }
        }
    }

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
            Text("Actualización", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.padding(vertical = 12.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Nueva versión ${info.versionName}", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Mejoras de esta actualización:",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
                info.notas.split("\n").filter { it.isNotBlank() }.forEach { nota ->
                    Row {
                        Text("• ")
                        Text(nota, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(Modifier.padding(vertical = 12.dp))
        if (descargando || fraccion > 0f) {
            ProgressBarBonita(fraccion)
            Spacer(Modifier.padding(vertical = 8.dp))
            if (descargando) {
                CargandoBonito("Descargando actualización…")
            } else {
                Text("Descarga completa", style = MaterialTheme.typography.bodyMedium)
            }
        }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        if (conflictoFirma) {
            Spacer(Modifier.padding(vertical = 8.dp))
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "No se puede actualizar así",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        "La app que tienes instalada se firmó con una llave distinta " +
                            "(eso pasó en las versiones anteriores a la 1.8). Android no " +
                            "permite actualizar entre firmas diferentes: por eso aparece " +
                            "el error \"conflicto con un paquete\".",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        "Solución: desinstala la versión anterior de PrecioCuba e instala " +
                            "esta APK de nuevo. Tus reportes locales se borrarán; si guardas " +
                            "tus precios en la nube, seguirán ahí.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Button(
                        onClick = {
                            conflictoFirma = false
                            archivoListo?.let { abrirInstalador(it) }
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                    ) {
                        Text("Abrir instalador de todos modos")
                    }
                    TextButton(onClick = { conflictoFirma = false }) {
                        Text("Cancelar")
                    }
                }
            }
        }
        Spacer(Modifier.padding(vertical = 12.dp))
        if (error != null) {
            Button(onClick = ::iniciarDescarga, modifier = Modifier.fillMaxWidth()) {
                Text("Reintentar descarga")
            }
        }
        Text(
            "Android pedirá tu confirmación final en el instalador del sistema.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
