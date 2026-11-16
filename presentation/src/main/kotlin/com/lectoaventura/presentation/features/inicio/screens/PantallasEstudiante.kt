package com.lectoaventura.presentation.features.inicio.screens

import com.lectoaventura.presentation.components.tituloVisible
import com.lectoaventura.domain.features.progreso.TareaAlumno
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.domain.features.progreso.AVATARES_ESTUDIANTE
import com.lectoaventura.domain.features.progreso.LigaAula
import com.lectoaventura.domain.features.progreso.MiAula
import com.lectoaventura.domain.features.progreso.PasaporteLector
import com.lectoaventura.presentation.R
import com.lectoaventura.presentation.components.flotando
import com.lectoaventura.presentation.features.iam.screens.avatarEstudiante

private val Tinta = Color(0xFF210951)
private val Morado = Color(0xFF6428F5)
private val Suave = Color(0xFF8065B0)
private val Oro = Color(0xFFFFD447)
private val Verde = Color(0xFF16A34A)
private val Borde = Color(0xFFE2D6FF)
internal val FondoMorado = Brush.verticalGradient(listOf(Color(0xFF8A5CFF), Color(0xFF5B2EEA), Color(0xFF7A4DFF)))

/** Nubes y destellos suaves del fondo morado, como en la referencia de diseño. */
@Composable
internal fun FondoDecorado(modifier: Modifier) {
    Canvas(modifier) {
        drawCircle(Color.White.copy(alpha = .10f), size.width * .22f, Offset(size.width * .95f, size.height * .12f))
        drawCircle(Color.White.copy(alpha = .08f), size.width * .16f, Offset(size.width * .05f, size.height * .85f))
        drawCircle(Color(0xFFAAD9FF).copy(alpha = .16f), size.width * .12f, Offset(size.width * .78f, size.height * .92f))
    }
}

/** Cabecera morada con ilustración, título y subtítulo; con flecha de regreso si corresponde. */
@Composable
internal fun CabeceraMagica(titulo: String, subtitulo: String, @DrawableRes arte: Int? = null, emoji: String? = null, onVolver: (() -> Unit)? = null) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)).background(FondoMorado)) {
        FondoDecorado(Modifier.matchParentSize())
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("✦", color = Oro, fontSize = 22.sp)
                if (arte != null) Image(painterResource(arte), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.height(84.dp).widthIn(max = 150.dp))
                else if (emoji != null) Text(emoji, fontSize = 60.sp)
                Text("✦", color = Oro, fontSize = 22.sp)
            }
            Text(titulo, color = Color.White, fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
            Text(subtitulo, color = Color.White.copy(alpha = .92f), fontSize = 15.sp, textAlign = TextAlign.Center)
        }
        if (onVolver != null) BotonCirculoVolver(onVolver, Modifier.align(Alignment.TopStart).padding(12.dp))
    }
}

@Composable
internal fun BotonCirculoVolver(onVolver: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.size(44.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(Color.White.copy(alpha = .92f))
        .clickable(role = Role.Button, onClick = onVolver).semantics { contentDescription = "Volver" }, contentAlignment = Alignment.Center) {
        Text("‹", color = Morado, fontSize = 30.sp, fontWeight = FontWeight.Black, modifier = Modifier.offset(y = (-2).dp))
    }
}

/** Avatar del estudiante: un círculo dorado con su animal o personaje elegido. */
@Composable
internal fun AvatarCirculo(codigo: String?, tamano: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(tamano).shadow(6.dp, CircleShape).clip(CircleShape)
        .background(Brush.radialGradient(listOf(Color(0xFFFFF6C8), Color(0xFFFFD447))))
        .border(3.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
        Text(avatarEstudiante(codigo ?: "BUHO"), fontSize = (tamano.value * .5f).sp)
    }
}

/** Saludo del inicio con avatar, nombre en dorado e ilustración de lectura. */
@Composable
internal fun CabeceraSaludo(nombre: String, avatarCodigo: String?, onPerfil: () -> Unit, onReto: () -> Unit) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)).background(FondoMorado)) {
        FondoDecorado(Modifier.matchParentSize())
        Column(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 18.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AvatarCirculo(avatarCodigo, 76.dp, Modifier.clickable(role = Role.Button, onClick = onPerfil).semantics { contentDescription = "Abrir mi perfil" })
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Hola,", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, lineHeight = 26.sp)
                    Text(nombre, color = Oro, fontSize = 30.sp, fontWeight = FontWeight.Black, lineHeight = 32.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("✦  ¡Vamos a explorar!", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.border(1.5.dp, Color(0xFFB79BFF), CircleShape).background(Color.White.copy(alpha = .12f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp))
                }
                Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = .16f))
                    .clickable(role = Role.Button, onClick = onReto).semantics { contentDescription = "Ver mi reto del día" }, contentAlignment = Alignment.Center) {
                    Text("🔔", fontSize = 22.sp)
                }
            }
            Image(painterResource(R.drawable.ilu_hero_buho), contentDescription = "El búho lector lee un libro mágico",
                contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().heightIn(max = 250.dp).padding(top = 6.dp).flotando())
        }
    }
}

