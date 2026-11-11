package com.lectoaventura.presentation.features.asistente

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.domain.features.asistente.AtajoAsistente
import com.lectoaventura.domain.features.asistente.EstudianteAsistente

private val Ink = Color(0xFF210951)
private val Violet = Color(0xFF6428F5)
private val Muted = Color(0xFF8065B0)

/** RF-072 a RF-074: el niño pide ayuda para pensar; nunca recibe la respuesta. */
@Composable
fun AsistentePanel(estado: EstadoAsistente, onAbrir: () -> Unit, onOcultar: () -> Unit,
    onPreguntar: (String) -> Unit, onAtajo: (AtajoAsistente) -> Unit) {
    if (!estado.disponible) {
        // Sin activación de un adulto el asistente no aparece; se explica para que el niño sepa que existe.
        if (estado.sesionId != null && !estado.cargando && estado.error == null)
            Text("🦉 Tu asistente de lectura aparece cuando tu familia o tu docente lo activan.", color = Muted, fontSize = 13.sp)
        return
    }
    if (!estado.abierto) {
        OutlinedButton(onClick = onAbrir, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text("🦉  Ayúdame a pensar", fontWeight = FontWeight.Bold, color = Violet)
        }
        return
    }
    val enabled = !estado.cargando && estado.restantes > 0
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F3FF)), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🦉 Búho guía", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Ink, modifier = Modifier.weight(1f))
                TextButton(onClick = onOcultar) { Text("Ocultar") }
            }
            Text("Te ayudo a pensar con preguntas y pistas. La respuesta la descubres tú.", color = Muted, fontSize = 14.sp)
            estado.turnos.takeLast(8).forEach { turno ->
                val nino = turno.emisor == "ESTUDIANTE"
                Text(turno.texto, color = if (nino) Color.White else Ink, fontSize = 16.sp, lineHeight = 22.sp,
                    modifier = Modifier.fillMaxWidth(if (nino) 0.85f else 1f).align(if (nino) Alignment.End else Alignment.Start)
                        .background(if (nino) Violet else Color.White, RoundedCornerShape(14.dp)).padding(10.dp))
            }
            if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Violet)
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (estado.restantes > 0) {
                AtajoAsistente.entries.chunked(2).forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        fila.forEach { atajo ->
                            AssistChip(onClick = { onAtajo(atajo) }, enabled = enabled, label = { Text(atajo.texto) }, modifier = Modifier.weight(1f))
                        }
                    }
                }
                var texto by rememberSaveable(estado.sesionId) { mutableStateOf("") }
                com.lectoaventura.presentation.components.BotonDictar({ texto = (texto + " " + it).trim().take(300) }, enabled)
                OutlinedTextField(value = texto, onValueChange = { if (it.length <= 300) texto = it }, enabled = enabled,
                    label = { Text("Escribe tu pregunta") }, modifier = Modifier.fillMaxWidth(),
                    supportingText = { Text("${texto.length}/300 · No escribas datos personales") })
                Button(onClick = { onPreguntar(texto); texto = "" }, enabled = enabled && texto.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                    Text("Preguntar")
                }
            }
            Text(if (estado.restantes > 0) "Te quedan ${estado.restantes} preguntas en esta lectura." else "Ya usaste tus 10 preguntas en esta lectura.",
                color = Muted, fontSize = 13.sp)
        }
    }
}

/** RF-072: la familia o la docente deciden quién usa el asistente. */
@Composable
fun ActivacionAsistentePanel(estado: EstadoActivacion, titulo: String, onCambiar: (String, Boolean) -> Unit,
    onTodos: ((Boolean) -> Unit)? = null, onActualizar: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            Text("Guía con preguntas y pistas durante la lectura. Nunca da la respuesta, no pide datos personales y permite 10 intercambios por lectura.",
                style = MaterialTheme.typography.bodySmall)
            val datos = estado.datos
            if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error); TextButton(onClick = onActualizar) { Text("Volver a intentar") } }
            if (datos != null) {
                if (!datos.plataformaHabilitada) Text("La administración aún no habilitó el asistente en la plataforma. Tu elección quedará guardada.",
                    color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                if (datos.estudiantes.isEmpty()) Text("No hay estudiantes para mostrar.")
                if (onTodos != null && datos.estudiantes.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onTodos(true) }, enabled = !estado.cargando) { Text("Activar a todos") }
                    OutlinedButton(onClick = { onTodos(false) }, enabled = !estado.cargando) { Text("Desactivar a todos") }
                }
                datos.estudiantes.forEach { e -> FilaActivacion(e, !estado.cargando, onCambiar) }
            }
        }
    }
}

@Composable
private fun FilaActivacion(e: EstudianteAsistente, enabled: Boolean, onCambiar: (String, Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(e.alias, modifier = Modifier.weight(1f))
        Switch(checked = e.activo, onCheckedChange = { onCambiar(e.id, it) }, enabled = enabled)
    }
}
