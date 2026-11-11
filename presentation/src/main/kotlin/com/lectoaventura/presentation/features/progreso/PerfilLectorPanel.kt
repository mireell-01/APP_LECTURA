package com.lectoaventura.presentation.features.progreso

import com.lectoaventura.presentation.components.tituloVisible
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.domain.features.progreso.EstadoProgreso
import kotlin.math.roundToInt

@Composable
fun PerfilLectorPanel(estado: EstadoProgreso, onActualizar: () -> Unit, onLeer: (String) -> Unit) {
    val ink = Color(0xFF210951)
    val violet = Color(0xFF6428F5)
    Text("Mi progreso lector", fontSize = 24.sp, fontWeight = FontWeight.Black, color = ink,
        modifier = Modifier.semantics { heading() })
    if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth(), color = violet)
    estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    TextButton(onClick = onActualizar, enabled = !estado.cargando) { Text("Actualizar mi progreso") }
    val perfil = estado.perfil ?: return
    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${perfil.lecturasCompletadas} cuentos terminados", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = ink)
            Text("${perfil.actividadesValoradas} actividades valoradas", color = ink)
            if (perfil.pendientesRevision > 0) Text("${perfil.pendientesRevision} ideas esperan revisión. Se sumarán a tus habilidades cuando sean valoradas.", color = ink)
        }
    }
    Text("Así crecen tus habilidades", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = ink)
    Text("Cada respuesta valorada ayuda a conocer tu avance. Con cinco actividades por habilidad, descubrimos tu nivel.", color = ink)
    perfil.habilidades.forEach { skill ->
        val color = if (skill.aReforzar) Color(0xFF8A4500) else violet
        Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(skill.nombre, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = ink)
                Text(skill.etiqueta, color = color, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { (skill.valor / 100).toFloat() }, modifier = Modifier.fillMaxWidth().height(10.dp), color = color, trackColor = Color(0xFFECE5FF))
                Text("${skill.valor.roundToInt()} de 100 · ${skill.itemsContados} actividades valoradas", color = ink)
                if (skill.aReforzar) Text("Vamos a practicar un poco más esta habilidad.", color = color)
            }
        }
    }
    Text("Tus próximas lecturas", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = ink,
        modifier = Modifier.semantics { heading() })
    if (perfil.recomendaciones.isEmpty()) Text("Todavía no hay nuevas lecturas para recomendarte. Puedes explorar tu biblioteca.", color = ink)
    perfil.recomendaciones.forEach { recommendation ->
        Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFE8DDFF), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tituloVisible(recommendation.titulo), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = ink)
                Text(recommendation.motivo, color = ink)
                Button(onClick = { onLeer(recommendation.versionId) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Leer este cuento") }
            }
        }
    }
}