/** Tarjeta blanca de menú con ilustración, título, detalle y flecha. */
@Composable
internal fun TarjetaMenu(titulo: String, detalle: String, onClick: () -> Unit, arte: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color.White)
        .border(2.dp, Color(0xFFEDE6FF), RoundedCornerShape(26.dp)).clickable(role = Role.Button, onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(70.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFFF3EEFF)), contentAlignment = Alignment.Center) { arte() }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(titulo, color = Tinta, fontSize = 20.sp, fontWeight = FontWeight.Black, lineHeight = 23.sp)
            Text(detalle, color = Tinta.copy(alpha = .75f), fontSize = 14.sp, lineHeight = 18.sp)
        }
        Text("›", color = Morado, fontSize = 32.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
internal fun ArteImagen(@DrawableRes arte: Int, modifier: Modifier = Modifier.fillMaxSize()) {
    Image(painterResource(arte), contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
}

/** Reto del día en el inicio: imagen, título y botón amarillo para jugarlo. */
@Composable
internal fun TarjetaRetoInicio(titulo: String?, completado: Boolean, onAbrir: () -> Unit) {
    // Misión del día, al estilo de las apps de idiomas: color cálido, recompensa y barra de avance.
    Row(Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
        .background(Brush.horizontalGradient(if (completado) listOf(Color(0xFF2BC27A), Color(0xFF12A36B)) else listOf(Color(0xFFFFA63D), Color(0xFFFF7A45))))
        .clickable(role = Role.Button, onClick = onAbrir).semantics { contentDescription = "Reto del día" + if (completado) ", completado" else "" }
        .padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(58.dp).clip(CircleShape).background(Color.White.copy(alpha = .25f)), contentAlignment = Alignment.Center) {
            Text(if (completado) "🏆" else "🎯", fontSize = 30.sp)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Reto del día", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black)
            Text(titulo ?: "Una pregunta corta para practicar", color = Color.White.copy(alpha = .92f), fontSize = 13.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = .3f))) {
                Box(Modifier.fillMaxWidth(if (completado) 1f else 0.08f).fillMaxHeight().clip(CircleShape).background(Color.White))
            }
        }
        Text(if (completado) "✅" else "+15⭐", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
    }
}

/** Valores que se van turnando cada día en el Inicio, con una frase sencilla para los niños. */
private val VALORES_DEL_DIA = listOf(
    Triple("🤝", "Amistad", "Un buen amigo escucha, comparte y ayuda."),
    Triple("🌱", "Responsabilidad", "Cumplo lo que me toca, aunque nadie me vea."),
    Triple("💡", "Solidaridad", "Ayudo con lo que tengo a quien lo necesita."),
    Triple("🔍", "Honestidad", "Digo la verdad, aunque a veces cueste."),
    Triple("🗣️", "Respeto", "Escucho a los demás, aunque piensen distinto."),
    Triple("💪", "Perseverancia", "Si algo no me sale, lo vuelvo a intentar."),
    Triple("🌎", "Cuidar la naturaleza", "Cuido el agua, las plantas y los animales."),
    Triple("🌿", "Paciencia", "Sé esperar mi turno con calma."),
    Triple("🙏", "Gratitud", "Doy las gracias por lo que recibo."),
    Triple("✨", "Curiosidad", "Pregunto, exploro y aprendo cada día."),
)

/** «Valor del día»: un valor distinto cada día para conversar en casa y en el aula. */
@Composable
internal fun TarjetaValorDelDia() {
    val (emoji, nombre, frase) = valorDelDia()
    Row(Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
        .background(Brush.horizontalGradient(listOf(Color(0xFFFFF0F4), Color(0xFFFFF8E8))))
        .border(2.dp, Color(0xFFFFC2D1), RoundedCornerShape(26.dp)).padding(14.dp)
        .semantics { contentDescription = "Valor del día: $nombre. $frase" },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(58.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = 30.sp, modifier = Modifier.flotando(altura = 4f))
        }
        Column(Modifier.weight(1f)) {
            Text("💛 Valor del día", color = Color(0xFFB8304F), fontSize = 12.sp, fontWeight = FontWeight.Black)
            Text(nombre, color = Tinta, fontSize = 19.sp, fontWeight = FontWeight.Black)
            Text(frase, color = Tinta.copy(alpha = .8f), fontSize = 14.sp, lineHeight = 19.sp)
        }
    }
}

