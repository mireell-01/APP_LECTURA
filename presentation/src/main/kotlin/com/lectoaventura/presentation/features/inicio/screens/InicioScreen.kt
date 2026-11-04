package com.lectoaventura.presentation.features.inicio.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.presentation.R
import com.lectoaventura.domain.features.iam.PerfilEstudiante
import com.lectoaventura.domain.features.iam.AventuraEducativa
import com.lectoaventura.domain.features.iam.MapaAventura
import com.lectoaventura.domain.features.iam.LecturaEducativa
import com.lectoaventura.domain.features.biblioteca.CuentoBiblioteca
import com.lectoaventura.domain.features.biblioteca.EstadoBiblioteca
import com.lectoaventura.presentation.features.iam.screens.avatarEstudiante
import androidx.compose.ui.text.style.TextOverflow
import kotlin.math.cos
import kotlin.math.sin
import com.lectoaventura.domain.features.progreso.EstadoProgreso
import com.lectoaventura.domain.features.progreso.EstadoPasaporte
import com.lectoaventura.domain.features.progreso.EstadoReto
import com.lectoaventura.domain.features.progreso.PasaporteLector
import com.lectoaventura.domain.features.progreso.RetoDelDia
import com.lectoaventura.presentation.features.progreso.PerfilLectorPanel

private val Ink = Color(0xFF210951)
private val Violet = Color(0xFF6428F5)
private val Muted = Color(0xFF8065B0)
private val Gold = Color(0xFFFFD447)
private val Paper = Color(0xFFF0EEFF)

