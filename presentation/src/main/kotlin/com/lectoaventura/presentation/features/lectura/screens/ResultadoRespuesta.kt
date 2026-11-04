package com.lectoaventura.presentation.features.lectura.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.domain.features.lectura.ResultadoLectura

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
        resultado.correcta == true -> Triple("¡Correcto!", Color(0xFF176338), Color(0xFFE9F8ED))
        explicacion -> Triple("Aprendamos juntos", Color(0xFF8A4500), Color(0xFFFFF3DB))
        resultado.correcta == false -> Triple("Todavía no", Color(0xFFAA2942), Color(0xFFFFEDF0))
        else -> Triple("¡Idea guardada!", Color(0xFF6428F5), Color(0xFFF1EBFF))
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = fondo,
        contentColor = Color(0xFF210951),
        border = BorderStroke(2.dp, acento.copy(alpha = 0.3f)),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(
                Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconoResultado(resultado.correcta, acento)
                    Text(
                        titulo,
                        modifier = Modifier.weight(1f).semantics { heading() },
                        fontSize = 26.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = acento,
                    )
                }
                if (resultado.correcta == false) {
                    Text(
                        if (explicacion) "Esta respuesta no fue correcta. Descubramos cómo resolverla."
                        else "Tu respuesta no es correcta. Prueba con esta pista.",
                        fontSize = 18.sp,
                        lineHeight = 26.sp,
                    )
                } else if (resultado.correcta == null) {
                    Text("Pendiente de revisión", fontWeight = FontWeight.Bold, color = acento)
                }
                HorizontalDivider(color = acento.copy(alpha = 0.2f))
                Text(resultado.retroalimentacion, fontSize = 20.sp, lineHeight = 29.sp)
            }
            apoyoDePista()
            if (resultado.correcta == false && !resultado.cerrada) {
                Text(
                    "Pista ${resultado.pistasUsadas} de 3 · Intento ${resultado.intentos}",
                    fontWeight = FontWeight.Bold,
                    color = acento,
                )
            }
            Button(
                onClick = onContinuar,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = acento, contentColor = Color.White),
            ) {
                Text(
                    when {
                        !resultado.cerrada -> "Intentar de nuevo"
                        explicacion -> "Entendido, continuar"
                        else -> "Continuar"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun IconoResultado(correcta: Boolean?, color: Color) {
    // El título comunica el mismo estado sin depender del color o del icono.
    Canvas(Modifier.size(52.dp).background(Color.White.copy(alpha = 0.8f), CircleShape).padding(12.dp)) {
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
