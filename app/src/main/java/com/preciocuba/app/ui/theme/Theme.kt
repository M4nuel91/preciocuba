package com.preciocuba.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.preciocuba.app.R

val VerdeProfundo = Color(0xFF1B5E20)
val AmarilloAmbar = Color(0xFFFFB300)
val Crema = Color(0xFFFAF7F2)
val FondoOscuro = Color(0xFF121212)

private val LightColors = lightColorScheme(
    primary = VerdeProfundo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8F5E9),
    onPrimaryContainer = Color(0xFF0D3B10),
    secondary = AmarilloAmbar,
    onSecondary = Color(0xFF3D2C00),
    secondaryContainer = Color(0xFFFFF3D6),
    onSecondaryContainer = Color(0xFF4A3400),
    background = Crema,
    onBackground = Color(0xFF1C1C1C),
    surface = Color.White,
    onSurface = Color(0xFF1C1C1C),
    surfaceVariant = Color(0xFFE9E4DC),
    onSurfaceVariant = Color(0xFF49453F),
    outline = Color(0xFF79746C)
)

private val DarkColors = darkColorScheme(
    // Se conservan los acentos de identidad: verde y ambar.
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF0D3B10),
    primaryContainer = Color(0xFF24402A),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = AmarilloAmbar,
    onSecondary = Color(0xFF3D2C00),
    secondaryContainer = Color(0xFF3D2C00),
    onSecondaryContainer = Color(0xFFFFECB3),
    background = FondoOscuro,
    onBackground = Color(0xFFE6E6E6),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFE6E6E6),
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFCAC4BF),
    outline = Color(0xFF938F89)
)

/** Tipografia display para titulos; el cuerpo usa la fuente del sistema (legible y ligera). */
private val DisplayFont = FontFamily(Font(R.font.dmserif_display_regular))

val AppTypography = Typography(
    displaySmall = TextStyle(fontFamily = DisplayFont, fontSize = 40.sp),
    headlineMedium = TextStyle(fontFamily = DisplayFont, fontSize = 28.sp),
    headlineSmall = TextStyle(fontFamily = DisplayFont, fontSize = 24.sp),
    titleLarge = TextStyle(fontFamily = DisplayFont, fontSize = 20.sp)
)

/** Formas redondeadas generosas para un look premium en tarjetas y dialogos. */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun PrecioCubaTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
