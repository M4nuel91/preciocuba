package com.preciocuba.app.data

/** Producto basico del canasta de precios de PrecioCuba. */
data class Producto(
    val id: String,
    val nombre: String,
    val categoria: String,
    val unidadDefault: String
)

/** Punto donde se reporto un precio. Funciona offline: se guarda en el dispositivo. */
data class PuntoPrecio(
    val id: String,
    val productoId: String,
    val precio: Double,
    val unidad: String,
    val latitud: Double,
    val longitud: Double,
    val nombrePunto: String,
    val provincia: String,
    val municipio: String,
    val comunidad: String,
    val timestamp: Long,
    val confirmaciones: Int = 1,
    val usuarioId: String? = null,
    val monedaOriginal: String? = null,
    val precioOriginal: Double? = null
)

/** Usuario local opcional. No hay registro obligatorio. */
data class Usuario(
    val id: String? = null,
    val municipio: String = "",
    val premium: Boolean = false
)

/** Alerta premium: avisa cuando el producto baja de un umbral de precio. */
data class Alerta(
    val id: String,
    val productoId: String,
    val umbralPrecio: Double,
    val municipio: String
)

/** Catalogo predefinido de productos basicos. */
object ProductosCatalogo {
    val lista = listOf(
        Producto("arroz", "Arroz", "Granos", "libra"),
        Producto("frijoles", "Frijoles", "Granos", "libra"),
        Producto("gandules", "Gandules", "Granos", "libra"),
        Producto("azucar", "Azúcar", "Granos", "libra"),
        Producto("sal", "Sal", "Granos", "kilo"),
        Producto("fideos", "Fideos", "Abarrotes", "paquete"),
        Producto("aceite", "Aceite comestible", "Abarrotes", "litro"),
        Producto("cafe", "Café molido", "Abarrotes", "libra"),
        Producto("leche", "Leche en polvo", "Lácteos", "kilo"),
        Producto("huevos", "Huevos", "Proteínas", "docena"),
        Producto("pollo", "Pollo", "Carnes", "libra"),
        Producto("res", "Carne de res", "Carnes", "libra"),
        Producto("pescado", "Pescado", "Carnes", "libra"),
        Producto("pan", "Pan", "Horneados", "unidad")
    )

    val unidades = listOf("libra", "kilo", "litro", "unidad", "docena", "paquete")

    fun porId(id: String): Producto = lista.first { it.id == id }
}
