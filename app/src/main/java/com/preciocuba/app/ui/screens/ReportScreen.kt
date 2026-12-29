package com.preciocuba.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.preciocuba.app.data.PuntoPrecio
import com.preciocuba.app.data.aplicarJitter
import com.preciocuba.app.data.convertirAPesos
import com.preciocuba.app.data.PrecioRepository
import com.preciocuba.app.data.ProductosCatalogo
import com.preciocuba.app.data.UbicacionesCuba
import com.preciocuba.app.data.formatoPrecio
import com.preciocuba.app.ui.components.BotonMiUbicacion
import com.preciocuba.app.ui.components.HeaderMarca
import com.preciocuba.app.ui.components.NuevoProductoDialog
import com.preciocuba.app.ui.components.ProductCard
import com.preciocuba.app.ui.components.SelectField
import com.preciocuba.app.ui.components.TileAgregarProducto
import org.osmdroid.util.GeoPoint
import kotlin.random.Random

/**
 * Reporte de precio en 3 pasos: producto (rejilla visual), precio y ubicacion.
 * Sin fotos, sin texto libre y sin registro obligatorio. Permite agregar
 * productos nuevos desde el propio selector.
 */
@Composable
fun ReportScreen(repo: PrecioRepository, previo: PuntoPrecio?, onDone: () -> Unit) {
    var paso by remember { mutableIntStateOf(1) }
    var productoId by remember { mutableStateOf(previo?.productoId ?: repo.productos.first().id) }
    var precio by remember {
        mutableStateOf(previo?.precio?.let { formatoPrecio(it) } ?: "")
    }
    var unidad by remember {
        mutableStateOf(previo?.unidad ?: repo.productos.first().unidadDefault)
    }
    var provincia by remember { mutableStateOf(previo?.provincia ?: "La Habana") }
    var municipio by remember { mutableStateOf(previo?.municipio ?: "Vedado") }
    var comunidad by remember {
        mutableStateOf(previo?.comunidad ?: UbicacionesCuba.zonasComunidad.first())
    }
    var gpsPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var mostrarNuevo by remember { mutableStateOf(false) }
    var moneda by remember { mutableStateOf("CUP") }
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current

    fun continuar() {
        val valor = precio.toDoubleOrNull()
        if (valor == null || valor <= 0) {
            error = "Ingresa un precio válido"
        } else {
            error = null
            paso = 3
        }
    }

    fun publicar() {
        val valor = precio.toDoubleOrNull()
        if (valor == null || valor <= 0) {
            error = "Ingresa un precio válido"
            paso = 2
            return
        }
        val baseLat: Double
        val baseLng: Double
        if (gpsPoint != null) {
            baseLat = gpsPoint!!.latitude
            baseLng = gpsPoint!!.longitude
        } else {
            val coords = UbicacionesCuba.coordenadas(provincia, municipio)
            if (coords == null) {
                error = "Selecciona una ubicación válida"
                return
            }
            baseLat = coords.lat
            baseLng = coords.lng
        }
        val variacion = if (gpsPoint != null) 0.0 else 0.004
        val (precioCUP, monedaOriginal) = convertirAPesos(valor, moneda, repo.tasaCambio)
        try {
            repo.reportar(
                PuntoPrecio(
                    id = "punto_${System.currentTimeMillis()}",
                    productoId = productoId,
                    precio = precioCUP,
                    monedaOriginal = monedaOriginal,
                    precioOriginal = if (monedaOriginal != null) valor else null,
                    unidad = unidad,
                    latitud = aplicarJitter(baseLat, variacion) { a, b -> Random.nextDouble(a, b) },
                    longitud = aplicarJitter(baseLng, variacion) { a, b -> Random.nextDouble(a, b) },
                    nombrePunto = "Punto reportado en $comunidad, $municipio",
                    provincia = provincia,
                    municipio = municipio,
                    comunidad = comunidad,
                    timestamp = System.currentTimeMillis()
                )
            )
            haptics.performHapticFeedback(
                androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress
            )
            onDone()
        } catch (e: Exception) {
            error = "No se pudo publicar el precio: ${e.message}"
        }
    }

    Column(Modifier.fillMaxSize()) {
        HeaderMarca("Reportar", "Comparte un precio en 3 pasos")
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text("Paso $paso de 3", style = MaterialTheme.typography.labelLarge)
            LinearProgressIndicator(
                progress = { paso / 3f },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
        }

        when (paso) {
            1 -> Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
                Text(
                    "1. ¿Qué producto compraste?",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(repo.productos, key = { it.id }) { prod ->
                        ProductCard(
                            producto = prod,
                            seleccionada = productoId == prod.id,
                            onClick = {
                                productoId = prod.id
                                unidad = prod.unidadDefault
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        TileAgregarProducto(
                            onClick = { mostrarNuevo = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Button(
                    onClick = { error = null; paso = 2 },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                ) {
                    Text("Continuar")
                }
            }
            else -> Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                if (paso == 2) {
                    Text("2. ¿A qué precio lo compraste?", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = precio,
                        onValueChange = { precio = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text(if (moneda == "USD") "Precio en USD" else "Precio en CUP") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    SelectField(
                        label = "Moneda de pago",
                        value = moneda,
                        options = listOf("CUP", "USD"),
                        onSelect = { moneda = it }
                    )
                    if (moneda == "USD") {
                        Text(
                            "Se convertirá a CUP con la tasa de cambio: ${formatoPrecio(repo.tasaCambio)} CUP por USD",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.padding(vertical = 8.dp))
                    SelectField(
                        label = "Unidad de medida",
                        value = unidad,
                        options = ProductosCatalogo.unidades,
                        onSelect = { unidad = it }
                    )
                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                    Row(Modifier.padding(top = 16.dp)) {
                        TextButton(onClick = { paso = 1 }) { Text("Atrás") }
                        Button(onClick = ::continuar) { Text("Continuar") }
                    }
                } else {
                    Text("3. ¿Dónde lo compraste?", style = MaterialTheme.typography.titleLarge)
                    SelectField(
                        label = "Provincia",
                        value = provincia,
                        options = UbicacionesCuba.provincias.keys.toList(),
                        onSelect = { p ->
                            provincia = p
                            municipio = UbicacionesCuba.municipiosDe(p).firstOrNull() ?: ""
                        }
                    )
                    SelectField(
                        label = "Municipio",
                        value = municipio,
                        options = UbicacionesCuba.municipiosDe(provincia),
                        onSelect = { municipio = it }
                    )
                    SelectField(
                        label = "Comunidad / zona",
                        value = comunidad,
                        options = UbicacionesCuba.zonasComunidad,
                        onSelect = { comunidad = it }
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BotonMiUbicacion(onUbicacion = { lat, lng -> gpsPoint = GeoPoint(lat, lng) })
                        Text(
                            if (gpsPoint != null) "Usando tu ubicación GPS"
                            else "GPS opcional: toca el pin para usar tu ubicación",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                    Row(Modifier.padding(top = 16.dp)) {
                        TextButton(onClick = { paso = 2 }) { Text("Atrás") }
                        Button(onClick = ::publicar) { Text("Publicar precio") }
                    }
                }
            }
        }
    }

    if (mostrarNuevo) {
        NuevoProductoDialog(
            repo = repo,
            onDismiss = { mostrarNuevo = false },
            onCreado = {
                productoId = it.id
                unidad = it.unidadDefault
                mostrarNuevo = false
            }
        )
    }
}