/** Etiqueta de estado tipo píldora: completado, disponible o bloqueado. */
@Composable
internal fun PildoraEstado(estado: String?) {
    val (texto, fondo, color) = when (estado) {
        "COMPLETADO" -> Triple("✓ Completado", Color(0xFFDDF7E6), Verde)
        "DISPONIBLE" -> Triple("✓ Disponible", Color(0xFFDDEBFF), Color(0xFF1D5FD1))
        else -> Triple("🔒 Bloqueado", Color(0xFFEDEAF3), Suave)
    }
    Text(texto, color = color, fontWeight = FontWeight.Black, fontSize = 14.sp,
        modifier = Modifier.shadow(2.dp, CircleShape).clip(CircleShape).background(fondo).padding(horizontal = 14.dp, vertical = 6.dp))
}

@Composable
internal fun BarraAvance(valor: Float, modifier: Modifier = Modifier, alto: Dp = 10.dp, color: Color = Verde) {
    Box(modifier.fillMaxWidth().height(alto).clip(CircleShape).background(Color(0xFFE7E1F5))) {
        Box(Modifier.fillMaxWidth(valor.coerceIn(0f, 1f)).fillMaxHeight().clip(CircleShape)
            .background(Brush.horizontalGradient(listOf(color.copy(alpha = .75f), color))))
    }
}

/** Ilustración de cada mundo, tomada de la referencia de diseño o del arte ya incluido. */
@Composable
internal fun ArteMundo(orden: Int, modifier: Modifier = Modifier.fillMaxSize()) {
    when (orden) {
        1 -> ArteImagen(R.drawable.ilu_mundo_1, modifier)
        2 -> ArteImagen(R.drawable.ilu_mundo_2, modifier)
        3 -> ArteImagen(R.drawable.ilu_mundo_3, modifier)
        4 -> ArteImagen(R.drawable.ilu_mundo_4, modifier)
        else -> ArteImagen(R.drawable.ilu_mundo_5, modifier)
    }
}

/** Tarjeta de un mundo en la lista: ilustración, nombre, estado y avance. */
@Composable
internal fun TarjetaMundo(orden: Int, nombre: String, estado: String?, total: Int, leidos: Int, onClick: () -> Unit) {
    val abierto = estado == "DISPONIBLE" || estado == "COMPLETADO"
    Row(Modifier.fillMaxWidth().shadow(5.dp, RoundedCornerShape(28.dp)).clip(RoundedCornerShape(28.dp))
        .background(Brush.horizontalGradient(if (abierto) listOf(Color(0xFFE3F4FF), Color(0xFFF7FBFF)) else listOf(Color(0xFFF1EEF7), Color(0xFFF9F8FC))))
        .border(2.dp, Color.White, RoundedCornerShape(28.dp)).clickable(role = Role.Button, onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(98.dp).clip(RoundedCornerShape(22.dp)).background(Color.White)) {
            ArteMundo(orden)
            if (!abierto) Box(Modifier.matchParentSize().background(Color.White.copy(alpha = .35f)))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Mundo $orden", color = Tinta, fontSize = 19.sp, fontWeight = FontWeight.Black, lineHeight = 21.sp)
            Text(nombre, color = Tinta, fontSize = 21.sp, fontWeight = FontWeight.Black, lineHeight = 23.sp)
            PildoraEstado(estado)
            BarraAvance(if (total == 0) 0f else leidos.toFloat() / total, alto = 8.dp)
            Text("📖 $leidos de $total cuentos leídos", color = Suave, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.size(38.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
            Text("›", color = Morado, fontSize = 28.sp, fontWeight = FontWeight.Black, modifier = Modifier.offset(y = (-2).dp))
        }
    }
}

/** Cabecera del mundo abierto: paisaje, ilustración del mundo y cartel con su nombre. */
@Composable
internal fun CabeceraMundo(orden: Int, nombre: String, onVolver: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))) {
        ArteImagen(R.drawable.ilu_paisaje)
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x33000000)))))
        BotonCirculoVolver(onVolver, Modifier.align(Alignment.TopStart).padding(12.dp))
        Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.flotando(6f, 1500).size(86.dp).shadow(8.dp, CircleShape).clip(CircleShape).background(Color.White).border(4.dp, Oro, CircleShape)) {
                ArteMundo(orden, Modifier.fillMaxSize().clip(CircleShape))
            }
            Text("Mundo $orden · $nombre", color = Color(0xFF4A2A0A), fontSize = 22.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center,
                modifier = Modifier.offset(y = (-8).dp).shadow(6.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFE7B8), Color(0xFFF2C178))))
                    .border(2.dp, Color(0xFFC98A3C), RoundedCornerShape(16.dp)).padding(horizontal = 18.dp, vertical = 8.dp))
        }
    }
}

