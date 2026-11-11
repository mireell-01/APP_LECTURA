package com.lectoaventura.presentation.features.lectura.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.domain.features.lectura.ResultadoLectura
import com.lectoaventura.presentation.R
import com.lectoaventura.presentation.components.BuhoAnimado
import com.lectoaventura.presentation.components.Confeti
import com.lectoaventura.presentation.components.PuntosIntento
import com.lectoaventura.presentation.components.SonidoAlMostrar
import com.lectoaventura.presentation.components.entradaConRebote

@Composable
internal fun ResultadoRespuesta(
    resultado: ResultadoLectura,
    enabled: Boolean,
    onContinuar: () -> Unit,
    apoyoDePista: @Composable () -> Unit,
) {
    // La corrección siempre viene del servidor; una idea por revisar no es un acierto.
    val explicacion = resultado.correcta == false && resultado.cerrada
    val (titulo, acento, fondo) = when {
        resultado.correcta == true -> Triple("¡Correcto!", Color(0xFF14864A), listOf(Color(0xFFDFF8E8), Color(0xFFF4FFF7)))
        explicacion -> Triple("Aprendamos juntos", Color(0xFF9A5200), listOf(Color(0xFFFFEBC4), Color(0xFFFFF8EA)))
        resultado.correcta == false -> Triple("¡Casi! Inténtalo otra vez", Color(0xFFB4284A), listOf(Color(0xFFFFE1E8), Color(0xFFFFF5F7)))
        else -> Triple("¡Idea guardada!", Color(0xFF6428F5), listOf(Color(0xFFEDE4FF), Color(0xFFF8F4FF)))
    }
    val haptico = LocalHapticFeedback.current
    SonidoAlMostrar(if (resultado.correcta == false) R.raw.sonido_intento else R.raw.sonido_correcto, resultado)
    LaunchedEffect(resultado) { if (resultado.correcta == true) haptico.performHapticFeedback(HapticFeedbackType.LongPress) }
    Box(Modifier.fillMaxWidth().entradaConRebote(resultado)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = Color.Transparent,
            contentColor = Color(0xFF210951),
            border = BorderStroke(3.dp, acento.copy(alpha = 0.35f)),
        ) {
            Column(Modifier.background(Brush.verticalGradient(fondo)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(
                    Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        BuhoAnimado(resultado.correcta != false, Modifier.size(78.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                IconoResultado(resultado.correcta, acento)
                                if (resultado.correcta == true) Text("⭐ ⭐ ⭐", fontSize = 18.sp)
                            }
                            Text(titulo, modifier = Modifier.semantics { heading() }, fontSize = 25.sp, lineHeight = 29.sp,
                                fontWeight = FontWeight.Black, color = acento)
                        }
                    }
                    // Un solo mensaje por resultado: la pista o la explicación del servidor, sin repetirla.
                    when {
                        resultado.correcta == false && !resultado.cerrada ->
                            PistaDestacada(resultado.pistasUsadas, resultado.retroalimentacion, acento)
                        explicacion -> {
                            Text("La respuesta era otra. Así se resuelve:", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(resultado.retroalimentacion, fontSize = 20.sp, lineHeight = 29.sp)
                        }
                        resultado.correcta == null -> {
                            Text("Pendiente de revisión", fontWeight = FontWeight.Bold, color = acento)
                            Text(resultado.retroalimentacion, fontSize = 18.sp, lineHeight = 26.sp)
                        }
                        else -> Text(resultado.retroalimentacion, fontSize = 20.sp, lineHeight = 29.sp)
                    }
                }
                apoyoDePista()
                if (resultado.correcta == false && !resultado.cerrada) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PuntosIntento(resultado.intentos, acento)
                        Text(if (resultado.intentos >= 3) "Último intento" else "Intento ${resultado.intentos} de 4",
                            fontWeight = FontWeight.Bold, color = acento)
                    }
                }
                Button(
                    onClick = onContinuar,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = acento, contentColor = Color.White),
                ) {
                    Text(
                        when {
                            !resultado.cerrada -> "🔁 Intentar de nuevo"
                            explicacion -> "Entendido, continuar ➜"
                            else -> "¡Siguiente! ➜"
                        },
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
            }
        }
        if (resultado.correcta == true) Confeti(resultado, Modifier.matchParentSize())
    }
}

/** La pista del momento, destacada y numerada (P1 a P3). */
@Composable
internal fun PistaDestacada(numero: Int, texto: String, acento: Color) {
    Row(Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(18.dp)).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("💡", fontSize = 26.sp)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Pista ${numero.coerceIn(1, 3)} de 3", fontWeight = FontWeight.Black, color = acento, fontSize = 15.sp)
            Text(texto, fontSize = 19.sp, lineHeight = 27.sp)
        }
    }
}

@Composable
private fun IconoResultado(correcta: Boolean?, color: Color) {
    // El título comunica el mismo estado sin depender del color o del icono.
    Canvas(Modifier.size(34.dp).background(Color.White.copy(alpha = 0.85f), CircleShape).padding(8.dp)) {
        val trazo = 3.dp.toPx()
        when (correcta) {
            true -> drawPath(
                Path().apply {
                    moveTo(size.width * 0.12f, size.height * 0.5f)
                    lineTo(size.width * 0.4f, size.height * 0.78f)
                    lineTo(size.width * 0.9f, size.height * 0.22f)
                },
                color,
                style = Stroke(trazo, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            false -> {
                drawLine(color, Offset(size.width * 0.2f, size.height * 0.2f), Offset(size.width * 0.8f, size.height * 0.8f), trazo, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.8f, size.height * 0.2f), Offset(size.width * 0.2f, size.height * 0.8f), trazo, StrokeCap.Round)
            }
            null -> {
                drawRoundRect(
                    color,
                    topLeft = Offset(size.width * 0.15f, size.height * 0.05f),
                    size = Size(size.width * 0.7f, size.height * 0.9f),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                    style = Stroke(trazo),
                )
                listOf(0.35f, 0.65f).forEach { y ->
                    drawLine(color, Offset(size.width * 0.35f, size.height * y), Offset(size.width * 0.65f, size.height * y), trazo, StrokeCap.Round)
                }
            }
        }
    }
}
