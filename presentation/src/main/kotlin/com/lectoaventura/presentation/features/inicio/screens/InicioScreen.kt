package com.lectoaventura.presentation.features.inicio.screens

import com.lectoaventura.presentation.components.BotonEscuchar
import com.lectoaventura.presentation.components.rememberLectorVoz
import com.lectoaventura.presentation.components.OpcionRespuesta
import com.lectoaventura.presentation.components.esFixtureTecnico
import com.lectoaventura.presentation.components.BuhoAnimado
import com.lectoaventura.presentation.components.Confeti
import com.lectoaventura.presentation.components.SonidoAlMostrar
import com.lectoaventura.presentation.components.entradaConRebote
import com.lectoaventura.presentation.components.tituloVisible

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.domain.features.iam.PerfilEstudiante
import com.lectoaventura.domain.features.iam.AventuraEducativa
import com.lectoaventura.domain.features.iam.MapaAventura
import com.lectoaventura.domain.features.iam.LecturaEducativa
import com.lectoaventura.domain.features.iam.MundoEducativo
import com.lectoaventura.domain.features.iam.EstadoMundoAventura
import androidx.compose.ui.text.style.TextAlign
import com.lectoaventura.domain.features.biblioteca.CuentoBiblioteca
import com.lectoaventura.domain.features.biblioteca.EstadoBiblioteca
import com.lectoaventura.presentation.features.iam.screens.avatarEstudiante
import androidx.compose.ui.text.style.TextOverflow
import com.lectoaventura.domain.features.progreso.EstadoProgreso
import com.lectoaventura.domain.features.progreso.EstadoPasaporte
import com.lectoaventura.domain.features.progreso.EstadoReto
import com.lectoaventura.domain.features.progreso.LigaAula
import com.lectoaventura.domain.features.progreso.PasaporteLector
import com.lectoaventura.domain.features.progreso.RetoDelDia
import com.lectoaventura.presentation.features.progreso.PerfilLectorPanel
import com.lectoaventura.presentation.R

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
    onMensajeLeido: (String) -> Unit = {},
    onUnirmeAula: (String) -> Unit = {},
    reto: EstadoReto = EstadoReto(),
    onActualizarReto: () -> Unit = {},
    onResponderReto: (List<String>) -> Unit = {},
    diagnosticoPausado: Boolean = false,
    onReanudarDiagnostico: () -> Unit = {},
    avatarGuardando: String? = null,
    errorAvatar: String? = null,
    onElegirAvatar: (String) -> Unit = {},
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    // Al abrir Progreso se piden los datos al servidor: el niño siempre ve sus puntos al día.
    LaunchedEffect(tab, perfilEstudiante?.id) {
        if ((tab == 0 || tab == 2) && perfilEstudiante != null) { onActualizarPasaporte(); onActualizarProgreso() }
    }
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
    var mundoAbiertoId by rememberSaveable { mutableStateOf<String?>(null) }
    var verBiblioteca by rememberSaveable { mutableStateOf(false) }
    var verReto by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(verReto) { if (verReto && perfilEstudiante != null) onActualizarReto() }
    BackHandler(enabled = tab != 0) {
        when {
            mundoAbiertoId != null -> mundoAbiertoId = null
            verBiblioteca -> verBiblioteca = false
            else -> tab = 0
        }
    }
    val contenido = Modifier.fillMaxWidth().widthIn(max = 620.dp).padding(horizontal = 14.dp, vertical = 16.dp)
    Scaffold(modifier = modifier, containerColor = Paper, contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = { MagicNavigation(tab) { tab = it; mundoAbiertoId = null; verBiblioteca = false; verReto = false } }) { padding ->
        key(tab, mundoAbiertoId, verBiblioteca, verReto) {
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())) {
                when {
                    tab == 0 && verReto -> {
                        // El reto vive en Inicio: una pregunta corta; el texto del cuento se abre solo si el niño lo pide.
                        CabeceraMagica("Reto del día", "Una pregunta rápida para ganar +15 puntos.", R.drawable.ilu_medalla, onVolver = { verReto = false })
                        Column(contenido, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            if (perfilEstudiante == null) TarjetaAviso("Reto del día", "Inicia sesión para jugar el reto.")
                            else RetoPanel(reto, biblioteca.cuentos.firstOrNull { it.titulo == reto.reto?.titulo }?.portada, onActualizarReto, onResponderReto) { verReto = false }
                        }
                    }
                    tab == 0 -> {
                        // Inicio como un camino de aventura: encabezado con racha y datos, escena con nodos y el reto del día.
                        val datos = pasaporte.pasaporte
                        CabeceraInicio(perfilEstudiante?.alias ?: "lector", perfilEstudiante?.avatarCodigo,
                            diasRacha = datos?.diasRacha ?: 0,
                            cuentosLeidos = datos?.lecturasCompletadas ?: progreso.perfil?.lecturasCompletadas ?: 0,
                            puntos = datos?.puntos ?: 0, onPerfil = { tab = 3 }, onRacha = { tab = 2 })
                        // El reto del día va primero, justo debajo del encabezado.
                        // Mismo espacio entre todo: barra de racha, franjas del día y el camino de los mundos.
                        Column(Modifier.fillMaxWidth().widthIn(max = 620.dp).padding(horizontal = 14.dp).padding(top = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            if (diagnosticoPausado) TarjetaAviso("Tu reto quedó guardado", "Puedes continuar el diagnóstico cuando estés listo.") {
                                MagicButton("Continuar diagnóstico  ➜", onClick = onReanudarDiagnostico)
                            }
                            // El mensaje de la docente, si hay uno nuevo (se cierra con «Gracias»).
                            pasaporte.mensajeDocente?.let { TarjetaMensajeProfe(it.texto) { onMensajeLeido(it.id) } }
                            // Así el camino de los mundos queda como protagonista de la pantalla.
                            val pendiente = pasaporte.tareas.firstOrNull { !it.completada }
                            val retoHecho = reto.reto?.estado == "COMPLETADO"
                            // Franjas delgadas solo para lo pendiente: la tarea de la docente y el reto del día.
                            run {
                                if (pendiente != null) MisionHoy("📋", "Tarea de tu profe · hasta el ${diaSemana(pendiente.fechaLimite)}",
                                    tituloVisible(pendiente.titulo.removePrefix("Misión · ")), listOf(Color(0xFF4DABF7), Color(0xFF1C7ED6))) {
                                    pendiente.versionId?.let(onAbrirCuento) ?: run { tab = 1 }
                                }
                                if (!retoHecho) MisionHoy("🎯", "Reto del día · +15⭐", reto.reto?.titulo?.let(::tituloVisible) ?: "Una pregunta corta para practicar",
                                    listOf(Color(0xFFFFA63D), Color(0xFFFF7A45))) { verReto = true }
                                // El valor del día siempre está: delgado, se abre al tocarlo.
                                TarjetaValorHoy()
                            }
                        }
                        Box(Modifier.fillMaxWidth().padding(bottom = 8.dp), contentAlignment = Alignment.TopCenter) {
                            RecorridoMundos(unidadesRecorrido(aventura, mapaAventura), cargando = cargandoAventura,
                                onCuento = onAbrirCuento, onMundo = { tab = 1; mundoAbiertoId = it }, onPremios = { tab = 2 })
                        }
                    }
                    tab == 1 && verBiblioteca -> {
                        CabeceraMagica("Todos los cuentos", "Elige un cuento para leer y explorar.", R.drawable.ilu_libro, onVolver = { verBiblioteca = false })
                        Column(contenido, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            BibliotecaScreen(
                                cuentos = biblioteca.cuentos, cargando = biblioteca.cargando, error = biblioteca.error,
                                onReintentar = { onFiltroBiblioteca(null, null) },
                                onAbrir = { onAbrirCuento(it.versionId) },
                            )
                        }
                    }
                    tab == 1 && mundoAbiertoId != null -> {
                        val mundo = aventura.mundos.firstOrNull { it.id == mundoAbiertoId }
                        if (mundo == null) CabeceraMagica("Mis mundos", "Este mundo ya no está disponible.", R.drawable.ilu_libro, onVolver = { mundoAbiertoId = null })
                        else MundoDetalle(mundo, mapaAventura?.mundos?.firstOrNull { it.id == mundo.id }, biblioteca.cuentos, contenido,
                            onVolver = { mundoAbiertoId = null }) { onAbrirCuento(it.versionId) }
                    }
                    tab == 1 -> {
                        CabeceraMagica("Mis mundos", "Lee los cuentos de cada mundo para abrir el siguiente.", R.drawable.ilu_libro)
                        Column(contenido, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            // Al terminar los cinco mundos el niño no se queda sin nada que hacer.
                            val todosCompletados = mapaAventura?.mundos?.let { lista -> lista.isNotEmpty() && lista.all { it.estado == "COMPLETADO" } } == true
                            if (todosCompletados) Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFFFFF1C9), Color(0xFFFFFBF0))))
                                .border(2.dp, Color(0xFFFFD447), RoundedCornerShape(24.dp)).padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("🏆", fontSize = 52.sp)
                                Text("¡Completaste los 5 mundos!", color = Ink, fontWeight = FontWeight.Black, fontSize = 22.sp, textAlign = TextAlign.Center)
                                Text("Eres un gran lector. Puedes releer tus cuentos favoritos para ganar más estrellas, jugar el reto del día y esperar los cuentos nuevos que publique tu docente.",
                                    color = Ink, fontSize = 15.sp, textAlign = TextAlign.Center, lineHeight = 21.sp)
                                BotonPildora("📚 Releer mis cuentos") { verBiblioteca = true }
                                BotonPildora("🎯 Jugar el reto del día") { tab = 0; verReto = true }
                            }
                            MapaMundos(aventura, mapaAventura, cargandoAventura, errorAventura, onReintentarAventura) { mundoAbiertoId = it }
                            BotonPildora("📚 Ver todos los cuentos") { verBiblioteca = true }
                        }
                    }
                    tab == 2 -> {
                        CabeceraMagica("Mi progreso", "Tu nivel, tus rachas y tus habilidades lectoras.", R.drawable.ilu_medalla)
                        Column(contenido, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            if (perfilEstudiante == null) TarjetaAviso("Tu progreso", "Inicia sesión para guardar tu avance.")
                            else {
                                PasaportePanel(pasaporte, perfilEstudiante?.avatarCodigo, onActualizarPasaporte)
                                PerfilLectorPanel(progreso, onActualizarProgreso, onAbrirCuento)
                                ArteImagen(R.drawable.ilu_trofeo, Modifier.fillMaxWidth().aspectRatio(2f).clip(RoundedCornerShape(26.dp)))
                            }
                        }
                    }
                    else -> {
                        CabeceraMagica("Mi perfil", perfilEstudiante?.alias ?: "Todos tenemos un lugar en esta aventura.",
                            emoji = avatarEstudiante(perfilEstudiante?.avatarCodigo ?: "BUHO"))
                        Column(contenido, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            if (perfilEstudiante != null) {
                                SelectorAvatar(perfilEstudiante.avatarCodigo, avatarGuardando, errorAvatar, onElegirAvatar)
                                TarjetaMiAula(pasaporte.miAula, pasaporte.enviandoAula, pasaporte.mensajeAula, onUnirmeAula)
                                TarjetaMenu("Mi progreso", "Mira tu nivel, tus rachas y tus cinco habilidades.", { tab = 2 }) { Text("📊", fontSize = 40.sp) }
                            } else {
                                listOf(
                                    Triple("ESTUDIANTE", "Soy estudiante", "Descubre historias y reúne tus logros."),
                                    Triple("DOCENTE", "Soy docente", "Acompaña a tu aula en cada lectura."),
                                ).forEachIndexed { index, (tipo, title, description) ->
                                    TarjetaMenu(title, description, { onSeleccionar(tipo) }) {
                                        ArteImagen(listOf(R.drawable.ilu_nav_perfil, R.drawable.ilu_nav_libro, R.drawable.ilu_nav_casa)[index], Modifier.size(56.dp))
                                    }
                                }
                                mensajeAcceso?.let { Text(it) }
                                if (estadoServicio.isNotEmpty()) {
                                    Text(estadoServicio, fontSize = 12.sp, color = Muted)
                                    TextButton(onClick = onReintentar, enabled = estadoServicio != "Comprobando conexión…") { Text("Comprobar conexión") }
                                }
                            }
                            OutlinedButton(
                                onClick = onSalirEstudiante,
                                enabled = perfilEstudiante != null && !cerrandoSesion,
                                shape = RoundedCornerShape(18.dp), border = BorderStroke(2.dp, Violet),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            ) {
                                Text(if (cerrandoSesion) "Cerrando sesión…" else "🚪 Cerrar sesión", color = Violet, fontWeight = FontWeight.Black, fontSize = 16.sp)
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

private val META_MUNDO = listOf(
    "Encuentra lo que dice el texto.",
    "Descubre las pistas escondidas.",
    "Investiga palabras e ideas nuevas.",
    "Piensa y da tu opinión.",
    "Usa todo lo que aprendiste.",
)

/**
 * Todos los mundos como unidades del recorrido, con sus cuentos leídos, el actual (el primero sin leer
 * en el primer mundo abierto) y los pendientes; los mundos cerrados se muestran con candado.
 */
private fun unidadesRecorrido(aventura: AventuraEducativa, mapa: MapaAventura?): List<UnidadCamino> {
    var actualAsignado = false
    return aventura.mundos.sortedBy { it.orden }.map { mundo ->
        val estado = mapa?.mundos?.firstOrNull { it.id == mundo.id }
        val abierto = estado.abierto()
        val paradas = mundo.misionesVisibles().flatMap { mision ->
            val estadoMision = estado?.misiones?.firstOrNull { it.id == mision.id }
            mision.lecturas.mapIndexed { posicion, lectura ->
                val leido = estadoMision?.estado == "COMPLETADA" || posicion < (estadoMision?.lecturasCompletadas ?: 0)
                val actual = abierto && !leido && !actualAsignado
                if (actual) actualAsignado = true
                ParadaCuento(tituloVisible(lectura.titulo), lectura.versionId, leido, actual)
            }
        }
        UnidadCamino(mundo.id, mundo.orden, tituloVisible(mundo.nombre), abierto, paradas)
    }
}

private fun MundoEducativo.misionesVisibles() = misiones.filterNot { esFixtureTecnico(it.titulo) }.sortedBy { it.orden }

/** Cuentos del mundo y cuántos ya terminó el estudiante, según su mapa. */
private fun avanceMundo(mundo: MundoEducativo, estado: EstadoMundoAventura?): Pair<Int, Int> {
    val misiones = mundo.misionesVisibles()
    val total = misiones.sumOf { it.lecturas.size }
    val leidos = misiones.sumOf { mision ->
        estado?.misiones?.firstOrNull { it.id == mision.id }?.lecturasCompletadas?.coerceAtMost(mision.lecturas.size) ?: 0
    }
    return total to leidos
}

private fun EstadoMundoAventura?.abierto() = this?.estado == "DISPONIBLE" || this?.estado == "COMPLETADO"

/** La pestaña Mundos: los cinco mundos en orden, con sus cuentos y el avance del estudiante. */
@Composable
private fun MapaMundos(
    aventura: AventuraEducativa,
    mapa: MapaAventura?,
    cargando: Boolean,
    error: String?,
    reintentar: () -> Unit,
    onAbrir: (String) -> Unit,
) {
    when {
        cargando && aventura.mundos.isEmpty() -> CircularProgressIndicator()
        error != null && aventura.mundos.isEmpty() -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(error, color = Muted)
            TextButton(onClick = reintentar) { Text("Volver a intentar") }
        }
        aventura.mundos.isEmpty() -> Text("Aún no hay mundos ni lecturas disponibles.", color = Muted)
        else -> aventura.mundos.sortedBy { it.orden }.forEach { mundo ->
            val estado = mapa?.mundos?.firstOrNull { it.id == mundo.id }
            val (total, leidos) = avanceMundo(mundo, estado)
            TarjetaMundo(mundo.orden, mundo.nombre, estado?.estado?.etiquetaMundo(), total, leidos) { onAbrir(mundo.id) }
        }
    }
}

/** Un mundo abierto: paisaje con su cartel, meta, avance y sus cuentos. */
@Composable
private fun MundoDetalle(
    mundo: MundoEducativo,
    estadoMundo: EstadoMundoAventura?,
    cuentos: List<CuentoBiblioteca>,
    contenido: Modifier,
    onVolver: () -> Unit,
    onLectura: (LecturaEducativa) -> Unit,
) {
    val disponible = estadoMundo.abierto()
    val (total, leidos) = avanceMundo(mundo, estadoMundo)
    CabeceraMundo(mundo.orden, mundo.nombre, onVolver)
    Column(contenido, verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(META_MUNDO.getOrElse(mundo.orden - 1) { "Lee y descubre." }, color = Ink, fontSize = 17.sp, textAlign = TextAlign.Center)
        PildoraEstado(estadoMundo?.estado?.etiquetaMundo())
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Has leído $leidos de $total cuentos", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            if (total > 0 && leidos >= total) Text("⭐", fontSize = 26.sp)
        }
        BarraAvance(if (total == 0) 0f else leidos.toFloat() / total, alto = 14.dp)
        if (!disponible) TarjetaAviso("🔒 Este mundo aún está cerrado", "Lee los cuentos del mundo anterior para abrirlo. Los cuentos que te asigne tu docente sí puedes leerlos.")
        Text("📖  Cuentos de este mundo", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Black, modifier = Modifier.fillMaxWidth())
        var indice = 0
        mundo.misionesVisibles().forEach { mision ->
            val estadoMision = estadoMundo?.misiones?.firstOrNull { it.id == mision.id }
            if (estadoMision?.asignadaPorDocente == true)
                Text("🍎 Misión de tu docente", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Violet, modifier = Modifier.fillMaxWidth())
            mision.lecturas.forEachIndexed { posicion, lectura ->
                val abierta = disponible || estadoMision?.asignadaPorDocente == true
                // El mapa informa cuántas lecturas de la misión se terminaron, en su orden.
                val leido = estadoMision?.estado == "COMPLETADA" || posicion < (estadoMision?.lecturasCompletadas ?: 0)
                val portada = cuentos.firstOrNull { it.versionId == lectura.versionId || it.id == lectura.id }?.portada
                FilaCuento(tituloVisible(lectura.titulo), abierta, leido, indice++, portada) { onLectura(lectura) }
            }
        }
        if (mundo.misionesVisibles().isEmpty()) Text("Aún no hay lecturas publicadas en este mundo.", fontSize = 13.sp, color = Muted)
    }
}

@Composable
private fun PasaportePanel(estado: EstadoPasaporte, avatarCodigo: String?, actualizar: () -> Unit) {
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
        else -> PasaporteResumen(pasaporte, estado.liga, error, estado.cargando)
    }
}

