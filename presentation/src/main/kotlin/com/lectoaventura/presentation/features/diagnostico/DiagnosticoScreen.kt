package com.lectoaventura.presentation.features.diagnostico

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lectoaventura.domain.features.diagnostico.EstadoDiagnostico

@Composable
fun DiagnosticoScreen(
    estado: EstadoDiagnostico,
    onSeleccionar: (String, Boolean) -> Unit,
    onResponder: () -> Unit,
    onContinuar: () -> Unit,
    onPausar: () -> Unit,
    onSalir: () -> Unit,
) {
    BackHandler(enabled = estado.resumen?.finalizado != true) { onPausar() }
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val summary = estado.resumen
            val response = estado.respuesta
            val currentItem = summary?.item
            Text("Reto de lectura", style = MaterialTheme.typography.headlineLarge)
            when {
                estado.cargando && summary == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
                summary?.finalizado == true -> {
                    Text("¡Completaste tu diagnóstico inicial!", style = MaterialTheme.typography.headlineSmall)
                    Text("Este es tu punto de partida en las cinco habilidades lectoras.")
                    summary.habilidades.forEach { skill ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(skill.nombre, style = MaterialTheme.typography.titleMedium)
                                Text("${skill.valor.toInt()}% · ${skill.etiqueta} · nivel ${skill.nivel}")
                                LinearProgressIndicator(
                                    progress = { (skill.valor / 100.0).toFloat() },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                    Button(onClick = onSalir, modifier = Modifier.fillMaxWidth()) { Text("Continuar a mi aventura") }
                }
                response != null -> {
                    Text("Resultado de la pregunta ${summary?.respondidos ?: 0} de ${summary?.total ?: 0}")
                    val statusColor = if (response.correcta) Color(0xFF176338) else Color(0xFF8A4500)
                    val statusBackground = if (response.correcta) Color(0xFFE9F8ED) else Color(0xFFFFF3DB)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = statusBackground),
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                if (response.correcta) "¡Correcto!" else "Buen intento; sigamos aprendiendo.",
                                style = MaterialTheme.typography.titleLarge,
                                color = statusColor,
                            )
                            Text(response.retroalimentacion, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    Text("Al final verás tu avance en cada habilidad.")
                    Button(onClick = onContinuar, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) {
                        Text(if (summary?.respondidos == summary?.total) "Ver mi resultado" else "Continuar")
                    }
                }
                currentItem != null -> {
                    val item = currentItem
                    Text("Pregunta ${summary.respondidos + 1} de ${summary.total} · ${item.habilidad}")
                    LinearProgressIndicator(
                        progress = { summary.respondidos.toFloat() / summary.total.coerceAtLeast(1) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(item.titulo, style = MaterialTheme.typography.titleLarge)
                    item.contexto.forEach { line ->
                        Text("Párrafo ${line.parrafo}: ${line.texto}", style = MaterialTheme.typography.bodyLarge)
                    }
                    Text(item.instrucciones, style = MaterialTheme.typography.titleMedium)
                    Text(item.enunciado, style = MaterialTheme.typography.headlineSmall)
                    item.opciones.forEach { option ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (item.multiple) {
                                    Checkbox(
                                        checked = option.id in estado.seleccionadas,
                                        onCheckedChange = { onSeleccionar(option.id, true) },
                                        enabled = !estado.cargando,
                                    )
                                } else {
                                    RadioButton(
                                        selected = option.id in estado.seleccionadas,
                                        onClick = { onSeleccionar(option.id, false) },
                                        enabled = !estado.cargando,
                                    )
                                }
                                Text(option.texto, modifier = Modifier.weight(1f).padding(vertical = 12.dp))
                            }
                        }
                    }
                    estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Button(
                        onClick = onResponder,
                        enabled = !estado.cargando && estado.seleccionadas.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(if (estado.cargando) "Guardando…" else "Comprobar respuesta") }
                    TextButton(onClick = onPausar, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) {
                        Text("Pausar y salir")
                    }
                }
                else -> {
                    Text(estado.error ?: "Preparando tu reto inicial…")
                    Spacer(Modifier.height(8.dp))
                    if (summary != null && !summary.finalizado) {
                        Button(onClick = onContinuar, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) {
                            Text(if (summary.respondidos >= summary.total) "Reintentar resultado" else "Reintentar pregunta")
                        }
                        TextButton(onClick = onPausar, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) {
                            Text("Pausar y salir")
                        }
                    } else Button(onClick = onSalir, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
                }
            }
        }
    }
}
