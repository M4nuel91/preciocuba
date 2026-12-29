package com.preciocuba.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.preciocuba.app.data.PrecioRepository
import com.preciocuba.app.ui.PrecioCubaApp
import com.preciocuba.app.ui.SplashScreen
import kotlinx.coroutines.delay
import com.preciocuba.app.ui.theme.PrecioCubaTheme
import org.osmdroid.config.Configuration
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // osmdroid guarda las teselas en almacenamiento interno de la app:
        // no requiere permisos de almacenamiento y funciona offline.
        val cfg = Configuration.getInstance()
        cfg.userAgentValue = packageName
        cfg.osmdroidBasePath = File(filesDir, "osmdroid")
        cfg.osmdroidTileCache = File(cfg.osmdroidBasePath, "map_tiles")
        setContent { RootApp() }
    }
}

/** Raiz de la app: crea el repositorio local y aplica el tema claro/oscuro. */
@Composable
fun RootApp() {
    val context = LocalContext.current
    val repo = remember { PrecioRepository(context) }
    val modoOscuro = remember { mutableStateOf(repo.modoOscuro) }
    val darkTheme = when (modoOscuro.value) {
        "oscuro" -> true
        "claro" -> false
        else -> isSystemInDarkTheme()
    }
    var mostrandoSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1600)
        mostrandoSplash = false
    }
    PrecioCubaTheme(darkTheme = darkTheme) {
        if (mostrandoSplash) SplashScreen()
        else PrecioCubaApp(repo = repo, modoOscuro = modoOscuro)
    }
}
