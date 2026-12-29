package com.preciocuba.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import com.preciocuba.app.R

/** Splash de marca: aparece al abrir la app antes de la interfaz principal. */
@Composable
fun SplashScreen() {
    val escala = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) {
        escala.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1B5E20), Color(0xFF0D3B10)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = "PrecioCuba",
                modifier = Modifier
                    .size(120.dp)
                    .scale(scaleX = escala.value, scaleY = escala.value),
                tint = Color.Unspecified
            )
            Spacer(Modifier.padding(vertical = 16.dp))
            Text(
                "PrecioCuba",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )
            Spacer(Modifier.padding(vertical = 4.dp))
            Text(
                "Precios de la comunidad, cerca de ti",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFC8E6C9)
            )
            Spacer(Modifier.padding(vertical = 32.dp))
            CircularProgressIndicator(color = Color(0xFFFFB300), strokeWidth = 4.dp)
        }
    }
}
