package com.lectoaventura.presentation.features.inicio.screens

import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.layout
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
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

private val TintaCamino = Color(0xFF210951)
private val OroCamino = Color(0xFFFFD447)

/** Encabezado de Inicio: avatar, saludo, racha y una barra con cuentos leídos y puntos. */
@Composable
internal fun CabeceraInicio(
    nombre: String, avatarCodigo: String?, diasRacha: Int, cuentosLeidos: Int, puntos: Int,
    onPerfil: () -> Unit, onRacha: () -> Unit, valorHoy: String? = null,
) {
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)).background(FondoMorado)) {
            FondoDecorado(Modifier.matchParentSize())
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 14.dp, top = 20.dp, bottom = 52.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AvatarCirculo(avatarCodigo, 82.dp, Modifier.clickable(role = Role.Button, onClick = onPerfil)
                    .semantics { contentDescription = "Abrir mi perfil" })
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Hola, ", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
                        Text(nombre, color = OroCamino, fontSize = 26.sp, fontWeight = FontWeight.Black, maxLines = 1,
                            overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                        Text(" ✦", color = OroCamino, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    }
                    Text("✦  ¡Vamos a explorar!", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, softWrap = false,
                        modifier = Modifier.border(1.5.dp, Color(0xFFB79BFF), CircleShape).background(Color.White.copy(alpha = .14f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
        }
        // Barra blanca sobre el borde del encabezado: racha, cuentos leídos y puntos, como en las apps de idiomas.
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp).subir(34.dp)
            .shadow(8.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Color.White)
            .padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            DatoInicio("🔥", "$diasRacha", if (diasRacha == 1) "día de racha" else "días de racha", Modifier.weight(1f)
                .clickable(role = Role.Button, onClick = onRacha))
            Box(Modifier.width(1.5.dp).height(40.dp).background(Color(0xFFE2D6FF)))
            DatoInicio("📖", "$cuentosLeidos", if (cuentosLeidos == 1) "cuento leído" else "cuentos leídos", Modifier.weight(1f))
            Box(Modifier.width(1.5.dp).height(40.dp).background(Color(0xFFE2D6FF)))
            DatoInicio("⭐", "$puntos", "puntos", Modifier.weight(1f))
        }
    }
}

