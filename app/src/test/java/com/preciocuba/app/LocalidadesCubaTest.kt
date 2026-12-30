package com.preciocuba.app

import com.preciocuba.app.data.LocalidadesCuba
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalidadesCubaTest {

    @Test
    fun catalogoTieneTodasLasLocalidadesDeCuba() {
        assertEquals(16067, LocalidadesCuba.lista.size)
    }

    @Test
    fun buscarIgnoraAcentosYMayusculas() {
        val resultados = LocalidadesCuba.buscar("vinales")
        assertTrue(resultados.any { it.nombre == "Viñales" })

        val pinar = LocalidadesCuba.buscar("PINAR DEL RIO")
        assertTrue(pinar.any { it.nombre == "Pinar del Río" && it.provincia == "Pinar del Río" })
    }

    @Test
    fun buscarVacioDevuelveLasMasPobladasPrimero() {
        val resultados = LocalidadesCuba.buscar("")
        assertTrue(resultados.size in 1..60)
        assertTrue(resultados.first().poblacion >= resultados.last().poblacion)
    }

    @Test
    fun masCercanaEncuentraLocalidadDelArea() {
        val cercana = LocalidadesCuba.masCercana(23.1136, -82.3666)
        assertTrue(cercana != null)
        val distancia = LocalidadesCuba.distanciaMetros(
            23.1136, -82.3666, cercana!!.lat, cercana.lng
        )
        assertTrue("Distancia inesperada: $distancia", distancia < 5000)
    }
}
