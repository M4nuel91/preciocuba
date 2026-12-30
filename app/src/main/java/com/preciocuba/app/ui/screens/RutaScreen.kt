package com.preciocuba.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.preciocuba.app.R
import com.preciocuba.app.data.PuntoPrecio
import com.preciocuba.app.data.PrecioRepository
import com.preciocuba.app.ui.components.BotonMiUbicacion
import com.preciocuba.app.ui.components.CargandoBonito
import com.preciocuba.app.ui.components.obtenerUltimaUbicacion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private data class RutaResultado(
    val puntos: List<GeoPoint>,
    val distanciaMetros: Double?,
    val duracionSegundos: Double?,
    val exacta: Boolean
)

/**
 * Ruta "Cómo llegar" DENTRO de la app, en un mapa cuadrado como el principal.
 * La tarjeta superior muestra siempre el calculo (distancia y tiempo). Si no hay
 * ruta por carreteras, muestra la distancia en linea recta de forma amable.
 */
@Composable
fun RutaScreen(repo: PrecioRepository, punto: PuntoPrecio, onBack: () -> Unit) {
    val context = LocalContext.current
    var origen by remember { mutableStateOf<GeoPoint?>(null) }
    var resultado by remember { mutableStateOf<RutaResultado?>(null) }
    var cargando by remember { mutableStateOf(false) }
    val destino = GeoPoint(punto.latitud, punto.longitud)

    LaunchedEffect(Unit) {
        val permiso = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (permiso == PackageManager.PERMISSION_GRANTED) {
            obtenerUltimaUbicacion(context) { geo -> if (geo != null) origen = geo }
        }
    }

    LaunchedEffect(origen, punto.id) {
        val o = origen ?: return@LaunchedEffect
        cargando = true
        resultado = withContext(Dispatchers.IO) { calcularRuta(o, destino) }
        cargando = false
    }

    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
            }
            Column {
                Text("Cómo llegar", style = MaterialTheme.typography.titleLarge)
                Text(
                    punto.nombrePunto,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Card(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            Column(Modifier.padding(12.dp)) {
                when {
                    cargando -> CargandoBonito("Calculando ruta…")
                    resultado != null -> {
                        val r = resultado!!
                        val km = r.distanciaMetros?.let {
                            String.format(Locale.US, "%.1f", it / 1000)
                        } ?: "—"
                        if (r.exacta) {
                            val min = r.duracionSegundos?.div(60)?.toInt()?.toString() ?: "—"
                            Text("$km km · $min min", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Ruta por carreteras (OSRM + OpenStreetMap)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                "Distancia en línea recta: $km km",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "No hay ruta por carreteras disponible ahora; te muestro la línea directa.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    else -> Text(
                        "Toca el botón de ubicación para elegir tu punto de partida",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BotonMiUbicacion(onUbicacion = { lat, lng -> origen = GeoPoint(lat, lng) })
                    Text("Cambiar origen (GPS)", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
                AndroidView(
                    modifier = Modifier.matchParentSize(),
                    factory = { ctx ->
                        MapView(ctx).apply {
                            setTileSource(TileSourceFactory.MAPNIK)
                            setMultiTouchControls(true)
                            setBuiltInZoomControls(false)
                            controller.setZoom(15.0)
                            controller.setCenter(destino)
                            onResume()
                        }
                    },
                    onRelease = { it.onPause() },
                    update = { map ->
                        actualizarMapaRuta(map, origen, destino, resultado, punto.nombrePunto)
                    }
                )
            }
        }
    }
}

/** Dibuja la ruta (verde si es por carreteras, ambar si es linea recta). */
private fun actualizarMapaRuta(
    map: MapView,
    origen: GeoPoint?,
    destino: GeoPoint,
    resultado: RutaResultado?,
    tituloDestino: String
) {
    map.overlays.clear()
    val puntos = resultado?.puntos
    if (!puntos.isNullOrEmpty()) {
        val poly = Polyline(map).apply {
            setPoints(puntos)
            outlinePaint.color = android.graphics.Color.parseColor(
                if (resultado.exacta) "#1B5E20" else "#FFB300"
            )
            outlinePaint.strokeWidth = 8f
        }
        map.overlays.add(poly)
        try {
            map.zoomToBoundingBox(BoundingBox.fromGeoPoints(puntos), true, 100)
        } catch (e: Exception) {
            map.controller.setCenter(destino)
        }
    } else {
        map.controller.setCenter(destino)
    }
    map.overlays.add(
        Marker(map).apply {
            position = destino
            title = tituloDestino
            setIcon(map.context.getDrawable(R.drawable.ic_pin_cheap))
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        }
    )
    if (origen != null) {
        map.overlays.add(
            Marker(map).apply {
                position = origen
                title = "Tu ubicación de partida"
                setIcon(map.context.getDrawable(R.drawable.ic_pin_user))
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            }
        )
    }
    map.invalidate()
}

/** Calcula la ruta con OSRM; si falla, calcula la distancia en linea recta. */
private fun calcularRuta(origen: GeoPoint, destino: GeoPoint): RutaResultado {
    return try {
        val url = URL(
            "https://router.project-osrm.org/route/v1/driving/" +
                "${origen.longitude},${origen.latitude};${destino.longitude},${destino.latitude}" +
                "?overview=full&geometries=geojson"
        )
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        val json = conn.inputStream.bufferedReader().use { it.readText() }
        val routes = JSONObject(json).getJSONArray("routes")
        if (routes.length() == 0) throw Exception("Sin rutas")
        val route = routes.getJSONObject(0)
        val coords = route.getJSONObject("geometry").getJSONArray("coordinates")
        val puntos = (0 until coords.length()).map { i ->
            val c = coords.getJSONArray(i)
            GeoPoint(c.getDouble(1), c.getDouble(0))
        }
        RutaResultado(
            puntos = puntos,
            distanciaMetros = route.optDouble("distance"),
            duracionSegundos = route.optDouble("duration"),
            exacta = true
        )
    } catch (e: Exception) {
        val distancia = FloatArray(1)
        Location.distanceBetween(
            origen.latitude, origen.longitude, destino.latitude, destino.longitude, distancia
        )
        RutaResultado(listOf(origen, destino), distancia[0].toDouble(), null, exacta = false)
    }
}