@Composable
fun InicioScreen(
    onSeleccionar: (String) -> Unit,
    modifier: Modifier = Modifier,
    estadoServicio: String = "",
    onReintentar: () -> Unit = {},
    mensajeAcceso: String? = null,
    perfilEstudiante: PerfilEstudiante? = null,
    cerrandoSesion: Boolean = false,
    onSalirEstudiante: () -> Unit = {},
    aventura: AventuraEducativa = AventuraEducativa(),
    mapaAventura: MapaAventura? = null,
    cargandoMapaAventura: Boolean = false,
    errorMapaAventura: String? = null,
    onReintentarMapaAventura: () -> Unit = {},
    cargandoAventura: Boolean = false,
    errorAventura: String? = null,
    onReintentarAventura: () -> Unit = {},
    biblioteca: EstadoBiblioteca = EstadoBiblioteca(),
    edadBiblioteca: Int? = null,
    dificultadBiblioteca: Int? = null,
    onFiltroBiblioteca: (Int?, Int?) -> Unit = { _, _ -> },
    cuentoAbierto: CuentoBiblioteca? = null,
    cargandoDetalleCuento: Boolean = false,
    errorDetalleCuento: String? = null,
    onAbrirCuento: (String) -> Unit = {},
    onCerrarCuento: () -> Unit = {},
    onReintentarDetalle: () -> Unit = {},
    progreso: EstadoProgreso = EstadoProgreso(),
    onActualizarProgreso: () -> Unit = {},
    pasaporte: EstadoPasaporte = EstadoPasaporte(),
    onActualizarPasaporte: () -> Unit = {},
    reto: EstadoReto = EstadoReto(),
    onActualizarReto: () -> Unit = {},
    onResponderReto: (List<String>) -> Unit = {},
    diagnosticoPausado: Boolean = false,
    onReanudarDiagnostico: () -> Unit = {},
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var aviso by rememberSaveable { mutableStateOf<String?>(null) }
    var historiaAbiertaId by remember { mutableStateOf<String?>(null) }
    var lecturaAbierta by remember { mutableStateOf<LecturaEducativa?>(null) }
    lecturaAbierta?.let { lectura ->
            LecturaPublicadaScreen(lectura) { lecturaAbierta = null }
            return
    }
    if (cuentoAbierto != null || cargandoDetalleCuento || errorDetalleCuento != null) {
        BackHandler(onBack = onCerrarCuento)
        LecturaBiblioteca(cuentoAbierto, cargandoDetalleCuento, errorDetalleCuento, onCerrarCuento, onReintentarDetalle)
        return
    }
    BackHandler(enabled = tab != 0) { tab = 0 }
    Scaffold(modifier = modifier, containerColor = Paper, contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = { MagicNavigation(tab) { tab = it } }) { padding ->
        key(tab) {
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())) {
                MagicHeader(nombre = perfilEstudiante?.alias ?: "lector", avatarCodigo = perfilEstudiante?.avatarCodigo, onProfile = { tab = 3 }, onStars = { tab = 2 })
                Column(Modifier.fillMaxWidth().widthIn(max = 620.dp).padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (tab == 2) {
                        PageTitle("Mis grandes logros", "Tus puntos y avances guardados.")
                        if (perfilEstudiante == null) InfoCard("Tu pasaporte", "Inicia sesión para guardar tus logros.") {}
                        else {
                            PasaportePanel(pasaporte, onActualizarPasaporte)
                            RetoPanel(reto, onActualizarReto, onResponderReto)
                        }
                    } else when (tab) {
                        0 -> {
                            PageTitle("Tu aventura de lectura", "Explora los mundos disponibles.")
                            if (diagnosticoPausado) InfoCard("Tu reto quedó guardado", "Puedes continuar el diagnóstico cuando estés listo.") {
                                MagicButton("Continuar diagnóstico  ➜", onClick = onReanudarDiagnostico)
                            }
                            if (perfilEstudiante != null) MapaAventuraPanel(mapaAventura, cargandoMapaAventura, errorMapaAventura, onReintentarMapaAventura)
                            ContenidoPublicado(aventura, mapaAventura, cargandoAventura, errorAventura, onReintentarAventura) { onAbrirCuento(it.versionId) }
                        }
                        1 -> {
                            PageTitle("Un mundo de historias", "Elige un cuento para leer y explorar.")
                            BibliotecaScreen(
                                cuentos = biblioteca.cuentos, cargando = biblioteca.cargando, error = biblioteca.error,
                                edad = edadBiblioteca, dificultad = dificultadBiblioteca,
                                onEdad = { onFiltroBiblioteca(it, dificultadBiblioteca) },
                                onDificultad = { onFiltroBiblioteca(edadBiblioteca, it) },
                                onReintentar = { onFiltroBiblioteca(edadBiblioteca, dificultadBiblioteca) },
                                onAbrir = { onAbrirCuento(it.versionId) },
                            )
                        }
                        2 -> {
                            PageTitle("Mis grandes logros", "Cada página es una nueva aventura.")
                            InfoCard("¡Aquí brillarán tus estrellas!", if (perfilEstudiante == null) "Vincula tu perfil para guardar tu camino y descubrir tus logros." else "Tus lecturas, rachas y logros aparecerán aquí cuando esté listo el módulo de progreso.") {
                                MagicButton("Volver al camino") { tab = 0 }
                            }
                        }
                        else -> {
                            PageTitle("Mi perfil", "Todos tenemos un lugar en esta aventura.")
                            if (perfilEstudiante == null) {
                                Text("No has iniciado sesión. Elige tu perfil para entrar.", fontSize = 13.sp, color = Muted)
                            }
                            if (perfilEstudiante != null) {
                                PerfilLectorPanel(progreso, onActualizarProgreso, onAbrirCuento)
                                InfoCard(perfilEstudiante.alias, "Tu sesión de estudiante está iniciada.") {
                                    Text("Puedes cerrar tu sesión con el botón de abajo.")
                                }
                            } else {
                            listOf(
                                Triple("ESTUDIANTE", "Soy estudiante", "Descubre historias y reúne tus logros."),
                                Triple("DOCENTE", "Soy docente", "Acompaña a tu aula en cada lectura."),
                                Triple("FAMILIA", "Soy familiar", "Comparte la magia de leer en casa."),
                            ).forEachIndexed { index, (tipo, title, description) ->
                                Card(onClick = { onSeleccionar(tipo) }, shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(2.dp, Color(0xFFE2D6FF)),
                                    modifier = Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                        ReferenceArt(listOf(MagicArt.Profile, MagicArt.Book, MagicArt.Home)[index], Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)))
                                        Column(Modifier.weight(1f)) {
                                            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Black)
                                            Text(description, fontSize = 13.sp, color = Muted)
                                        }
                                        Text("›", color = Violet, fontSize = 28.sp)
                                    }
                                }
                            }
                            Text("Los perfiles de niños se crean con un adulto responsable.", fontSize = 12.sp, color = Muted)
                            mensajeAcceso?.let { Text(it) }
                            if (estadoServicio.isNotEmpty()) {
                                Text(estadoServicio, fontSize = 12.sp, color = Muted)
                                TextButton(onClick = onReintentar, enabled = estadoServicio != "Comprobando conexión…") { Text("Comprobar conexión") }
                            }
                            }
                            Button(
                                onClick = onSalirEstudiante,
                                enabled = perfilEstudiante != null && !cerrandoSesion,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(if (cerrandoSesion) "Cerrando sesión…" else "Cerrar sesión")
                            }
                        }
                    }
                }
            }
        }
    }
    aviso?.let { message ->
        AlertDialog(onDismissRequest = { aviso = null }, title = { Text("Tu camino se prepara") }, text = { Text(message) },
            confirmButton = { TextButton(onClick = { aviso = null }) { Text("Entendido") } },
            dismissButton = { TextButton(onClick = { aviso = null }) { Text("Volver") } })
    }
}

