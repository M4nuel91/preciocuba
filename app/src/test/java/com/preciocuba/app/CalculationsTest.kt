package com.preciocuba.app

import com.preciocuba.app.data.PuntoPrecio
import com.preciocuba.app.data.aplicarJitter
import com.preciocuba.app.data.convertirAPesos
import com.preciocuba.app.data.calcularStats
import com.preciocuba.app.data.promediosPorDia
import com.preciocuba.app.data.variacionPrecio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class CalculationsTest {

    private fun punto(productoId: String, precio: Double, timestamp: Long) = PuntoPrecio(
        id = "p_${timestamp}_$precio",
        productoId = productoId,
        precio = precio,
        unidad = "libra",
        latitud = 23.0,
        longitud = -82.0,
        nombrePunto = "punto",
        provincia = "La Habana",
        municipio = "Vedado",
        comunidad = "Centro",
        timestamp = timestamp
    )

    @Test
    fun statsVacias() {
        val s = calcularStats(emptyList())
        assertNull(s.minimo)
        assertNull(s.promedio)
        assertNull(s.maximo)
        assertEquals(0, s.conteo)
    }

    @Test
    fun statsConValores() {
        val s = calcularStats(listOf(100.0, 200.0, 300.0))
        assertEquals(100.0, s.minimo!!, 0.001)
        assertEquals(200.0, s.promedio!!, 0.001)
        assertEquals(300.0, s.maximo!!, 0.001)
        assertEquals(3, s.conteo)
    }

    @Test
    fun tendenciaAgrupaPorDiaYProducto() {
        val ahora = 1_800_000_000_000L
        val dia = 86_400_000L
        val puntos = listOf(
            punto("arroz", 100.0, ahora - 1_000),
            punto("arroz", 300.0, ahora - 1_000),
            punto("arroz", 200.0, ahora - dia - 1_000),
            punto("otro", 999.0, ahora - 1_000)
        )
        val t = promediosPorDia(puntos, "arroz", 3, ahora)
        assertEquals(3, t.size)
        assertEquals(200.0, t[2]!!, 0.001) // hoy: promedio de 100 y 300
        assertEquals(200.0, t[1]!!, 0.001) // ayer: 200
        assertNull(t[0]) // hace 2 dias: sin datos
    }

    @Test
    fun variacionSubeYBaja() {
        val ahora = System.currentTimeMillis()
        val sube = listOf(
            punto("arroz", 100.0, ahora - 1_000),
            punto("arroz", 120.0, ahora)
        )
        val v = variacionPrecio(sube)!!
        assertEquals(20.0, v.first, 0.001)
        assertEquals(20.0, v.second!!, 0.001)

        val baja = listOf(
            punto("arroz", 120.0, ahora - 1_000),
            punto("arroz", 100.0, ahora)
        )
        assertEquals(-20.0, variacionPrecio(baja)!!.first, 0.001)

        assertNull(variacionPrecio(listOf(punto("arroz", 100.0, ahora))))
    }

    @Test
    fun jitterCeroNoCambiaNiLlamaAlGenerador() {
        var llamado = false
        val resultado = aplicarJitter(23.5, 0.0) { _, _ ->
            llamado = true
            0.1
        }
        assertEquals(23.5, resultado, 0.0001)
        assertFalse(llamado)
    }

    @Test
    fun jitterConVariacionUsaElGenerador() {
        val resultado = aplicarJitter(23.5, 0.004) { a, b -> (a + b) / 2 }
        assertEquals(23.5, resultado, 0.0001)
    }

    @Test
    fun conversionUsdACup() {
        val (cup, original) = convertirAPesos(100.0, "USD", 970.0)
        assertEquals(97000.0, cup, 0.001)
        assertEquals("USD", original)
    }

    @Test
    fun conversionCupNoCambia() {
        val (cup, original) = convertirAPesos(500.0, "CUP", 970.0)
        assertEquals(500.0, cup, 0.001)
        assertEquals(null, original)
    }
}
