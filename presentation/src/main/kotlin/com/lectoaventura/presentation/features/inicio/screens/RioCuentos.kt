package com.lectoaventura.presentation.features.inicio.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.presentation.R
import com.lectoaventura.presentation.components.flotando

/**
 * «El río de los cuentos»: en cada mundo un río baja desde la cascada de las montañas y serpentea entre los
 * cuentos, que son piedras en el agua. La exploradora navega en su barquito de papel junto al cuento actual
 * y el río termina en un estanque con el cofre del mundo.
 */
private data class EstiloRio(val pradera: Color, val claro: Color, val oscuro: Color, val arriba: Int, val abajo: Int)

private fun estiloRio(orden: Int): EstiloRio = when ((orden - 1).mod(5) + 1) {
    1 -> EstiloRio(Color(0xFF86D45F), Color(0xFF8FDBFF), Color(0xFF3FA9F5), R.drawable.ilu_escena_1_arriba, R.drawable.ilu_escena_1_abajo)
    2 -> EstiloRio(Color(0xFF86CF98), Color(0xFF8FF0E6), Color(0xFF22B8CF), R.drawable.ilu_escena_2_arriba, R.drawable.ilu_escena_2_abajo)
    3 -> EstiloRio(Color(0xFF5FA866), Color(0xFF748FFC), Color(0xFF3B5BDB), R.drawable.ilu_escena_3_arriba, R.drawable.ilu_escena_3_abajo)
    4 -> EstiloRio(Color(0xFF93CF6A), Color(0xFFB5D8FF), Color(0xFF5C9DF5), R.drawable.ilu_escena_4_arriba, R.drawable.ilu_escena_4_abajo)
    else -> EstiloRio(Color(0xFF86CF62), Color(0xFFA5E9FF), Color(0xFF4DABF7), R.drawable.ilu_escena_5_arriba, R.drawable.ilu_escena_5_abajo)
}

/** Desplazamiento de cada piedra respecto al centro: el río serpentea a un lado y al otro. */
private val SERPENTEO = listOf(0, 64, 92, 64, 0, -64, -92, -64)

/** Ancho del río en las ilustraciones: 176 px de 900 (la cascada de arriba y la entrada del estanque). */
private const val ANCHO_RIO = 176f / 900f