@Composable
private fun ContenidoPublicado(
    aventura: AventuraEducativa,
    mapa: MapaAventura?,
    cargando: Boolean,
    error: String?,
    reintentar: () -> Unit,
    onLectura: (LecturaEducativa) -> Unit,
) {
    when {
        cargando && aventura.mundos.isEmpty() -> CircularProgressIndicator()
        error != null && aventura.mundos.isEmpty() -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(error, color = Muted)
            TextButton(onClick = reintentar) { Text("Volver a intentar") }
        }
        aventura.mundos.isEmpty() -> Text("Aún no hay mundos ni lecturas disponibles.", color = Muted)
        else -> aventura.mundos.sortedBy { it.orden }.forEach { mundo ->
            val estadoMundo = mapa?.mundos?.firstOrNull { it.id == mundo.id }
            val disponible = estadoMundo?.estado == "DISPONIBLE" || estadoMundo?.estado == "COMPLETADO"
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color.White)
                .border(2.dp, Color(0xFFE2D6FF), RoundedCornerShape(22.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🌎 ${mundo.nombre}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Ink)
                Text("Estado: ${estadoMundo?.estado?.etiquetaMundo() ?: "EN ESPERA"}", fontSize = 13.sp, color = Muted)
                mundo.misiones.sortedBy { it.orden }.forEach { mision ->
                    val estadoMision = estadoMundo?.misiones?.firstOrNull { it.id == mision.id }
                    Text("${mision.titulo} · ${estadoMision?.estado?.etiquetaMision() ?: "PENDIENTE"}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Muted)
                    mision.lecturas.forEach { lectura ->
                        TextButton(onClick = { onLectura(lectura) }, enabled = disponible, modifier = Modifier.fillMaxWidth()) {
                            Text("📖  ${lectura.titulo}  ›", modifier = Modifier.fillMaxWidth(), color = Violet)
                        }
                    }
                }
                if (mundo.misiones.isEmpty()) Text("Aún no hay lecturas publicadas en este mundo.", fontSize = 13.sp, color = Muted)
            }
        }
    }
}

@Composable
private fun MapaAventuraPanel(mapa: MapaAventura?, cargando: Boolean, error: String?, reintentar: () -> Unit) {
    when {
        cargando && mapa == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
        error != null && mapa == null -> InfoCard("No se pudo actualizar tu mapa", error) {
            TextButton(onClick = reintentar) { Text("Volver a intentar") }
        }
        mapa == null -> InfoCard("Preparando tu mapa", "Conectando tu avance guardado.") {}
        else -> InfoCard("Tu mapa está al día", "Tienes ${mapa.mundos.count { it.estado == "DISPONIBLE" }} mundos disponibles de ${mapa.mundos.size}.") {
            TextButton(onClick = reintentar) { Text("Actualizar mapa") }
        }
    }
}

