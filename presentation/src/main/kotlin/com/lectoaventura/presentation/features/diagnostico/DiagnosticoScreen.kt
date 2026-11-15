package com.lectoaventura.presentation.features.diagnostico

import com.lectoaventura.presentation.components.ColoresBoton
import com.lectoaventura.presentation.components.BotonJuego
import com.lectoaventura.presentation.components.OpcionRespuesta
import com.lectoaventura.presentation.components.tituloVisible
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.domain.features.diagnostico.EstadoDiagnostico

private val Tinta = Color(0xFF210951)
private val Morado = Color(0xFF6428F5)
private val Suave = Color(0xFF6E5F96)
private val Fondo = Color(0xFFF0EEFF)

/** Nombre de cada habilidad en palabras de niño, con su dibujito. */
private fun habilidadAmigable(codigo: String): String = when (codigo.uppercase()) {
    "LIT" -> "🔎 Encontrar datos"
    "INF" -> "🕵️ Descubrir pistas"
    "VOC" -> "📖 Palabras nuevas"
    "CRI" -> "💭 Dar mi opinión"
    "ARG" -> "🗣️ Explicar razones"
    else -> "⭐ Lectura"
}

/** Nivel CNEB como una plantita que crece: así el niño entiende que puede avanzar. */
private fun nivelAmigable(nivel: String?): Triple<String, Color, Color> = when (nivel) {
    "AD" -> Triple("🏆 Destacado", Color(0xFFEDE4FF), Color(0xFF5B2EEA))
    "A" -> Triple("🌳 Logrado", Color(0xFFDFF8E8), Color(0xFF07844B))
    "B" -> Triple("🌿 En proceso", Color(0xFFFFF1C9), Color(0xFF9A6700))
    "C" -> Triple("🌱 En inicio", Color(0xFFFFE6EC), Color(0xFFB8304F))
    else -> Triple("✨ Por descubrir", Color(0xFFF1EFF6), Color(0xFF8A84A3))
}