/** Un dato de la barra: ícono y número arriba, y su nombre debajo. */
@Composable
private fun DatoInicio(icono: String, valor: String, etiqueta: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icono, fontSize = 22.sp)
            Spacer(Modifier.width(4.dp))
            Text(valor, color = TintaCamino, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }
        Text(etiqueta, color = TintaCamino.copy(alpha = .75f), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/** Un cuento del recorrido: leído, donde va el niño, por leer o cerrado (si su mundo aún no se abre). */
internal data class ParadaCuento(val titulo: String, val versionId: String, val leido: Boolean, val actual: Boolean)

/** Un mundo del recorrido, como una unidad: su franja de color, sus cuentos y su cofre. */
internal data class UnidadCamino(
    val mundoId: String, val orden: Int, val nombre: String, val abierto: Boolean, val paradas: List<ParadaCuento>,
) {
    val leidos get() = paradas.count { it.leido }
    val completado get() = paradas.isNotEmpty() && leidos == paradas.size
}

private val COLORES_MUNDO = listOf(
    Color(0xFF7A4DFF) to Color(0xFF5B2EEA), Color(0xFF14A9A0) to Color(0xFF0E8079), Color(0xFFF08C00) to Color(0xFFC46F00),
    Color(0xFFE5486B) to Color(0xFFB8304F), Color(0xFF2F86F0) to Color(0xFF1C62C0),
)
private val GrisCerrado = Color(0xFFCFC9E2) to Color(0xFFADA6C6)
private val Dorado = Color(0xFFFFC93C) to Color(0xFFE0A000)

private fun ilustracionMundo(orden: Int) = when (orden) {
    1 -> R.drawable.ilu_mundo_1; 2 -> R.drawable.ilu_mundo_2; 3 -> R.drawable.ilu_mundo_3
    4 -> R.drawable.ilu_mundo_4; else -> R.drawable.ilu_mundo_5
}

// Desplazamiento horizontal del zigzag, como un sendero que serpentea (se repite si el mundo tiene más cuentos).
private val ZIGZAG = listOf(0, 56, 88, 56)

/**
 * Recorrido del Inicio al estilo de las apps de idiomas: cada mundo es una unidad con su franja,
 * sus cuentos en zigzag y su cofre. Se desplaza solo hasta el cuento donde se quedó el niño.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun RecorridoMundos(
    unidades: List<UnidadCamino>, cargando: Boolean,
    onCuento: (String) -> Unit, onMundo: (String) -> Unit, onPremios: () -> Unit,
) {
    val traerActual = remember { BringIntoViewRequester() }
    val ordenActual = unidades.firstOrNull { u -> u.paradas.any { it.actual } }?.orden
    LaunchedEffect(ordenActual) { if ((ordenActual ?: 1) > 1) traerActual.bringIntoView() }
    // Fondo pastel que cambia suavemente a lo largo del recorrido, con nubes y destellos en los costados.
    Box(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFFF0EEFF), Color(0xFFEAF8F1),
        Color(0xFFFFF3E4), Color(0xFFFDEBF1), Color(0xFFE9F3FF)))), contentAlignment = Alignment.TopCenter) {
    Canvas(Modifier.matchParentSize()) { decorarFondo() }
    Column(Modifier.fillMaxWidth().widthIn(max = 620.dp).padding(horizontal = 16.dp).padding(top = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        if (unidades.isEmpty()) {
            Text(if (cargando) "Preparando tus mundos…" else "Aún no hay mundos disponibles.", color = TintaCamino.copy(alpha = .7f),
                fontSize = 16.sp, modifier = Modifier.padding(24.dp))
            return@Column
        }
        unidades.forEach { unidad ->
            // Mundos impares serpentean a la derecha (ilustración a la izquierda); pares, al revés.
            val lado = if (unidad.orden % 2 == 1) 1 else -1
            var posicion = 0
            val colores = if (unidad.abierto) COLORES_MUNDO[(unidad.orden - 1).mod(COLORES_MUNDO.size)] else GrisCerrado
            FranjaMundo(unidad, colores) { onMundo(unidad.mundoId) }
            Spacer(Modifier.height(28.dp))
            // La ilustración del mundo acompaña al sendero por el lado contrario al zigzag; un panel tenue
            // del color del mundo agrupa sus cuentos.
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(colores.first.copy(alpha = .08f))
                .border(2.dp, colores.first.copy(alpha = .14f), RoundedCornerShape(32.dp)).padding(vertical = 18.dp, horizontal = 8.dp)) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    unidad.paradas.forEach { parada ->
                        val desplazamiento = (ZIGZAG[posicion % ZIGZAG.size] * lado).dp
                        posicion++
                        Box(Modifier.offset(x = desplazamiento).then(if (parada.actual) Modifier.bringIntoViewRequester(traerActual) else Modifier)) {
                            BotonCuento(parada, unidad.abierto, colores) {
                                if (unidad.abierto) onCuento(parada.versionId) else onMundo(unidad.mundoId)
                            }
                        }
                        Spacer(Modifier.height(if (parada.actual) 26.dp else 20.dp))
                    }
                    val desplazamiento = (ZIGZAG[posicion % ZIGZAG.size] * lado).dp
                    posicion++
                    Box(Modifier.offset(x = desplazamiento)) { CofreMundo(unidad, onPremios) }
                }
                Image(painterResource(ilustracionMundo(unidad.orden)), contentDescription = null,
                    modifier = Modifier.align(if (unidad.orden % 2 == 1) Alignment.CenterStart else Alignment.CenterEnd)
                        .size(96.dp).clip(RoundedCornerShape(28.dp)).alpha(if (unidad.abierto) 1f else .45f))
            }
            Spacer(Modifier.height(36.dp))
        }
        Text("🏆 ¡Al final de los 5 mundos te espera el trofeo de gran lector!", color = TintaCamino.copy(alpha = .75f),
            fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 24.dp))
    }
    }
}

/** Nubes, destellos y puntitos repartidos en los costados del recorrido; siempre en las mismas posiciones. */
private fun DrawScope.decorarFondo() {
    val u = 1.dp.toPx()
    val azar = java.util.Random(11)
    var y = 60 * u
    var lado = true
    while (y < size.height) {
        val x = if (lado) size.width * (.03f + azar.nextFloat() * .09f) else size.width * (.88f + azar.nextFloat() * .09f)
        when (azar.nextInt(3)) {
            0 -> { // nube
                val nube = Color.White.copy(alpha = .8f)
                drawCircle(nube, 13 * u, Offset(x - 12 * u, y + 3 * u)); drawCircle(nube, 17 * u, Offset(x, y - 3 * u))
                drawCircle(nube, 12 * u, Offset(x + 13 * u, y + 4 * u))
            }
            1 -> destello(Offset(x, y), (7 + azar.nextInt(5)) * u, Color(0xFFFFD447).copy(alpha = .7f))
            else -> destello(Offset(x, y), (6 + azar.nextInt(4)) * u, Color(0xFFC9B6FF).copy(alpha = .8f))
        }
        // Puntitos de colores alrededor.
        repeat(2) {
            val px = if (lado) size.width * (.02f + azar.nextFloat() * .14f) else size.width * (.84f + azar.nextFloat() * .14f)
            drawCircle(listOf(Color(0xFFB9A1FF), Color(0xFF8FD9B6), Color(0xFFFFB3C7))[azar.nextInt(3)].copy(alpha = .45f),
                3 * u, Offset(px, y + (20 + azar.nextInt(40)) * u))
        }
        y += (70 + azar.nextInt(50)) * u
        lado = !lado
    }
}

private fun DrawScope.destello(centro: Offset, radio: Float, color: Color) {
    val estrella = Path().apply {
        moveTo(centro.x, centro.y - radio)
        quadraticTo(centro.x, centro.y, centro.x + radio, centro.y)
        quadraticTo(centro.x, centro.y, centro.x, centro.y + radio)
        quadraticTo(centro.x, centro.y, centro.x - radio, centro.y)
        quadraticTo(centro.x, centro.y, centro.x, centro.y - radio)
        close()
    }
    drawPath(estrella, color)
}

/** Franja de color que abre cada mundo: número, nombre y avance. */
@Composable
private fun FranjaMundo(unidad: UnidadCamino, colores: Pair<Color, Color>, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
        .background(Brush.horizontalGradient(listOf(colores.first, colores.second)))
        .clickable(role = Role.Button, onClick = onClick)
        .semantics { contentDescription = "Mundo ${unidad.orden}: ${unidad.nombre}. ${unidad.leidos} de ${unidad.paradas.size} cuentos leídos" +
            if (unidad.abierto) "" else ". Cerrado" }
        .padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("MUNDO ${unidad.orden}", color = Color.White.copy(alpha = .8f), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
            Text(unidad.nombre, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black, lineHeight = 24.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(when {
                !unidad.abierto -> "🔒 Termina el mundo anterior para abrirlo"
                unidad.completado -> "⭐ ¡Mundo completado!"
                else -> "📖 ${unidad.leidos} de ${unidad.paradas.size} cuentos"
            }, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        // La ilustración del mundo (brújula, lupa, telescopio, idea, corona) en un marco blanco; cerrado, con candado.
        Box(Modifier.size(64.dp)) {
            Box(Modifier.matchParentSize().shadow(4.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp)).background(Color.White)
                .border(3.dp, Color.White, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                Image(painterResource(ARTE_MUNDO[(unidad.orden - 1).mod(ARTE_MUNDO.size)]), contentDescription = null,
                    contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(15.dp)),
                    colorFilter = if (unidad.abierto) null else ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }))
            }
            if (!unidad.abierto) Box(Modifier.align(Alignment.BottomEnd).offset(x = 6.dp, y = 6.dp).size(26.dp).clip(CircleShape)
                .background(Color(0xFF6E6A85)), contentAlignment = Alignment.Center) { Text("🔒", fontSize = 13.sp) }
            else if (unidad.completado) Box(Modifier.align(Alignment.BottomEnd).offset(x = 6.dp, y = 6.dp).size(26.dp).clip(CircleShape)
                .background(Color(0xFFFFD447)), contentAlignment = Alignment.Center) { Text("⭐", fontSize = 13.sp) }
        }
    }
}

