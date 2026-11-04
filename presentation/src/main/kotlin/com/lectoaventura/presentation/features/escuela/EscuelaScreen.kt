package com.lectoaventura.presentation.features.escuela

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ExperimentalMaterial3Api
import com.lectoaventura.domain.features.escuela.EstadoEscuela
import com.lectoaventura.domain.features.escuela.InstitucionDocente
import com.lectoaventura.domain.features.escuela.ConsentimientoInstitucional
import com.lectoaventura.domain.features.biblioteca.EstadoBiblioteca
import androidx.compose.runtime.mutableStateListOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EscuelaScreen(estado: EstadoEscuela, onCargar: () -> Unit, onDetalle: (String) -> Unit,
                  onCrear: (InstitucionDocente?, ConsentimientoInstitucional?, String, Int, Int) -> Unit,
                  onMatricular: (String, String, Int, Int, String) -> Unit,
                  biblioteca: EstadoBiblioteca, onAsignar: (String, String, String, List<String>) -> Unit,
                  onValorar: (String, Int, String, String) -> Unit, onSalir: () -> Unit) {
    var aulaId by remember { mutableStateOf("") }; var nombre by remember { mutableStateOf("") }
    var alias by remember { mutableStateOf("") }; var pin by remember { mutableStateOf("") }
    var comentario by remember { mutableStateOf("") }; var grado by remember { mutableIntStateOf(1) }
    var nacimiento by remember { mutableIntStateOf(2018) }; var mes by remember { mutableIntStateOf(1) }
    var institucionIndex by remember { mutableIntStateOf(0) }
    var selectedStory by remember { mutableStateOf("") }
    val selectedStudents = remember { mutableStateListOf<String>() }
    LaunchedEffect(aulaId) { selectedStudents.clear(); selectedStory = "" }
    LaunchedEffect(Unit) { onCargar() }
    Scaffold(topBar = { TopAppBar(title = { Text("Panel docente") }, actions = { TextButton(onClick = onSalir) { Text("Salir") } }) }) { inset ->
        Column(Modifier.padding(inset).fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Aulas y seguimiento", style = MaterialTheme.typography.headlineSmall)
            Text("Administra el aula, revisa respuestas abiertas y acompaña el progreso lector.")
            if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            estado.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Crear aula", style = MaterialTheme.typography.titleMedium)
                if (estado.instituciones.isEmpty() || estado.consentimientos.isEmpty()) Text("Tu cuenta aún no está vinculada a una institución con autorización vigente. Un administrador debe completar ese vínculo antes de crear un aula.")
                else {
                    val inst = estado.instituciones.getOrNull(institucionIndex.coerceAtMost(estado.instituciones.lastIndex))
                    val consent = estado.consentimientos.firstOrNull { it.institucionId == inst?.id }
                    Text("Institución: ${inst?.nombre ?: "—"}")
                    OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre del aula") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { (1..6).forEach { n -> FilterChip(selected = grado == n, onClick = { grado = n }, label = { Text("$n°") }) } }
                    Button(enabled = !estado.cargando && nombre.isNotBlank(), onClick = { onCrear(inst, consent, nombre, grado, 2026) }) { Text("Crear aula") }
                }
            } }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Text("Mis aulas", style = MaterialTheme.typography.titleLarge); TextButton(onClick = onCargar) { Text("Actualizar") } }
            estado.aulas.forEach { aula ->
                Card(onClick = { aulaId = aula.id; onDetalle(aula.id) }, modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(aula.nombre, style = MaterialTheme.typography.titleMedium); Text("${aula.institucion} · ${aula.grado}° · ${aula.anioLectivo}")
                    Text("Código ${aula.codigo} · ${aula.estudiantes} estudiantes")
                } }
            }
            if (aulaId.isNotBlank()) {
                val aulaSeleccionada = estado.aulas.firstOrNull { it.id == aulaId }
                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Matricular estudiante", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(alias, { alias = it }, label = { Text("Alias del estudiante") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(nacimiento.toString(), { it.toIntOrNull()?.let { n -> nacimiento = n } }, label = { Text("Año de nacimiento") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(mes.toString(), { it.toIntOrNull()?.let { n -> mes = n } }, label = { Text("Mes") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(pin, { pin = it.filter(Char::isDigit).take(4) }, label = { Text("PIN") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Button(enabled = aulaSeleccionada?.estado == "ACTIVA" && !estado.cargando, onClick = { onMatricular(aulaId, alias, nacimiento, mes, pin) }) { Text("Matricular") }
                } }
                Text("Estudiantes", style = MaterialTheme.typography.titleLarge)
                estado.estudiantes.forEach { alumno -> Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(14.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = alumno.id in selectedStudents, onCheckedChange = { checked -> if (checked) selectedStudents.add(alumno.id) else selectedStudents.remove(alumno.id) })
                    Column {
                    Text(alumno.alias, style = MaterialTheme.typography.titleMedium)
                    Text(alumno.habilidades.joinToString(" · ") { "${it.nombre}: ${it.etiqueta}" })
                    if (alumno.pendientesRevision > 0) Text("${alumno.pendientesRevision} respuestas por revisar")
                    }
                } } }
                if (estado.asignaciones.isNotEmpty()) {
                    Text("Lecturas asignadas", style = MaterialTheme.typography.titleLarge)
                    estado.asignaciones.forEach { assignment -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(assignment.titulo, style = MaterialTheme.typography.titleMedium)
                        Text("Completadas: ${assignment.completadas}/${assignment.destinatarios}")
                        Text("Fecha límite: ${assignment.fechaLimite.substringBefore('T')}")
                        Text("Estado: ${assignment.estado}")
                    } } }
                }
                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Asignar una lectura", style = MaterialTheme.typography.titleMedium)
                    Text("Selecciona estudiantes arriba y una lectura publicada. La fecha límite será dentro de siete días.")
                    if (biblioteca.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
                    if (biblioteca.cuentos.isEmpty() && !biblioteca.cargando) Text("No hay lecturas publicadas disponibles.")
                    biblioteca.cuentos.forEach { story -> FilterChip(selected = selectedStory == story.versionId, onClick = { selectedStory = story.versionId }, label = { Text(story.titulo) }) }
                    Button(enabled = !estado.cargando && aulaId.isNotBlank() && selectedStory.isNotBlank() && selectedStudents.isNotEmpty(), onClick = {
                        val story = biblioteca.cuentos.firstOrNull { it.versionId == selectedStory } ?: return@Button
                        onAsignar(aulaId, story.versionId, story.titulo, selectedStudents.toList())
                    }) { Text("Asignar a ${selectedStudents.size} estudiantes") }
                } }
                Text("Respuestas abiertas", style = MaterialTheme.typography.titleLarge)
                if (estado.respuestas.isEmpty()) Text("No hay respuestas pendientes de revisión.")
                estado.respuestas.forEach { r -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${r.alias} · ${r.titulo}", style = MaterialTheme.typography.titleMedium); Text(r.enunciado)
                    r.contenido.values.forEach { Text(it) }; if (r.pistasUsadas > 0) Text("Pistas usadas: ${r.pistasUsadas}")
                    OutlinedTextField(comentario, { comentario = it }, label = { Text("Comentario para el estudiante") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { (1..3).forEach { level -> Button(enabled = !estado.cargando, onClick = { onValorar(r.id, level, comentario, aulaId) }) { Text("${level}: ${estado.rubrica.firstOrNull { it.nivel == level }?.nombre ?: "Nivel"}") } } }
                } } }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
