package com.lectoaventura.presentation.features.escuela

import com.lectoaventura.presentation.features.iam.screens.avatarEstudiante
import com.lectoaventura.presentation.components.esFixtureTecnico
import com.lectoaventura.presentation.components.tituloVisible
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import com.lectoaventura.presentation.features.inicio.screens.FondoDecorado
import com.lectoaventura.presentation.features.inicio.screens.FondoMorado
import com.lectoaventura.domain.features.escuela.AulaDocente
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ExperimentalMaterial3Api
import com.lectoaventura.domain.features.escuela.EstadoEscuela
import com.lectoaventura.domain.features.escuela.InstitucionDocente
import com.lectoaventura.domain.features.escuela.ConsentimientoInstitucional
import com.lectoaventura.domain.features.escuela.TarjetaAccesoDocente
import com.lectoaventura.domain.features.biblioteca.EstadoBiblioteca
import androidx.compose.runtime.mutableStateListOf
import android.content.Context
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.pdf.PrintedPdfDocument
import java.io.FileOutputStream
import java.io.ByteArrayOutputStream

private val TintaD = Color(0xFF210951)
private val MoradoD = Color(0xFF6428F5)
private val SuaveD = Color(0xFF8065B0)
private val FondoD = Color(0xFFF4F1FF)
private val BordeD = Color(0xFFE2D6FF)

/** Pestañas del aula elegida: cada una es un botón grande y claro. */
private enum class PestanaAula { ESTUDIANTES, ASIGNAR, REVISAR, ASISTENTE }

/** Ventanitas que se abren desde los botones del panel. */
private enum class Ventana { NUEVA_AULA, MATRICULAR, CSV, HISTORIAL, AYUDA }

/** Colores de cada nivel CNEB para que la docente los lea de un vistazo. */
private fun coloresNivel(nivel: String?): Pair<Color, Color> = when (nivel) {
    "C" -> Color(0xFFFFE1E1) to Color(0xFFB42318)
    "B" -> Color(0xFFFFF1C9) to Color(0xFF9A6700)
    "A" -> Color(0xFFDFF8E8) to Color(0xFF07844B)
    "AD" -> Color(0xFFEDE4FF) to Color(0xFF5B2EEA)
    else -> Color(0xFFF1EFF6) to Color(0xFF8A84A3)
}

private val EMOJI_HABILIDAD = mapOf("LIT" to "🔎", "INF" to "🕵️", "VOC" to "📖", "CRI" to "💭", "ARG" to "🗣️")
private val NOMBRE_HABILIDAD = mapOf("LIT" to "Literal", "INF" to "Inferir", "VOC" to "Vocabulario", "CRI" to "Crítica", "ARG" to "Opinar")
private val DESCRIPCION_HABILIDAD = mapOf(
    "LIT" to "encuentra lo que dice el texto",
    "INF" to "descubre lo que no se dice directamente",
    "VOC" to "entiende palabras nuevas",
    "CRI" to "da su opinión sobre el texto",
    "ARG" to "explica sus razones",
)

