package com.lectoaventura.presentation.features.progreso

import com.lectoaventura.presentation.components.tituloVisible
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.domain.features.progreso.EstadoProgreso
import kotlin.math.roundToInt

private val Tinta = Color(0xFF210951)
private val Morado = Color(0xFF6428F5)

/** Color, ícono y explicación sencilla de cada habilidad lectora. */
private data class EstiloHabilidad(val emoji: String, val color: Color, val claro: Color, val que: String)

private val ESTILOS = mapOf(
    "LIT" to EstiloHabilidad("🔎", Color(0xFF1E88E5), Color(0xFFE3F0FF), "Encuentro lo que dice el texto"),
    "INF" to EstiloHabilidad("🕵️", Color(0xFF8E44EC), Color(0xFFF1E6FF), "Descubro lo que no se dice"),
    "VOC" to EstiloHabilidad("📖", Color(0xFF16A34A), Color(0xFFE2F7E9), "Entiendo palabras nuevas"),
    "CRI" to EstiloHabilidad("💭", Color(0xFFF08C00), Color(0xFFFFF0DB), "Doy mi opinión"),
    "ARG" to EstiloHabilidad("🗣️", Color(0xFFE5486B), Color(0xFFFFE6EC), "Explico mis razones"),
)

@Composable
fun PerfilLectorPanel(estado: EstadoProgreso, onActualizar: () -> Unit, onLeer: (String) -> Unit) {
    Text("🌱 Mis habilidades lectoras", fontSize = 23.sp, fontWeight = FontWeight.Black, color = Tinta,
        modifier = Modifier.semantics { heading() })
    if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Morado)
    estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error); TextButton(onClick = onActualizar) { Text("Volver a intentar") } }
    val perfil = estado.perfil ?: return
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Cifra("📚", "${perfil.lecturasCompletadas}", "cuentos terminados", Color(0xFF7C4DFF), Color(0xFFB388FF), Modifier.weight(1f))
        Cifra("✅", "${perfil.actividadesValoradas}", "actividades valoradas", Color(0xFF00A86B), Color(0xFF5FD8A4), Modifier.weight(1f))
    }
    if (perfil.pendientesRevision > 0)
        Text("📝 ${perfil.pendientesRevision} ideas esperan la revisión de tu docente.", color = Tinta, fontSize = 14.sp)
    Text("Con cinco actividades de una habilidad descubrimos tu nivel. ¡Sigue leyendo!", color = Tinta.copy(alpha = .75f), fontSize = 14.sp)
    perfil.habilidades.forEach { skill ->
        val e = ESTILOS[skill.codigo] ?: EstiloHabilidad("⭐", Morado, Color(0xFFF1E6FF), "")
        Column(Modifier.fillMaxWidth().shadow(3.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(listOf(e.claro, Color.White))).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(e.color), contentAlignment = Alignment.Center) { Text(e.emoji, fontSize = 24.sp) }
                Column(Modifier.weight(1f)) {
                    Text(skill.nombre, fontSize = 18.sp, fontWeight = FontWeight.Black, color = Tinta)
                    Text(e.que, fontSize = 13.sp, color = Tinta.copy(alpha = .7f))
                }
                Text("${skill.valor.roundToInt()}", fontSize = 26.sp, fontWeight = FontWeight.Black, color = e.color)
            }
            Box(Modifier.fillMaxWidth().height(12.dp).clip(CircleShape).background(Color.White)) {
                Box(Modifier.fillMaxWidth((skill.valor / 100).toFloat().coerceIn(0f, 1f)).fillMaxHeight().clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(e.color.copy(alpha = .6f), e.color))))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(skill.etiqueta, color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp,
                    modifier = Modifier.clip(CircleShape).background(if (skill.aReforzar) Color(0xFFF08C00) else e.color).padding(horizontal = 10.dp, vertical = 4.dp))
                Text("${skill.itemsContados} actividades", color = Tinta.copy(alpha = .7f), fontSize = 13.sp)
            }
            if (skill.aReforzar) Text("💪 Practiquemos un poco más esta habilidad.", color = Color(0xFFB45F00), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
    Text("✨ Te recomendamos leer", fontSize = 21.sp, fontWeight = FontWeight.Black, color = Tinta, modifier = Modifier.semantics { heading() })
    if (perfil.recomendaciones.isEmpty()) Text("Explora tus mundos para encontrar tu próxima aventura.", color = Tinta)
    perfil.recomendaciones.forEach { recommendation ->
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF8A5CFF), Color(0xFF5B2EEA)))).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("📖 ${tituloVisible(recommendation.titulo)}", fontSize = 19.sp, fontWeight = FontWeight.Black, color = Color.White)
            Text(recommendation.motivo, color = Color.White.copy(alpha = .9f))
            Button(onClick = { onLeer(recommendation.versionId) }, shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD447), contentColor = Tinta),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) { Text("¡Leer ahora! ›", fontWeight = FontWeight.Black) }
        }
    }
}

@Composable
private fun Cifra(emoji: String, valor: String, texto: String, c1: Color, c2: Color, modifier: Modifier) {
    Column(modifier.shadow(4.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
        .background(Brush.linearGradient(listOf(c1, c2))).padding(14.dp)) {
        Text(emoji, fontSize = 26.sp)
        Text(valor, fontSize = 30.sp, fontWeight = FontWeight.Black, color = Color.White)
        Text(texto, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}
