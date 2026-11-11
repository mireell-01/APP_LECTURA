package com.lectoaventura.presentation.components

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.annotation.RawRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lectoaventura.presentation.R
import kotlin.math.sin
import kotlin.random.Random

/** Reproduce un sonido corto una vez por cada valor de [clave]; respeta el volumen multimedia. */
@Composable
fun SonidoAlMostrar(@RawRes sonido: Int, clave: Any?) {
    val context = LocalContext.current
    LaunchedEffect(clave) {
        if (clave == null) return@LaunchedEffect
        runCatching {
            MediaPlayer.create(context, sonido, AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build(), 0)
                ?.apply { setOnCompletionListener { it.release() }; start() }
        }
    }
}

private data class Pieza(val x: Float, val velocidad: Float, val fase: Float, val giro: Float, val color: Color, val circulo: Boolean)

private val COLORES = listOf(Color(0xFFFF5A7A), Color(0xFFFFC928), Color(0xFF4F8BFF), Color(0xFF2BC27A), Color(0xFF9B5CFF), Color(0xFFFF9A3C))

/** Lluvia de confeti que cae una vez cada vez que cambia [clave]. */
@Composable
fun Confeti(clave: Any?, modifier: Modifier = Modifier, cantidad: Int = 40) {
    val progreso = remember(clave) { Animatable(0f) }
    val piezas = remember(clave) {
        val r = Random(clave.hashCode())
        List(cantidad) { Pieza(r.nextFloat(), 0.7f + r.nextFloat() * 0.6f, r.nextFloat() * 6f, r.nextFloat() * 360f, COLORES[it % COLORES.size], it % 3 == 0) }
    }
    LaunchedEffect(clave) { if (clave != null) progreso.animateTo(1f, tween(1900, easing = LinearEasing)) }
    Canvas(modifier) {
        val t = progreso.value
        if (clave == null || t >= 1f) return@Canvas
        val lado = 9.dp.toPx()
        piezas.forEach { p ->
            val x = size.width * p.x + sin(t * 9f + p.fase) * 18.dp.toPx()
            val y = -lado * 2 + (size.height + lado * 4) * (t * p.velocidad).coerceAtMost(1f)
            val alfa = (1f - t).coerceIn(0f, 1f)
            if (p.circulo) drawCircle(p.color.copy(alpha = alfa), lado * 0.55f, Offset(x, y))
            else rotate(p.giro + t * 720f, Offset(x, y)) {
                drawRect(p.color.copy(alpha = alfa), topLeft = Offset(x - lado / 2, y - lado), size = Size(lado, lado * 1.8f))
            }
        }
    }
}

/** El búho guía: salta de alegría al acertar y se mece con calma para animar a intentarlo otra vez. */
@Composable
fun BuhoAnimado(alegre: Boolean, modifier: Modifier = Modifier) {
    val transicion = rememberInfiniteTransition(label = "buho")
    val salto by transicion.animateFloat(0f, 1f,
        infiniteRepeatable(tween(if (alegre) 420 else 1300, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "salto")
    Image(painterResource(R.drawable.ilu_nav_perfil), contentDescription = null,
        modifier = modifier.graphicsLayer {
            translationY = -salto * (if (alegre) 16.dp else 3.dp).toPx()
            rotationZ = if (alegre) 0f else (salto - 0.5f) * 12f
            val escala = if (alegre) 1f + salto * 0.06f else 1f
            scaleX = escala; scaleY = escala
        })
}

/** Flotación lenta y continua para ilustraciones de cabecera. */
@Composable
fun Modifier.flotando(altura: Float = 8f, duracion: Int = 1800): Modifier {
    val transicion = rememberInfiniteTransition(label = "flotar")
    val t by transicion.animateFloat(0f, 1f, infiniteRepeatable(tween(duracion, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "t")
    return graphicsLayer { translationY = -t * altura.dp.toPx() }
}

/** Entrada con rebote para tarjetas que aparecen después de responder. */
@Composable
fun Modifier.entradaConRebote(clave: Any?): Modifier {
    val escala = remember(clave) { Animatable(0.82f) }
    LaunchedEffect(clave) { escala.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)) }
    return graphicsLayer { scaleX = escala.value; scaleY = escala.value; alpha = ((escala.value - 0.82f) / 0.18f).coerceIn(0.4f, 1f) }
}

/** Cuatro puntos que muestran cuántos intentos se usaron de los cuatro posibles. */
@Composable
fun PuntosIntento(usados: Int, color: Color, total: Int = 4) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.semantics { contentDescription = "Intento $usados de $total" }) {
        repeat(total) { i ->
            Box(Modifier.size(16.dp).background(if (i < usados) color else color.copy(alpha = 0.18f), CircleShape))
        }
    }
}