/** Días desde la última lectura; null si nunca leyó o la fecha no se entiende. */
internal fun diasSinLeer(ultimaLectura: String?, hoy: java.time.LocalDate = java.time.LocalDate.now()): Long? = ultimaLectura?.let {
    runCatching { java.time.temporal.ChronoUnit.DAYS.between(java.time.Instant.parse(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate(), hoy) }.getOrNull()
}

/** «📅 Leyó hoy», «📅 Leyó hace 3 días» o «😴 Aún no lee». */
internal fun textoUltimaLectura(ultimaLectura: String?, hoy: java.time.LocalDate = java.time.LocalDate.now()): String =
    when (val d = diasSinLeer(ultimaLectura, hoy)) {
        null -> "😴 Aún no lee"
        0L -> "📅 Leyó hoy"
        1L -> "📅 Leyó ayer"
        else -> "📅 Leyó hace $d días"
    }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EscuelaScreen(estado: EstadoEscuela, onCargar: () -> Unit, onDetalle: (String) -> Unit,
                  onCrear: (InstitucionDocente?, ConsentimientoInstitucional?, String, Int, Int) -> Unit,
                  onMatricular: (String, String, Int, Int, String, String) -> Unit,
                  onImportarCsv: (String, String) -> Unit,
                  biblioteca: EstadoBiblioteca, onAsignar: (String, String, String, List<String>, Int) -> Unit,
                  onAsignarMision: (String, String, String, List<String>, Int) -> Unit,
                  onValorar: (String, Int, String, String) -> Unit,
                  onVerHistorial: (String, String) -> Unit, onLimpiarTarjetas: () -> Unit,
                  panelAsistente: @Composable (String) -> Unit = {},
                  onSugerirComentario: (String, (String) -> Unit) -> Unit = { _, _ -> },
                  onAutorizarInstitucion: (String) -> Unit = {},
                  mensajeAutorizacion: String? = null,
                  onArchivarAula: (String) -> Unit = {},
                  onDecidirSolicitud: (String, String, Boolean) -> Unit = { _, _, _ -> },
                  onTarjetas: (String, List<String>) -> Unit = { _, _ -> },
                  onEnviarMensaje: (String, String, String) -> Unit = { _, _, _ -> },
                  onSalir: () -> Unit) {
    val context = LocalContext.current
    var confirmarArchivo by remember { mutableStateOf<String?>(null) }
    var ventana by remember { mutableStateOf<Ventana?>(null) }
    var pestana by rememberSaveable { mutableStateOf(PestanaAula.ESTUDIANTES) }
    var autorizaInstitucion by remember { mutableStateOf(false) }
    var errorImpresion by remember { mutableStateOf<String?>(null) }
    var aulaId by remember { mutableStateOf("") }; var nombre by remember { mutableStateOf("") }
    var alias by remember { mutableStateOf("") }
    var grado by remember { mutableIntStateOf(1) }
    var nacimiento by remember { mutableIntStateOf(2018) }; var mes by remember { mutableIntStateOf(1) }
    var anioTexto by remember { mutableStateOf("2018") }; var mesTexto by remember { mutableStateOf("1") }
    var avatarNuevo by remember { mutableStateOf("BUHO") }
    var institucionIndex by remember { mutableIntStateOf(0) }
    var errorCsv by remember { mutableStateOf<String?>(null) }
    var csvTexto by rememberSaveable { mutableStateOf("") }
    var paraTodos by rememberSaveable { mutableStateOf(true) }
    var diasTarea by rememberSaveable { mutableIntStateOf(7) }
    // Niño al que la docente le escribe un mensaje de ánimo.
    var mensajePara by remember { mutableStateOf<String?>(null) }
    // Lo que había en la lista de tarjetas al abrir «Matricular»: así se muestra quiénes se matricularon en esta tanda.
    var tarjetasAlAbrir by remember { mutableIntStateOf(0) }
    var selectedStory by remember { mutableStateOf("") }
    var selectedMission by remember { mutableStateOf("") }
    var tipoAsignacion by remember { mutableStateOf("CUENTO") }
    val selectedStudents = remember { mutableStateListOf<String>() }
    // Un comentario por respuesta: antes se compartía uno solo entre todas.
    val comentarios = remember { mutableStateMapOf<String, String>() }
    var informePendiente by remember { mutableStateOf<String?>(null) }
    val csvPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val targetClassId = aulaId
            runCatching {
                val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                    val output = ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    var total = 0
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        total += read
                        require(total <= 100000) { "El archivo supera el máximo de 100 KB." }
                        output.write(buffer, 0, read)
                    }
                    output.toByteArray()
                } ?: error("No se pudo abrir el archivo seleccionado.")
                require(targetClassId.isNotBlank()) { "Selecciona primero un aula activa." }
                bytes.toString(Charsets.UTF_8)
            }.onSuccess { csv ->
                errorCsv = null
                csvTexto = csv.removePrefix("\uFEFF")
            }.onFailure { errorCsv = it.message ?: "No se pudo leer el archivo CSV." }
        }
    }
    LaunchedEffect(aulaId) { selectedStudents.clear(); selectedStory = ""; selectedMission = "" }
    LaunchedEffect(Unit) { onCargar() }
    // Al matricular con éxito se limpia el formulario para el siguiente niño.
    LaunchedEffect(estado.tarjetasAcceso.size) { if (estado.tarjetasAcceso.isNotEmpty()) alias = "" }
    LaunchedEffect(estado.informeImportacion) { if ((estado.informeImportacion?.creados ?: 0) > 0) csvTexto = "" }
    val imprimirTarjetas: () -> Unit = {
        errorImpresion = null
        runCatching {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as android.print.PrintManager
            printManager.print("Tarjetas de acceso LectoAventura",
                TarjetasAccesoPrintAdapter(context, estado.tarjetasAcceso, onLimpiarTarjetas), atributosA4())
        }.onFailure { errorImpresion = "No se pudo preparar el PDF. Vuelve a intentarlo o descarta estas tarjetas." }
    }
    val aulasActivas = estado.aulas.filter { it.estado == "ACTIVA" }
    // Con una sola aula se elige sola.
    LaunchedEffect(aulasActivas.map { it.id }) {
        if (aulaId.isNotBlank() && aulasActivas.none { it.id == aulaId }) aulaId = ""
        if (aulaId.isBlank() && aulasActivas.size == 1) { aulaId = aulasActivas.first().id; onDetalle(aulaId) }
    }
    val aulaSeleccionada = estado.aulas.firstOrNull { it.id == aulaId }
    // Informe para los papás: se pide el historial del niño y, cuando llega, se arma el PDF.
    LaunchedEffect(estado.detalleEstudiante?.id, informePendiente) {
        val detalle = estado.detalleEstudiante
        val id = informePendiente ?: return@LaunchedEffect
        if (detalle?.id != id) return@LaunchedEffect
        val alumno = estado.estudiantes.firstOrNull { it.id == id }
        informePendiente = null
        if (alumno != null) runCatching {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as android.print.PrintManager
            printManager.print("Informe de lectura de ${alumno.alias}",
                InformePapasPrintAdapter(context, alumno, detalle, aulaSeleccionada?.nombre.orEmpty()), atributosA4())
        }.onFailure { errorImpresion = "No se pudo preparar el informe. Vuelve a intentarlo." }
    }

    Scaffold(containerColor = FondoD) { inset ->
        Column(Modifier.padding(inset).fillMaxSize().verticalScroll(rememberScrollState())) {
            CabeceraDocente(onCargar, onSalir, estado.cargando)
            Column(Modifier.fillMaxWidth().widthIn(max = 720.dp).padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Un solo lugar para los avisos, siempre a la vista.
                estado.error?.let { Aviso("⚠️ $it", Color(0xFFFFE1E1), Color(0xFFB42318)) }
                estado.mensaje?.let { Aviso("✅ $it", Color(0xFFDFF8E8), Color(0xFF07844B)) }
                errorImpresion?.let { Aviso("⚠️ $it", Color(0xFFFFE1E1), Color(0xFFB42318)) }
                if (estado.tarjetasAcceso.isNotEmpty() && ventana != Ventana.MATRICULAR) TarjetaBlanca {
                    Text("🪪 PIN listos para exportar (${estado.tarjetasAcceso.size})", color = TintaD, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    ListaMatriculados(estado.tarjetasAcceso)
                    Text("Cada niño entra con el código del aula y el PIN de su tarjeta.", color = SuaveD, fontSize = 13.sp)
                    BotonGrande("📤 Exportar PIN en PDF", enabled = !estado.cargando, onClick = imprimirTarjetas)
                    TextButton(onClick = { onLimpiarTarjetas(); errorImpresion = null }) { Text("Descartar", color = MoradoD) }
                }
                when {
                    estado.instituciones.isEmpty() -> TarjetaBlanca {
                        // Paso 1: la docente se registra sola; el administrador confirma su colegio (protege a los niños).
                        Text("👋 ¡Tu cuenta docente ya está creada!", color = TintaD, fontSize = 19.sp, fontWeight = FontWeight.Black)
                        Text("Para cuidar los datos de los niños, el administrador de LectoAventura debe vincularte con tu colegio. Dale tu correo y, cuando te vincule, toca el botón.",
                            color = SuaveD, fontSize = 15.sp, lineHeight = 20.sp)
                        BotonGrande("🔄 Comprobar de nuevo", enabled = !estado.cargando, onClick = onCargar)
                    }
                    estado.consentimientos.isEmpty() -> TarjetaBlanca {
                        // Paso 2: con el colegio vinculado, la docente registra la autorización institucional.
                        val inst = estado.instituciones.getOrNull(institucionIndex.coerceAtMost(estado.instituciones.lastIndex))
                        Text("🏫 ${inst?.nombre ?: "Tu colegio"}", color = TintaD, fontSize = 19.sp, fontWeight = FontWeight.Black)
                        Text("Último paso: registra que tu institución autorizó el uso de LectoAventura con sus estudiantes.", color = SuaveD, fontSize = 15.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = autorizaInstitucion, onCheckedChange = { autorizaInstitucion = it })
                            Text("Confirmo que mi institución autorizó el tratamiento de los datos de sus estudiantes.", color = TintaD)
                        }
                        BotonGrande("✅ Registrar autorización", enabled = autorizaInstitucion && inst != null) { inst?.let { onAutorizarInstitucion(it.id) } }
                        mensajeAutorizacion?.let { Text(it, color = SuaveD) }
                    }
                    else -> {
                        // Mis aulas: fichas para elegir y un botón para crear otra.
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🏫 Mis aulas", color = TintaD, fontSize = 21.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                            val archivadas = estado.aulas.size - aulasActivas.size
                            if (archivadas > 0) Text("🗄️ $archivadas archivada${if (archivadas == 1) "" else "s"}", color = SuaveD, fontSize = 13.sp)
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            aulasActivas.forEach { aula ->
                                val elegida = aula.id == aulaId
                                Pildora("${aula.nombre} · ${aula.estudiantes} 👧", elegida) { aulaId = aula.id; pestana = PestanaAula.ESTUDIANTES; onDetalle(aula.id) }
                            }
                            Pildora("➕ Nueva aula", false, borde = true) { ventana = Ventana.NUEVA_AULA }
                        }
                        if (aulasActivas.isEmpty()) TarjetaBlanca {
                            Text("Crea tu primera aula para matricular a tus estudiantes.", color = TintaD, fontSize = 16.sp)
                            BotonGrande("➕ Crear mi primera aula") { ventana = Ventana.NUEVA_AULA }
                        } else if (aulaSeleccionada == null) Text("👆 Toca un aula para ver a tus estudiantes.", color = SuaveD, fontSize = 15.sp)
                        aulaSeleccionada?.let { aula ->
                            TarjetaAula(aula, onMatricular = { tarjetasAlAbrir = estado.tarjetasAcceso.size; ventana = Ventana.MATRICULAR },
                                onCsv = { errorCsv = null; ventana = Ventana.CSV }, onAyuda = { ventana = Ventana.AYUDA },
                                onArchivar = { confirmarArchivo = aula.id })
                            // Pestañas como mosaicos con ícono, número y globito de pendientes.
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Mosaico("👧", "${estado.estudiantes.size}", "Estudiantes", pestana == PestanaAula.ESTUDIANTES, estado.solicitudes.size,
                                    Modifier.weight(1f)) { pestana = PestanaAula.ESTUDIANTES }
                                Mosaico("📚", "${estado.asignaciones.size}", "Tareas", pestana == PestanaAula.ASIGNAR, 0, Modifier.weight(1f)) { pestana = PestanaAula.ASIGNAR }
                                Mosaico("✍️", "${estado.respuestas.size}", "Revisar", pestana == PestanaAula.REVISAR, estado.respuestas.size,
                                    Modifier.weight(1f)) { pestana = PestanaAula.REVISAR }
                                Mosaico("🦉", "IA", "Asistente", pestana == PestanaAula.ASISTENTE, 0, Modifier.weight(1f)) { pestana = PestanaAula.ASISTENTE }
                            }
                            when (pestana) {
                                PestanaAula.ESTUDIANTES -> SeccionEstudiantes(estado, onDecidir = { id, aceptar -> onDecidirSolicitud(aulaId, id, aceptar) }, onHistorial = { id -> onVerHistorial(aulaId, id); ventana = Ventana.HISTORIAL },
                                    onInforme = { id -> errorImpresion = null; informePendiente = id; onVerHistorial(aulaId, id) },
                                    onMatricular = { tarjetasAlAbrir = estado.tarjetasAcceso.size; ventana = Ventana.MATRICULAR },
                                    onTarjetas = { ids -> onTarjetas(aulaId, ids) },
                                    onMensaje = { id -> mensajePara = id },
                                    onApoyo = { ids -> paraTodos = false; selectedStudents.clear(); selectedStudents.addAll(ids); pestana = PestanaAula.ASIGNAR })
                                PestanaAula.ASIGNAR -> SeccionAsignar(estado, biblioteca, selectedStudents, paraTodos, { paraTodos = it }, tipoAsignacion, { tipoAsignacion = it },
                                    diasTarea, { diasTarea = it },
                                    selectedStory, { selectedStory = it; selectedMission = "" }, selectedMission, { selectedMission = it; selectedStory = "" }) {
                                    // «Toda el aula» envía a todos los activos; «Elegir» solo a los marcados.
                                    val destinatarios = if (paraTodos) estado.estudiantes.filter { it.estado == "ACTIVO" }.map { it.id } else selectedStudents.toList()
                                    if (selectedMission.isNotBlank()) {
                                        val mission = estado.misionesAsignables.firstOrNull { it.id == selectedMission }
                                        if (mission != null) onAsignarMision(aulaId, mission.id, "Misión · ${tituloVisible(mission.titulo)}", destinatarios, diasTarea)
                                    } else {
                                        val story = biblioteca.cuentos.firstOrNull { it.versionId == selectedStory }
                                        if (story != null) onAsignar(aulaId, story.versionId, tituloVisible(story.titulo), destinatarios, diasTarea)
                                    }
                                }
                                PestanaAula.REVISAR -> SeccionRevisar(estado, comentarios, onSugerir = { id -> onSugerirComentario(id) { comentarios[id] = it } },
                                    onValorar = { id, nivel -> onValorar(id, nivel, comentarios[id].orEmpty(), aulaId); comentarios.remove(id) })
                                PestanaAula.ASISTENTE -> TarjetaBlanca {
                                    Text("🦉 Asistente del aula", color = TintaD, fontSize = 18.sp, fontWeight = FontWeight.Black)
                                    panelAsistente(aulaId)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // Ventanitas de acción.
    confirmarArchivo?.let { id ->
        AlertDialog(onDismissRequest = { confirmarArchivo = null },
            title = { Text("¿Archivar esta aula?") },
            text = { Text("El aula dejará de aparecer en tu lista y quedará de solo lectura. Sus estudiantes ya no podrán entrar con este código.") },
            confirmButton = { TextButton(onClick = { confirmarArchivo = null; onArchivarAula(id) }) { Text("Archivar") } },
            dismissButton = { TextButton(onClick = { confirmarArchivo = null }) { Text("Cancelar") } })
    }
    mensajePara?.let { id ->
        val alumno = estado.estudiantes.firstOrNull { it.id == id }
        var texto by remember(id) { mutableStateOf("") }
        AlertDialog(onDismissRequest = { mensajePara = null },
            title = { Text("💌 Mensaje para ${alumno?.alias ?: "tu estudiante"}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Lo verá en su Inicio. Toca una idea o escribe la tuya.", color = SuaveD, fontSize = 14.sp)
                    val nombre = alumno?.alias.orEmpty()
                    listOf("¡Muy bien, $nombre! ⭐", "¡Sigue así, vas muy bien! 💪", "Te extraño leyendo, ¿lees un cuento hoy? 📚",
                        "¡Qué buena respuesta escribiste! ✨").forEach { idea ->
                        Text(idea, color = TintaD, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (texto == idea) Color(0xFFF1EAFF) else FondoD)
                                .clickable { texto = idea }.padding(horizontal = 12.dp, vertical = 8.dp))
                    }
                    OutlinedTextField(texto, { texto = it.take(140) }, label = { Text("Tu mensaje") }, modifier = Modifier.fillMaxWidth(),
                        supportingText = { Text("${texto.length}/140 · Sin datos personales") })
                }
            },
            confirmButton = { Button(enabled = texto.trim().length >= 2 && !estado.cargando,
                onClick = { onEnviarMensaje(aulaId, id, texto); mensajePara = null }) { Text("💌 Enviar") } },
            dismissButton = { TextButton(onClick = { mensajePara = null }) { Text("Cancelar") } })
    }
    when (ventana) {
        Ventana.NUEVA_AULA -> {
            val inst = estado.instituciones.getOrNull(institucionIndex.coerceAtMost(estado.instituciones.lastIndex))
            val consent = estado.consentimientos.firstOrNull { it.institucionId == inst?.id }
            AlertDialog(onDismissRequest = { ventana = null }, title = { Text("➕ Nueva aula") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("🏫 ${inst?.nombre ?: "—"}", color = SuaveD)
                        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre del aula") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Text("Grado", color = TintaD, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { (1..6).forEach { n -> FilterChip(selected = grado == n, onClick = { grado = n }, label = { Text("$n°") }) } }
                    }
                },
                confirmButton = { Button(enabled = !estado.cargando && nombre.isNotBlank(), onClick = { onCrear(inst, consent, nombre.trim(), grado, 2026); nombre = ""; ventana = null }) { Text("Crear aula") } },
                dismissButton = { TextButton(onClick = { ventana = null }) { Text("Cancelar") } })
        }
        Ventana.MATRICULAR -> AlertDialog(onDismissRequest = { ventana = null }, title = { Text("➕ Matricular uno por uno") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(alias, { alias = it.take(60) }, label = { Text("Alias (sin apellidos)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(anioTexto, { v -> anioTexto = v.filter(Char::isDigit).take(4); anioTexto.toIntOrNull()?.let { nacimiento = it } },
                            label = { Text("Año de nacimiento") }, modifier = Modifier.weight(1.4f), singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(mesTexto, { v -> mesTexto = v.filter(Char::isDigit).take(2); mesTexto.toIntOrNull()?.let { mes = it } },
                            label = { Text("Mes") }, modifier = Modifier.weight(1f), singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    }
                    Text("Su avatar", color = TintaD, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("BUHO", "ZORRO", "CONEJO", "OSO", "GATO", "COLIBRI").forEach { codigo ->
                            FilterChip(selected = avatarNuevo == codigo, onClick = { avatarNuevo = codigo },
                                label = { Text(avatarEstudiante(codigo) + " " + codigo.lowercase().replaceFirstChar { it.uppercase() }) })
                        }
                    }
                    Text("🔐 El PIN se crea solo, seguro y diferente para cada niño. Al terminar, expórtalos todos en un PDF.", color = SuaveD, fontSize = 13.sp)
                    estado.error?.let { Text("⚠️ $it", color = MaterialTheme.colorScheme.error) }
                    val tanda = estado.tarjetasAcceso.drop(tarjetasAlAbrir.coerceAtMost(estado.tarjetasAcceso.size))
                    if (tanda.isNotEmpty()) {
                        Text("✅ Matriculados ahora (${tanda.size})", color = Color(0xFF07844B), fontWeight = FontWeight.Black)
                        ListaMatriculados(tanda)
                    }
                    if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth(), color = MoradoD)
                }
            },
            confirmButton = { Button(enabled = aulaSeleccionada?.estado == "ACTIVA" && !estado.cargando && alias.trim().length >= 2,
                onClick = { onMatricular(aulaId, alias, nacimiento, mes, "", avatarNuevo) }) { Text("➕ Matricular") } },
            dismissButton = { TextButton(onClick = {
                ventana = null
                if (estado.tarjetasAcceso.isNotEmpty()) imprimirTarjetas()
            }) { Text(if (estado.tarjetasAcceso.isEmpty()) "Cerrar" else "📤 Terminar y exportar PIN (${estado.tarjetasAcceso.size})") } })
        Ventana.CSV -> AlertDialog(onDismissRequest = { ventana = null }, title = { Text("📄 Matricular varios (CSV)") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Escribe un niño por línea: alias, año, mes, avatar. El avatar es opcional (búho, zorro, conejo, oso, gato o colibrí). Hasta 60.",
                        color = SuaveD, fontSize = 14.sp)
                    OutlinedTextField(csvTexto, { csvTexto = it.take(100000) }, modifier = Modifier.fillMaxWidth(), minLines = 6, maxLines = 12,
                        label = { Text("Lista de estudiantes") }, placeholder = { Text(EJEMPLO_CSV) })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { csvPicker.launch(arrayOf("text/csv", "text/comma-separated-values", "application/vnd.ms-excel", "text/plain", "*/*")) },
                            enabled = !estado.cargando) { Text("📎 Abrir archivo") }
                        FilledTonalButton(onClick = { csvTexto = EJEMPLO_CSV }, enabled = !estado.cargando) { Text("✨ Ejemplo") }
                    }
                    val filas = filasCsvMatricula(csvTexto)
                    if (filas.isNotEmpty()) Text("👀 ${filas.size} estudiante${if (filas.size == 1) "" else "s"} listo${if (filas.size == 1) "" else "s"}: " +
                        filas.take(6).joinToString(" · ") { avatarEstudiante(it.avatar.ifBlank { "BUHO" }) + " " + it.alias } + if (filas.size > 6) " …" else "",
                        color = TintaD, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    errorCsv?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    estado.informeImportacion?.let { informe ->
                        Text("✅ ${informe.creados} estudiantes matriculados; ${informe.rechazadas.size} filas rechazadas.", fontWeight = FontWeight.Bold)
                        informe.rechazadas.forEach { fila -> Text("Fila ${fila.fila}${if (fila.alias.isBlank()) "" else " · ${fila.alias}"}: ${fila.motivo}") }
                    }
                }
            },
            confirmButton = {
                val filas = filasCsvMatricula(csvTexto)
                Button(enabled = aulaSeleccionada?.estado == "ACTIVA" && !estado.cargando && filas.isNotEmpty() && filas.size <= 60,
                    onClick = { errorCsv = null; onImportarCsv(aulaId, csvMatricula(filas)) }) { Text("➕ Matricular (${filas.size})") }
            },
            dismissButton = { TextButton(onClick = {
                ventana = null
                if (estado.tarjetasAcceso.isNotEmpty()) imprimirTarjetas()
            }) { Text(if (estado.tarjetasAcceso.isEmpty()) "Cerrar" else "📤 Terminar y exportar PIN") } })
        Ventana.HISTORIAL -> AlertDialog(onDismissRequest = { ventana = null },
            title = { Text("📜 Historial" + (estado.detalleEstudiante?.alias?.let { " de $it" } ?: "")) },
            text = {
                val historial = estado.detalleEstudiante
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when {
                        historial == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
                        historial.sesiones.isEmpty() -> Text("Todavía no tiene lecturas.")
                        else -> historial.sesiones.forEach { sesion ->
                            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(FondoD).padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("📖 ${tituloVisible(sesion.titulo)}", fontWeight = FontWeight.Black, color = TintaD)
                                Text("${sesion.iniciadaEn.substringBefore('T')} · ${if (sesion.estado == "FINALIZADA") "terminado" else "en curso"}", color = SuaveD, fontSize = 13.sp)
                                Text("${sesion.cantidadRespuestas} respuestas · aciertos sin pistas: ${sesion.tasaAciertoSinPista?.let { "${it.toInt()} %" } ?: "—"} · pistas: ${sesion.pistasUsadas}", fontSize = 13.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { ventana = null }) { Text("Cerrar") } })
        Ventana.AYUDA -> AlertDialog(onDismissRequest = { ventana = null }, title = { Text("❓ ¿Cómo entran mis estudiantes?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("➕ Los que matriculas: tocan «🏫 Entrar con el código de mi aula», escriben el código, eligen su avatar y su PIN.")
                    Text("🙋 Los que ya tienen cuenta: en Mi perfil tocan «Unirme a mi aula» y escriben el código. Tú los aceptas en 👧 Estudiantes.")
                    Text("📄 Informe: en cada estudiante, para enviar o imprimir a los papás.")
                }
            },
            confirmButton = { TextButton(onClick = { ventana = null }) { Text("Entendido") } })
        null -> Unit
    }
}

/** Encabezado morado del panel con saludo y botones grandes. */
@Composable
private fun CabeceraDocente(onActualizar: () -> Unit, onSalir: () -> Unit, cargando: Boolean) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)).background(FondoMorado)) {
        FondoDecorado(Modifier.matchParentSize())
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("🍎", fontSize = 32.sp)
                Text("Panel docente", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                BotonRedondoCabecera("🔄", "Actualizar", !cargando, onActualizar)
                BotonRedondoCabecera("🚪", "Salir", true, onSalir)
            }
            if (cargando) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Color(0xFFFFD447), trackColor = Color.White.copy(alpha = .2f))
        }
    }
}

