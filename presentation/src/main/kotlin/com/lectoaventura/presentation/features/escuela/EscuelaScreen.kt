package com.lectoaventura.presentation.features.escuela

import com.lectoaventura.presentation.components.BotonVerClave
import com.lectoaventura.presentation.features.iam.screens.avatarEstudiante
import com.lectoaventura.presentation.components.transformacionClave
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
private enum class PestanaAula(val titulo: String) { ESTUDIANTES("👧 Estudiantes"), ASIGNAR("📚 Asignar"), REVISAR("✍️ Revisar"), ASISTENTE("🦉 Asistente") }

/** Ventanitas que se abren desde los botones del panel. */
private enum class Ventana { NUEVA_AULA, MATRICULAR, CSV, HISTORIAL }

/** Colores de cada nivel CNEB para que la docente los lea de un vistazo. */
private fun coloresNivel(nivel: String?): Pair<Color, Color> = when (nivel) {
    "C" -> Color(0xFFFFE1E1) to Color(0xFFB42318)
    "B" -> Color(0xFFFFF1C9) to Color(0xFF9A6700)
    "A" -> Color(0xFFDFF8E8) to Color(0xFF07844B)
    "AD" -> Color(0xFFEDE4FF) to Color(0xFF5B2EEA)
    else -> Color(0xFFF1EFF6) to Color(0xFF8A84A3)
}

