package com.lectoaventura.presentation.features.escuela

import com.lectoaventura.presentation.components.BotonVerClave
import com.lectoaventura.presentation.features.iam.screens.avatarEstudiante
import com.lectoaventura.presentation.components.transformacionClave
import com.lectoaventura.presentation.components.esFixtureTecnico
import com.lectoaventura.presentation.components.tituloVisible
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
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

@OptIn(ExperimentalMaterial3Api::class)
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
                  onSalir: () -> Unit) {
    var confirmarArchivo by remember { mutableStateOf<String?>(null) }
    confirmarArchivo?.let { id ->
        AlertDialog(onDismissRequest = { confirmarArchivo = null },
            title = { Text("¿Archivar esta aula?") },
            text = { Text("El aula dejará de aparecer en tu lista y quedará de solo lectura. Sus estudiantes ya no podrán entrar con este código.") },
            confirmButton = { TextButton(onClick = { confirmarArchivo = null; onArchivarAula(id) }) { Text("Archivar") } },
            dismissButton = { TextButton(onClick = { confirmarArchivo = null }) { Text("Cancelar") } })
    }
    var autorizaInstitucion by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var errorImpresion by remember { mutableStateOf<String?>(null) }
    var aulaId by remember { mutableStateOf("") }; var nombre by remember { mutableStateOf("") }
    var alias by remember { mutableStateOf("") }; var pin by remember { mutableStateOf("") }
    var verPin by remember { mutableStateOf(false) }
    var comentario by remember { mutableStateOf("") }; var grado by remember { mutableIntStateOf(1) }
    var nacimiento by remember { mutableIntStateOf(2018) }; var mes by remember { mutableIntStateOf(1) }
    var anioTexto by remember { mutableStateOf("2018") }; var mesTexto by remember { mutableStateOf("1") }
    var avatarNuevo by remember { mutableStateOf("BUHO") }
    var institucionIndex by remember { mutableIntStateOf(0) }
    var errorCsv by remember { mutableStateOf<String?>(null) }
    var selectedStory by remember { mutableStateOf("") }
    var selectedMission by remember { mutableStateOf("") }
    val selectedStudents = remember { mutableStateListOf<String>() }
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
    Scaffold(topBar = { TopAppBar(title = { Text("Panel docente") }, actions = { TextButton(onClick = onSalir) { Text("Salir") } }) }) { inset ->
        Column(Modifier.padding(inset).fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Aulas y seguimiento", style = MaterialTheme.typography.headlineSmall)
            Text("Administra el aula, revisa respuestas abiertas y acompaña el progreso lector.")
            if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            estado.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            if (estado.tarjetasAcceso.isNotEmpty()) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Tarjetas de acceso listas (${estado.tarjetasAcceso.size})", style = MaterialTheme.typography.titleMedium)
                        Text("El PIN solo aparece en el PDF de impresión. Se conserva en memoria hasta imprimirlo o descartarlo.")
                        errorImpresion?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        Button(enabled = !estado.cargando, onClick = {
                            errorImpresion = null
                            runCatching {
                                val printManager = context.getSystemService(android.content.Context.PRINT_SERVICE) as android.print.PrintManager
                                printManager.print(
                                    "Tarjetas de acceso LectoAventura",
                                    TarjetasAccesoPrintAdapter(context, estado.tarjetasAcceso, onLimpiarTarjetas),
                                    android.print.PrintAttributes.Builder()
                                        .setMediaSize(android.print.PrintAttributes.MediaSize.ISO_A4)
                                        .setResolution(android.print.PrintAttributes.Resolution("lectoaventura", "LectoAventura", 300, 300))
                                        .setColorMode(android.print.PrintAttributes.COLOR_MODE_COLOR)
                                        .setMinMargins(android.print.PrintAttributes.Margins(250, 250, 250, 250))
                                        .build(),
                                )
                            }.onFailure { errorImpresion = "No se pudo preparar el PDF. Vuelve a intentarlo o descarta estas tarjetas." }
                        }) { Text("Preparar PDF A4 · ${estado.tarjetasAcceso.size} tarjetas") }
                        TextButton(onClick = { onLimpiarTarjetas(); errorImpresion = null }) { Text("Descartar PIN guardado en memoria") }
                    }
                }
            }
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Crear aula", style = MaterialTheme.typography.titleMedium)
                if (estado.instituciones.isEmpty()) {
                    // Paso 1: la docente se registra sola; el administrador confirma su colegio (protege a los niños).
                    Text("✅ Tu cuenta docente ya está creada.", fontWeight = FontWeight.Bold)
                    Text("Para cuidar los datos de los niños, el administrador de LectoAventura debe vincularte con tu colegio antes de crear aulas. Dale tu correo; cuando te vincule, toca «Comprobar de nuevo».")
                    OutlinedButton(onClick = onCargar, enabled = !estado.cargando) { Text("Comprobar de nuevo") }
                } else if (estado.consentimientos.isEmpty()) {
                    // Paso 2: con el colegio vinculado, la docente registra la autorización institucional.
                    val inst = estado.instituciones.getOrNull(institucionIndex.coerceAtMost(estado.instituciones.lastIndex))
                    Text("Tu colegio: ${inst?.nombre ?: "—"}", fontWeight = FontWeight.Bold)
                    Text("Último paso: registra que tu institución autorizó el uso de LectoAventura con sus estudiantes.")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = autorizaInstitucion, onCheckedChange = { autorizaInstitucion = it })
                        Text("Confirmo que mi institución autorizó el tratamiento de los datos de sus estudiantes.")
                    }
                    Button(onClick = { inst?.let { onAutorizarInstitucion(it.id) } }, enabled = autorizaInstitucion && inst != null,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Registrar autorización") }
                    mensajeAutorizacion?.let { Text(it) }
                } else {
                    val inst = estado.instituciones.getOrNull(institucionIndex.coerceAtMost(estado.instituciones.lastIndex))
                    val consent = estado.consentimientos.firstOrNull { it.institucionId == inst?.id }
                    Text("Institución: ${inst?.nombre ?: "—"}")
                    OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre del aula") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { (1..6).forEach { n -> FilterChip(selected = grado == n, onClick = { grado = n }, label = { Text("$n°") }) } }
                    Button(enabled = !estado.cargando && nombre.isNotBlank(), onClick = { onCrear(inst, consent, nombre.trim(), grado, 2026); nombre = "" },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Crear aula") }
                    // El aviso queda junto al botón para que se vea que el aula ya se creó.
                    estado.mensaje?.takeIf { it.startsWith("Aula creada") }?.let { Text("✅ $it. Tócala en «Mis aulas» para matricular.", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
                }
            } }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Text("Mis aulas", style = MaterialTheme.typography.titleLarge); TextButton(onClick = onCargar) { Text("Actualizar") } }
            // Con una sola aula se elige sola; con varias, se indica que hay que tocar una.
            val aulasActivas = estado.aulas.filter { it.estado == "ACTIVA" }
            LaunchedEffect(aulasActivas.map { it.id }) {
                if (aulaId.isNotBlank() && aulasActivas.none { it.id == aulaId }) aulaId = ""
                if (aulaId.isBlank() && aulasActivas.size == 1) { aulaId = aulasActivas.first().id; onDetalle(aulaId) }
            }
            if (aulasActivas.size > 1 && aulaId.isBlank()) Text("👇 Toca un aula para matricular estudiantes y ver su avance.")
            val archivadas = estado.aulas.size - aulasActivas.size
            if (archivadas > 0) Text("🗄️ $archivadas ${if (archivadas == 1) "aula archivada" else "aulas archivadas"}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            aulasActivas.forEach { aula ->
                val elegida = aula.id == aulaId
                Card(onClick = { aulaId = aula.id; onDetalle(aula.id) }, modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = if (elegida) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text((if (elegida) "✅ " else "") + aula.nombre, style = MaterialTheme.typography.titleMedium); Text("${aula.institucion} · ${aula.grado}° · ${aula.anioLectivo}")
                        Text("Código ${aula.codigo} · ${aula.estudiantes} estudiantes")
                    }
                }
            }
            if (aulaId.isNotBlank()) {
                val aulaSeleccionada = estado.aulas.firstOrNull { it.id == aulaId }
                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Matricular estudiante en «${aulaSeleccionada?.nombre.orEmpty()}»", style = MaterialTheme.typography.titleMedium)
                    aulaSeleccionada?.let {
                        Text("Código del aula: ${it.codigo}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                        Text("Cada niño entra con «🏫 Entrar con el código de mi aula», este código, su avatar y su PIN.")
                    }
                    OutlinedTextField(alias, { alias = it.take(60) }, label = { Text("Alias del estudiante (sin apellidos)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(anioTexto, { v -> anioTexto = v.filter(Char::isDigit).take(4); anioTexto.toIntOrNull()?.let { nacimiento = it } },
                            label = { Text("Año de nacimiento") }, modifier = Modifier.weight(1.4f), singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(mesTexto, { v -> mesTexto = v.filter(Char::isDigit).take(2); mesTexto.toIntOrNull()?.let { mes = it } },
                            label = { Text("Mes (1-12)") }, modifier = Modifier.weight(1f), singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    }
                    OutlinedTextField(pin, { pin = it.filter(Char::isDigit).take(4) }, label = { Text("PIN de 4 números") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                        visualTransformation = transformacionClave(verPin), trailingIcon = { BotonVerClave(verPin) { verPin = !verPin } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        supportingText = { Text("Evita 1111, 1234 y el año de nacimiento.") })
                    Text("Elige su avatar")
                    listOf("BUHO", "ZORRO", "CONEJO", "OSO", "GATO", "COLIBRI").chunked(3).forEach { fila ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            fila.forEach { codigo ->
                                FilterChip(selected = avatarNuevo == codigo, onClick = { avatarNuevo = codigo },
                                    label = { Text(avatarEstudiante(codigo) + " " + codigo.lowercase().replaceFirstChar { it.uppercase() }) })
                            }
                        }
                    }
                    Button(enabled = aulaSeleccionada?.estado == "ACTIVA" && !estado.cargando && alias.isNotBlank() && pin.length == 4,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        onClick = { onMatricular(aulaId, alias, nacimiento, mes, pin, avatarNuevo); alias = ""; pin = "" }) { Text("Matricular") }
                    if (aulaSeleccionada?.estado == "ACTIVA") TextButton(onClick = { confirmarArchivo = aulaId }, enabled = !estado.cargando) {
                        Text("🗄️ Archivar esta aula (por ejemplo, si la creaste por error)")
                    }
                    estado.error?.let { Text("⚠️ $it", color = MaterialTheme.colorScheme.error) }
                    estado.mensaje?.takeIf { !it.startsWith("Aula creada") }?.let { Text("✅ $it", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
                } }
                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Matrícula masiva desde CSV", style = MaterialTheme.typography.titleMedium)
                    Text("CSV UTF-8 de hasta 60 filas. Encabezados: alias, anioNacimiento, mesNacimiento, avatarCodigo. Si el avatar queda vacío se usará BUHO; se generará un PIN seguro para la tarjeta impresa.")
                    Text("Ejemplo: alias,anioNacimiento,mesNacimiento,avatarCodigo · Luna,2018,4,BUHO")
                    errorCsv?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Button(enabled = aulaSeleccionada?.estado == "ACTIVA" && !estado.cargando, onClick = {
                        csvPicker.launch(arrayOf("text/csv", "text/comma-separated-values", "application/vnd.ms-excel", "text/plain", "*/*"))
                    }) { Text("Seleccionar archivo CSV") }
                    estado.informeImportacion?.let { informe ->
                        Text("Importación: ${informe.creados} estudiantes matriculados; ${informe.rechazadas.size} filas rechazadas.")
                        informe.rechazadas.forEach { fila ->
                            Text("Fila ${fila.fila}${if (fila.alias.isBlank()) "" else " · ${fila.alias}"}: ${fila.motivo}")
                        }
                    }
                } }
                panelAsistente(aulaId)
                Text("Desempeño por habilidad · niveles CNEB", style = MaterialTheme.typography.titleLarge)
                Text("C: en inicio · B: en proceso · A: logrado · AD: destacado · —: sin datos")
                val ordenHabilidades = listOf("LIT", "INF", "VOC", "CRI", "ARG")
                estado.estudiantes.forEach { alumno -> Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Checkbox(
                                checked = alumno.id in selectedStudents,
                                enabled = alumno.estado == "ACTIVO",
                                onCheckedChange = { checked -> if (checked) selectedStudents.add(alumno.id) else selectedStudents.remove(alumno.id) },
                            )
                            Column(Modifier.weight(1f)) {
                                Text(alumno.alias, style = MaterialTheme.typography.titleMedium)
                                if (alumno.pendientesRevision > 0) Text("${alumno.pendientesRevision} respuestas por revisar")
                            }
                            TextButton(enabled = !estado.cargando && alumno.estado == "ACTIVO", onClick = { onVerHistorial(aulaId, alumno.id) }) { Text("Ver historial") }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            ordenHabilidades.forEach { codigo ->
                                val habilidad = alumno.habilidades.firstOrNull { it.codigo == codigo }
                                val nivel = habilidad?.nivel
                                val fondo = when (nivel) {
                                    "C" -> MaterialTheme.colorScheme.errorContainer
                                    "B" -> MaterialTheme.colorScheme.tertiaryContainer
                                    "A" -> MaterialTheme.colorScheme.secondaryContainer
                                    "AD" -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                                val texto = when (nivel) {
                                    "C" -> MaterialTheme.colorScheme.onErrorContainer
                                    "B" -> MaterialTheme.colorScheme.onTertiaryContainer
                                    "A" -> MaterialTheme.colorScheme.onSecondaryContainer
                                    "AD" -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                Surface(
                                    modifier = Modifier.weight(1f).semantics {
                                        contentDescription = "${alumno.alias}, ${habilidad?.nombre ?: codigo}: ${habilidad?.etiqueta ?: "sin datos"}."
                                    },
                                    color = fondo,
                                    contentColor = texto,
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Column(Modifier.padding(vertical = 5.dp, horizontal = 2.dp), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                                        Text(codigo, style = MaterialTheme.typography.labelSmall)
                                        Text(nivel ?: "—", style = MaterialTheme.typography.labelMedium)
                                        Text(if (habilidad != null && habilidad.itemsContados > 0) "${habilidad.valor.toInt()}%" else "Sin datos", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                } }
                estado.detalleEstudiante?.let { historial ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Historial de ${historial.alias}", style = MaterialTheme.typography.titleLarge)
                            Text("Últimas ${historial.sesiones.size} sesiones, hasta 20")
                            if (historial.sesiones.isEmpty()) Text("Este estudiante todavía no tiene sesiones de lectura.")
                            historial.sesiones.forEach { sesion ->
                                Card(Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(tituloVisible(sesion.titulo), style = MaterialTheme.typography.titleSmall)
                                        Text("${sesion.iniciadaEn.substringBefore('T')} · ${sesion.estado}")
                                        Text("${sesion.cantidadRespuestas} respuestas · aciertos sin pistas: ${sesion.tasaAciertoSinPista?.let { "${it}%" } ?: "sin datos"} · pistas: ${sesion.pistasUsadas}")
                                        sesion.respuestas.forEach { respuesta ->
                                            Text("${respuesta.habilidad} · ${respuesta.enunciado}", style = MaterialTheme.typography.bodyMedium)
                                            Text(when (respuesta.correcta) {
                                                true -> "Respuesta correcta"
                                                false -> "Respuesta incorrecta"
                                                null -> "Pendiente de revisión"
                                            })
                                            Text("Pistas usadas: ${respuesta.pistasUsadas}")
                                            if (respuesta.evidencias.isNotEmpty()) Text("Evidencia seleccionada: ${respuesta.evidencias.joinToString(" · ")}")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (estado.asignaciones.isNotEmpty()) {
                    Text("Lecturas y misiones asignadas", style = MaterialTheme.typography.titleLarge)
                    estado.asignaciones.forEach { assignment -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(tituloVisible(assignment.titulo), style = MaterialTheme.typography.titleMedium)
                        Text("Completadas: ${assignment.completadas}/${assignment.destinatarios}")
                        Text("Fecha límite: ${assignment.fechaLimite.substringBefore('T')}")
                        Text("Estado: ${assignment.estado}")
                    } } }
                }
                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Asignar una lectura o misión", style = MaterialTheme.typography.titleMedium)
                    Text("Selecciona estudiantes arriba y contenido publicado. La fecha límite será dentro de siete días.")
                    if (biblioteca.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
                    if (biblioteca.cuentos.isEmpty() && !biblioteca.cargando) Text("No hay lecturas publicadas disponibles.")
                    Text("Lecturas")
                    biblioteca.cuentos.forEach { story -> FilterChip(selected = selectedStory == story.versionId, onClick = { selectedStory = story.versionId; selectedMission = "" }, label = { Text(tituloVisible(story.titulo)) }) }
                    Text("Misiones")
                    if (estado.misionesAsignables.isEmpty()) Text("No hay misiones con cuentos publicados disponibles.")
                    estado.misionesAsignables.filterNot { esFixtureTecnico(it.titulo) }.forEach { mission -> FilterChip(selected = selectedMission == mission.id, onClick = { selectedMission = mission.id; selectedStory = "" }, label = { Text("${mission.mundo} · ${tituloVisible(mission.titulo)}") }) }
                    Button(enabled = !estado.cargando && aulaId.isNotBlank() && (selectedStory.isNotBlank() || selectedMission.isNotBlank()) && selectedStudents.isNotEmpty(), onClick = {
                        if (selectedMission.isNotBlank()) {
                            val mission = estado.misionesAsignables.firstOrNull { it.id == selectedMission } ?: return@Button
                            onAsignarMision(aulaId, mission.id, "Misión · ${tituloVisible(mission.titulo)}", selectedStudents.toList())
                        } else {
                            val story = biblioteca.cuentos.firstOrNull { it.versionId == selectedStory } ?: return@Button
                            onAsignar(aulaId, story.versionId, tituloVisible(story.titulo), selectedStudents.toList())
                        }
                    }) { Text("Asignar a ${selectedStudents.size} estudiantes") }
                } }
                Text("Respuestas abiertas", style = MaterialTheme.typography.titleLarge)
                if (estado.respuestas.isEmpty()) Text("No hay respuestas pendientes de revisión.")
                estado.respuestas.forEach { r -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${r.alias} · ${tituloVisible(r.titulo)}", style = MaterialTheme.typography.titleMedium); Text(r.enunciado)
                    r.contenido.values.forEach { Text(it) }; if (r.pistasUsadas > 0) Text("Pistas usadas: ${r.pistasUsadas}")
                    OutlinedTextField(comentario, { comentario = it }, label = { Text("Comentario para el estudiante") }, modifier = Modifier.fillMaxWidth())
                    TextButton(enabled = !estado.cargando, onClick = { onSugerirComentario(r.id) { comentario = it } }) { Text("✨ Sugerir un comentario (borrador para revisar)") }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { (1..3).forEach { level -> Button(enabled = !estado.cargando, onClick = { onValorar(r.id, level, comentario, aulaId) }) { Text("${level}: ${estado.rubrica.firstOrNull { it.nivel == level }?.nombre ?: "Nivel"}") } } }
                } } }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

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