@Composable
private fun BotonRedondoCabecera(emoji: String, descripcion: String, enabled: Boolean, onClick: () -> Unit) {
    Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = if (enabled) 1f else .5f))
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick).semantics { contentDescription = descripcion },
        contentAlignment = Alignment.Center) { Text(emoji, fontSize = 20.sp) }
}

/** Botoncito redondo con ícono y una palabra debajo. */
@Composable
private fun BotonIcono(emoji: String, etiqueta: String, color: Color, enabled: Boolean = true, tamano: Int = 50, onClick: () -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(16.dp)).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .semantics { contentDescription = etiqueta }.padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(Modifier.size(tamano.dp).shadow(if (enabled) 3.dp else 0.dp, CircleShape).clip(CircleShape)
            .background(if (enabled) color else color.copy(alpha = .35f)), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = (tamano * .42f).sp)
        }
        Text(etiqueta, color = TintaD, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/** Tarjeta del aula: nombre, código y cuatro botoncitos de acción. */
@Composable
private fun TarjetaAula(aula: AulaDocente, onMatricular: () -> Unit, onCsv: () -> Unit, onAyuda: () -> Unit, onArchivar: () -> Unit) {
    Column(Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
        .background(Brush.linearGradient(listOf(Color(0xFFFFF7E6), Color.White))).border(2.dp, Color(0xFFFFE3A3), RoundedCornerShape(26.dp))
        .padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f)) {
                Text(aula.nombre, color = TintaD, fontSize = 22.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${aula.grado}° grado · ${aula.anioLectivo}", color = SuaveD, fontSize = 13.sp)
            }
            Column(Modifier.clip(RoundedCornerShape(14.dp)).background(Color.White).border(2.dp, BordeD, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp).semantics { contentDescription = "Código del aula ${aula.codigo}" },
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🔑 CÓDIGO", color = SuaveD, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(aula.codigo, color = MoradoD, fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            BotonIcono("➕", "Matricular", MoradoD, onClick = onMatricular)
            BotonIcono("📄", "CSV", Color(0xFF14A9A0), onClick = onCsv)
            BotonIcono("❓", "Ayuda", Color(0xFF2F86F0), onClick = onAyuda)
            BotonIcono("🗄️", "Archivar", Color(0xFF8A84A3), onClick = onArchivar)
        }
    }
}

