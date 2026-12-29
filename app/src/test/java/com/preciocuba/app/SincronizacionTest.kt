package com.preciocuba.app

import com.preciocuba.app.data.PuntoPrecio
import com.preciocuba.app.data.mergePuntos
import org.junit.Assert.assertEquals
import org.junit.Test

class SincronizacionTest {

    private fun punto(id: String, precio: Double = 100.0, conf: Int = 1) = PuntoPrecio(
        id = id,
        productoId = "arroz",
        precio = precio,
        unidad = "libra",
        latitud = 23.0,
        longitud = -82.0,
        nombrePunto = "punto $id",
        provincia = "La Habana",
        municipio = "Vedado",
        comunidad = "Centro",
        timestamp = 1_000L,
        confirmaciones = conf
    )

    @Test
    fun mergeAgregaNuevosYConservaLocales() {
        val locales = listOf(punto("a", conf = 1), punto("b", conf = 2))
        val remotos = listOf(punto("b", conf = 5), punto("c", conf = 1))
        val resultado = mergePuntos(locales, remotos)
        assertEquals(3, resultado.size)
        assertEquals(5, resultado.first { it.id == "b" }.confirmaciones)
        assertEquals(1, resultado.first { it.id == "a" }.confirmaciones)
        assertEquals(1, resultado.first { it.id == "c" }.confirmaciones)
    }

    @Test
    fun mergeRemotoActualizaPrecioYMaxConfirmaciones() {
        val locales = listOf(punto("a", precio = 100.0, conf = 4))
        val remotos = listOf(punto("a", precio = 120.0, conf = 2))
        val resultado = mergePuntos(locales, remotos).first()
        assertEquals(120.0, resultado.precio, 0.001)
        assertEquals(4, resultado.confirmaciones)
    }
}