/** Botón redondo con relieve para cada cuento; el actual tiene anillo y un globo que invita a seguir. */
@Composable
private fun BotonCuento(parada: ParadaCuento, abierto: Boolean, colores: Pair<Color, Color>, onClick: () -> Unit) {
    val (arriba, abajo) = when {
        !abierto -> GrisCerrado
        parada.leido -> Dorado
        else -> colores
    }
    val tamano = if (parada.actual) 84.dp else 72.dp
    val estado = when { !abierto -> "cerrado"; parada.leido -> "leído"; parada.actual -> "aquí vas"; else -> "por leer" }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (parada.actual) GloboSigue(parada.titulo)
        Box(Modifier.size(tamano + 18.dp), contentAlignment = Alignment.Center) {
            // Anillo de avance alrededor del cuento actual.
            if (parada.actual) Box(Modifier.matchParentSize().border(6.dp, Color(0xFFE6DCFF), CircleShape))
            Box(Modifier.size(tamano).clickable(role = Role.Button, onClick = onClick)
                .semantics { contentDescription = "${parada.titulo}, $estado" }) {
                // Sombra inferior que da el efecto de botón en relieve.
                Box(Modifier.size(tamano).offset(y = 6.dp).clip(CircleShape).background(abajo))
                Box(Modifier.size(tamano).clip(CircleShape).background(Brush.verticalGradient(listOf(arriba, arriba.copy(alpha = .92f)))),
                    contentAlignment = Alignment.Center) {
                    if (abierto && !parada.leido && !parada.actual) EstrellaBlanca(tamano * .46f)
                    else Text(when { !abierto -> "🔒"; parada.leido -> "✓"; else -> "▶" },
                        color = Color.White, fontSize = if (abierto) 34.sp else 28.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

/** Globo «Sigue leyendo» sobre el cuento donde se quedó el niño. */
@Composable
private fun GloboSigue(titulo: String) {
    Column(Modifier.flotando(altura = 5f).padding(bottom = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 220.dp).shadow(6.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
            .background(Color.White).border(2.dp, Color(0xFFE6DCFF), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("▶ SIGUE LEYENDO", color = Color(0xFF6428F5), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Text(titulo, color = TintaCamino, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 17.sp)
        }
        Canvas(Modifier.size(16.dp, 9.dp)) {
            drawPath(Path().apply { moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width / 2, size.height); close() }, Color.White)
        }
    }
}

/** Cofre al final de cada mundo: se ilumina y flota cuando el mundo está completo. */
@Composable
private fun CofreMundo(unidad: UnidadCamino, onPremios: () -> Unit) {
    Image(painterResource(R.drawable.ilu_cofre),
        contentDescription = if (unidad.completado) "Cofre del mundo ${unidad.orden}: ¡ganado!" else "Cofre del mundo ${unidad.orden}: termina sus cuentos para abrirlo",
        modifier = Modifier.width(86.dp).aspectRatio(400f / 360f).alpha(if (unidad.completado) 1f else .5f)
            .then(if (unidad.completado) Modifier.flotando() else Modifier)
            .clickable(role = Role.Button, onClick = onPremios))
}

/** Estrella blanca dibujada para los cuentos por leer. */
@Composable
private fun EstrellaBlanca(tamano: Dp) {
    Canvas(Modifier.size(tamano)) {
        val c = Offset(size.width / 2, size.height / 2)
        val externo = size.minDimension / 2
        val interno = externo * .45f
        val estrella = Path().apply {
            for (i in 0 until 10) {
                val radio = if (i % 2 == 0) externo else interno
                val angulo = Math.toRadians((-90 + i * 36).toDouble())
                val x = c.x + (radio * kotlin.math.cos(angulo)).toFloat()
                val y = c.y + (radio * kotlin.math.sin(angulo)).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(estrella, Color.White)
    }
}

/**
 * Sube el elemento sobre lo que está arriba (como la barra blanca sobre el encabezado) sin dejar un hueco abajo:
 * `offset` solo lo dibuja más arriba, pero conserva su espacio original.
 */
internal fun Modifier.subir(cuanto: androidx.compose.ui.unit.Dp): Modifier = this.then(
    androidx.compose.ui.Modifier.layout { medible, limites ->
        val p = medible.measure(limites)
        val px = cuanto.roundToPx()
        layout(p.width, (p.height - px).coerceAtLeast(0)) { p.place(0, -px) }
    })

/** Ilustración de cada mundo, en orden. */
private val ARTE_MUNDO = listOf(
    com.lectoaventura.presentation.R.drawable.ilu_mundo_1, com.lectoaventura.presentation.R.drawable.ilu_mundo_2,
    com.lectoaventura.presentation.R.drawable.ilu_mundo_3, com.lectoaventura.presentation.R.drawable.ilu_mundo_4,
    com.lectoaventura.presentation.R.drawable.ilu_mundo_5,
)
