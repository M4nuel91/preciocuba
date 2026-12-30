package com.preciocuba.app.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.location.Location
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.preciocuba.app.R
import com.preciocuba.app.data.ActualizacionInfo
import com.preciocuba.app.data.Producto
import com.preciocuba.app.data.PuntoPrecio
import com.preciocuba.app.data.PrecioRepository
import com.preciocuba.app.data.UbicacionesCuba
import com.preciocuba.app.data.formatoPrecio
import com.preciocuba.app.data.horaRelativa
import com.preciocuba.app.ui.components.BotonMiUbicacion
import com.preciocuba.app.ui.components.HeaderMarca
import com.preciocuba.app.ui.components.SelectField
import com.preciocuba.app.ui.components.colorProducto
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import kotlin.math.floor

private data class GrupoMapa(val centro: GeoPoint, val puntos: List<PuntoPrecio>)

/**
 * Mapa en cuadrado con filtros limpios en un dialogo. El zoom ocurre DENTRO del
 * cuadrado. Tu ubicacion aparece con un punto azul y los puntos buscados desde
 * la pestaña Buscar se resaltan con una estrella ambar.
 */
@Composable
fun MapScreen(
    repo: PrecioRepository,
    onPuntoClick: (PuntoPrecio) -> Unit,
    actualizacion: ActualizacionInfo? = null,
    onActualizar: () -> Unit = {},
    productoFiltro: String? = null,
    onProductoFiltroChange: (String?) -> Unit = {},
    centroSolicitado: GeoPoint? = null,
    destacarPuntoId: String? = null
) {
    val context = LocalContext.current
    var provinciaFiltro by remember { mutableStateOf<String?>(null) }
    var municipioFiltro by remember { mutableStateOf<String?>(null) }
    var distanciaMax by remember { mutableStateOf<Double?>(null) }
    var precioMax by remember { mutableStateOf<Double?>(null) }
    var mostrarFiltros by remember { mutableStateOf(false) }
    var miUbicacion by remember { mutableStateOf<GeoPoint?>(null) }
    var siguiendo by remember { mutableStateOf<Boolean>(false) }
    val scrollFlag = remember { arrayOfNulls<Boolean>(1) }
    var zoom by remember { mutableFloatStateOf(15f) }
    var centroMapa by remember { mutableStateOf(GeoPoint(23.1136, -82.3666)) }
    var referencia by remember { mutableStateOf<GeoPoint?>(null) }
    var centroAplicado by remember { mutableStateOf<GeoPoint?>(null) }
    val mapHolder = remember { arrayOfNulls<MapView>(1) }
    val keyHolder = remember { arrayOfNulls<String>(1) }
    val userMarkerHolder = remember { arrayOfNulls<Marker>(1) }
    val filtroAjusteHolder = remember { arrayOfNulls<String?>(1) }

    LaunchedEffect(centroSolicitado) {
        centroSolicitado?.let { centroMapa = it }
    }

    // Seguimiento en vivo: mientras "siguiendo" esta activo, tu punto y el mapa
    // se mueven contigo, como en los mapas actuales. Se detiene al mover el mapa.
    DisposableEffect(siguiendo) {
        var client: FusedLocationProviderClient? = null
        var callback: LocationCallback? = null
        val permiso = ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (siguiendo && permiso == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            val fused = LocationServices.getFusedLocationProviderClient(context)
            client = fused
            val cb = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    result.locations.lastOrNull()?.let { loc ->
                        val geo = GeoPoint(loc.latitude, loc.longitude)
                        miUbicacion = geo
                        referencia = geo
                        scrollFlag[0] = true
                        centroMapa = geo
                    }
                }
            }
            callback = cb
            val request = LocationRequest.Builder(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY, 5000L
            ).setMinUpdateIntervalMillis(2000L).build()
            try {
                fused.requestLocationUpdates(request, cb, Looper.getMainLooper())
            } catch (e: Exception) {
            }
        }
        onDispose {
            try {
                callback?.let { client?.removeLocationUpdates(it) }
            } catch (e: Exception) {
            }
        }
    }

    // Al elegir un producto, deja de seguir tu GPS para que el mapa muestre
    // los puntos de ese producto en vez de recentrarse en ti.
    LaunchedEffect(productoFiltro) {
        if (productoFiltro != null) siguiendo = false
    }

    val puntosBase = repo.puntosVisibles(productoFiltro)
    val referenciaEfectiva = referencia
        ?: repo.ubicacionLatitud?.let { lat ->
            repo.ubicacionLongitud?.let { lng -> GeoPoint(lat, lng) }
        }
        ?: centroMapa
    val puntosFiltrados = puntosBase.filter { p ->
        val okPrecio = precioMax == null || p.precio <= precioMax!!
        val okDistancia = if (distanciaMax == null) true else
            distanciaEnMetros(referenciaEfectiva, GeoPoint(p.latitud, p.longitud)) <= distanciaMax!!
        val okProvincia = provinciaFiltro == null || p.provincia == provinciaFiltro
        val okMunicipio = municipioFiltro == null || p.municipio == municipioFiltro
        okPrecio && okDistancia && okProvincia && okMunicipio
    }
    // El "mas barato" solo tiene sentido dentro de un producto seleccionado;
    // con "Todos" se muestra el punto mas cercano en su lugar.
    val masBarato = if (productoFiltro != null) puntosFiltrados.minByOrNull { it.precio } else null
    val masCercano = puntosFiltrados.minByOrNull {
        distanciaEnMetros(referenciaEfectiva, GeoPoint(it.latitud, it.longitud))
    }

    // Clustering segun el zoom: celdas geograficas mas grandes al alejar.
    val celda = when {
        zoom < 12f -> 0.08
        zoom < 14f -> 0.03
        zoom < 16f -> 0.01
        else -> 0.0
    }
    val grupos: List<GrupoMapa> = if (celda == 0.0) {
        puntosFiltrados.map { GrupoMapa(GeoPoint(it.latitud, it.longitud), listOf(it)) }
    } else {
        puntosFiltrados.groupBy { p ->
            "${floor(p.latitud / celda)}|${floor(p.longitud / celda)}"
        }.values.map { lista ->
            GrupoMapa(
                GeoPoint(lista.map { it.latitud }.average(), lista.map { it.longitud }.average()),
                lista
            )
        }
    }
    val markersKey = grupos.joinToString("|") { g -> g.puntos.joinToString(",") { it.id } } +
        "|dest:" + destacarPuntoId

    val filtrosActivos = listOf(
        provinciaFiltro != null, municipioFiltro != null, distanciaMax != null, precioMax != null
    ).count { it }

    fun limpiarFiltros() {
        provinciaFiltro = null
        municipioFiltro = null
        distanciaMax = null
        precioMax = null
    }

    Column(Modifier.fillMaxSize()) {
        HeaderMarca("Mapa de precios", "El más barato cerca de ti")
        if (actualizacion != null) {
            ActualizacionBanner(actualizacion!!, onActualizar)
        }
        LazyRow(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                FilterChip(
                    selected = productoFiltro == null,
                    onClick = { onProductoFiltroChange(null) },
                    label = { Text("Todos") }
                )
            }
            items(repo.productos, key = { it.id }) { prod ->
                FilterChip(
                    selected = productoFiltro == prod.id,
                    onClick = { onProductoFiltroChange(if (productoFiltro == prod.id) null else prod.id) },
                    leadingIcon = {
                        Box(
                            Modifier
                                .size(10.dp)
                                .background(
                                    colorProducto(repo.productos.indexOf(prod).coerceAtLeast(0)),
                                    CircleShape
                                )
                        )
                    },
                    label = { Text(prod.nombre) }
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = { mostrarFiltros = true }, modifier = Modifier.weight(1f)) {
                Text(
                    if (filtrosActivos > 0) "Filtros ($filtrosActivos)"
                    else "Filtros de ubicación y precio"
                )
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }
            if (filtrosActivos > 0) {
                IconButton(onClick = ::limpiarFiltros) {
                    Icon(Icons.Filled.Close, contentDescription = "Limpiar filtros")
                }
            }
        }

        val destacado = masBarato ?: masCercano
        if (destacado != null) {
            val distancia = distanciaEnMetros(
                referenciaEfectiva, GeoPoint(destacado.latitud, destacado.longitud)
            )
            Card(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    Modifier.background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer
                            )
                        )
                    )
                ) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        if (masBarato != null) "El más barato de ${repo.productoPorId(masBarato.productoId).nombre} cerca de ti"
                        else "Punto de precio más cercano",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "${repo.productoPorId(destacado.productoId).nombre}: " +
                            "${formatoPrecio(destacado.precio)} CUP / ${destacado.unidad}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "${destacado.nombrePunto} · a ${distancia.toInt()} m · " +
                            horaRelativa(destacado.timestamp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                }
            }
        }

        // Mapa en cuadrado: el zoom ocurre dentro de el, sin distorsiones.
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
                            mapHolder[0] = this
                            setTileSource(TileSourceFactory.MAPNIK)
                            setMultiTouchControls(true)
                            setBuiltInZoomControls(false)
                            controller.setZoom(15.0)
                            controller.setCenter(centroMapa)
                            addMapListener(object : MapListener {
                                override fun onScroll(event: ScrollEvent): Boolean {
                                    if (scrollFlag[0] == true) scrollFlag[0] = false
                                    else siguiendo = false
                                    return false
                                }
                                override fun onZoom(event: ZoomEvent): Boolean {
                                    zoom = this@apply.zoomLevelDouble.toFloat()
                                    return false
                                }
                            })
                            onResume()
                        }
                    },
                    onRelease = {
                        it.onPause()
                        mapHolder[0] = null
                        userMarkerHolder[0] = null
                    },
                    update = { map ->
                        if (centroAplicado != centroMapa) {
                            scrollFlag[0] = true
                            map.controller.setCenter(centroMapa)
                            centroAplicado = centroMapa
                        }
                        // Solo redibuja marcadores cuando cambian los datos,
                        // no en cada zoom: evita parpadeos y distorsiones.
                        if (keyHolder[0] != markersKey) {
                            map.overlays.removeAll { it is Marker }
                            userMarkerHolder[0] = null
                            grupos.forEach { grupo ->
                                val marker = Marker(map)
                                marker.position = grupo.centro
                                if (grupo.puntos.size == 1) {
                                    val p = grupo.puntos.first()
                                    val esMasBarato = masBarato?.id == p.id
                                    if (p.id == destacarPuntoId) {
                                        marker.setIcon(context.getDrawable(R.drawable.ic_pin_destacado))
                                    } else {
                                        val indice = repo.productos.indexOfFirst {
                                            it.id == p.productoId
                                        }
                                        marker.setIcon(
                                            productIcon(
                                                context,
                                                repo.productoPorId(p.productoId),
                                                colorProducto(indice.coerceAtLeast(0)),
                                                esMasBarato
                                            )
                                        )
                                    }
                                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                    marker.title =
                                        "${repo.productoPorId(p.productoId).nombre}: " +
                                            "${formatoPrecio(p.precio)} CUP / ${p.unidad}"
                                    marker.snippet = "${p.nombrePunto}\n${horaRelativa(p.timestamp)}"
                                    marker.setOnMarkerClickListener { m, _ ->
                                        if (m === marker) {
                                            onPuntoClick(p)
                                            true
                                        } else false
                                    }
                                } else {
                                    marker.setIcon(clusterIcon(context, grupo.puntos.size))
                                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                                    marker.title = "${grupo.puntos.size} puntos de precio"
                                    marker.snippet = "Toca para acercar el mapa"
                                    marker.setOnMarkerClickListener { m, _ ->
                                        if (m === marker) {
                                            map.controller.setZoom((map.zoomLevelDouble + 3).coerceAtMost(19.0))
                                            map.controller.setCenter(grupo.centro)
                                            true
                                        } else false
                                    }
                                }
                                map.overlays.add(marker)
                            }
                            keyHolder[0] = markersKey
                        }
                        // Tu ubicacion se mueve sin redibujar los demas marcadores:
                        // antes cada aktualizacion GPS redibujaba todos los iconos
                        // (nuevos bitmaps) y el mapa se trababa.
                        val um = userMarkerHolder[0]
                        if (um == null) {
                            miUbicacion?.let { geo ->
                                val marker = Marker(map).apply {
                                    position = geo
                                    title = "Tu ubicación"
                                    setIcon(context.getDrawable(R.drawable.ic_pin_user))
                                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                                }
                                map.overlays.add(marker)
                                userMarkerHolder[0] = marker
                            }
                        } else {
                            miUbicacion?.let { um.position = it }
                        }
                        map.invalidate()
                        // Al CAMBIAR el producto, ajusta el zoom una sola vez a sus
                        // puntos (y a ti si estas localizado), sin pelearse con el GPS.
                        if (filtroAjusteHolder[0] != productoFiltro) {
                            filtroAjusteHolder[0] = productoFiltro
                            if (productoFiltro != null && puntosFiltrados.isNotEmpty()) {
                                try {
                                    scrollFlag[0] = true
                                    val puntosGeo = puntosFiltrados.map {
                                        GeoPoint(it.latitud, it.longitud)
                                    }
                                    val conUsuario = puntosGeo + listOfNotNull(miUbicacion)
                                    if (conUsuario.size == 1) {
                                        map.controller.setZoom(16.0)
                                        map.controller.setCenter(conUsuario.first())
                                    } else {
                                        map.zoomToBoundingBox(
                                            BoundingBox.fromGeoPoints(conUsuario),
                                            true, 120
                                        )
                                    }
                                } catch (e: Exception) {
                                }
                            }
                        }
                    }
                )
                Column(Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                    Card {
                        IconButton(onClick = { mapHolder[0]?.controller?.zoomIn() }) {
                            Text("+", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.padding(vertical = 4.dp))
                    Card {
                        IconButton(onClick = { mapHolder[0]?.controller?.zoomOut() }) {
                            Text("−", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                BotonMiUbicacion(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                    activo = siguiendo,
                    onUbicacion = { lat, lng ->
                        val geo = GeoPoint(lat, lng)
                        miUbicacion = geo
                        referencia = geo
                        scrollFlag[0] = true
                        centroMapa = geo
                        siguiendo = true
                    }
                )
            }
        }
    }

    if (mostrarFiltros) {
        AlertDialog(
            onDismissRequest = { mostrarFiltros = false },
            title = { Text("Filtros del mapa") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    SelectField(
                        label = "Provincia",
                        value = provinciaFiltro ?: "Todas",
                        options = listOf("Todas") + UbicacionesCuba.provincias.keys.toList(),
                        onSelect = { p ->
                            provinciaFiltro = if (p == "Todas") null else p
                            municipioFiltro = null
                        }
                    )
                    SelectField(
                        label = "Municipio",
                        value = municipioFiltro ?: "Todos",
                        options = listOf("Todos") + (
                            provinciaFiltro?.let { UbicacionesCuba.municipiosDe(it) }
                                ?: UbicacionesCuba.provincias.values.flatMap { it.keys }.distinct().sorted()
                            ),
                        onSelect = { m ->
                            municipioFiltro = if (m == "Todos") null else m
                            if (m != "Todos") {
                                val prov = provinciaFiltro ?: UbicacionesCuba.provinciaDeMunicipio(m)
                                val coords = UbicacionesCuba.coordenadas(prov ?: "", m)
                                if (coords != null) centroMapa = GeoPoint(coords.lat, coords.lng)
                            }
                        }
                    )
                    Text(
                        "Distancia",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Row {
                        FilterChip(
                            selected = distanciaMax == null,
                            onClick = { distanciaMax = null },
                            label = { Text("Sin límite") }
                        )
                        Spacer(Modifier.width(4.dp))
                        listOf(500.0 to "500 m", 1000.0 to "1 km", 3000.0 to "3 km").forEach { (valor, etiqueta) ->
                            FilterChip(
                                selected = distanciaMax == valor,
                                onClick = { distanciaMax = valor },
                                label = { Text(etiqueta) }
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                    }
                    Text(
                        "Precio máximo",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Row {
                        FilterChip(
                            selected = precioMax == null,
                            onClick = { precioMax = null },
                            label = { Text("Sin límite") }
                        )
                        Spacer(Modifier.width(4.dp))
                        listOf(100.0 to "100", 300.0 to "300", 600.0 to "600", 1000.0 to "1000", 4000.0 to "4000").forEach { (valor, etiqueta) ->
                            FilterChip(
                                selected = precioMax == valor,
                                onClick = { precioMax = valor },
                                label = { Text("$etiqueta CUP") }
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarFiltros = false }) { Text("Listo") }
            },
            dismissButton = {
                TextButton(onClick = ::limpiarFiltros) { Text("Limpiar") }
            }
        )
    }
}

/** Icono de cluster dibujado en runtime con el número de puntos dentro. */
private fun clusterIcon(context: Context, cantidad: Int): BitmapDrawable {
    val tamano = 120
    val bitmap = Bitmap.createBitmap(tamano, tamano, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.style = Paint.Style.FILL
    paint.color = android.graphics.Color.parseColor("#1B5E20")
    canvas.drawCircle(60f, 60f, 56f, paint)
    paint.color = android.graphics.Color.parseColor("#FFB300")
    canvas.drawCircle(60f, 60f, 44f, paint)
    paint.color = android.graphics.Color.parseColor("#1B5E20")
    paint.textSize = 48f
    paint.textAlign = Paint.Align.CENTER
    paint.isFakeBoldText = true
    canvas.drawText(cantidad.toString(), 60f, 60f + paint.textSize / 3, paint)
    return BitmapDrawable(context.resources, bitmap)
}

/** Icono de marcador por producto: color unico del producto e inicial. */
private fun productIcon(
    context: Context,
    producto: Producto,
    color: Color,
    esMasBarato: Boolean
): BitmapDrawable {
    val tamano = 96
    val bitmap = Bitmap.createBitmap(tamano, tamano, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.style = Paint.Style.FILL
    paint.color = android.graphics.Color.rgb(
        (color.red * 255).toInt(), (color.green * 255).toInt(), (color.blue * 255).toInt()
    )
    canvas.drawCircle(48f, 48f, 44f, paint)
    if (esMasBarato) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 8f
        paint.color = android.graphics.Color.parseColor("#FFB300")
        canvas.drawCircle(48f, 48f, 40f, paint)
        paint.style = Paint.Style.FILL
    }
    paint.color = android.graphics.Color.WHITE
    paint.textSize = 44f
    paint.textAlign = Paint.Align.CENTER
    paint.isFakeBoldText = true
    canvas.drawText(producto.nombre.take(1).uppercase(), 48f, 48f + paint.textSize / 3, paint)
    return BitmapDrawable(context.resources, bitmap)
}

private fun distanciaEnMetros(a: GeoPoint, b: GeoPoint): Float {
    val resultado = FloatArray(1)
    Location.distanceBetween(a.latitude, a.longitude, b.latitude, b.longitude, resultado)
    return resultado[0]
}