/** Mosaico de pestaña: ícono, número y una palabra; globito rojo cuando hay algo pendiente. */
@Composable
private fun Mosaico(emoji: String, valor: String?, etiqueta: String, elegido: Boolean, alerta: Int, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.fillMaxHeight().shadow(if (elegido) 5.dp else 2.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
        .background(if (elegido) MoradoD else Color.White).border(2.dp, if (elegido) MoradoD else BordeD, RoundedCornerShape(18.dp))
        .clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = "$etiqueta${valor?.let { ": $it" } ?: ""}" }
        .padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box {
            Text(emoji, fontSize = 24.sp, modifier = Modifier.padding(horizontal = 8.dp))
            if (alerta > 0) Box(Modifier.align(Alignment.TopEnd).size(18.dp).clip(CircleShape).background(Color(0xFFE5486B)),
                contentAlignment = Alignment.Center) { Text("$alerta", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black) }
        }
        valor?.let { Text(it, color = if (elegido) Color.White else TintaD, fontSize = 16.sp, fontWeight = FontWeight.Black) }
        Text(etiqueta, color = if (elegido) Color.White.copy(alpha = .9f) else SuaveD, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/** Pestaña «Estudiantes»: solicitudes, leyenda y una tarjeta compacta por niño. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeccionEstudiantes(estado: EstadoEscuela, onDecidir: (String, Boolean) -> Unit, onHistorial: (String) -> Unit,
                                onInforme: (String) -> Unit, onMatricular: () -> Unit, onTarjetas: (List<String>) -> Unit,
                                onMensaje: (String) -> Unit, onApoyo: (List<String>) -> Unit) {
    var modoTarjetas by rememberSaveable { mutableStateOf(false) }
    val elegidos = remember { mutableStateListOf<String>() }
    if (estado.solicitudes.isNotEmpty()) Column(Modifier.fillMaxWidth().shadow(5.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp))
        .background(Color(0xFFFFF7E6)).border(2.dp, Color(0xFFFFD447), RoundedCornerShape(24.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("🙋 Quieren unirse (${estado.solicitudes.size})", color = TintaD, fontSize = 17.sp, fontWeight = FontWeight.Black)
        estado.solicitudes.forEach { s ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White).padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(avatarEstudiante(s.avatarCodigo), fontSize = 26.sp)
                Column(Modifier.weight(1f)) {
                    Text(s.alias, color = TintaD, fontSize = 16.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    s.edad?.let { Text("$it años", color = SuaveD, fontSize = 12.sp) }
                }
                BotonIcono("✅", "Aceptar", Color(0xFFDFF8E8), enabled = !estado.cargando, tamano = 40) { onDecidir(s.id, true) }
                BotonIcono("❌", "Rechazar", Color(0xFFFFE1E1), enabled = !estado.cargando, tamano = 40) { onDecidir(s.id, false) }
            }
        }
    }
    val activosAula = estado.estudiantes.filter { it.estado == "ACTIVO" }
    // 😴 Quiénes no leyeron en 7 días: un toque para mandarles ánimo.
    val sinLeer = activosAula.filter { diasSinLeer(it.ultimaLectura)?.let { d -> d >= 7 } ?: true }
    if (sinLeer.isNotEmpty() && activosAula.isNotEmpty()) Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
        .background(Color(0xFFEFF5FF)).border(2.dp, Color(0xFFCFE0FF), RoundedCornerShape(22.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("😴 Sin leer esta semana (${sinLeer.size})", color = TintaD, fontSize = 16.sp, fontWeight = FontWeight.Black)
        Text("Toca a un niño para enviarle un mensaje de ánimo.", color = SuaveD, fontSize = 13.sp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            sinLeer.forEach { a ->
                Text("${avatarEstudiante(a.avatarCodigo)} ${a.alias} 💌", color = TintaD, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(CircleShape).background(Color.White).clickable(role = Role.Button) { onMensaje(a.id) }
                        .padding(horizontal = 10.dp, vertical = 6.dp))
            }
        }
    }
    // 🎯 Niños en «Inicio» (C) en alguna habilidad: se les puede asignar un cuento con un toque.
    val apoyo = listOf("LIT", "INF", "VOC", "CRI", "ARG").mapNotNull { codigo ->
        val ninos = activosAula.filter { a -> a.habilidades.firstOrNull { it.codigo == codigo }?.nivel == "C" }
        if (ninos.isEmpty()) null else codigo to ninos
    }
    if (apoyo.isNotEmpty()) Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color(0xFFFFF7E6))
        .border(2.dp, Color(0xFFFFD447), RoundedCornerShape(22.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("🎯 Necesitan apoyo", color = TintaD, fontSize = 16.sp, fontWeight = FontWeight.Black)
        apoyo.forEach { (codigo, ninos) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("${EMOJI_HABILIDAD[codigo]} ${NOMBRE_HABILIDAD[codigo]}", color = TintaD, fontSize = 14.sp, fontWeight = FontWeight.Black)
                    Text(ninos.joinToString(", ") { it.alias }, color = SuaveD, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                FilledTonalButton(onClick = { onApoyo(ninos.map { it.id }) }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("📚 Asignar") }
            }
        }
    }
    // Leyenda: qué significa cada letra y cada dibujito.
    var verLeyenda by rememberSaveable { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { verLeyenda = !verLeyenda }.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text("ℹ️ ¿Qué significan AD, A, B y C?", color = MoradoD, fontSize = 14.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
        Text(if (verLeyenda) "▲" else "▼", color = MoradoD)
    }
    if (verLeyenda) Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Cada cuadrito es una habilidad lectora y su letra es el nivel del CNEB:", color = TintaD, fontSize = 13.sp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("AD" to "Destacado", "A" to "Logrado", "B" to "En proceso", "C" to "En inicio").forEach { (nivel, nombre) ->
                val (fondo, texto) = coloresNivel(nivel)
                Text("$nivel = $nombre", color = texto, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(CircleShape).background(fondo).padding(horizontal = 9.dp, vertical = 4.dp))
            }
        }
        listOf("LIT", "INF", "VOC", "CRI", "ARG").forEach { codigo ->
            Text("${EMOJI_HABILIDAD[codigo]} ${NOMBRE_HABILIDAD[codigo]}: ${DESCRIPCION_HABILIDAD[codigo]}", color = TintaD, fontSize = 13.sp)
        }
    }
    if (estado.estudiantes.isEmpty()) TarjetaBlanca {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Aún no hay estudiantes.", color = TintaD, fontSize = 16.sp, modifier = Modifier.weight(1f))
            BotonIcono("➕", "Matricular", MoradoD, onClick = onMatricular)
        }
    } else {
        // Tarjetas de acceso como en la versión web: se eligen niños (o todos) y se crea un PIN nuevo para cada uno.
        val activos = estado.estudiantes.filter { it.estado == "ACTIVO" }
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(if (modoTarjetas) Color(0xFFFFF1C9) else Color.White)
            .border(2.dp, if (modoTarjetas) Color(0xFFFFD447) else BordeD, RoundedCornerShape(20.dp)).padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (!modoTarjetas) {
                Text("🪪 Tarjetas con PIN", color = TintaD, fontSize = 15.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                TextButton(onClick = { elegidos.clear(); modoTarjetas = true }) { Text("Elegir", color = MoradoD, fontWeight = FontWeight.Black) }
            } else {
                val todos = activos.isNotEmpty() && activos.all { it.id in elegidos }
                Checkbox(checked = todos, onCheckedChange = { if (todos) elegidos.clear() else { elegidos.clear(); elegidos.addAll(activos.map { it.id }) } })
                Text("Todos", color = TintaD, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Button(onClick = { onTarjetas(elegidos.toList()); modoTarjetas = false }, enabled = elegidos.isNotEmpty() && !estado.cargando,
                    colors = ButtonDefaults.buttonColors(containerColor = MoradoD), contentPadding = PaddingValues(horizontal = 12.dp)) {
                    Text("🪪 Crear (${elegidos.size})", fontWeight = FontWeight.Black)
                }
                TextButton(onClick = { modoTarjetas = false; elegidos.clear() }) { Text("✖") }
            }
        }
        if (modoTarjetas) Text("Cada tarjeta trae un PIN nuevo; las tarjetas impresas antes dejan de servir.", color = SuaveD, fontSize = 12.sp)
    }
    estado.estudiantes.forEach { alumno ->
        Column(Modifier.fillMaxWidth().shadow(3.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(Color.White)
            .then(if (modoTarjetas && alumno.estado == "ACTIVO") Modifier.clickable { if (alumno.id in elegidos) elegidos.remove(alumno.id) else elegidos.add(alumno.id) } else Modifier)
            .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (modoTarjetas) Checkbox(checked = alumno.id in elegidos, enabled = alumno.estado == "ACTIVO",
                    onCheckedChange = { if (it) elegidos.add(alumno.id) else elegidos.remove(alumno.id) },
                    modifier = Modifier.semantics { contentDescription = "Elegir a ${alumno.alias}" })
                Box(Modifier.size(44.dp).clip(CircleShape).background(FondoD).border(2.dp, BordeD, CircleShape), contentAlignment = Alignment.Center) {
                    Text(avatarEstudiante(alumno.avatarCodigo), fontSize = 24.sp)
                }
                Column(Modifier.weight(1f)) {
                    Text(alumno.alias, color = TintaD, fontSize = 17.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(textoUltimaLectura(alumno.ultimaLectura) + if (alumno.pendientesRevision > 0) " · ✍️ ${alumno.pendientesRevision} por revisar" else "",
                        color = SuaveD, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                val activo = !estado.cargando && alumno.estado == "ACTIVO"
                BotonIcono("💌", "Mensaje", Color(0xFFFFE3F1), enabled = activo, tamano = 40) { onMensaje(alumno.id) }
                BotonIcono("📜", "Historial", Color(0xFFEDE4FF), enabled = activo, tamano = 40) { onHistorial(alumno.id) }
                BotonIcono("📄", "Informe", Color(0xFFFFF1C9), enabled = activo, tamano = 40) { onInforme(alumno.id) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("LIT", "INF", "VOC", "CRI", "ARG").forEach { codigo ->
                    val habilidad = alumno.habilidades.firstOrNull { it.codigo == codigo }
                    val (fondo, texto) = coloresNivel(habilidad?.nivel)
                    // Dos líneas: dibujito y nivel arriba, nombre corto de la habilidad abajo.
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(fondo).padding(vertical = 4.dp)
                        .semantics { contentDescription = "${NOMBRE_HABILIDAD[codigo]}: ${habilidad?.etiqueta ?: "sin datos"}" },
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(EMOJI_HABILIDAD[codigo] ?: "⭐", fontSize = 12.sp)
                            Text(habilidad?.nivel ?: "—", color = texto, fontSize = 13.sp, fontWeight = FontWeight.Black)
                        }
                        Text(NOMBRE_HABILIDAD[codigo].orEmpty(), color = texto, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
}

/** Pestaña «Tareas»: tres pasos numerados (quién, qué y hasta cuándo), un resumen y las tareas activas. */
@Composable
private fun SeccionAsignar(
    estado: EstadoEscuela, biblioteca: EstadoBiblioteca, elegidos: MutableList<String>, paraTodos: Boolean, onParaTodos: (Boolean) -> Unit,
    tipo: String, onTipo: (String) -> Unit, dias: Int, onDias: (Int) -> Unit,
    cuento: String, onCuento: (String) -> Unit, mision: String, onMision: (String) -> Unit, onAsignar: () -> Unit,
) {
    val activos = estado.estudiantes.filter { it.estado == "ACTIVO" }
    val marcados = elegidos.count { id -> activos.any { it.id == id } }
    val cuantos = if (paraTodos) activos.size else marcados
    val misiones = estado.misionesAsignables.filterNot { esFixtureTecnico(it.titulo) }
    val tituloElegido = if (tipo == "CUENTO") biblioteca.cuentos.firstOrNull { it.versionId == cuento }?.titulo?.let(::tituloVisible)
        else misiones.firstOrNull { it.id == mision }?.titulo?.let(::tituloVisible)
    TarjetaBlanca {
        Text("📚 Nueva tarea", color = TintaD, fontSize = 20.sp, fontWeight = FontWeight.Black)
        if (activos.isEmpty()) { Text("Primero matricula a tus estudiantes.", color = SuaveD, fontSize = 15.sp); return@TarjetaBlanca }

        // Paso 1: quién.
        PasoTarea(1, "¿Quién la hará?")
        OpcionDestino("👥", "Todo el salón", "Los ${activos.size} estudiante${if (activos.size == 1) "" else "s"} del aula", paraTodos) { onParaTodos(true) }
        OpcionDestino("☑️", "Solo algunos", if (paraTodos) "Tú marcas a quiénes" else "$marcados de ${activos.size} marcados", !paraTodos) { onParaTodos(false) }
        if (!paraTodos) Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(FondoD).padding(horizontal = 6.dp, vertical = 4.dp)) {
            val todos = activos.all { it.id in elegidos }
            TextButton(onClick = { if (todos) elegidos.clear() else { elegidos.clear(); elegidos.addAll(activos.map { it.id }) } }) {
                Text(if (todos) "Quitar todas las marcas" else "Marcar a todos", color = MoradoD, fontWeight = FontWeight.Black)
            }
            activos.forEach { alumno ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Checkbox) { if (alumno.id in elegidos) elegidos.remove(alumno.id) else elegidos.add(alumno.id) }
                    .padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = alumno.id in elegidos, onCheckedChange = null, modifier = Modifier.padding(horizontal = 8.dp))
                    Text(avatarEstudiante(alumno.avatarCodigo), fontSize = 22.sp)
                    Text(alumno.alias, color = TintaD, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }

        // Paso 2: qué.
        PasoTarea(2, "¿Qué van a leer?")
        Row(Modifier.fillMaxWidth().clip(CircleShape).background(FondoD).padding(4.dp)) {
            listOf("CUENTO" to "📖 Un cuento", "MISION" to "🗺️ Una misión").forEach { (valor, texto) ->
                val elegido = tipo == valor
                Text(texto, color = if (elegido) Color.White else TintaD, fontWeight = FontWeight.Black, fontSize = 15.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).clip(CircleShape).background(if (elegido) MoradoD else Color.Transparent)
                        .clickable(role = Role.Tab) { onTipo(valor) }.padding(vertical = 10.dp))
            }
        }
        var verTodos by rememberSaveable { mutableStateOf(false) }
        val opciones: List<Pair<String, String>> = if (tipo == "CUENTO") biblioteca.cuentos.map { it.versionId to tituloVisible(it.titulo) }
            else misiones.map { it.id to "${it.mundo} · ${tituloVisible(it.titulo)}" }
        val actual = if (tipo == "CUENTO") cuento else mision
        if (tipo == "CUENTO" && biblioteca.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (opciones.isEmpty() && !biblioteca.cargando) Text(if (tipo == "CUENTO") "No hay cuentos publicados." else "No hay misiones para asignar.", color = SuaveD)
        // Se muestran 5 y el elegido; el resto con «Ver todos».
        val visibles = if (verTodos) opciones else (opciones.take(5) + opciones.filter { it.first == actual }).distinct()
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(2.dp, BordeD, RoundedCornerShape(18.dp))) {
            visibles.forEachIndexed { indice, (id, titulo) ->
                if (indice > 0) HorizontalDivider(color = BordeD)
                Row(Modifier.fillMaxWidth().background(if (id == actual) Color(0xFFF1EAFF) else Color.White)
                    .clickable(role = Role.RadioButton) { if (tipo == "CUENTO") onCuento(id) else onMision(id) }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = id == actual, onClick = null, modifier = Modifier.padding(horizontal = 10.dp))
                    Text(titulo, color = TintaD, fontSize = 15.sp, fontWeight = if (id == actual) FontWeight.Black else FontWeight.Normal,
                        modifier = Modifier.weight(1f).padding(end = 10.dp))
                }
            }
        }
        if (opciones.size > 5) TextButton(onClick = { verTodos = !verTodos }) {
            Text(if (verTodos) "Ver menos" else "Ver todos (${opciones.size})", color = MoradoD, fontWeight = FontWeight.Black)
        }

        // Paso 3: hasta cuándo.
        PasoTarea(3, "¿Hasta cuándo?")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(3 to "3 días", 7 to "1 semana", 14 to "2 semanas").forEach { (d, texto) -> Pildora(texto, dias == d) { onDias(d) } }
        }

        // Resumen en una frase y el botón.
        val fecha = fechaCorta(java.time.LocalDate.now().plusDays(dias.toLong()))
        val quien = when {
            paraTodos -> "todo el salón (${activos.size})"
            marcados == 1 -> activos.first { it.id in elegidos }.alias
            else -> "$marcados estudiantes"
        }
        Text(if (tituloElegido == null) "👆 Elige qué van a leer." else "📝 «$tituloElegido» para $quien, hasta el $fecha.",
            color = TintaD, fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFFFF7E6)).padding(12.dp))
        BotonGrande("✅ Asignar tarea", enabled = !estado.cargando && tituloElegido != null && cuantos > 0, onClick = onAsignar)
        if (!paraTodos && marcados == 0) Text("Marca al menos a un estudiante.", color = Color(0xFFB45F00), fontSize = 13.sp)
    }
    if (estado.asignaciones.isNotEmpty()) Text("📋 Tareas activas (${estado.asignaciones.size})", color = TintaD, fontSize = 18.sp, fontWeight = FontWeight.Black)
    estado.asignaciones.forEach { a ->
        var abierta by rememberSaveable(a.id) { mutableStateOf(false) }
        Column(Modifier.fillMaxWidth().shadow(3.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Color.White)
            .clickable { abierta = !abierta }.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text((if (abierta) "▲ " else "▼ ") + tituloVisible(a.titulo), color = TintaD, fontSize = 15.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val avance = if (a.destinatarios == 0) 0f else a.completadas.toFloat() / a.destinatarios
            LinearProgressIndicator(progress = { avance }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = Color(0xFF2BC27A), trackColor = Color(0xFFE7E1F5))
            Row {
                Text("✅ Terminaron ${a.completadas} de ${a.destinatarios}", color = Color(0xFF07844B), fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                val vence = runCatching { fechaCorta(java.time.LocalDate.parse(a.fechaLimite.substringBefore('T'))) }.getOrDefault(a.fechaLimite.substringBefore('T'))
                Text("📅 Hasta el $vence", color = SuaveD, fontSize = 13.sp)
            }
            if (abierta) {
                val (listos, faltan) = a.alumnos.partition { it.completada }
                if (listos.isNotEmpty()) Text("✅ Terminaron: " + listos.joinToString(", ") { it.alias }, color = Color(0xFF07844B), fontSize = 13.sp)
                if (faltan.isNotEmpty()) Text("⏳ Faltan: " + faltan.joinToString(", ") { it.alias }, color = Color(0xFFB45F00), fontSize = 13.sp)
                if (a.alumnos.isEmpty()) Text("Actualiza el aula para ver quién terminó.", color = SuaveD, fontSize = 13.sp)
            }
        }
    }
}

/** Número del paso en un círculo y la pregunta. */
@Composable
private fun PasoTarea(numero: Int, pregunta: String) {
    Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(28.dp).clip(CircleShape).background(MoradoD), contentAlignment = Alignment.Center) {
            Text("$numero", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black)
        }
        Text(pregunta, color = TintaD, fontSize = 17.sp, fontWeight = FontWeight.Black)
    }
}

