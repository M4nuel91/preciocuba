package com.preciocuba.app.ui

import android.widget.Toast
import com.preciocuba.app.BuildConfig
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.osmdroid.util.GeoPoint
import com.preciocuba.app.data.ActualizacionInfo
import com.preciocuba.app.data.Actualizador
import com.preciocuba.app.data.Sincronizador
import com.preciocuba.app.data.SupabaseNube
import com.preciocuba.app.data.PuntoPrecio
import com.preciocuba.app.data.PrecioRepository
import com.preciocuba.app.ui.components.LineaCargando
import com.preciocuba.app.ui.screens.AcercaScreen
import com.preciocuba.app.ui.screens.ActualizacionScreen
import com.preciocuba.app.ui.screens.ConfigScreen
import com.preciocuba.app.ui.screens.DetalleScreen
import com.preciocuba.app.ui.screens.AyudaScreen
import com.preciocuba.app.ui.screens.MapScreen
import com.preciocuba.app.ui.screens.PerfilScreen
import com.preciocuba.app.ui.screens.RutaScreen
import com.preciocuba.app.ui.screens.ReportScreen
import com.preciocuba.app.ui.screens.SearchScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

/** Secciones de la barra inferior. */
enum class Tab(val titulo: String, val icono: ImageVector) {
    Mapa("Mapa", Icons.Filled.LocationOn),
    Buscar("Buscar", Icons.Filled.Search),
    Reportar("Reportar", Icons.Filled.Add),
    Perfil("Perfil", Icons.Filled.Person)
}

