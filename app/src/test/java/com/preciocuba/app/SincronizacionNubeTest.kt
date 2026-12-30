package com.preciocuba.app

import com.preciocuba.app.data.AccionSync
import com.preciocuba.app.data.decidirAccion
import org.junit.Assert.assertEquals
import org.junit.Test

class SincronizacionNubeTest {

    @Test
    fun decideSegunTimestamps() {
        assertEquals(AccionSync.NADA, decidirAccion(1000, 1000, 1000))
        assertEquals(AccionSync.DESCARGAR, decidirAccion(1000, 2000, 1000))
        assertEquals(AccionSync.SUBIR, decidirAccion(2000, 1000, 1000))
        assertEquals(AccionSync.FUSIONAR, decidirAccion(2000, 3000, 1000))
    }

    @Test
    fun nubeVaciaSubeElLocal() {
        assertEquals(AccionSync.SUBIR, decidirAccion(1000, 0, 0))
    }
}