@Composable
private fun PasaportePanel(estado: EstadoPasaporte, actualizar: () -> Unit) {
    val pasaporte = estado.pasaporte
    val error = estado.error
    when {
        estado.cargando && pasaporte == null -> CircularProgressIndicator()
        error != null && pasaporte == null -> InfoCard("No se pudo cargar tu pasaporte", error) {
            TextButton(onClick = actualizar) { Text("Volver a intentar") }
        }
        pasaporte == null -> InfoCard("Tu pasaporte te espera", "Completa una lectura para registrar tus primeros puntos.") {
            TextButton(onClick = actualizar) { Text("Actualizar") }
        }
        else -> PasaporteResumen(pasaporte, error, estado.cargando, actualizar)
    }
}

@Composable
private fun PasaporteResumen(pasaporte: PasaporteLector, error: String?, cargando: Boolean, actualizar: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White)
        .border(2.dp, Color(0xFFE2D6FF), RoundedCornerShape(24.dp)).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Nivel lector ${pasaporte.nivelLector}", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Ink)
        Text("${pasaporte.puntos} puntos  ·  ${pasaporte.lecturasCompletadas} lecturas", color = Violet, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(
            progress = { if (pasaporte.puntosSiguienteNivel == 0) 0f else (pasaporte.puntos.toFloat() / pasaporte.puntosSiguienteNivel).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
        )
        Text("Siguiente nivel: ${pasaporte.puntosSiguienteNivel} puntos", color = Muted, fontSize = 13.sp)
        Text("Racha actual: ${pasaporte.diasRacha} días  ·  Mejor: ${pasaporte.mejorRacha}", color = Ink)
        Text("Mundos completados: ${pasaporte.mundosCompletados.size}", color = Ink)
        Text("Insignias: ${pasaporte.insignias.size}", color = Ink)
        pasaporte.insignias.forEach { Text("🏅 ${it.nombre}: ${it.descripcion}", color = Muted, fontSize = 13.sp) }
        error?.let { Text(it, color = Muted, fontSize = 12.sp) }
        TextButton(onClick = actualizar, enabled = !cargando) { Text(if (cargando) "Actualizando…" else "Actualizar pasaporte") }
    }
}