private val EMOJI_HABILIDAD = mapOf("LIT" to "🔎", "INF" to "🕵️", "VOC" to "📖", "CRI" to "💭", "ARG" to "🗣️")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EscuelaScreen(estado: EstadoEscuela, onCargar: () -> Unit, onDetalle: (String) -> Unit,
                  onCrear: (InstitucionDocente?, ConsentimientoInstitucional?, String, Int, Int) -> Unit,
                  onMatricular: (String, String, Int, Int, String, String) -> Unit,
                  onImportarCsv: (String, String) -> Unit,
                  biblioteca: EstadoBiblioteca, onAsignar: (String, String, String, List<String>) -> Unit,
                  onAsignarMision: (String, String, String, List<String>) -> Unit,
                  onValorar: (String, Int, String, String) -> Unit,
                  onVerHistorial: (String, String) -> Unit, onLimpiarTarjetas: () -> Unit,
                  panelAsistente: @Composable (String) -> Unit = {},
                  onSugerirComentario: (String, (String) -> Unit) -> Unit = { _, _ -> },
                  onAutorizarInstitucion: (String) -> Unit = {},
                  mensajeAutorizacion: String? = null,
                  onArchivarAula: (String) -> Unit = {},
                  onDecidirSolicitud: (String, String, Boolean) -> Unit = { _, _, _ -> },
                  onSalir: () -> Unit) {
    val context = LocalContext.current
    var confirmarArchivo by remember { mutableStateOf<String?>(null) }
    var ventana by remember { mutableStateOf<Ventana?>(null) }
    var pestana by rememberSaveable { mutableStateOf(PestanaAula.ESTUDIANTES) }
    var autorizaInstitucion by remember { mutableStateOf(false) }
    var errorImpresion by remember { mutableStateOf<String?>(null) }
    var aulaId by remember { mutableStateOf("") }; var nombre by remember { mutableStateOf("") }
    var alias by remember { mutableStateOf("") }; var pin by remember { mutableStateOf("") }
    var verPin by remember { mutableStateOf(false) }; var grado by remember { mutableIntStateOf(1) }
    var nacimiento by remember { mutableIntStateOf(2018) }; var mes by remember { mutableIntStateOf(1) }
    var anioTexto by remember { mutableStateOf("2018") }; var mesTexto by remember { mutableStateOf("1") }
    var avatarNuevo by remember { mutableStateOf("BUHO") }
    var institucionIndex by remember { mutableIntStateOf(0) }
    var errorCsv by remember { mutableStateOf<String?>(null) }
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
                onImportarCsv(targetClassId, csv)
            }.onFailure { errorCsv = it.message ?: "No se pudo leer el archivo CSV." }
        }
    }
    LaunchedEffect(aulaId) { selectedStudents.clear(); selectedStory = ""; selectedMission = "" }
    LaunchedEffect(Unit) { onCargar() }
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
                if (estado.tarjetasAcceso.isNotEmpty()) TarjetaBlanca {
                    Text("🪪 Tarjetas de acceso listas (${estado.tarjetasAcceso.size})", color = TintaD, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text("El PIN solo aparece en el PDF. Se guarda en memoria hasta imprimirlo o descartarlo.", color = SuaveD, fontSize = 14.sp)
                    BotonGrande("🖨️ Imprimir tarjetas en A4", enabled = !estado.cargando) {
                        errorImpresion = null
                        runCatching {
                            val printManager = context.getSystemService(Context.PRINT_SERVICE) as android.print.PrintManager
                            printManager.print("Tarjetas de acceso LectoAventura",
                                TarjetasAccesoPrintAdapter(context, estado.tarjetasAcceso, onLimpiarTarjetas), atributosA4())
                        }.onFailure { errorImpresion = "No se pudo preparar el PDF. Vuelve a intentarlo o descarta estas tarjetas." }
                    }
                    TextButton(onClick = { onLimpiarTarjetas(); errorImpresion = null }) { Text("Descartar los PIN guardados", color = MoradoD) }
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
                            TarjetaAula(aula, estado.estudiantes.size, onMatricular = { ventana = Ventana.MATRICULAR },
                                onCsv = { errorCsv = null; ventana = Ventana.CSV }, onArchivar = { confirmarArchivo = aula.id })
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PestanaAula.values().forEach { p ->
                                    val extra = when {
                                        p == PestanaAula.REVISAR && estado.respuestas.isNotEmpty() -> " (${estado.respuestas.size})"
                                        p == PestanaAula.ESTUDIANTES && estado.solicitudes.isNotEmpty() -> " · ${estado.solicitudes.size} 🙋"
                                        else -> ""
                                    }
                                    Pildora(p.titulo + extra, pestana == p) { pestana = p }
                                }
                            }
                            when (pestana) {
                                PestanaAula.ESTUDIANTES -> SeccionEstudiantes(estado, onDecidir = { id, aceptar -> onDecidirSolicitud(aulaId, id, aceptar) }, onHistorial = { id -> onVerHistorial(aulaId, id); ventana = Ventana.HISTORIAL },
                                    onInforme = { id -> errorImpresion = null; informePendiente = id; onVerHistorial(aulaId, id) },
                                    onMatricular = { ventana = Ventana.MATRICULAR })
                                PestanaAula.ASIGNAR -> SeccionAsignar(estado, biblioteca, selectedStudents, tipoAsignacion, { tipoAsignacion = it },
                                    selectedStory, { selectedStory = it; selectedMission = "" }, selectedMission, { selectedMission = it; selectedStory = "" }) {
                                    if (selectedMission.isNotBlank()) {
                                        val mission = estado.misionesAsignables.firstOrNull { it.id == selectedMission }
                                        if (mission != null) onAsignarMision(aulaId, mission.id, "Misión · ${tituloVisible(mission.titulo)}", selectedStudents.toList())
                                    } else {
                                        val story = biblioteca.cuentos.firstOrNull { it.versionId == selectedStory }
                                        if (story != null) onAsignar(aulaId, story.versionId, tituloVisible(story.titulo), selectedStudents.toList())
                                    }
                                }
                                PestanaAula.REVISAR -> SeccionRevisar(estado, comentarios, onSugerir = { id -> onSugerirComentario(id) { comentarios[id] = it } },
                                    onValorar = { id, nivel -> onValorar(id, nivel, comentarios[id].orEmpty(), aulaId); comentarios.remove(id) })
                                PestanaAula.ASISTENTE -> TarjetaBlanca {
                                    Text("🦉 Asistente de lectura del aula", color = TintaD, fontSize = 18.sp, fontWeight = FontWeight.Black)
                                    Text("Cuando está activo, tus estudiantes ven «Ayúdame a pensar» mientras leen. Orienta con preguntas y nunca da la respuesta.",
                                        color = SuaveD, fontSize = 14.sp, lineHeight = 19.sp)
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
        Ventana.MATRICULAR -> AlertDialog(onDismissRequest = { ventana = null }, title = { Text("➕ Matricular estudiante") },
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
                    OutlinedTextField(pin, { pin = it.filter(Char::isDigit).take(4) }, label = { Text("PIN de 4 números") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                        visualTransformation = transformacionClave(verPin), trailingIcon = { BotonVerClave(verPin) { verPin = !verPin } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        supportingText = { Text("Evita 1111, 1234 y el año de nacimiento.") })
                    Text("Su avatar", color = TintaD, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("BUHO", "ZORRO", "CONEJO", "OSO", "GATO", "COLIBRI").forEach { codigo ->
                            FilterChip(selected = avatarNuevo == codigo, onClick = { avatarNuevo = codigo },
                                label = { Text(avatarEstudiante(codigo) + " " + codigo.lowercase().replaceFirstChar { it.uppercase() }) })
                        }
                    }
                    estado.error?.let { Text("⚠️ $it", color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = { Button(enabled = aulaSeleccionada?.estado == "ACTIVA" && !estado.cargando && alias.isNotBlank() && pin.length == 4,
                onClick = { onMatricular(aulaId, alias, nacimiento, mes, pin, avatarNuevo); alias = ""; pin = "" }) { Text("Matricular") } },
            dismissButton = { TextButton(onClick = { ventana = null }) { Text("Cerrar") } })
        Ventana.CSV -> AlertDialog(onDismissRequest = { ventana = null }, title = { Text("📄 Matrícula desde un archivo") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Un archivo CSV de hasta 60 filas con los encabezados: alias, anioNacimiento, mesNacimiento, avatarCodigo. Se genera un PIN seguro para cada tarjeta.")
                    Text("Ejemplo: Luna,2018,4,BUHO", fontWeight = FontWeight.Bold)
                    errorCsv?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    estado.informeImportacion?.let { informe ->
                        Text("✅ ${informe.creados} estudiantes matriculados; ${informe.rechazadas.size} filas rechazadas.", fontWeight = FontWeight.Bold)
                        informe.rechazadas.forEach { fila -> Text("Fila ${fila.fila}${if (fila.alias.isBlank()) "" else " · ${fila.alias}"}: ${fila.motivo}") }
                    }
                }
            },
            confirmButton = { Button(enabled = aulaSeleccionada?.estado == "ACTIVA" && !estado.cargando, onClick = {
                csvPicker.launch(arrayOf("text/csv", "text/comma-separated-values", "application/vnd.ms-excel", "text/plain", "*/*"))
            }) { Text("Elegir archivo") } },
            dismissButton = { TextButton(onClick = { ventana = null }) { Text("Cerrar") } })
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
        null -> Unit
    }
}

/** Encabezado morado del panel con saludo y botones grandes. */
@Composable
private fun CabeceraDocente(onActualizar: () -> Unit, onSalir: () -> Unit, cargando: Boolean) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)).background(FondoMorado)) {
        FondoDecorado(Modifier.matchParentSize())
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🍎", fontSize = 34.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Panel docente", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Text("Tus aulas, tus estudiantes y su avance lector", color = Color.White.copy(alpha = .85f), fontSize = 13.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotonCabecera("🔄 Actualizar", !cargando, onActualizar)
                BotonCabecera("🚪 Salir", true, onSalir)
            }
            if (cargando) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Color(0xFFFFD447), trackColor = Color.White.copy(alpha = .2f))
        }
    }
}

