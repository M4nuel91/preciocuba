package com.preciocuba.app.ui.components

import androidx.compose.ui.graphics.Color

/**
 * Paleta con un color distinto por producto. El mapa pinta cada marcador con el
 * color de su producto y los chips de filtro muestran el mismo punto de color,
 * para que cada producto se reconozca facil.
 */
val PALETA_PRODUCTOS = listOf(
    Color(0xFF1B5E20), // verde
    Color(0xFFE65100), // naranja
    Color(0xFF0D47A1), // azul
    Color(0xFF6A1B9A), // morado
    Color(0xFF00695C), // verde azulado
    Color(0xFFB71C1C), // rojo
    Color(0xFF4E342E), // cafe
    Color(0xFF283593), // indigo
    Color(0xFFAD1457), // fucsia
    Color(0xFF00838F), // celesta oscuro
    Color(0xFFF9A825), // ambar
    Color(0xFF558B2F), // lima oscuro
    Color(0xFF4A148C), // violeta
    Color(0xFF006064)  // turquesa oscuro
)

/** Color asignado a un producto por su posicion en el catalogo. */
fun colorProducto(indice: Int): Color =
    PALETA_PRODUCTOS[indice % PALETA_PRODUCTOS.size]