@Composable
private fun RetoPanel(estado: EstadoReto, actualizar: () -> Unit, responder: (List<String>) -> Unit) {
    val reto = estado.reto
    val error = estado.error
    var seleccion by remember(reto?.id) { mutableStateOf(emptySet<String>()) }
    when {
        estado.cargando && reto == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
        error != null && reto == null -> InfoCard("No pudimos abrir el reto", error) {
            TextButton(onClick = actualizar) { Text("Volver a intentar") }
        }
        reto == null -> InfoCard("Reto del día", "Abre una actividad breve para practicar tu habilidad más débil.") {
            TextButton(onClick = actualizar) { Text("Cargar reto") }
        }
        else -> Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White)
            .border(2.dp, Color(0xFFE2D6FF), RoundedCornerShape(24.dp)).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Reto del día · ${reto.habilidad}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Ink)
            Text(reto.titulo, fontSize = 14.sp, color = Muted)
            reto.contexto.takeLast(10).forEach { Text(it.texto, color = Ink, fontSize = 14.sp, lineHeight = 20.sp) }
            Text(reto.enunciado, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
            if (reto.instrucciones.isNotBlank()) Text(reto.instrucciones, color = Muted, fontSize = 13.sp)
            if (reto.estado == "COMPLETADO") {
                Text("¡Reto completado! Tus puntos ya están guardados.", color = Color(0xFF07844B), fontWeight = FontWeight.Bold)
            } else {
                reto.opciones.forEach { opcion ->
                    FilterChip(
                        selected = opcion.id in seleccion,
                        onClick = {
                            seleccion = if (reto.multiple) {
                                if (opcion.id in seleccion) seleccion - opcion.id else seleccion + opcion.id
                            } else setOf(opcion.id)
                        },
                        label = { Text(opcion.texto) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                estado.resultado?.let { resultado ->
                    Text(
                        if (resultado.correcta) "¡Correcto! Ganaste ${resultado.puntosOtorgados} puntos."
                        else resultado.retroalimentacion ?: "Vuelve al texto e inténtalo otra vez.",
                        color = if (resultado.correcta) Color(0xFF07844B) else Muted,
                    )
                }
                error?.let { Text(it, color = Muted, fontSize = 12.sp) }
                Button(
                    onClick = { responder(seleccion.toList()) },
                    enabled = seleccion.isNotEmpty() && !estado.enviando,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(if (estado.enviando) "Revisando…" else "Enviar respuesta") }
            }
        }
    }
}

private fun String.etiquetaMundo(): String = when (this) {
    "DISPONIBLE" -> "DISPONIBLE"
    "COMPLETADO" -> "COMPLETADO"
    else -> "BLOQUEADO"
}

private fun String.etiquetaMision(): String = when (this) {
    "COMPLETADA" -> "COMPLETADA"
    "EN_CURSO" -> "EN CURSO"
    else -> "PENDIENTE"
}

@Composable
private fun LecturaPublicadaScreen(lectura: LecturaEducativa, onVolver: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = Paper) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            TextButton(onClick = onVolver) { Text("‹ Volver a mis mundos") }
            Text(lectura.titulo, fontSize = 27.sp, fontWeight = FontWeight.Black, color = Ink)
            Text("${lectura.tematica} · ${lectura.rangoEdad}", color = Muted)
            if (lectura.parrafos.isEmpty()) Text("Esta lectura todavía no tiene texto disponible.", color = Muted)
            lectura.parrafos.forEach { Text(it, fontSize = 19.sp, lineHeight = 29.sp, color = Ink) }
        }
    }
}

