package com.lectoaventura.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Estrellas dibujadas, todas del mismo tamaño y centradas con el texto de al lado
 * (el carácter ★ cambia de altura según la fuente del celular).
 */
@Composable
fun Estrellas(llenas: Int, total: Int = 5, tamano: Dp = 14.dp, color: Color = Color(0xFFF2A900), vacia: Color = Color(0xFFE6D9A8)) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(total) { k ->
            Canvas(Modifier.size(tamano)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension / 2f
                val path = Path()
                for (i in 0 until 10) {
                    val radio = if (i % 2 == 0) r else r * 0.45f
                    val a = Math.PI / 2 + i * Math.PI / 5
                    val p = Offset(c.x + (radio * cos(a)).toFloat(), c.y - (radio * sin(a)).toFloat())
                    if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
                }
                path.close()
                drawPath(path, if (k < llenas) color else vacia)
            }
        }
    }
}
