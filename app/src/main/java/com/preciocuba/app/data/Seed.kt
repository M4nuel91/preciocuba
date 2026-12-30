package com.preciocuba.app.data

/**
 * Datos semilla: productos basicos (en ProductosCatalogo) y puntos de precio de
 * ejemplo en La Habana para que la app se vea poblada al primer arranque.
 *
 * PRECIOS DE REFERENCIA INVESTIGADOS EN WEB (noviembre-diciembre 2026),
 * no son precios oficial/unicos; las fuentes estan en README.md:
 * - Arroz 220-530 CUP/libra (mediana de anuncios 384)
 * - Pollo 720-850 CUP/libra (mediana 815)
 * - Aceite 2.500-4.000+ CUP/litro (mediana 2.721)
 * - Huevos ~200-300 CUP la unidad (carton de 30: 6.600-9.000)
 * - Azucar ~600-700 CUP/libra (1.300-1.500 el kilo en privado)
 * - Frijoles 285 CUP/libra en bodega; 700-850 en mercado informal
 * - Leche en polvo 3.500-5.000 CUP/kilo
 * - Cafe: paquete de 125 g a 300 CUP (~1.090 la libra)
 * - Cerdo/carne 1.100-1.750 CUP/libra; pastas ~1.000 el paquete
 *
 * Las marcas de tiempo son relativas al primer inicio para demostrar los
 * estados de actualidad (fresco y "puede estar desactualizado").
 * Para refrescar una instalacion existente: Configuracion > Borrar cache.
 */
fun datosSemilla(): List<PuntoPrecio> {
    val ahora = System.currentTimeMillis()

    fun p(
        id: String,
        productoId: String,
        precio: Double,
        unidad: String,
        municipio: String,
        lat: Double,
        lng: Double,
        nombrePunto: String,
        comunidad: String,
        horasAtras: Double,
        confirmaciones: Int = 1
    ) = PuntoPrecio(
        id = id,
        productoId = productoId,
        precio = precio,
        unidad = unidad,
        latitud = lat,
        longitud = lng,
        nombrePunto = nombrePunto,
        provincia = "La Habana",
        municipio = municipio,
        comunidad = comunidad,
        timestamp = ahora - (horasAtras * HORA_SEED).toLong(),
        confirmaciones = confirmaciones
    )

    return listOf(
        p("semilla_01", "arroz", 320.0, "libra", "Vedado", 23.1420, -82.3900,
            "Tienda acopiadora Vedado", "Centro", 3.0, 4),
        p("semilla_02", "arroz", 395.0, "libra", "Centro Habana", 23.1450, -82.3560,
            "Mercado Mayorista de Centro Habana", "Mercados y ferias", 26.0, 2),
        p("semilla_03", "aceite", 2600.0, "litro", "Vedado", 23.1436, -82.3801,
            "Aceite a granel en Vedado", "Zona norte", 8.0, 3),
        p("semilla_04", "aceite", 3400.0, "litro", "Marianao", 23.0000, -82.3800,
            "Mipyme La Esperanza, Marianao", "Zona sur", 50.0, 1),
        p("semilla_05", "huevos", 2800.0, "docena", "Centro Habana", 23.1450, -82.3560,
            "Fincas del centro", "Mercados y ferias", 12.0, 5),
        p("semilla_06", "pollo", 780.0, "libra", "Diez de Octubre", 23.1200, -82.4000,
            "Feria agrícola Diez de Octubre", "Mercados y ferias", 5.0, 6),
        p("semilla_07", "pollo", 850.0, "libra", "La Lisa", 22.9500, -82.4500,
            "Vendedor a domicilio La Lisa", "Zona oeste", 30.0, 1),
        p("semilla_08", "pollo", 720.0, "libra", "Arroyo Naranjo", 23.0500, -82.3200,
            "Tienda de carnes Arroyo Naranjo", "Centro", 20.0, 2),
        p("semilla_09", "azucar", 640.0, "libra", "Habana Vieja", 23.1365, -82.3586,
            "Tienda acopiadora Habana Vieja", "Centro", 15.0, 3),
        p("semilla_10", "cafe", 1200.0, "libra", "Plaza de la Revolución", 23.1567, -82.3850,
            "Café molido a granel, Plaza", "Zona norte", 50.0, 2),
        p("semilla_11", "leche", 3900.0, "kilo", "Vedado", 23.1435, -82.3850,
            "Distribuidor de leche en polvo", "Zona norte", 9.0, 4),
        p("semilla_12", "frijoles", 700.0, "libra", "Guanabacoa", 23.1200, -82.3300,
            "Feria de Guanabacoa", "Mercados y ferias", 28.0, 1),
        p("semilla_13", "pan", 15.0, "unidad", "Habana Vieja", 23.1360, -82.3590,
            "Panadería de Habana Vieja", "Centro", 2.0, 7),
        p("semilla_14", "res", 1400.0, "libra", "Boyeros", 22.9800, -82.3800,
            "Carne de res Boyeros", "Zona sur", 40.0, 2),
        p("semilla_15", "pescado", 950.0, "libra", "Regla", 23.1500, -82.3900,
            "Pescadería de Regla", "Zona norte", 6.0, 3),
        p("semilla_16", "fideos", 1000.0, "paquete", "Marianao", 23.0010, -82.3810,
            "Pastas y fideos, mipyme Marianao", "Zona sur", 7.0, 2),
        p("semilla_17", "gandules", 650.0, "libra", "Diez de Octubre", 23.1210, -82.3990,
            "Feria de granos Diez de Octubre", "Mercados y ferias", 18.0, 1),
        p("semilla_18", "sal", 30.0, "kilo", "La Lisa", 22.9510, -82.4490,
            "Bodega de abasto La Lisa", "Centro", 22.0, 2)
    )
}

private const val HORA_SEED = 3600_000L
