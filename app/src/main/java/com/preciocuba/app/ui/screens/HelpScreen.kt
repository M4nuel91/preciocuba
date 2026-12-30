package com.preciocuba.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Ayuda integrada: tutorial de 3 pasos y preguntas frecuentes. */
@Composable
fun AyudaScreen(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text("Ayuda", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.padding(vertical = 8.dp))
        Text("Cómo funciona PrecioCuba", style = MaterialTheme.typography.headlineSmall)
        Text(
            "PrecioCuba te ayuda a encontrar el precio más bajo de los productos " +
                "básicos cerca de ti. Funciona sin conexión: guarda lo último que consultaste.",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.padding(vertical = 12.dp))
        Text("Tutorial en 3 pasos", style = MaterialTheme.typography.titleLarge)
        Paso(
            "1. Reporta",
            "Selecciona el producto, escribe el precio y elige provincia, municipio y " +
                "comunidad. Sin registro."
        )
        Paso(
            "2. Explora el mapa",
            "Verás los precios cercanos. El más barato aparece en verde con su precio visible."
        )
        Paso(
            "3. Ahorra",
            "Compara, confirma los precios que conoces y comparte lo que aprendiste."
        )
        Spacer(Modifier.padding(vertical = 12.dp))
        Text("Preguntas frecuentes", style = MaterialTheme.typography.titleLarge)
        Faq("¿La app cuesta dinero?", "No. El MVP es gratis. El modo Premium es una demo simulada.")
        Faq(
            "¿Necesito internet?",
            "Para cargar las teselas del mapa sí; los precios guardados se ven sin conexión."
        )
        Faq(
            "¿Cuándo se actualizan los precios?",
            "Menos de 24 h se ven normales; de 24 h a 3 días se marcan en gris; " +
                "después de 3 días se eliminan del mapa."
        )
        Faq(
            "¿Cómo se calcula la distancia?",
            "Con tu municipio seleccionado o, si lo autorizas, con tu ubicación GPS aproximada."
        )
        Faq(
            "¿Los precios son oficiales?",
            "No. Son reportes de la comunidad; confirma siempre antes de comprar."
        )
    }
}

@Composable
private fun Paso(titulo: String, texto: String) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(
                titulo,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(texto, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Faq(pregunta: String, respuesta: String) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(pregunta, style = MaterialTheme.typography.titleSmall)
            Text(
                respuesta,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