@Composable
fun DiagnosticoScreen(
    estado: EstadoDiagnostico,
    onSeleccionar: (String, Boolean) -> Unit,
    onResponder: () -> Unit,
    onContinuar: () -> Unit,
    onPausar: () -> Unit,
    onSalir: () -> Unit,
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(estado.resumen?.item?.id, estado.respuesta) { scrollState.scrollTo(0) }
    BackHandler(enabled = estado.resumen?.finalizado != true) { onPausar() }
    Surface(Modifier.fillMaxSize(), color = Fondo) {
        Column(Modifier.fillMaxSize().verticalScroll(scrollState)) {
            val summary = estado.resumen
            val response = estado.respuesta
            val currentItem = summary?.item
            // Cabecera: qué es el reto y cuánto falta.
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF7080FF), Color(0xFF4C22EF), Color(0xFF8353FF))))
                .statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🎯 Reto inicial", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
                Text(if (summary?.finalizado == true) "¡Ya conocemos tu nivel!" else "Respondemos juntos para elegir los cuentos perfectos para ti.",
                    color = Color(0xFFFFD447), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                if (summary != null && summary.finalizado != true) {
                    val avance = summary.respondidos.toFloat() / summary.total.coerceAtLeast(1)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.weight(1f).height(14.dp).clip(CircleShape).background(Color.White.copy(alpha = .3f))) {
                            Box(Modifier.fillMaxWidth(avance).fillMaxHeight().clip(CircleShape).background(Color(0xFFFFD447)))
                        }
                        Text("${summary.respondidos}/${summary.total} ⭐", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            Column(Modifier.fillMaxWidth().widthIn(max = 640.dp).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                when {
                    estado.cargando && summary == null -> LinearProgressIndicator(Modifier.fillMaxWidth(), color = Morado)
                    summary?.finalizado == true -> {
                        Text("¡Lo lograste! 🎉", color = Tinta, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        Text("Este es tu punto de partida. Con él elegimos tus cuentos y tus preguntas: practicarás más lo que te cuesta.",
                            color = Suave, fontSize = 16.sp, lineHeight = 22.sp)
                        summary.habilidades.forEach { skill ->
                            val (texto, fondo, fuerte) = nivelAmigable(skill.nivel)
                            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(habilidadAmigable(skill.codigo), color = Tinta, fontSize = 17.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                                    Text(texto, color = fuerte, fontSize = 13.sp, fontWeight = FontWeight.Black,
                                        modifier = Modifier.clip(CircleShape).background(fondo).padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                                Box(Modifier.fillMaxWidth().height(12.dp).clip(CircleShape).background(Color(0xFFEDE9F7))) {
                                    Box(Modifier.fillMaxWidth((skill.valor / 100.0).toFloat().coerceIn(0.03f, 1f)).fillMaxHeight().clip(CircleShape).background(fuerte))
                                }
                            }
                        }
                        BotonJuego(onClick = onSalir, modifier = Modifier.fillMaxWidth(), color = ColoresBoton.Verde) { Text("¡A mi aventura! ➜") }
                    }
                    response != null -> {
                        val bien = response.correcta
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(if (bien) Color(0xFFE9F8ED) else Color(0xFFFFF3DB))
                            .border(2.dp, if (bien) Color(0xFF8CE0A8) else Color(0xFFFFD27A), RoundedCornerShape(24.dp)).padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(if (bien) "🎉" else "💪", fontSize = 48.sp)
                            Text(if (bien) "¡Muy bien!" else "¡Buen intento! Sigamos.", color = if (bien) Color(0xFF176338) else Color(0xFF8A4500),
                                fontSize = 24.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                            Text(response.retroalimentacion, color = Tinta, fontSize = 17.sp, lineHeight = 24.sp, textAlign = TextAlign.Center)
                        }
                        Text("En el reto no hay notas: solo queremos conocerte para ayudarte mejor.", color = Suave, fontSize = 14.sp, textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth())
                        BotonJuego(onClick = onContinuar, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) {
                            Text(if (summary?.respondidos == summary?.total) "🏆 Ver mi resultado" else "Siguiente ➜")
                        }
                    }
                    currentItem != null -> {
                        val item = currentItem
                        Text(habilidadAmigable(item.habilidad), color = Morado, fontSize = 14.sp, fontWeight = FontWeight.Black,
                            modifier = Modifier.clip(CircleShape).background(Color.White).padding(horizontal = 12.dp, vertical = 5.dp))
                        // El texto para leer, en una tarjeta como página de libro.
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color(0xFFFFFBF0))
                            .border(2.dp, Color(0xFFF3E3B8), RoundedCornerShape(22.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("📖 " + tituloVisible(item.titulo), color = Tinta, fontSize = 19.sp, fontWeight = FontWeight.Black)
                            item.contexto.forEach { line -> Text(line.texto, color = Tinta, fontSize = 18.sp, lineHeight = 27.sp) }
                        }
                        Text(item.instrucciones, color = Suave, fontSize = 15.sp)
                        Text(item.enunciado, color = Tinta, fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.Black)
                        item.opciones.forEach { option ->
                            OpcionRespuesta(
                                texto = option.texto,
                                seleccionada = option.id in estado.seleccionadas,
                                onSeleccionar = { onSeleccionar(option.id, item.multiple) },
                                multiple = item.multiple,
                                enabled = !estado.cargando,
                            )
                        }
                        estado.error?.let { Text("⚠️ $it", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold) }
                        BotonJuego(onClick = onResponder, enabled = !estado.cargando && estado.seleccionadas.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth(), color = ColoresBoton.Verde) {
                            Text(if (estado.cargando) "Guardando…" else "✔️ Comprobar")
                        }
                        TextButton(onClick = onPausar, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) {
                            Text("⏸️ Pausar y seguir después", color = Suave, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {
                        Text(estado.error ?: "Preparando tu reto inicial…", color = Tinta, fontSize = 17.sp)
                        if (summary != null && !summary.finalizado) {
                            BotonJuego(onClick = onContinuar, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth(), color = ColoresBoton.Naranja) {
                                Text(if (summary.respondidos >= summary.total) "Reintentar resultado" else "Reintentar pregunta")
                            }
                            TextButton(onClick = onPausar, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) {
                                Text("⏸️ Pausar y seguir después", color = Suave, fontWeight = FontWeight.Bold)
                            }
                        } else BotonJuego(onClick = onSalir, modifier = Modifier.fillMaxWidth(), color = ColoresBoton.Blanco) { Text("Volver") }
                    }
                }
            }
        }
    }
}
