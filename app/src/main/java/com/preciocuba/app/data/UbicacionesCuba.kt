package com.preciocuba.app.data

/**
 * Catalogo inicial de provincias y municipios de Cuba con coordenadas aproximadas
 * del centro de cada municipio. La ubicacion aproximada es suficiente para la app;
 * el GPS es opcional y se usa solo si el usuario lo autoriza.
 *
 * Decision de diseno: el catalogo incluye los municipios principales de cada
 * provincia y se puede ampliar sin cambiar el codigo.
 */
object UbicacionesCuba {

    data class MunicipioInfo(val lat: Double, val lng: Double)

    val provincias: Map<String, Map<String, MunicipioInfo>> = mapOf(
        "Pinar del Río" to mapOf(
            "Pinar del Río" to MunicipioInfo(22.4000, -83.7000),
            "San Diego de los Baños" to MunicipioInfo(22.3500, -83.6500),
            "Los Palacios" to MunicipioInfo(22.3000, -83.2500),
            "Viñales" to MunicipioInfo(22.6100, -83.6800),
            "Mantua" to MunicipioInfo(22.4500, -83.4500),
            "Sandino" to MunicipioInfo(22.5500, -83.3500)
        ),
        "Artemisa" to mapOf(
            "Artemisa" to MunicipioInfo(22.9500, -82.9000),
            "Güira de Melena" to MunicipioInfo(22.8500, -82.6500),
            "Caimito" to MunicipioInfo(22.7500, -82.7500),
            "San Cristóbal" to MunicipioInfo(22.8500, -83.1000),
            "Bahía Honda" to MunicipioInfo(22.5500, -83.0500)
        ),
        "La Habana" to mapOf(
            "Habana Vieja" to MunicipioInfo(23.1365, -82.3586),
            "Centro Habana" to MunicipioInfo(23.1450, -82.3560),
            "Vedado" to MunicipioInfo(23.1420, -82.3900),
            "Plaza de la Revolución" to MunicipioInfo(23.1567, -82.3850),
            "Diez de Octubre" to MunicipioInfo(23.1200, -82.4000),
            "Marianao" to MunicipioInfo(23.0000, -82.3800),
            "La Lisa" to MunicipioInfo(22.9500, -82.4500),
            "Cotorro" to MunicipioInfo(22.9500, -82.3500),
            "Arroyo Naranjo" to MunicipioInfo(23.0500, -82.3200),
            "Boyeros" to MunicipioInfo(22.9800, -82.3800),
            "Playa" to MunicipioInfo(23.0500, -82.4300),
            "Regla" to MunicipioInfo(23.1500, -82.3900),
            "Guanabacoa" to MunicipioInfo(23.1200, -82.3300),
            "San Miguel del Padrón" to MunicipioInfo(23.1500, -82.3200)
        ),
        "Mayabeque" to mapOf(
            "San José de las Lajas" to MunicipioInfo(23.0000, -82.1167),
            "Güines" to MunicipioInfo(22.8500, -82.1500),
            "Jaruco" to MunicipioInfo(23.1000, -82.0500),
            "Madruga" to MunicipioInfo(22.9500, -81.9500),
            "Batabanó" to MunicipioInfo(22.8500, -82.3500),
            "Melena del Sur" to MunicipioInfo(22.9000, -82.4000),
            "Santa Cruz del Norte" to MunicipioInfo(23.1500, -81.9500)
        ),
        "Matanzas" to mapOf(
            "Matanzas" to MunicipioInfo(23.0450, -81.5570),
            "Cárdenas" to MunicipioInfo(23.0450, -81.2167),
            "Jovellanos" to MunicipioInfo(22.7500, -81.2000),
            "Colón" to MunicipioInfo(22.7000, -81.3500),
            "Unión de Reyes" to MunicipioInfo(22.9500, -81.1500),
            "Perico" to MunicipioInfo(22.9000, -81.3000),
            "Jagüey Grande" to MunicipioInfo(22.7500, -81.0500)
        ),
        "Cienfuegos" to mapOf(
            "Cienfuegos" to MunicipioInfo(22.1500, -80.4500),
            "Aguada de Pasajeros" to MunicipioInfo(22.0500, -80.1500),
            "Cruces" to MunicipioInfo(22.2500, -80.2500),
            "Lajas" to MunicipioInfo(22.1000, -80.3000),
            "Palmira" to MunicipioInfo(22.0500, -80.3500),
            "Rodas" to MunicipioInfo(22.1500, -80.0500)
        ),
        "Villa Clara" to mapOf(
            "Santa Clara" to MunicipioInfo(22.4000, -79.9500),
            "Caibarién" to MunicipioInfo(22.5500, -79.3500),
            "Sagua la Grande" to MunicipioInfo(22.3000, -79.7500),
            "Remedios" to MunicipioInfo(22.3500, -79.6500),
            "Camajuaní" to MunicipioInfo(22.2500, -79.5500),
            "Placetas" to MunicipioInfo(22.3500, -79.8500),
            "Encrucijada" to MunicipioInfo(22.3500, -80.0500)
        ),
        "Sancti Spíritus" to mapOf(
            "Sancti Spíritus" to MunicipioInfo(21.9500, -79.4500),
            "Trinidad" to MunicipioInfo(21.8000, -79.9833),
            "Cabaiguán" to MunicipioInfo(21.9000, -79.6500),
            "Yaguajay" to MunicipioInfo(22.1500, -79.2500),
            "Jatibonico" to MunicipioInfo(21.8500, -79.3500),
            "Taguasco" to MunicipioInfo(21.9500, -79.2500)
        ),
        "Ciego de Ávila" to mapOf(
            "Ciego de Ávila" to MunicipioInfo(21.8500, -78.7833),
            "Morón" to MunicipioInfo(21.7000, -78.6500),
            "Boyeros" to MunicipioInfo(21.9000, -78.9000),
            "Chambas" to MunicipioInfo(21.8000, -78.4500),
            "Majagua" to MunicipioInfo(21.6500, -78.5500),
            "Florencia" to MunicipioInfo(21.9500, -78.5500)
        ),
        "Camagüey" to mapOf(
            "Camagüey" to MunicipioInfo(21.3833, -77.9167),
            "Nuevitas" to MunicipioInfo(21.5500, -77.4500),
            "Santa Cruz del Sur" to MunicipioInfo(21.2500, -78.1500),
            "Florida" to MunicipioInfo(21.6000, -78.1500),
            "Najasa" to MunicipioInfo(21.4500, -77.6500),
            "Vertientes" to MunicipioInfo(21.2000, -77.5500),
            "Guáimaro" to MunicipioInfo(21.3000, -78.0500)
        ),
        "Las Tunas" to mapOf(
            "Las Tunas" to MunicipioInfo(20.9667, -76.9500),
            "Puerto Padre" to MunicipioInfo(21.0500, -76.3500),
            "Jobabo" to MunicipioInfo(20.8500, -77.1500),
            "Colombia" to MunicipioInfo(20.9500, -77.0500),
            "Manatí" to MunicipioInfo(21.0500, -76.7500),
            "Majibacoa" to MunicipioInfo(20.8000, -76.8000)
        ),
        "Granma" to mapOf(
            "Bayamo" to MunicipioInfo(20.3500, -76.6500),
            "Manzanillo" to MunicipioInfo(20.3500, -77.0833),
            "Campechuela" to MunicipioInfo(20.1500, -76.7500),
            "Jiguaní" to MunicipioInfo(20.2500, -76.5500),
            "Media Luna" to MunicipioInfo(20.0500, -77.1500)
        ),
        "Holguín" to mapOf(
            "Holguín" to MunicipioInfo(20.8667, -76.1833),
            "Gibara" to MunicipioInfo(20.9000, -75.9500),
            "Mayarí" to MunicipioInfo(20.7500, -75.6500),
            "Moa" to MunicipioInfo(20.6500, -75.4500),
            "Frank País" to MunicipioInfo(20.8000, -75.8500),
            "Calixto García" to MunicipioInfo(20.7000, -76.0500),
            "Báguanos" to MunicipioInfo(20.9500, -75.8000)
        ),
        "Santiago de Cuba" to mapOf(
            "Santiago de Cuba" to MunicipioInfo(20.0167, -75.7833),
            "Contramaestre" to MunicipioInfo(19.9500, -75.8500),
            "Palma Soriano" to MunicipioInfo(20.0500, -75.6500),
            "San Luis" to MunicipioInfo(20.1500, -75.9500),
            "Tercer Frente" to MunicipioInfo(19.9000, -75.5500),
            "Mella" to MunicipioInfo(20.0500, -75.9000)
        ),
        "Guantánamo" to mapOf(
            "Guantánamo" to MunicipioInfo(20.1500, -75.2167),
            "Baracoa" to MunicipioInfo(20.3500, -74.5000),
            "Caimanera" to MunicipioInfo(20.1500, -74.5500),
            "Imías" to MunicipioInfo(20.0500, -74.3500),
            "Maisí" to MunicipioInfo(20.2500, -74.2500),
            "San Antonio del Sur" to MunicipioInfo(20.0500, -75.0500),
            "Yateras" to MunicipioInfo(20.1000, -74.8000)
        ),
        "Isla de la Juventud" to mapOf(
            "Nueva Gerona" to MunicipioInfo(21.4500, -82.8667)
        )
    )

    /** Zonas genericas para seleccionar la comunidad sin texto libre. */
    val zonasComunidad = listOf(
        "Centro", "Zona norte", "Zona sur", "Zona este", "Zona oeste", "Mercados y ferias"
    )

    fun municipiosDe(provincia: String): List<String> =
        provincias[provincia]?.keys?.toList().orEmpty()

    fun coordenadas(provincia: String, municipio: String): MunicipioInfo? =
        provincias[provincia]?.get(municipio)

    fun provinciaDeMunicipio(municipio: String): String? =
        provincias.entries.firstOrNull { it.value.containsKey(municipio) }?.key
}