@Composable
private fun MagicHeader(nombre: String, avatarCodigo: String?, onProfile: () -> Unit, onStars: () -> Unit) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF7080FF), Color(0xFF4C22EF), Color(0xFF8353FF))))) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(Color.White.copy(alpha = .10f), size.width * .24f, Offset(size.width, size.height * .15f))
            drawCircle(Color(0xFFAAD9FF).copy(alpha = .18f), size.width * .18f, Offset(0f, size.height))
        }
        Text("✦", color = Gold, fontSize = 23.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 3.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 22.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            val avatarModifier = Modifier.size(77.dp).shadow(6.dp, CircleShape).clip(CircleShape)
                .clickable(role = Role.Button, onClick = onProfile).semantics { contentDescription = "Abrir mi perfil" }
            if (avatarCodigo == null) ReferenceArt(MagicArt.Avatar, avatarModifier)
            else Box(avatarModifier.background(Color(0xFFFFF0AC)).border(3.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                Text(avatarEstudiante(avatarCodigo), fontSize = 39.sp)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(buildAnnotatedString {
                    append("Hola, ")
                    withStyle(SpanStyle(color = Gold)) { append(nombre) }
                }, fontSize = 27.sp, lineHeight = 30.sp, color = Color.White, fontWeight = FontWeight.Black,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("✧  ¡Vamos a explorar!", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.border(1.5.dp, Color(0xFFA88BFF), CircleShape).background(Color.White.copy(alpha = .10f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 6.dp))
            }
            Surface(onClick = onStars, shape = CircleShape, color = Gold, shadowElevation = 3.dp,
                modifier = Modifier.semantics { contentDescription = "Tu racha de lectura" }) {
                Text("🔥", fontSize = 20.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
            }
        }
    }
}

@Composable
private fun ReadingStreak() {
    Surface(shape = RoundedCornerShape(27.dp), color = Color(0xFFFFF9E6), shadowElevation = 4.dp, border = BorderStroke(3.dp, Color.White)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ReferenceArt(MagicArt.HappyStar, Modifier.size(width = 74.dp, height = 68.dp).clip(RoundedCornerShape(18.dp)))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Tu racha de lectura", fontSize = 19.sp, lineHeight = 21.sp, fontWeight = FontWeight.Black)
                Text("🔥  Comienza con tu primera aventura", color = Color(0xFF8061DC), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun Star(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val star = Path().apply {
            repeat(10) { point ->
                val angle = -Math.PI / 2 + point * Math.PI / 5
                val radius = size.minDimension * if (point % 2 == 0) .46f else .24f
                val x = size.width / 2 + cos(angle).toFloat() * radius
                val y = size.height / 2 + sin(angle).toFloat() * radius
                if (point == 0) moveTo(x, y) else lineTo(x, y)
            }; close()
        }
        drawPath(star, Brush.verticalGradient(listOf(Color(0xFFF6F0FF), Color(0xFFD4C3FF))))
        drawPath(star, Color(0xFFAF91EE), style = Stroke(1.3.dp.toPx()))
    }
}

@Composable
private fun MissionCard(onStart: () -> Unit) {
    Box(Modifier.fillMaxWidth().shadow(7.dp, RoundedCornerShape(27.dp)).clip(RoundedCornerShape(27.dp))
        .background(Color(0xFFE8F8FF)).border(2.dp, Color.White, RoundedCornerShape(27.dp))) {
        Image(painterResource(R.drawable.magic_hummingbird), contentDescription = null, modifier = Modifier.matchParentSize(), contentScale = ContentScale.FillBounds)
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("✦  TU PRÓXIMO PASO", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White,
                modifier = Modifier.shadow(3.dp, CircleShape).background(Brush.horizontalGradient(listOf(Color(0xFFFF288A), Color(0xFFFF55AB))), CircleShape)
                    .padding(horizontal = 13.dp, vertical = 7.dp))
            Text("El misterio del\ncolibrí dorado", Modifier.fillMaxWidth(.69f), fontSize = 27.sp, lineHeight = 30.sp,
                fontWeight = FontWeight.Black, color = Ink)
            Text("Una aventura para descubrir palabras y pistas.", Modifier.fillMaxWidth(.67f),
                fontSize = 13.sp, color = Ink, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("📖  Lectura", fontSize = 12.sp, color = Violet, fontWeight = FontWeight.Black,
                    modifier = Modifier.background(Color(0xFFE8DDFF), CircleShape).padding(horizontal = 11.dp, vertical = 7.dp))
                Text("✨  Aventura", fontSize = 12.sp, color = Color(0xFF07844B), fontWeight = FontWeight.Black,
                    modifier = Modifier.background(Color(0xFFCAFAE4), CircleShape).padding(horizontal = 11.dp, vertical = 7.dp))
            }
            Spacer(Modifier.height(12.dp))
            MagicButton("Comenzar  ➜", modifier = Modifier.padding(horizontal = 22.dp), onClick = onStart)
        }
    }
}

@Composable
private fun LearningPath(onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Color.White)
        .border(2.dp, Color(0xFFE2D6FF), RoundedCornerShape(26.dp)).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("🌱  TU CAMINO DE LECTURA", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Ink)
        Text("Lee, responde y descubre qué comprendiste.", fontSize = 13.sp, color = Muted)
        Spacer(Modifier.height(8.dp))
        historiasDePrueba.forEachIndexed { index, historia ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable(role = Role.Button) { onSelect(historia.id) }, verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(52.dp).shadow(if (index == 0) 4.dp else 0.dp, CircleShape)
                    .clip(CircleShape).background(if (index == 0) Color(0xFF6BCB77) else Color(0xFFEAE5F5))
                    , contentAlignment = Alignment.Center) {
                    Text(if (index == 0) "▶" else "📖", color = if (index == 0) Color.White else Violet,
                        fontSize = if (index == 0) 19.sp else 16.sp, fontWeight = FontWeight.Black)
                }
                Column(Modifier.weight(1f)) {
                    Text(historia.titulo, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                    Text("${historia.mundo} · Aventura de lectura", fontSize = 12.sp, color = Color(0xFF138747))
                }
                Text("›", fontSize = 25.sp, color = Violet)
            }
            if (index < 2) Box(Modifier.padding(start = 24.dp).width(4.dp).height(14.dp)
                .background(Color(0xFFDAD1EB), CircleShape))
        }
    }
}