@Composable
private fun BotonCabecera(texto: String, enabled: Boolean, onClick: () -> Unit) {
    Text(texto, color = Color(0xFF210951), fontSize = 14.sp, fontWeight = FontWeight.Black,
        modifier = Modifier.clip(CircleShape).background(if (enabled) Color.White else Color.White.copy(alpha = .5f))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp))
}

/** Tarjeta del aula elegida: código grande y botones de acción. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaAula(aula: AulaDocente, estudiantes: Int, onMatricular: () -> Unit, onCsv: () -> Unit, onArchivar: () -> Unit) {
    Column(Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp))
        .background(Brush.linearGradient(listOf(Color(0xFFFFF7E6), Color.White))).border(2.dp, Color(0xFFFFE3A3), RoundedCornerShape(26.dp))
        .padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(aula.nombre, color = TintaD, fontSize = 23.sp, fontWeight = FontWeight.Black)
        Text("${aula.grado}° grado · ${aula.anioLectivo} · $estudiantes estudiante${if (estudiantes == 1) "" else "s"}", color = SuaveD, fontSize = 14.sp)
        Row(Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White).border(2.dp, BordeD, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Código del aula  ", color = SuaveD, fontSize = 13.sp)
            Text(aula.codigo, color = MoradoD, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
        }
        Text("Los niños que matriculas entran con «🏫 Entrar con el código de mi aula», este código y su PIN. Los que ya tienen cuenta escriben este código en Mi perfil → «Unirme a mi aula».", color = SuaveD, fontSize = 13.sp, lineHeight = 18.sp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonAccion("➕ Matricular", MoradoD, onMatricular)
            BotonAccion("📄 Importar CSV", Color(0xFF14A9A0), onCsv)
            BotonAccion("🗄️ Archivar", Color(0xFF8A84A3), onArchivar)
        }
    }
}

@Composable
private fun BotonAccion(texto: String, color: Color, onClick: () -> Unit) {
    Text(texto, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black,
        modifier = Modifier.shadow(3.dp, CircleShape).clip(CircleShape).background(color)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp))
}

/** Pestaña «Estudiantes»: tarjetas con avatar, niveles por habilidad y botones de historial e informe. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeccionEstudiantes(estado: EstadoEscuela, onDecidir: (String, Boolean) -> Unit, onHistorial: (String) -> Unit,
                                onInforme: (String) -> Unit, onMatricular: () -> Unit) {
    // Niños con cuenta propia que pidieron unirse con el código del aula.
    if (estado.solicitudes.isNotEmpty()) Column(Modifier.fillMaxWidth().shadow(5.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp))
        .background(Color(0xFFFFF7E6)).border(2.dp, Color(0xFFFFD447), RoundedCornerShape(24.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("🙋 Quieren unirse a tu aula (${estado.solicitudes.size})", color = TintaD, fontSize = 18.sp, fontWeight = FontWeight.Black)
        Text("Ya tienen su cuenta y escribieron el código del aula. Al aceptarlos, entran con su mismo avance.", color = SuaveD, fontSize = 13.sp)
        estado.solicitudes.forEach { s ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(avatarEstudiante(s.avatarCodigo), fontSize = 26.sp)
                Column(Modifier.weight(1f)) {
                    Text(s.alias, color = TintaD, fontSize = 16.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    s.edad?.let { Text("$it años", color = SuaveD, fontSize = 13.sp) }
                }
                Text("✅", fontSize = 22.sp, modifier = Modifier.clip(CircleShape).background(Color(0xFFDFF8E8))
                    .clickable(enabled = !estado.cargando, role = Role.Button) { onDecidir(s.id, true) }.padding(8.dp)
                    .semantics { contentDescription = "Aceptar a ${s.alias}" })
                Text("❌", fontSize = 18.sp, modifier = Modifier.clip(CircleShape).background(Color(0xFFFFE1E1))
                    .clickable(enabled = !estado.cargando, role = Role.Button) { onDecidir(s.id, false) }.padding(10.dp)
                    .semantics { contentDescription = "Rechazar a ${s.alias}" })
            }
        }
    }
    // Leyenda corta de los niveles CNEB.
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("C" to "En inicio", "B" to "En proceso", "A" to "Logrado", "AD" to "Destacado").forEach { (nivel, nombre) ->
            val (fondo, texto) = coloresNivel(nivel)
            Text("$nivel · $nombre", color = texto, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(CircleShape).background(fondo).padding(horizontal = 10.dp, vertical = 4.dp))
        }
    }
    if (estado.estudiantes.isEmpty()) TarjetaBlanca {
        Text("Aún no hay estudiantes en esta aula.", color = TintaD, fontSize = 16.sp)
        BotonGrande("➕ Matricular al primero", onClick = onMatricular)
    }
    estado.estudiantes.forEach { alumno ->
        TarjetaBlanca {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(FondoD).border(2.dp, BordeD, CircleShape), contentAlignment = Alignment.Center) {
                    Text(avatarEstudiante(alumno.avatarCodigo), fontSize = 26.sp)
                }
                Column(Modifier.weight(1f)) {
                    Text(alumno.alias, color = TintaD, fontSize = 18.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (alumno.pendientesRevision > 0) Text("✍️ ${alumno.pendientesRevision} por revisar", color = Color(0xFFB45F00), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    else if (alumno.estado != "ACTIVO") Text("Perfil suspendido", color = SuaveD, fontSize = 13.sp)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("LIT", "INF", "VOC", "CRI", "ARG").forEach { codigo ->
                    val habilidad = alumno.habilidades.firstOrNull { it.codigo == codigo }
                    val (fondo, texto) = coloresNivel(habilidad?.nivel)
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(fondo).padding(vertical = 6.dp)
                        .semantics { contentDescription = "${habilidad?.nombre ?: codigo}: ${habilidad?.etiqueta ?: "sin datos"}" },
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(EMOJI_HABILIDAD[codigo] ?: "⭐", fontSize = 16.sp)
                        Text(habilidad?.nivel ?: "—", color = texto, fontSize = 15.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onHistorial(alumno.id) }, enabled = !estado.cargando && alumno.estado == "ACTIVO",
                    shape = CircleShape, modifier = Modifier.weight(1f).heightIn(min = 46.dp)) { Text("📜 Historial", fontWeight = FontWeight.Bold) }
                Button(onClick = { onInforme(alumno.id) }, enabled = !estado.cargando && alumno.estado == "ACTIVO",
                    shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = MoradoD),
                    modifier = Modifier.weight(1f).heightIn(min = 46.dp)) { Text("📄 Informe papás", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

/** Pestaña «Asignar»: a quiénes, qué leer y las asignaciones activas con su avance. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeccionAsignar(
    estado: EstadoEscuela, biblioteca: EstadoBiblioteca, elegidos: MutableList<String>, tipo: String, onTipo: (String) -> Unit,
    cuento: String, onCuento: (String) -> Unit, mision: String, onMision: (String) -> Unit, onAsignar: () -> Unit,
) {
    TarjetaBlanca {
        Text("1️⃣ ¿A quiénes?", color = TintaD, fontSize = 18.sp, fontWeight = FontWeight.Black)
        val activos = estado.estudiantes.filter { it.estado == "ACTIVO" }
        if (activos.isEmpty()) Text("Primero matricula estudiantes en esta aula.", color = SuaveD)
        else {
            val todos = activos.all { it.id in elegidos }
            TextButton(onClick = { if (todos) elegidos.clear() else { elegidos.clear(); elegidos.addAll(activos.map { it.id }) } }) {
                Text(if (todos) "Quitar a todos" else "✅ Elegir a todos", color = MoradoD, fontWeight = FontWeight.Bold)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                activos.forEach { alumno ->
                    FilterChip(selected = alumno.id in elegidos, onClick = { if (alumno.id in elegidos) elegidos.remove(alumno.id) else elegidos.add(alumno.id) },
                        label = { Text("${avatarEstudiante(alumno.avatarCodigo)} ${alumno.alias}") })
                }
            }
        }
        Text("2️⃣ ¿Qué van a leer?", color = TintaD, fontSize = 18.sp, fontWeight = FontWeight.Black)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pildora("📖 Un cuento", tipo == "CUENTO") { onTipo("CUENTO") }
            Pildora("🗺️ Una misión", tipo == "MISION") { onTipo("MISION") }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (tipo == "CUENTO") {
                if (biblioteca.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (biblioteca.cuentos.isEmpty() && !biblioteca.cargando) Text("No hay cuentos publicados.", color = SuaveD)
                biblioteca.cuentos.forEach { story -> FilterChip(selected = cuento == story.versionId, onClick = { onCuento(story.versionId) }, label = { Text(tituloVisible(story.titulo)) }) }
            } else {
                val misiones = estado.misionesAsignables.filterNot { esFixtureTecnico(it.titulo) }
                if (misiones.isEmpty()) Text("No hay misiones disponibles.", color = SuaveD)
                misiones.forEach { m -> FilterChip(selected = mision == m.id, onClick = { onMision(m.id) }, label = { Text("${m.mundo} · ${tituloVisible(m.titulo)}") }) }
            }
        }
        BotonGrande("📚 Asignar a ${elegidos.size} estudiante${if (elegidos.size == 1) "" else "s"} · 7 días",
            enabled = !estado.cargando && (cuento.isNotBlank() || mision.isNotBlank()) && elegidos.isNotEmpty(), onClick = onAsignar)
    }
    if (estado.asignaciones.isNotEmpty()) {
        Text("📋 Asignaciones activas", color = TintaD, fontSize = 18.sp, fontWeight = FontWeight.Black)
        estado.asignaciones.forEach { a ->
            TarjetaBlanca {
                Text(tituloVisible(a.titulo), color = TintaD, fontSize = 16.sp, fontWeight = FontWeight.Black)
                val avance = if (a.destinatarios == 0) 0f else a.completadas.toFloat() / a.destinatarios
                LinearProgressIndicator(progress = { avance }, modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                    color = Color(0xFF2BC27A), trackColor = Color(0xFFE7E1F5))
                Text("${a.completadas} de ${a.destinatarios} terminaron · hasta el ${a.fechaLimite.substringBefore('T')}", color = SuaveD, fontSize = 13.sp)
            }
        }
    }
}

/** Pestaña «Revisar»: respuestas abiertas con comentario propio y botones de rúbrica. */
@Composable
private fun SeccionRevisar(estado: EstadoEscuela, comentarios: MutableMap<String, String>, onSugerir: (String) -> Unit, onValorar: (String, Int) -> Unit) {
    if (estado.respuestas.isEmpty()) TarjetaBlanca {
        Text("🎉 No hay respuestas pendientes de revisión.", color = TintaD, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
    estado.respuestas.forEach { r ->
        TarjetaBlanca {
            Text("${r.alias} · ${tituloVisible(r.titulo)}", color = SuaveD, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(r.enunciado, color = TintaD, fontSize = 16.sp, fontWeight = FontWeight.Black)
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(FondoD).padding(12.dp)) {
                r.contenido.values.forEach { Text("“$it”", color = TintaD, fontSize = 15.sp) }
            }
            if (r.pistasUsadas > 0) Text("💡 Usó ${r.pistasUsadas} pista${if (r.pistasUsadas == 1) "" else "s"}", color = SuaveD, fontSize = 13.sp)
            OutlinedTextField(comentarios[r.id].orEmpty(), { comentarios[r.id] = it }, label = { Text("Comentario para el estudiante") }, modifier = Modifier.fillMaxWidth())
            TextButton(enabled = !estado.cargando, onClick = { onSugerir(r.id) }) { Text("✨ Sugerir un comentario", color = MoradoD, fontWeight = FontWeight.Bold) }
            val colores = listOf(Color(0xFFF08C00), Color(0xFF2F86F0), Color(0xFF07844B))
            (1..3).forEach { nivel ->
                Button(enabled = !estado.cargando, onClick = { onValorar(r.id, nivel) }, shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = colores[nivel - 1]), modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)) {
                    Text("$nivel · ${estado.rubrica.firstOrNull { it.nivel == nivel }?.nombre ?: "Nivel $nivel"}", fontWeight = FontWeight.Bold)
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
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.DKGRAY
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        tarjetas.drop(pageIndex * 8).take(8).forEachIndexed { localIndex, tarjeta ->
            val card = bounds[localIndex]
            val left = card.left
            val top = card.top
            val cardWidth = card.width
            val cardHeight = card.height
            canvas.drawRoundRect(RectF(left, top, left + cardWidth, top + cardHeight), 10f, 10f, border)
            val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.BLACK
                typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            }
            val x = left + 14f
            val maxWidth = cardWidth - 28f
            text.textSize = 13f
            text.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            canvas.drawText("LECTOAVENTURA", x, top + 28f, text)
            text.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            text.textSize = 11f
            drawFitted(canvas, "Aula: ${tarjeta.codigoAula} · ${tarjeta.aula}", x, top + 52f, maxWidth, text)
            drawFitted(canvas, "Estudiante: ${tarjeta.alias}", x, top + 76f, maxWidth, text)
            canvas.drawText("Avatar: ${tarjeta.avatarCodigo}", x, top + 100f, text)
            text.textSize = 22f
            text.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            canvas.drawText("PIN: ${tarjeta.pin}", x, top + 138f, text)
            text.textSize = 9f
            text.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            canvas.drawText("Guarda esta tarjeta en un lugar seguro.", x, top + cardHeight - 14f, text)
        }
    }

    private fun drawFitted(
        canvas: android.graphics.Canvas,
        value: String,
        x: Float,
        y: Float,
        maxWidth: Float,
        paint: Paint,
    ) {
        val fitted = android.text.TextUtils.ellipsize(value, android.text.TextPaint(paint),
            maxWidth.coerceAtLeast(0f), android.text.TextUtils.TruncateAt.END)
        canvas.drawText(fitted.toString(), x, y, paint)
    }
}