@Composable
private fun PasaporteResumen(pasaporte: PasaporteLector, liga: LigaAula?, error: String?, cargando: Boolean) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        liga?.let { TablaLiga(it) }
        TarjetaNivel(pasaporte)
        CuadrosLogros(pasaporte)
        pasaporte.insignias.forEach { Text("🏅 ${it.nombre}: ${it.descripcion}", color = Ink, fontSize = 14.sp) }
        error?.let { Text(it, color = Muted, fontSize = 12.sp) }
        if (cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}

@Composable
private fun RetoPanel(estado: EstadoReto, portada: String?, actualizar: () -> Unit, responder: (List<String>) -> Unit, onTerminar: () -> Unit) {
    val reto = estado.reto
    val error = estado.error
    var seleccion by remember(reto?.id, reto?.itemId) { mutableStateOf(emptySet<String>()) }
    var leerTodo by remember(reto?.id) { mutableStateOf(false) }
    val voz = rememberLectorVoz()
    when {
        estado.cargando && reto == null -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Violet) }
        error != null && reto == null -> InfoCard("No pudimos abrir el reto", error) {
            TextButton(onClick = actualizar) { Text("Volver a intentar") }
        }
        reto == null -> InfoCard("Reto del día", "Abre una actividad breve para practicar tu habilidad más débil.") {
            TextButton(onClick = actualizar) { Text("Cargar reto") }
        }
        else -> Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            val completado = reto.estado == "COMPLETADO" || estado.resultado?.completado == true
            // 1. Qué se practica hoy y cuánto vale.
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF7A4DFF), Color(0xFF4B22D6)))).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("🎯", fontSize = 40.sp)
                Column(Modifier.weight(1f)) {
                    Text("Hoy practicas: ${nombreHabilidadReto(reto.habilidad)}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    Text(if (completado) "¡Ya ganaste tus puntos de hoy!" else "Responde bien y gana +15 puntos", color = Color(0xFFE4DCFF), fontSize = 14.sp)
                }
                Text(if (completado) "✅" else "+15⭐", color = Color(0xFFFFC93C), fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
            // 2. El cuento: portada, una parte para leer y la opción de escucharla o leer todo.
            Column(Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Color.White)) {
                if (!portada.isNullOrBlank()) RemoteLibraryImage(portada, "Portada: ${tituloVisible(reto.titulo)}",
                    Modifier.fillMaxWidth().height(170.dp))
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("📖 ${tituloVisible(reto.titulo)}", color = Ink, fontWeight = FontWeight.Black, fontSize = 19.sp)
                    val partes = if (leerTodo || reto.contexto.size <= 5) reto.contexto else reto.contexto.take(5)
                    partes.forEach { Text(it.texto, color = Ink, fontSize = 17.sp, lineHeight = 26.sp) }
                    if (reto.contexto.size > 5) TextButton(onClick = { leerTodo = !leerTodo }) {
                        Text(if (leerTodo) "▲ Leer menos" else "▼ Seguir leyendo (${reto.contexto.size - 5} oraciones más)", fontWeight = FontWeight.Bold, color = Violet)
                    }
                    BotonEscuchar(voz, reto.contexto.joinToString(" ") { it.texto }, "🔊 Escuchar esta parte")
                }
            }
            // 3. La pregunta con opciones grandes.
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFFFF1C9), Color(0xFFFFFBF0))))
                .border(2.dp, Color(0xFFFFD447), RoundedCornerShape(24.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("❓ ${reto.enunciado}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Ink, lineHeight = 25.sp)
                if (reto.instrucciones.isNotBlank() && !completado) Text(reto.instrucciones, color = Muted, fontSize = 14.sp)
                if (!completado) {
                    reto.opciones.forEach { opcion ->
                        OpcionRespuesta(
                            texto = opcion.texto,
                            seleccionada = opcion.id in seleccion,
                            multiple = reto.multiple,
                            enabled = !estado.enviando && !estado.cargando,
                            onSeleccionar = {
                                seleccion = if (reto.multiple) {
                                    if (opcion.id in seleccion) seleccion - opcion.id else seleccion + opcion.id
                                } else setOf(opcion.id)
                            },
                        )
                    }
                    error?.let { Text(it, color = Muted, fontSize = 13.sp) }
                    Button(
                        onClick = { responder(seleccion.toList()) },
                        enabled = seleccion.isNotEmpty() && !estado.enviando,
                        shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Violet),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                    ) { Text(if (estado.enviando) "Revisando…" else "Comprobar respuesta ✨", fontWeight = FontWeight.Black, fontSize = 17.sp) }
                }
            }
            // 4. Resultado: el búho celebra o anima a volver al texto.
            estado.resultado?.let { resultado ->
                val retroalimentacion = resultado.retroalimentacion?.takeIf { it.isNotBlank() }
                val mensaje = if (resultado.correcta) {
                    "¡Correcto! Ganaste ${resultado.puntosOtorgados} puntos." + (retroalimentacion?.let { " $it" } ?: "")
                } else {
                    "¡Casi! ${retroalimentacion ?: "Vuelve a leer la parte del cuento e inténtalo otra vez."}"
                }
                SonidoAlMostrar(if (resultado.correcta) R.raw.sonido_correcto else R.raw.sonido_intento, resultado)
                Box(Modifier.fillMaxWidth().entradaConRebote(resultado)) {
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(if (resultado.correcta) Color(0xFFDFF8E8) else Color(0xFFFFE1E8)).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BuhoAnimado(resultado.correcta, Modifier.size(58.dp))
                        Text(mensaje, modifier = Modifier.weight(1f),
                            color = if (resultado.correcta) Color(0xFF07844B) else Color(0xFFAA2942),
                            fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 23.sp)
                    }
                    if (resultado.correcta) Confeti(resultado, Modifier.matchParentSize())
                }
            }
            if (completado) {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color(0xFFDFF8E8)).padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🏆", fontSize = 48.sp)
                    Text("¡Reto del día completado!", color = Color(0xFF07844B), fontWeight = FontWeight.Black, fontSize = 20.sp)
                    Text("Tus puntos ya están guardados. Mañana te espera un reto nuevo.", color = Ink, fontSize = 15.sp, textAlign = TextAlign.Center)
                    BotonPildora("🏠 Volver al inicio", onClick = onTerminar)
                }
            }
        }
    }
}