@Composable
private fun MagicButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.fillMaxWidth().shadow(4.dp, CircleShape).clip(CircleShape)
        .background(Brush.verticalGradient(listOf(Color(0xFF9E60FF), Color(0xFF6324F5), Color(0xFF4B13DE))))
        .border(2.dp, Color(0xFFBC96FF), CircleShape).clickable(role = Role.Button, onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
        Text(text, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun WorldCards(onWorld: (String) -> Unit, onStory: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        WorldCard("Bosque de las\nPalabras", "Primera parada", MagicArt.Forest, Color(0xFF43DC8C), false, Modifier.weight(1f)) {
            onStory("buho")
        }
        WorldCard("Valle de los\nDetectives", "Próximas lecturas", MagicArt.Castle, Color(0xFF9C74FF), true, Modifier.weight(1f)) {
            onWorld("El Valle de los Detectives guarda nuevos misterios. Se abrirá cuando avances en tu camino de lectura.")
        }
    }
}

@Composable
private fun WorldCard(title: String, subtitle: String, art: MagicArt, accent: Color, locked: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(25.dp), border = BorderStroke(3.dp, accent),
        colors = CardDefaults.cardColors(containerColor = if (locked) Color(0xFFE8DFFF) else Color.White)) {
        ReferenceArt(art, Modifier.fillMaxWidth().aspectRatio(1.7f))
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, fontSize = 17.sp, lineHeight = 19.sp, fontWeight = FontWeight.Black)
            if (!locked) Box(Modifier.fillMaxWidth().height(8.dp).background(Color(0xFFDEDAFF), CircleShape))
            else Spacer(Modifier.height(8.dp))
            Text(subtitle, color = if (locked) Violet else Color(0xFF138747), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun MagicNavigation(selected: Int, onSelect: (Int) -> Unit) {
    val colors = listOf(Color(0xFFEBDFFF), Color(0xFFDEF9EF), Color(0xFFDFF3FF), Color(0xFFFFF3D9))
    val art = listOf(MagicArt.Home, MagicArt.Book, MagicArt.Progress, MagicArt.Profile)
    Surface(color = Paper) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 7.dp).fillMaxWidth().shadow(6.dp, RoundedCornerShape(28.dp))
            .background(Color.White, RoundedCornerShape(28.dp)).padding(7.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("Inicio", "Mundos", "Progreso", "Mi perfil").forEachIndexed { index, label ->
                Column(Modifier.weight(1f).clip(RoundedCornerShape(21.dp)).background(colors[index])
                    .selectable(selected = selected == index, role = Role.Tab, onClick = { onSelect(index) })
                    .padding(horizontal = 2.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    ReferenceArt(art[index], Modifier.size(35.dp).clip(RoundedCornerShape(8.dp)))
                    Text(label, fontSize = 12.sp, fontWeight = FontWeight.Black, color = if (selected == index) Violet else Muted)
                }
            }
        }
    }
}

@Composable
private fun PageTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, fontSize = 27.sp, fontWeight = FontWeight.Black)
        Text(subtitle, color = Muted, fontSize = 14.sp)
    }
}

@Composable
private fun InfoCard(title: String, description: String, action: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(25.dp), color = Color.White, border = BorderStroke(2.dp, Color(0xFFE2D6FF))) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(title, fontSize = 21.sp, fontWeight = FontWeight.Black)
            Text(description, color = Muted, fontSize = 14.sp)
            action()
        }
    }
}