private data class FilaRio(val parada: ParadaCuento, val desplazamiento: Int, val alto: Int) {
    /** Distancia desde arriba de la fila hasta el centro de su piedra. */
    val centro: Int get() = if (parada.actual) alto - 62 else alto / 2
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun PanelRio(
    unidad: UnidadCamino, traerActual: BringIntoViewRequester,
    onCuento: (String) -> Unit, onMundo: (String) -> Unit, cofre: @Composable () -> Unit,
) {
    val e = estiloRio(unidad.orden)
    val cerrado = !unidad.abierto
    val gris = if (cerrado) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null
    val pradera = if (cerrado) Color(0xFFC8C9CF) else e.pradera
    val claro = if (cerrado) Color(0xFFE6E7EC) else e.claro
    val oscuro = if (cerrado) Color(0xFFB4B6C2) else e.oscuro
    // El agua fluye: las ondas blancas bajan por el río.
    val fase by rememberInfiniteTransition(label = "rio").animateFloat(0f, 1f,
        infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "ondas")
    val filas = unidad.paradas.mapIndexed { i, p -> FilaRio(p, SERPENTEO[i % SERPENTEO.size], if (p.actual) 220 else 122) }
    Column(Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(32.dp)).clip(RoundedCornerShape(32.dp)).background(pradera)) {
        Image(painterResource(e.arriba), contentDescription = null, modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth, colorFilter = gris)
        Column(Modifier.fillMaxWidth().drawBehind {
            decorarPradera(unidad.orden, cerrado)
            val ancho = size.width * ANCHO_RIO
            val rio = Path()
            var x0 = size.width / 2
            var y0 = 0f
            var arriba = 0f
            rio.moveTo(x0, -2f)
            filas.forEach { f ->
                val x = size.width / 2 + f.desplazamiento.dp.toPx()
                val y = arriba + f.centro.dp.toPx()
                val medio = (y0 + y) / 2
                rio.cubicTo(x0, medio, x, medio, x, y)
                x0 = x; y0 = y
                arriba += f.alto.dp.toPx()
            }
            val medio = (y0 + size.height) / 2
            rio.cubicTo(x0, medio, size.width / 2, medio, size.width / 2, size.height + 2f)
            drawPath(rio, oscuro, style = Stroke(ancho, cap = StrokeCap.Butt, join = StrokeJoin.Round))
            drawPath(rio, claro, style = Stroke(ancho * .55f, cap = StrokeCap.Butt, join = StrokeJoin.Round))
            val periodo = 40.dp.toPx()
            drawPath(rio, Color.White.copy(alpha = .75f), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16.dp.toPx(), 24.dp.toPx()), (1f - fase) * periodo)))
        }) {
            filas.forEach { f ->
                Box(Modifier.fillMaxWidth().height(f.alto.dp)
                    .then(if (f.parada.actual) Modifier.bringIntoViewRequester(traerActual) else Modifier)) {
                    if (f.parada.actual) {
                        // La exploradora navega del lado contrario a la piedra.
                        Image(painterResource(R.drawable.ilu_mascota_exploradora), contentDescription = "Exploradora en su barquito de papel",
                            colorFilter = gris,
                            modifier = Modifier.align(if (f.desplazamiento >= 0) Alignment.BottomStart else Alignment.BottomEnd)
                                .padding(horizontal = 4.dp, vertical = 8.dp).size(width = 112.dp, height = 117.dp).balanceo())
                        Box(Modifier.align(Alignment.TopCenter).offset(x = (f.desplazamiento * .35f).dp)) { GloboLibro(f.parada.titulo) }
                    }
                    val tam = if (f.parada.actual) 92.dp else 74.dp
                    Box(Modifier.align(Alignment.TopCenter).offset(x = f.desplazamiento.dp, y = f.centro.dp - (tam + 24.dp) / 2)) {
                        PiedraCuento(f.parada, unidad.abierto, tam) {
                            if (unidad.abierto) onCuento(f.parada.versionId) else onMundo(unidad.mundoId)
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }
        Box(contentAlignment = Alignment.Center) {
            Image(painterResource(e.abajo), contentDescription = null, modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.FillWidth, colorFilter = gris)
            Box(Modifier.offset(y = 6.dp)) { cofre() }
        }
    }
}

/** Piedra del río: dorada si ya se leyó, morada y brillante si es la actual, clara con estrella si viene. */
@Composable
private fun PiedraCuento(parada: ParadaCuento, abierto: Boolean, tam: Dp, onClick: () -> Unit) {
    val (claro, base, borde) = when {
        !abierto -> Triple(Color(0xFFE2E2EA), Color(0xFFB4B6C2), Color(0xFFF4F4F8))
        parada.leido -> Triple(Color(0xFFFFE27A), Color(0xFFFFB300), Color.White)
        parada.actual -> Triple(Color(0xFFA77BFF), Color(0xFF6A2EF5), Color(0xFFFFD447))
        else -> Triple(Color.White, Color(0xFFD0EBFF), Color(0xFFA5D8FF))
    }
    val estado = when { !abierto -> "cerrado"; parada.leido -> "leído"; parada.actual -> "aquí vas"; else -> "por leer" }
    val pulso by rememberInfiniteTransition(label = "pulso").animateFloat(.92f, 1.12f,
        infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "brillo")
    Box(Modifier.size(tam + 24.dp), contentAlignment = Alignment.Center) {
        if (parada.actual && abierto) Box(Modifier.size(tam + 18.dp).scale(pulso).clip(CircleShape).background(Color(0xFFFFE066).copy(alpha = .5f)))
        // Onda en el agua alrededor de la piedra.
        Box(Modifier.align(Alignment.BottomCenter).size(width = tam + 14.dp, height = 18.dp).clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = .4f)))
        Box(Modifier.size(tam).clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = "${parada.titulo}, $estado" }) {
            Box(Modifier.size(tam).offset(y = 6.dp).clip(CircleShape).background(base))
            Box(Modifier.size(tam).clip(CircleShape).background(Brush.verticalGradient(listOf(claro, base)))
                .border(if (parada.actual) 5.dp else 4.dp, borde, CircleShape), contentAlignment = Alignment.Center) {
                when {
                    !abierto -> Text("🔒", fontSize = 26.sp)
                    parada.leido -> Text("✓", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Black)
                    parada.actual -> Text("▶", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Black)
                    else -> EstrellaColor(tam * .44f, Color(0xFF4DABF7))
                }
            }
        }
    }
}