private fun nombreHabilidadReto(codigo: String): String = when (codigo) {
    "LIT" -> "encontrar información"
    "INF" -> "deducir lo que no se dice"
    "VOC" -> "entender palabras"
    "CRI" -> "dar tu opinión"
    "ARG" -> "explicar por qué"
    else -> "comprensión lectora"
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
            Text(tituloVisible(lectura.titulo), fontSize = 27.sp, fontWeight = FontWeight.Black, color = Ink)
            Text("${lectura.tematica} · ${lectura.rangoEdad}", color = Muted)
            if (lectura.parrafos.isEmpty()) Text("Esta lectura todavía no tiene texto disponible.", color = Muted)
            lectura.parrafos.forEach { Text(it, fontSize = 19.sp, lineHeight = 29.sp, color = Ink) }
        }
    }
}

@Composable
private fun MagicButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    com.lectoaventura.presentation.components.BotonJuego(onClick = onClick, modifier = modifier.fillMaxWidth(), tamanoTexto = 21) { Text(text) }
}

@Composable
private fun MagicNavigation(selected: Int, onSelect: (Int) -> Unit) {
    val colors = listOf(Color(0xFFEBDFFF), Color(0xFFDEF9EF), Color(0xFFDFF3FF), Color(0xFFFFF3D9))
    val art = listOf(R.drawable.ilu_nav_casa, R.drawable.ilu_nav_libro, R.drawable.ilu_nav_trofeo, R.drawable.ilu_nav_perfil)
    Surface(color = Paper) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 7.dp).fillMaxWidth().shadow(6.dp, RoundedCornerShape(28.dp))
            .background(Color.White, RoundedCornerShape(28.dp)).padding(7.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("Inicio", "Mundos", "Progreso", "Mi perfil").forEachIndexed { index, label ->
                val activo = selected == index
                Column(Modifier.weight(1f).clip(RoundedCornerShape(21.dp))
                    .background(if (activo) Brush.verticalGradient(listOf(Color(0xFF9E60FF), Color(0xFF6324F5))) else Brush.verticalGradient(listOf(colors[index], colors[index])))
                    .selectable(selected = activo, role = Role.Tab, onClick = { onSelect(index) })
                    .padding(horizontal = 2.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    ArteImagen(art[index], Modifier.size(36.dp))
                    Text(label, fontSize = 12.sp, fontWeight = FontWeight.Black, color = if (activo) Color.White else Muted)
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
    Surface(shape = RoundedCornerShape(25.dp), color = Color.White, border = BorderStroke(2.dp, Color(0xFFE2D6FF)), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(title, fontSize = 21.sp, fontWeight = FontWeight.Black)
            Text(description, color = Muted, fontSize = 14.sp)
            action()
        }
    }
}