/** Navegacion principal: 4 pestañas + detalle, ayuda, configuracion y acerca de. */
@Composable
fun PrecioCubaApp(repo: PrecioRepository, modoOscuro: MutableState<String>) {
    val context = LocalContext.current
    var tab by remember { mutableStateOf(Tab.Mapa) }
    var puntoDetalle by remember { mutableStateOf<PuntoPrecio?>(null) }
    var pantalla by remember { mutableStateOf<String?>(null) }
    var reportePrevio by remember { mutableStateOf<PuntoPrecio?>(null) }
    var rutaPunto by remember { mutableStateOf<PuntoPrecio?>(null) }
    var actualizacion by remember { mutableStateOf<ActualizacionInfo?>(null) }
    var verificando by remember { mutableStateOf(false) }
    var sincronizando by remember { mutableStateOf(false) }
    var mapaProducto by remember { mutableStateOf<String?>(null) }
    var mapaCentro by remember { mutableStateOf<GeoPoint?>(null) }
    var destacarPuntoId by remember { mutableStateOf<String?>(null) }

    // Detecta automaticamente si hay una version nueva publicada en GitHub,
    // como maximo una vez cada 5 minutos para no estar consultando de fondo.
    LaunchedEffect(tab) {
        if (repo.puedeRevisarActualizacion()) {
            verificando = true
            val info = withContext(Dispatchers.IO) { Actualizador.consultarManifest() }
            repo.marcarRevisionActualizacion()
            if (info != null && info.versionCode > BuildConfig.VERSION_CODE) {
                actualizacion = info
            }
            verificando = false
        }
    }

    // Sincroniza los precios con la nube al arrancar: Supabase (bidireccional)
    // si esta configurada, si no, GitHub de solo lectura.
    LaunchedEffect(Unit) {
        sincronizando = true
        withContext(Dispatchers.IO) {
            if (repo.supabaseUrl.isNotBlank() && repo.supabaseKey.isNotBlank()) {
                SupabaseNube.sincronizar(repo, SupabaseNube.Config(repo.supabaseUrl, repo.supabaseKey))
            } else {
                Sincronizador.sincronizar(repo)
            }
        }
        sincronizando = false
    }

    fun toast(mensaje: String) {
        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
    }

    BackHandler(enabled = puntoDetalle != null || pantalla != null || rutaPunto != null) {
        when {
            rutaPunto != null -> rutaPunto = null
            puntoDetalle != null -> puntoDetalle = null
            else -> pantalla = null
        }
    }

    val scope = rememberCoroutineScope()

    fun revisarActualizacion() {
        scope.launch {
            verificando = true
            val info = withContext(Dispatchers.IO) { Actualizador.consultarManifest() }
            repo.marcarRevisionActualizacion()
            if (info != null && info.versionCode > BuildConfig.VERSION_CODE) {
                actualizacion = info
                toast("Nueva versión ${info.versionName} disponible")
            } else {
                toast("Ya tienes la última versión")
            }
            verificando = false
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(Modifier.fillMaxSize()) {
            if (sincronizando) LineaCargando("Sincronizando precios con la nube…")
            if (verificando) LineaCargando("Buscando actualizaciones…")
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    puntoDetalle != null -> DetalleScreen(
                        repo = repo,
                        punto = puntoDetalle!!,
                        onBack = { puntoDetalle = null },
                        onActualizar = { p ->
                            reportePrevio = p
                            puntoDetalle = null
                            tab = Tab.Reportar
                        },
                        onVerRuta = {
                            rutaPunto = puntoDetalle
                            puntoDetalle = null
                        }
                    )
                    rutaPunto != null -> RutaScreen(
                        repo = repo,
                        punto = rutaPunto!!,
                        onBack = { rutaPunto = null }
                    )
                    pantalla == "actualizacion" && actualizacion != null -> ActualizacionScreen(
                        info = actualizacion!!,
                        onBack = { pantalla = null }
                    )
                    pantalla == "ayuda" -> AyudaScreen(onBack = { pantalla = null })
                    pantalla == "config" -> ConfigScreen(
                        repo = repo,
                        modoOscuro = modoOscuro,
                        onBack = { pantalla = null },
                        onRevisarActualizacion = ::revisarActualizacion,
                        onBorrarCache = {
                            repo.borrarCache()
                            toast("Caché restaurada con datos semilla")
                        }
                    )
                    pantalla == "acerca" -> AcercaScreen(onBack = { pantalla = null })
                    else -> when (tab) {
                        Tab.Mapa -> MapScreen(
                            repo = repo,
                            onPuntoClick = { puntoDetalle = it },
                            actualizacion = actualizacion,
                            onActualizar = { pantalla = "actualizacion" },
                            productoFiltro = mapaProducto,
                            onProductoFiltroChange = { mapaProducto = it },
                            centroSolicitado = mapaCentro,
                            destacarPuntoId = destacarPuntoId
                        )
                        Tab.Buscar -> SearchScreen(
                            repo = repo,
                            onPuntoClick = { puntoDetalle = it },
                            onVerProductoEnMapa = { productoId ->
                                mapaProducto = productoId
                                val primero = repo.puntosVisibles(productoId).minByOrNull { it.precio }
                                mapaCentro = primero?.let { GeoPoint(it.latitud, it.longitud) }
                                destacarPuntoId = primero?.id
                                tab = Tab.Mapa
                            },
                            onVerPuntoEnMapa = { p ->
                                mapaProducto = null
                                mapaCentro = GeoPoint(p.latitud, p.longitud)
                                destacarPuntoId = p.id
                                tab = Tab.Mapa
                            }
                        )
                        Tab.Reportar -> ReportScreen(
                            repo = repo,
                            previo = reportePrevio,
                            onDone = {
                                reportePrevio = null
                                tab = Tab.Mapa
                                toast("Precio reportado. ¡Gracias por compartir!")
                            }
                        )
                        Tab.Perfil -> PerfilScreen(
                            repo = repo,
                            onAyuda = { pantalla = "ayuda" },
                            onConfig = { pantalla = "config" },
                            onAcerca = { pantalla = "acerca" }
                        )
                    }
                }
            }
            if (puntoDetalle == null && pantalla == null && rutaPunto == null) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    Tab.entries.forEach { t ->
                        NavigationBarItem(
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            selected = tab == t,
                            onClick = {
                                tab = t
                                if (t != Tab.Reportar) reportePrevio = null
                            },
                            icon = { Icon(t.icono, contentDescription = t.titulo) },
                            label = { Text(t.titulo) }
                        )
                    }
                }
                }
            }
        }
    }
}