/** «Sigue leyendo» como una tarjetita de libro sobre el cuento actual. */
@Composable
private fun GloboLibro(titulo: String) {
    Column(Modifier.flotando(altura = 4f), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.widthIn(max = 236.dp).shadow(8.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFFFFDF7)).border(2.dp, Color(0xFFCDB8FF), RoundedCornerShape(18.dp)).padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFF1EAFF)), contentAlignment = Alignment.Center) { Text("📖", fontSize = 20.sp) }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("▶ SIGUE LEYENDO", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = .8.sp,
                    modifier = Modifier.clip(CircleShape).background(Color(0xFF6A2EF5)).padding(horizontal = 8.dp, vertical = 2.dp))
                Text(titulo, color = Color(0xFF210951), fontSize = 14.sp, lineHeight = 17.sp, fontWeight = FontWeight.Black,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        Canvas(Modifier.size(18.dp, 10.dp)) {
            drawPath(Path().apply { moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width / 2, size.height); close() }, Color(0xFFFFFDF7))
        }
    }
}

/** El barquito se mece suavemente sobre el agua. */
@Composable
private fun Modifier.balanceo(): Modifier {
    val angulo by rememberInfiniteTransition(label = "barco").animateFloat(-4f, 4f,
        infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "meceo")
    return this.flotando(altura = 3f).rotate(angulo)
}

/** Estrella dibujada para los cuentos por leer. */
@Composable
private fun EstrellaColor(tam: Dp, color: Color) {
    Canvas(Modifier.size(tam)) {
        val c = Offset(size.width / 2, size.height / 2)
        val r = size.minDimension / 2
        val p = Path()
        for (i in 0 until 10) {
            val radio = if (i % 2 == 0) r else r * .45f
            val a = Math.toRadians((-90 + i * 36).toDouble())
            val x = c.x + (radio * kotlin.math.cos(a)).toFloat()
            val y = c.y + (radio * kotlin.math.sin(a)).toFloat()
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        drawPath(p, color)
    }
}

/** Pasto, flores y piedritas en las orillas de la pradera; siempre en el mismo lugar para cada mundo. */
private fun DrawScope.decorarPradera(semilla: Int, cerrado: Boolean) {
    val u = 1.dp.toPx()
    val azar = java.util.Random(semilla * 31L + 7)
    val flores = if (cerrado) listOf(Color(0xFFDADBE2)) else listOf(Color(0xFFFF6FA5), Color(0xFFFFD447), Color.White, Color(0xFFB07CFF))
    val pasto = if (cerrado) Color(0xFFB0B2BC) else Color(0xFF4FB34A).copy(alpha = .8f)
    var y = 30 * u
    var lado = azar.nextBoolean()
    while (y < size.height - 20 * u) {
        val x = if (lado) size.width * (.04f + azar.nextFloat() * .14f) else size.width * (.82f + azar.nextFloat() * .14f)
        when (azar.nextInt(3)) {
            0 -> { // matita de pasto
                val m = Path().apply {
                    moveTo(x - 12 * u, y); quadraticTo(x - 9 * u, y - 16 * u, x - 3 * u, y - 6 * u)
                    quadraticTo(x, y - 22 * u, x + 4 * u, y - 7 * u); quadraticTo(x + 10 * u, y - 17 * u, x + 13 * u, y); close()
                }
                drawPath(m, pasto)
            }
            1 -> { // flor
                val c = flores[azar.nextInt(flores.size)]
                repeat(5) { k ->
                    val a = k * (2 * Math.PI / 5)
                    drawCircle(c, 4 * u, Offset(x + (5 * u * kotlin.math.cos(a)).toFloat(), y + (5 * u * kotlin.math.sin(a)).toFloat()))
                }
                drawCircle(Color(0xFFFFB020), 3 * u, Offset(x, y))
            }
            else -> drawOval(if (cerrado) Color(0xFFD5D6DD) else Color(0xFFC9CCDA), Offset(x - 10 * u, y - 6 * u), androidx.compose.ui.geometry.Size(20 * u, 12 * u))
        }
        y += (34 + azar.nextInt(40)) * u
        lado = !lado
    }
}
