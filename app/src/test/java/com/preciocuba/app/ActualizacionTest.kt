package com.preciocuba.app

import com.preciocuba.app.data.parseActualizacion
import org.junit.Assert.assertEquals
import org.junit.Test

class ActualizacionTest {

    @Test
    fun parseManifestCompleto() {
        val info = parseActualizacion(
            """{"versionName":"1.2","versionCode":3,"apkUrl":"https://ejemplo.com/app.apk","notas":"Mejora A\nMejora B"}"""
        )
        assertEquals("1.2", info.versionName)
        assertEquals(3, info.versionCode)
        assertEquals("https://ejemplo.com/app.apk", info.apkUrl)
        assertEquals("Mejora A\nMejora B", info.notas)
    }

    @Test
    fun parseManifestSinNotas() {
        val info = parseActualizacion(
            """{"versionName":"2.0","versionCode":10,"apkUrl":"https://ejemplo.com/a.apk"}"""
        )
        assertEquals(10, info.versionCode)
        assertEquals("", info.notas)
    }
}
