package com.preciocuba.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.preciocuba.app.data.PrecioRepository
import com.preciocuba.app.data.Producto
import com.preciocuba.app.data.ProductosCatalogo

/** Dialogo con rejilla visual de productos y opcion de agregar uno nuevo. */
@Composable
fun ProductoGridDialog(
    repo: PrecioRepository,
    productoActualId: String?,
    onDismiss: () -> Unit,
    onSelect: (Producto) -> Unit,
    onAgregar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Elige un producto") },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(repo.productos, key = { it.id }) { prod ->
                    ProductCard(
                        producto = prod,
                        seleccionada = prod.id == productoActualId,
                        onClick = { onSelect(prod) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    TileAgregarProducto(onClick = onAgregar)
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}

/** Tarjeta para abrir el formulario de producto nuevo. */
@Composable
fun TileAgregarProducto(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "Agregar producto",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/** Formulario para crear un producto propio (nombre, categoria y unidad). */
@Composable
fun NuevoProductoDialog(
    repo: PrecioRepository,
    onDismiss: () -> Unit,
    onCreado: (Producto) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Abarrotes") }
    var unidad by remember { mutableStateOf("libra") }
    val categorias = listOf(
        "Granos", "Abarrotes", "Lácteos", "Proteínas", "Carnes", "Horneados", "Personalizado"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo producto") },
        text = {
            Column {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del producto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.padding(vertical = 4.dp))
                SelectField("Categoría", categoria, categorias, { categoria = it })
                SelectField("Unidad por defecto", unidad, ProductosCatalogo.unidades, { unidad = it })
            }
        },
        confirmButton = {
            TextButton(
                enabled = nombre.isNotBlank(),
                onClick = { onCreado(repo.agregarProducto(nombre, categoria, unidad)) }
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