/** Fila de un cuento dentro del mundo: imagen, título, marca de leído y flecha. */
@Composable
internal fun FilaCuento(titulo: String, abierta: Boolean, leido: Boolean, indice: Int, portada: String?, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().shadow(3.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(if (abierta) Color.White else Color(0xFFF4F2F9))
        .border(2.dp, Color(0xFFEDE6FF), RoundedCornerShape(22.dp)).clickable(enabled = abierta, role = Role.Button, onClick = onClick).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        val miniatura = Modifier.size(width = 86.dp, height = 66.dp).clip(RoundedCornerShape(14.dp))
        if (portada != null) RemoteLibraryImage(portada, "Portada: $titulo", miniatura)
        else ArteImagen(listOf(R.drawable.ilu_mini_arbol, R.drawable.ilu_mini_faro, R.drawable.ilu_mini_rio)[indice % 3], miniatura)
        Text(titulo, color = if (abierta) Tinta else Suave, fontSize = 17.sp, fontWeight = FontWeight.Black, lineHeight = 21.sp, modifier = Modifier.weight(1f))
        when {
            leido -> Box(Modifier.size(30.dp).clip(CircleShape).background(Verde), contentAlignment = Alignment.Center) { Text("✓", color = Color.White, fontWeight = FontWeight.Black) }
            !abierta -> Text("🔒", fontSize = 20.sp)
        }
        if (abierta) Text("›", color = Morado, fontSize = 28.sp, fontWeight = FontWeight.Black)
    }
}