/** Opción grande con círculo de selección, título y una explicación corta. */
@Composable
private fun OpcionDestino(emoji: String, titulo: String, detalle: String, elegida: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(if (elegida) Color(0xFFF1EAFF) else Color.White)
        .border(2.dp, if (elegida) MoradoD else BordeD, RoundedCornerShape(18.dp))
        .clickable(role = Role.RadioButton, onClick = onClick).padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = elegida, onClick = null, modifier = Modifier.padding(horizontal = 6.dp))
        Text(emoji, fontSize = 24.sp)
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            Text(titulo, color = TintaD, fontSize = 16.sp, fontWeight = FontWeight.Black)
            Text(detalle, color = SuaveD, fontSize = 13.sp)
        }
    }
}

/** «lun 23 de nov.» en español. */
private fun fechaCorta(fecha: java.time.LocalDate): String =
    fecha.format(java.time.format.DateTimeFormatter.ofPattern("EEE d 'de' MMM", java.util.Locale("es", "PE")))

/** Pestaña «Revisar»: respuesta, comentario con ✨ y tres botoncitos de rúbrica. */
@Composable
private fun SeccionRevisar(estado: EstadoEscuela, comentarios: MutableMap<String, String>, onSugerir: (String) -> Unit, onValorar: (String, Int) -> Unit) {
    if (estado.respuestas.isEmpty()) TarjetaBlanca {
        Text("🎉 Nada pendiente por revisar", color = TintaD, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
    estado.respuestas.forEach { r ->
        TarjetaBlanca {
            Text("${r.alias} · ${tituloVisible(r.titulo)}", color = SuaveD, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(r.enunciado, color = TintaD, fontSize = 15.sp, fontWeight = FontWeight.Black)
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(FondoD).padding(10.dp)) {
                r.contenido.values.forEach { Text("“$it”", color = TintaD, fontSize = 15.sp) }
                if (r.pistasUsadas > 0) Text("💡 ${r.pistasUsadas}", color = SuaveD, fontSize = 12.sp)
            }
            OutlinedTextField(comentarios[r.id].orEmpty(), { comentarios[r.id] = it }, label = { Text("Comentario") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                trailingIcon = { IconButton(onClick = { onSugerir(r.id) }, enabled = !estado.cargando) { Text("✨", fontSize = 20.sp) } })
            val estilos = listOf(Triple("🌱", Color(0xFFFFF1C9), Color(0xFF9A6700)), Triple("🌿", Color(0xFFE3F0FF), Color(0xFF1C62C0)),
                Triple("🌳", Color(0xFFDFF8E8), Color(0xFF07844B)))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..3).forEach { nivel ->
                    val (emoji, fondo, texto) = estilos[nivel - 1]
                    val nombre = estado.rubrica.firstOrNull { it.nivel == nivel }?.nombre ?: "Nivel $nivel"
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(fondo)
                        .clickable(enabled = !estado.cargando, role = Role.Button) { onValorar(r.id, nivel) }
                        .semantics { contentDescription = "Valorar con nivel $nivel, $nombre" }.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(emoji, fontSize = 22.sp)
                        Text(nombre, color = texto, fontSize = 11.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaBlanca(contenido: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Color.White)
        .padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = contenido)
}

@Composable
private fun Aviso(texto: String, fondo: Color, color: Color) {
    Text(texto, color = color, fontSize = 15.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(fondo).padding(12.dp))
}

@Composable
private fun Pildora(texto: String, elegida: Boolean, borde: Boolean = false, onClick: () -> Unit) {
    Text(texto, color = if (elegida) Color.White else TintaD, fontSize = 15.sp, fontWeight = FontWeight.Black,
        modifier = Modifier.clip(CircleShape).background(if (elegida) MoradoD else Color.White)
            .border(2.dp, if (elegida) MoradoD else if (borde) MoradoD else BordeD, CircleShape)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp))
}

@Composable
private fun BotonGrande(texto: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled, shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = MoradoD),
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(texto, fontWeight = FontWeight.Black, fontSize = 16.sp) }
}

private fun atributosA4(): PrintAttributes = PrintAttributes.Builder()
    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
    .setResolution(PrintAttributes.Resolution("lectoaventura", "LectoAventura", 300, 300))
    .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
    .setMinMargins(PrintAttributes.Margins(250, 250, 250, 250))
    .build()

private class TarjetasAccesoPrintAdapter(
    private val context: Context,
    private val tarjetas: List<TarjetaAccesoDocente>,
    private val onPdfWritten: () -> Unit,
) : PrintDocumentAdapter() {
    private var attributes: PrintAttributes? = null
    private val pageCount = ((tarjetas.size + 7) / 8).coerceAtLeast(1)

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal,
        callback: LayoutResultCallback,
        extras: Bundle?,
    ) {
        if (cancellationSignal.isCanceled) {
            callback.onLayoutCancelled()
            return
        }
        if (newAttributes == null) {
            callback.onLayoutFailed("No se pudo preparar el tamaño de página.")
            return
        }
        attributes = newAttributes
        callback.onLayoutFinished(
            PrintDocumentInfo.Builder("tarjetas-acceso-lectoaventura.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(pageCount)
                .build(),
            oldAttributes != newAttributes,
        )
    }

    override fun onWrite(
        pages: Array<out PageRange>,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal,
        callback: WriteResultCallback,
    ) {
        val currentAttributes = attributes
        if (currentAttributes == null) {
            callback.onWriteFailed("Vuelve a preparar la impresión.")
            return
        }
        val document = PrintedPdfDocument(context, currentAttributes)
        val writtenPages = mutableListOf<PageRange>()
        try {
            for (pageIndex in 0 until pageCount) {
                if (pages.none { pageIndex >= it.start && pageIndex <= it.end }) continue
                if (cancellationSignal.isCanceled) {
                    callback.onWriteCancelled()
                    return
                }
                val page = document.startPage(pageIndex + 1)
                try { drawPage(page, pageIndex) } finally { document.finishPage(page) }
                writtenPages += PageRange(pageIndex, pageIndex)
            }
            FileOutputStream(destination.fileDescriptor).use { document.writeTo(it) }
            callback.onWriteFinished(writtenPages.toTypedArray())
            if (writtenPages.size == pageCount) Handler(Looper.getMainLooper()).post(onPdfWritten)
        } catch (error: Exception) {
            callback.onWriteFailed(error.message ?: "No se pudo generar el PDF.")
        } finally {
            document.close()
        }
    }

    private fun drawPage(
        page: android.graphics.pdf.PdfDocument.Page,
        pageIndex: Int,
    ) {
        val canvas = page.canvas
        val content = page.info.contentRect
        val margin = maxOf(24f, content.left.toFloat(), content.top.toFloat(),
            (page.info.pageWidth - content.right).toFloat(), (page.info.pageHeight - content.bottom).toFloat())
        val bounds = distribuirTarjetas(page.info.pageWidth, page.info.pageHeight, margin)
        tarjetas.drop(pageIndex * 8).take(8).forEachIndexed { localIndex, tarjeta ->
            val card = bounds[localIndex]
            // Se dibuja en un tamaño de diseño fijo y se escala para que entre en el hueco de la hoja.
            val escala = minOf(card.width / ANCHO_TARJETA, card.height / ALTO_TARJETA)
            canvas.save()
            canvas.translate(card.left + (card.width - ANCHO_TARJETA * escala) / 2f, card.top + (card.height - ALTO_TARJETA * escala) / 2f)
            canvas.scale(escala, escala)
            dibujarTarjeta(canvas, tarjeta)
            canvas.restore()
        }
    }

    /** Tarjeta de acceso para el niño: su avatar a color, su nombre, el código del aula y su PIN en casillas grandes. */
    private fun dibujarTarjeta(canvas: android.graphics.Canvas, tarjeta: TarjetaAccesoDocente) {
        val w = ANCHO_TARJETA; val h = ALTO_TARJETA
        val (claro, fuerte) = coloresAvatar(tarjeta.avatarCodigo)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val forma = android.graphics.Path().apply { addRoundRect(RectF(0f, 0f, w, h), 14f, 14f, android.graphics.Path.Direction.CW) }
        // Fondo blanco con un toque del color del avatar abajo.
        p.color = android.graphics.Color.WHITE; canvas.drawPath(forma, p)
        canvas.save(); canvas.clipPath(forma)
        p.shader = android.graphics.LinearGradient(0f, 0f, w, 0f, fuerte, PaletaPdf.MORADO, android.graphics.Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, 34f, p)
        p.shader = null
        p.color = claro; p.alpha = 110; canvas.drawRect(0f, h - 30f, w, h, p); p.alpha = 255
        // Estrellitas en la franja.
        p.color = android.graphics.Color.WHITE; p.alpha = 150
        listOf(150f to 9f, 178f to 22f, 205f to 11f, 232f to 24f).forEach { (x, y) -> canvas.drawCircle(x, y, 1.8f, p) }
        p.alpha = 255
        canvas.restore()
        // Línea punteada para recortar.
        p.style = Paint.Style.STROKE; p.strokeWidth = 1.1f; p.color = android.graphics.Color.rgb(200, 186, 240)
        p.pathEffect = android.graphics.DashPathEffect(floatArrayOf(5f, 4f), 0f)
        canvas.drawPath(forma, p)
        p.pathEffect = null; p.style = Paint.Style.FILL

        EmojiPdf.dibujar(canvas, "📚", 22f, 17f, 18f)
        canvas.drawText("LectoAventura", 36f, 22.5f, pinturaTexto(android.graphics.Color.WHITE, 13f, negrita = true))
        val etiqueta = pinturaTexto(android.graphics.Color.WHITE, 8f, negrita = true)
        canvas.drawText("MI TARJETA LECTORA", w - 12f - etiqueta.measureText("MI TARJETA LECTORA"), 21f, etiqueta)

        // Avatar y saludo.
        dibujarAvatar(canvas, tarjeta.avatarCodigo, 44f, 72f, 27f)
        textoAjustado(canvas, "¡Hola, ${tarjeta.alias}!", 82f, 66f, w - 94f, pinturaTexto(PaletaPdf.TINTA, 15f, negrita = true))
        textoAjustado(canvas, "Aula ${tarjeta.aula}", 82f, 82f, w - 94f, pinturaTexto(PaletaPdf.SUAVE, 9.5f))

        // Código del aula.
        p.color = PaletaPdf.MORADO_CLARO
        canvas.drawRoundRect(RectF(12f, 106f, 124f, 150f), 10f, 10f, p)
        textoCentrado(canvas, "CÓDIGO DEL AULA", 68f, 118f, pinturaTexto(PaletaPdf.MORADO, 7.5f, negrita = true))
        textoCentrado(canvas, tarjeta.codigoAula, 68f, 141f, pinturaTexto(PaletaPdf.TINTA, 17f, mono = true))

        // PIN en cuatro casillas.
        p.color = PaletaPdf.ORO_CLARO
        canvas.drawRoundRect(RectF(132f, 106f, w - 12f, 150f), 10f, 10f, p)
        p.style = Paint.Style.STROKE; p.strokeWidth = 1.4f; p.color = PaletaPdf.ORO
        canvas.drawRoundRect(RectF(132f, 106f, w - 12f, 150f), 10f, 10f, p); p.style = Paint.Style.FILL
        val centroPin = (132f + w - 12f) / 2f
        textoCentrado(canvas, "MI PIN SECRETO", centroPin - 6f, 118f, pinturaTexto(android.graphics.Color.rgb(154, 103, 0), 7.5f, negrita = true))
        EmojiPdf.dibujar(canvas, "🔒", centroPin + 36f, 115.5f, 9f)
        val digito = pinturaTexto(PaletaPdf.TINTA, 15f, mono = true)
        tarjeta.pin.forEachIndexed { k, c ->
            val x = centroPin - 2 * 25f + k * 25f + 1.5f
            p.color = android.graphics.Color.WHITE
            canvas.drawRoundRect(RectF(x, 123f, x + 22f, 146f), 5f, 5f, p)
            p.style = Paint.Style.STROKE; p.strokeWidth = 1.2f; p.color = PaletaPdf.ORO
            canvas.drawRoundRect(RectF(x, 123f, x + 22f, 146f), 5f, 5f, p); p.style = Paint.Style.FILL
            textoCentrado(canvas, c.toString(), x + 11f, 140f, digito)
        }

        // Cómo entrar, en tres pasos cortos.
        val paso = pinturaTexto(PaletaPdf.TINTA, 7.2f)
        textoAjustado(canvas, "1 Toca «Entrar con el código de mi aula»   2 Escribe el código", 12f, 167f, w - 24f, paso)
        val tercero = "3 Elígete y escribe tu PIN."
        canvas.drawText(tercero, 12f, 180f, paso)
        val xSecreto = 12f + paso.measureText(tercero) + 10f
        EmojiPdf.dibujar(canvas, "🤫", xSecreto + 4f, 177.5f, 9f)
        textoAjustado(canvas, "¡Es secreto, no lo compartas!", xSecreto + 11f, 180f, w - xSecreto - 23f, pinturaTexto(PaletaPdf.SUAVE, 7.2f, negrita = true))
    }

    private companion object {
        const val ANCHO_TARJETA = 267f
        const val ALTO_TARJETA = 189f
    }
}

/** Ejemplo para la matrícula de varios: alias, año, mes y avatar. */
private const val EJEMPLO_CSV = "Luna, 2018, 4, búho\nMateo, 2017, 11, zorro\nSofía, 2018, 7"

/** Una fila escrita por la docente, ya ordenada para el servidor. */
internal data class FilaMatricula(val alias: String, val anio: String, val mes: String, val avatar: String, val extra: Boolean)

/**
 * Lee lo que la docente escribe o pega: una fila por niño, separada por comas, punto y coma o tabulaciones.
 * El encabezado es opcional y el avatar se acepta en minúsculas o con tilde (búho, colibrí).
 */
internal fun filasCsvMatricula(texto: String): List<FilaMatricula> = texto.lines().map { it.trim() }.filter { it.isNotEmpty() }
    .filterIndexed { i, linea -> !(i == 0 && linea.lowercase().startsWith("alias")) }
    .map { linea ->
        val partes = linea.split(',', ';', '\t').map { it.trim().trim('"').trim() }
        val avatar = java.text.Normalizer.normalize(partes.getOrElse(3) { "" }, java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "").uppercase()
        FilaMatricula(partes.getOrElse(0) { "" }, partes.getOrElse(1) { "" }, partes.getOrElse(2) { "" }, avatar, partes.size > 4)
    }

/** CSV con los encabezados que pide el servidor; las filas con columnas de más se envían tal cual para que las rechace con su motivo. */
internal fun csvMatricula(filas: List<FilaMatricula>): String =
    (listOf("alias,anioNacimiento,mesNacimiento,avatarCodigo") + filas.map { f ->
        listOf(f.alias, f.anio, f.mes, f.avatar).joinToString(",") { it.replace(",", " ") } + if (f.extra) ",?" else ""
    }).joinToString("\n")

/** Fichitas con el avatar y el alias de los niños que ya tienen su PIN. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ListaMatriculados(tarjetas: List<TarjetaAccesoDocente>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        tarjetas.forEach { t ->
            Text("${avatarEstudiante(t.avatarCodigo)} ${t.alias}", color = TintaD, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(CircleShape).background(Color(0xFFDFF8E8)).padding(horizontal = 10.dp, vertical = 5.dp))
        }
    }
}
