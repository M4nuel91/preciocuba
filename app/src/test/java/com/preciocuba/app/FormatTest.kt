package com.preciocuba.app

import com.preciocuba.app.data.Frescura
import com.preciocuba.app.data.esAntiguo
import com.preciocuba.app.data.formatoPrecio
import com.preciocuba.app.data.formatoVariacion
import com.preciocuba.app.data.frescuraDe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatTest {

    @Test
    fun frescuraYAntiguedad() {
        val ahora = System.currentTimeMillis()
        assertEquals(Frescura.FRESCA, frescuraDe(ahora - 3_600_000L, ahora))
        assertEquals(Frescura.MEDIA, frescuraDe(ahora - 2 * 86_400_000L, ahora))
        assertTrue(esAntiguo(ahora - 4 * 86_400_000L, ahora))
        assertFalse(esAntiguo(ahora - 3_600_000L, ahora))
    }

    @Test
    fun variacionTextoConFlechas() {
        assertTrue(formatoVariacion(20.0, 20.0).startsWith("▲"))
        assertTrue(formatoVariacion(-20.0, -20.0).startsWith("▼"))
        assertTrue(formatoVariacion(0.0, 0.0).startsWith("＝"))
    }

    @Test
    fun precioEnteroYDecimal() {
        assertEquals("320", formatoPrecio(320.0))
        assertEquals("320.50", formatoPrecio(320.5))
    }
}