/** Nivel lector con escudo, puntos y barra hacia el siguiente nivel. */
@Composable
internal fun TarjetaNivel(p: PasaporteLector) {
    val escudo = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 34.dp, bottomEnd = 34.dp)
    val faltan = (p.puntosSiguienteNivel - p.puntos).coerceAtLeast(0)
    Column(Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(28.dp)).clip(RoundedCornerShape(28.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF8A5CFF), Color(0xFF5B2EEA), Color(0xFF3F1FC2)))).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(70.dp).shadow(6.dp, escudo).clip(escudo)
                .background(Brush.verticalGradient(listOf(Color(0xFFFFE57A), Color(0xFFFFB300)))).border(3.dp, Color.White, escudo),
                contentAlignment = Alignment.Center) {
                Text("${p.nivelLector}", color = Color(0xFF6B3A00), fontSize = 30.sp, fontWeight = FontWeight.Black)
            }
            Column(Modifier.weight(1f)) {
                Text("Nivel lector ${p.nivelLector}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Text("⭐ ${p.puntos} puntos de ${p.puntosSiguienteNivel}", color = Oro, fontSize = 16.sp, fontWeight = FontWeight.Black)
            }
        }
        BarraAvance(if (p.puntosSiguienteNivel == 0) 0f else p.puntos.toFloat() / p.puntosSiguienteNivel, alto = 14.dp, color = Oro)
        Text(if (faltan == 0) "¡Listo para subir de nivel!" else "Te faltan $faltan puntos para el nivel ${p.nivelLector + 1}",
            color = Color.White.copy(alpha = .9f), fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

/** Cuadros pequeños de racha, mundos e insignias. */
@Composable
internal fun CuadrosLogros(p: PasaporteLector) {
    val datos = listOf(
        Triple("🗺️", "Mundos completados", "${p.mundosCompletados.size} de 5") to listOf(Color(0xFF12A36B), Color(0xFF55D6A0)),
        Triple("🏅", "Insignias", "${p.insignias.size}") to listOf(Color(0xFFE5486B), Color(0xFFFF8FA8)),
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(datos).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                fila.forEach { (dato, colores) ->
                    val (emoji, titulo, valor) = dato
                    Row(Modifier.weight(1f).heightIn(min = 86.dp).shadow(5.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(colores)).padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = .3f)), contentAlignment = Alignment.Center) {
                            Text(emoji, fontSize = 24.sp)
                        }
                        Column {
                            Text(titulo, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, lineHeight = 15.sp)
                            Text(valor, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

/** Botón principal morado en forma de píldora. */
@Composable
internal fun BotonPildora(texto: String, enabled: Boolean = true, onClick: () -> Unit) {
    com.lectoaventura.presentation.components.BotonJuego(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth(), tamanoTexto = 19) { Text(texto) }
}

/** Selector de avatar: el niño toca un personaje y queda guardado en su perfil. */
@Composable
internal fun SelectorAvatar(actual: String?, guardando: String?, error: String?, onElegir: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color.White)
        .border(2.dp, Color(0xFFEDE6FF), RoundedCornerShape(26.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("🎨 Elige tu avatar", color = Tinta, fontSize = 21.sp, fontWeight = FontWeight.Black)
        Text("Toca el personaje que más te guste.", color = Suave, fontSize = 14.sp)
        AVATARES_ESTUDIANTE.chunked(4).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                fila.forEach { codigo ->
                    val elegido = actual == codigo
                    Box(Modifier.weight(1f).aspectRatio(1f).clip(CircleShape)
                        .background(if (elegido) Brush.radialGradient(listOf(Color(0xFFFFF6C8), Oro)) else Brush.radialGradient(listOf(Color(0xFFF6F2FF), Color(0xFFE8DEFF))))
                        .border(if (elegido) 4.dp else 0.dp, Morado, CircleShape)
                        .clickable(enabled = guardando == null, role = Role.RadioButton) { onElegir(codigo) }
                        .semantics { contentDescription = "Avatar ${codigo.lowercase()}" }, contentAlignment = Alignment.Center) {
                        if (guardando == codigo) CircularProgressIndicator(Modifier.size(28.dp), color = Morado, strokeWidth = 3.dp)
                        else Text(avatarEstudiante(codigo), fontSize = 34.sp)
                    }
                }
            }
        }
        error?.let { Text("⚠️ $it", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold) }
    }
}

/** Tarjeta blanca simple para avisos dentro de las pestañas del estudiante. */
@Composable
internal fun TarjetaAviso(titulo: String, texto: String, contenido: @Composable ColumnScope.() -> Unit = {}) {
    Surface(shape = RoundedCornerShape(24.dp), color = Color.White, border = BorderStroke(2.dp, Borde), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(titulo, color = Tinta, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text(texto, color = Suave, fontSize = 14.sp)
            contenido()
        }
    }
}

/**
 * Liga semanal del aula, como en las apps de idiomas: los compañeros en orden según los puntos de la semana,
 * con alias y avatar. El niño se ve resaltado. Sin aula, se explica cómo aparecer en la liga.
 */
@Composable
internal fun TablaLiga(liga: LigaAula) {
    Column(Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(28.dp)).clip(RoundedCornerShape(28.dp)).background(Color.White)) {
        // Cabecera de color con el trofeo: el título como una insignia.
        Row(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFFFFC93C), Color(0xFFFF8A3D))))
            .padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(56.dp).clip(CircleShape).background(Color.White.copy(alpha = .3f)), contentAlignment = Alignment.Center) {
                Text("🏆", fontSize = 32.sp, modifier = Modifier.flotando(altura = 5f))
            }
            Column(Modifier.weight(1f)) {
                Text("Liga de mi aula", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                Text(if (liga.enAula) "Esta semana · ${liga.aula ?: "mi aula"}" else "Únete a tu aula para competir",
                    color = Color.White.copy(alpha = .92f), fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (!liga.enAula) {
            Text("👋 Cuando estés en un aula, aquí competirás con tus compañeros.", color = Suave, fontSize = 14.sp,
                modifier = Modifier.padding(16.dp))
            return@Column
        }
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val lista = liga.participantes.sortedBy { it.posicion }
            val yo = lista.firstOrNull { it.soyYo }
            // Mensaje que anima: cuánto falta para pasar al de arriba.
            if (yo != null) {
                val arriba = lista.lastOrNull { it.posicion < yo.posicion }
                val (emoji, texto) = when {
                    yo.posicion == 1 -> "👑" to "¡Eres el campeón de la semana! Sigue leyendo para mantener tu corona."
                    arriba != null -> "🚀" to "¡Vas ${yo.posicion}.º! Te faltan ${(arriba.puntos - yo.puntos + 1).coerceAtLeast(1)} ⭐ para pasar a ${arriba.alias}."
                    else -> "🚀" to "¡Lee un cuento y sube en la liga!"
                }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFFF1EAFF))
                    .border(2.dp, Morado, RoundedCornerShape(20.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(emoji, fontSize = 30.sp, modifier = Modifier.flotando(altura = 4f))
                    Text(texto, color = Tinta, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                }
            }
            // Podio de los tres primeros: 2.º a la izquierda, 1.º al centro y más alto, 3.º a la derecha.
            val podio = lista.take(3)
            if (podio.isNotEmpty()) Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom) {
                listOf(1, 0, 2).forEach { k ->
                    val puesto = podio.getOrNull(k)
                    Box(Modifier.weight(1f)) { if (puesto != null) EscalonPodio(puesto, k) }
                }
            }
            // Del 4.º en adelante, filas cortas.
            lista.drop(3).forEach { puesto ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(if (puesto.soyYo) Color(0xFFF1EAFF) else Color(0xFFFAF8FF))
                    .border(if (puesto.soyYo) 2.dp else 0.dp, if (puesto.soyYo) Morado else Color.Transparent, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .semantics { contentDescription = "Puesto ${puesto.posicion}, ${if (puesto.soyYo) "tú" else puesto.alias}, ${puesto.puntos} puntos" },
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${puesto.posicion}", color = Suave, fontSize = 17.sp, fontWeight = FontWeight.Black, modifier = Modifier.width(24.dp))
                    Text(avatarEstudiante(puesto.avatarCodigo), fontSize = 22.sp)
                    Text(if (puesto.soyYo) "Tú" else puesto.alias, color = Tinta, fontSize = 15.sp, fontWeight = FontWeight.Black,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text("⭐ ${puesto.puntos}", color = Tinta, fontSize = 15.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

/** Un escalón del podio: medalla, avatar, nombre, puntos y el bloque de color con su altura. */
@Composable
private fun EscalonPodio(puesto: com.lectoaventura.domain.features.progreso.PuestoLiga, indice: Int) {
    val (medalla, color, alto) = when (indice) {
        0 -> Triple("🥇", Color(0xFFFFC93C), 86.dp)
        1 -> Triple("🥈", Color(0xFFC9D1E0), 64.dp)
        else -> Triple("🥉", Color(0xFFF2A46F), 48.dp)
    }
    Column(Modifier.fillMaxWidth().semantics { contentDescription = "Puesto ${puesto.posicion}, ${if (puesto.soyYo) "tú" else puesto.alias}, ${puesto.puntos} puntos" },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(if (indice == 0) 58.dp else 48.dp).clip(CircleShape).background(Color.White)
            .border(3.dp, if (puesto.soyYo) Morado else color, CircleShape), contentAlignment = Alignment.Center) {
            Text(avatarEstudiante(puesto.avatarCodigo), fontSize = if (indice == 0) 30.sp else 24.sp,
                modifier = if (indice == 0) Modifier.flotando(altura = 3f) else Modifier)
        }
        Text(if (puesto.soyYo) "Tú" else puesto.alias, color = Tinta, fontSize = 13.sp, fontWeight = FontWeight.Black, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
        Column(Modifier.fillMaxWidth().height(alto).clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
            .background(Brush.verticalGradient(listOf(color, color.copy(alpha = .75f)))),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(medalla, fontSize = 22.sp)
            Text("⭐ ${puesto.puntos}", color = Tinta, fontSize = 13.sp, fontWeight = FontWeight.Black)
        }
    }
}

/** «Misión de hoy»: una franja delgada con lo más importante del día. */
@Composable
internal fun MisionHoy(emoji: String, etiqueta: String, titulo: String, colores: List<Color>, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().shadow(5.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
        .background(Brush.horizontalGradient(colores)).clickable(role = Role.Button, onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 10.dp).semantics { contentDescription = "$etiqueta: $titulo" },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(42.dp).clip(CircleShape).background(Color.White.copy(alpha = .25f)), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = 22.sp)
        }
        Column(Modifier.weight(1f)) {
            Text(etiqueta, color = Color.White.copy(alpha = .95f), fontSize = 12.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(titulo, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text("›", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
    }
}

/**
 * «Mi aula» en el perfil del niño: muestra su aula, o le deja escribir el código que le dio su docente
 * para pedir unirse con su misma cuenta (la docente acepta o rechaza).
 */
@Composable
internal fun TarjetaMiAula(miAula: MiAula?, enviando: Boolean, mensaje: String?, onUnirme: (String) -> Unit) {
    var codigo by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf("") }
    Column(Modifier.fillMaxWidth().shadow(5.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
        .background(Color.White).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("🏫 Mi aula", color = Tinta, fontSize = 21.sp, fontWeight = FontWeight.Black)
        when (miAula?.estado) {
            "EN_AULA" -> Text("✅ Estás en el aula «${miAula.aula.orEmpty()}». Tu docente ve tu avance y puede asignarte cuentos.",
                color = Verde, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 20.sp)
            "PENDIENTE" -> Text("⏳ Pediste unirte a «${miAula.aula.orEmpty()}». Tu docente debe aceptarte.",
                color = Morado, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 20.sp)
            else -> {
                if (miAula?.estado == "RECHAZADA") Text("Tu docente no aceptó la solicitud a «${miAula.aula.orEmpty()}». Revisa el código con ella.",
                    color = Suave, fontSize = 14.sp)
                Text("Escribe el código que te dio tu docente para unirte a tu aula con esta misma cuenta.", color = Suave, fontSize = 14.sp, lineHeight = 19.sp)
                OutlinedTextField(value = codigo, onValueChange = { v -> codigo = v.uppercase().filter { it in "ABCDEFGHJKMNPQRSTUVWXYZ23456789" }.take(6) },
                    label = { Text("Código del aula (6 letras y números)") }, singleLine = true, enabled = !enviando,
                    shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth())
                BotonPildora(if (enviando) "Enviando…" else "🏫 Unirme a mi aula", enabled = !enviando && codigo.length == 6) { onUnirme(codigo) }
            }
        }
        mensaje?.let { Text(it, color = if (it.startsWith("¡Listo")) Verde else MaterialTheme.colorScheme.error, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
    }
}

/** «💌 Mensaje de tu profe»: el ánimo de la docente, con un botón para guardarlo en el corazón. */
@Composable
internal fun TarjetaMensajeProfe(texto: String, onLeido: () -> Unit) {
    Row(Modifier.fillMaxWidth().shadow(5.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
        .background(Brush.horizontalGradient(listOf(Color(0xFFFFE3F1), Color(0xFFFFF4E0))))
        .border(2.dp, Color(0xFFFFB3D4), RoundedCornerShape(26.dp)).padding(14.dp)
        .semantics { contentDescription = "Mensaje de tu profe: $texto" },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("💌", fontSize = 34.sp, modifier = Modifier.flotando(altura = 4f))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Mensaje de tu profe", color = Color(0xFFB8304F), fontSize = 13.sp, fontWeight = FontWeight.Black)
            Text(texto, color = Tinta, fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.clip(CircleShape).background(Color.White).clickable(role = Role.Button, onClick = onLeido)
            .padding(horizontal = 12.dp, vertical = 8.dp)) { Text("❤️ Gracias", color = Color(0xFFB8304F), fontSize = 14.sp, fontWeight = FontWeight.Black) }
    }
}

/** «📋 Tareas de mi profe»: lo que la docente asignó, con su fecha y un botón para empezar. */
@Composable
internal fun TarjetaTareasProfe(tareas: List<TareaAlumno>, onCuento: (String) -> Unit, onMision: () -> Unit) {
    val pendientes = tareas.count { !it.completada }
    Column(Modifier.fillMaxWidth().shadow(5.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color.White)
        .border(2.dp, Color(0xFFCFE0FF), RoundedCornerShape(26.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("📋 Tareas de mi profe", color = Tinta, fontSize = 19.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            Text(if (pendientes == 0) "¡Todas listas! 🎉" else "$pendientes por hacer", color = if (pendientes == 0) Color(0xFF07844B) else Color(0xFF1C64D8),
                fontSize = 13.sp, fontWeight = FontWeight.Black)
        }
        tareas.take(3).forEach { t ->
            val vence = runCatching {
                java.time.Instant.parse(t.fechaLimite).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                    .format(java.time.format.DateTimeFormatter.ofPattern("EEEE d", java.util.Locale("es", "PE")))
            }.getOrDefault("")
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(if (t.completada) Color(0xFFE9FAF0) else Color(0xFFEFF5FF))
                .padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (t.completada) "✅" else if (t.misionId != null) "🗺️" else "📖", fontSize = 26.sp)
                Column(Modifier.weight(1f)) {
                    Text(tituloVisible(t.titulo.removePrefix("Misión · ")), color = Tinta, fontSize = 15.sp, fontWeight = FontWeight.Black,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(if (t.completada) "¡Hecha!" else "Hasta el $vence", color = Tinta.copy(alpha = .7f), fontSize = 13.sp)
                }
                if (!t.completada) Box(Modifier.shadow(3.dp, CircleShape).clip(CircleShape).background(Oro)
                    .clickable(role = Role.Button) { t.versionId?.let(onCuento) ?: onMision() }
                    .padding(horizontal = 14.dp, vertical = 8.dp)) { Text("¡Leer! ›", color = Tinta, fontSize = 15.sp, fontWeight = FontWeight.Black) }
            }
        }
    }
}

/** «✨ Elegido para tu nivel»: el cuento que la app eligió con la prueba inicial y el avance del niño. */
@Composable
internal fun TarjetaParaTuNivel(titulo: String, motivo: String, onLeer: () -> Unit) {
    Row(Modifier.fillMaxWidth().shadow(5.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
        .background(Brush.horizontalGradient(listOf(Color(0xFF7B4DFF), Color(0xFF5B2EEA))))
        .clickable(role = Role.Button, onClick = onLeer).padding(14.dp)
        .semantics { contentDescription = "Elegido para tu nivel: $titulo. $motivo" },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(58.dp).clip(CircleShape).background(Color.White.copy(alpha = .2f)), contentAlignment = Alignment.Center) {
            Text("✨", fontSize = 30.sp, modifier = Modifier.flotando(altura = 4f))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Elegido para tu nivel", color = Color(0xFFFFD447), fontSize = 13.sp, fontWeight = FontWeight.Black)
            Text(titulo, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("🎯 $motivo", color = Color.White.copy(alpha = .9f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Box(Modifier.shadow(3.dp, CircleShape).clip(CircleShape).background(Oro).padding(horizontal = 14.dp, vertical = 8.dp)) {
            Text("¡Leer! ›", color = Tinta, fontSize = 15.sp, fontWeight = FontWeight.Black)
        }
    }
}

/** Una idea sencilla para practicar cada valor hoy (mismo orden que VALORES_DEL_DIA). */
private val PRACTICA_DEL_DIA = listOf(
    "Juega o conversa con alguien que esté solo en el recreo.",
    "Ordena tus útiles sin que nadie te lo pida.",
    "Ayuda a un compañero que tenga una dificultad.",
    "Si te equivocas, dilo con calma y busca arreglarlo.",
    "Escucha a alguien hasta que termine de hablar.",
    "Vuelve a intentar algo que ayer te costó.",
    "Apaga la luz y cierra el caño cuando no los uses.",
    "Espera tu turno sin interrumpir.",
    "Di «gracias» a tres personas hoy.",
    "Pregunta algo nuevo que quieras saber.",
)

/** «💛 Valor del día»: franja delgada; al tocarla muestra la frase y una idea para practicarlo hoy. */
@Composable
internal fun TarjetaValorHoy() {
    val (emoji, nombre, frase) = valorDelDia()
    val dia = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
    val practica = PRACTICA_DEL_DIA[dia % PRACTICA_DEL_DIA.size]
    var abierta by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().shadow(5.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
        .background(Brush.horizontalGradient(listOf(Color(0xFFFF8FB8), Color(0xFFE5486B))))
        .clickable(role = Role.Button) { abierta = !abierta }.padding(horizontal = 12.dp, vertical = 10.dp)
        .semantics { contentDescription = "Valor del día: $nombre. $frase. Hoy intenta: $practica" },
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(Color.White.copy(alpha = .25f)), contentAlignment = Alignment.Center) {
                Text(emoji, fontSize = 22.sp, modifier = Modifier.flotando(altura = 3f))
            }
            Column(Modifier.weight(1f)) {
                Text("💛 Valor del día", color = Color.White.copy(alpha = .95f), fontSize = 12.sp, fontWeight = FontWeight.Black)
                Text(nombre, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(if (abierta) "▲" else "▼", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
        }
        if (abierta) Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("«$frase»", color = Tinta, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold)
            Text("💪 Hoy intenta: $practica", color = Color(0xFFB8304F), fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Black)
        }
    }
}

/** Valor que toca hoy: cambia cada día. */
internal fun valorDelDia(): Triple<String, String, String> {
    val dia = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
    return VALORES_DEL_DIA[dia % VALORES_DEL_DIA.size]
}

/** «lunes 20» a partir de la fecha límite; vacío si no se entiende. */
internal fun diaSemana(fechaIso: String): String = runCatching {
    java.time.Instant.parse(fechaIso).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        .format(java.time.format.DateTimeFormatter.ofPattern("EEEE d", java.util.Locale("es", "PE")))
}.getOrDefault("")
