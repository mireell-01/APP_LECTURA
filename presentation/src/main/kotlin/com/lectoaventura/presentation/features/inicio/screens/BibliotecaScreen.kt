package com.lectoaventura.presentation.features.inicio.screens

import com.lectoaventura.presentation.components.BotonJuego
import com.lectoaventura.presentation.components.tituloVisible
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.domain.features.biblioteca.CuentoBiblioteca
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import java.net.HttpURLConnection
import java.net.URL

private val LibraryInk = Color(0xFF210951)
private val LibraryViolet = Color(0xFF6428F5)
private val LibraryMuted = Color(0xFF8065B0)

@Composable
fun BibliotecaScreen(
    cuentos: List<CuentoBiblioteca>, cargando: Boolean, error: String?,
    onReintentar: () -> Unit, onAbrir: (CuentoBiblioteca) -> Unit,
) {
    // Filtros en el propio teléfono: cada chip muestra cuántos cuentos hay y los vacíos no se pueden elegir.
    var edad by rememberSaveable { mutableStateOf<String?>(null) }
    var dificultad by rememberSaveable { mutableStateOf<Int?>(null) }
    val conDificultad = cuentos.filter { dificultad == null || it.dificultad == dificultad }
    val conEdad = cuentos.filter { edad == null || it.rangoEdad == edad }
    val visibles = conEdad.filter { dificultad == null || it.dificultad == dificultad }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("🎂 Para mi edad", color = LibraryInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(null to "Todas", "R1" to "6–7 años", "R2" to "8–9 años", "R3" to "10–12 años").forEach { (value, label) ->
                val total = conDificultad.count { value == null || it.rangoEdad == value }
                ChipFiltro(label, total, edad == value) { edad = value }
            }
        }
        Text("⭐ Nivel de reto", color = LibraryInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (listOf(null) + (1..5).map { it as Int? }).forEach { value ->
                val total = conEdad.count { value == null || it.dificultad == value }
                ChipFiltro(value?.let { "★".repeat(it) } ?: "Todas", total, dificultad == value) { dificultad = value }
            }
        }
        if (cuentos.isNotEmpty()) Text(
            if (visibles.size == 1) "1 cuento para leer" else "${visibles.size} cuentos para leer",
            color = LibraryViolet, fontWeight = FontWeight.Black, fontSize = 15.sp,
        )
        when {
            cargando && cuentos.isEmpty() -> Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = LibraryViolet) }
            error != null && cuentos.isEmpty() -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("No pudimos cargar los cuentos. Comprueba tu conexión e inténtalo de nuevo.", color = LibraryMuted)
                TextButton(onClick = onReintentar) { Text("Volver a intentar") }
            }
            cuentos.isEmpty() -> Text("Todavía no hay cuentos publicados. Vuelve pronto.", color = LibraryMuted)
            visibles.isEmpty() -> TextButton(onClick = { edad = null; dificultad = null }) { Text("No hay cuentos con esa combinación. Ver todos") }
            else -> visibles.forEach { cuento ->
                val (tipoEmoji, tipoNombre) = tipoDeTexto(cuento.tipoTexto)
                // Tarjeta grande: la ilustración completa arriba (se ve a los personajes) y los datos abajo.
                Card(onClick = { onAbrir(cuento) }, shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
                    Column {
                        Box {
                            RemoteLibraryImage(cuento.portada, "Portada: ${tituloVisible(cuento.titulo)}", Modifier.fillMaxWidth().aspectRatio(1.5f),
                                emojiRespaldo = tipoEmoji, escala = ContentScale.Crop)
                            Text("$tipoEmoji $tipoNombre", color = LibraryViolet, fontSize = 13.sp, fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(10.dp).clip(CircleShape).background(Color.White.copy(alpha = .92f)).padding(horizontal = 12.dp, vertical = 5.dp))
                        }
                        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(tituloVisible(cuento.titulo), color = LibraryInk, fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.Black,
                                maxLines = 2, overflow = TextOverflow.Ellipsis)
                            // Dos fichas alineadas: el valor que enseña y el nivel de reto en estrellas.
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                cuento.valor?.let {
                                    Text("💛 ${cuento.valorEmoji.orEmpty()} $it", color = Color(0xFFB8304F), fontSize = 13.sp, fontWeight = FontWeight.Black,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false).clip(CircleShape).background(Color(0xFFFFE6EC)).padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                                val nivel = cuento.dificultad.coerceIn(1, 5)
                                Row(Modifier.clip(CircleShape).background(Color(0xFFFFF4CC)).padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Reto", color = Color(0xFF9A6700), fontSize = 13.sp, lineHeight = 14.sp, fontWeight = FontWeight.Black)
                                    com.lectoaventura.presentation.components.Estrellas(nivel, tamano = 15.dp)
                                }
                            }
                            BotonJuego(onClick = { onAbrir(cuento) }, modifier = Modifier.fillMaxWidth(), alto = 46.dp, tamanoTexto = 17) { Text("📖 ¡A leer!") }
                        }
                    }
                }
            }
        }
        if (cargando && cuentos.isNotEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth(), color = LibraryViolet)
    }
}

@Composable
fun LecturaBiblioteca(cuento: CuentoBiblioteca?, cargando: Boolean, error: String?, onVolver: () -> Unit, reintentar: () -> Unit) {
    if (cargando && cuento == null) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = LibraryViolet) }; return }
    if (cuento == null) { Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { TextButton(onClick=onVolver) { Text("‹ Volver a la biblioteca") }; Text(error ?: "No se pudo abrir el cuento.", color=LibraryMuted); TextButton(onClick=reintentar){Text("Volver a intentar")} }; return }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=20.dp, vertical=12.dp), verticalArrangement=Arrangement.spacedBy(16.dp)) {
        TextButton(onClick=onVolver) { Text("‹ Volver a la biblioteca") }
        Text(tituloVisible(cuento.titulo), color=LibraryInk, fontSize=28.sp, lineHeight=33.sp, fontWeight=FontWeight.Black)
        Text("${tipoDeTexto(cuento.tipoTexto).let { "${it.first} ${it.second}" }} · Por ${cuento.autor}", color=LibraryMuted, fontSize=15.sp)
        cuento.imagenes.forEach { image -> RemoteLibraryImage(image.url, image.textoAlternativo, Modifier.fillMaxWidth().heightIn(max=360.dp).clip(RoundedCornerShape(22.dp))) }
        cuento.parrafos.forEach { Text(it, color=LibraryInk, fontSize=20.sp, lineHeight=31.sp) }
        Text("Fin de la historia ✨", color=LibraryViolet, fontSize=18.sp, fontWeight=FontWeight.Bold)
        if (error != null) Text(error, color=LibraryMuted)
    }
}

/** Portadas ya descargadas: al volver a la lista no se descargan otra vez. */
private object CachePortadas {
    private val cache = object : android.util.LruCache<String, androidx.compose.ui.graphics.ImageBitmap>(8 * 1024 * 1024) {
        override fun sizeOf(key: String, value: androidx.compose.ui.graphics.ImageBitmap) = value.width * value.height * 4
    }
    /** Pocas descargas a la vez: con 19 portadas juntas la conexión del celular se saturaba y varias fallaban. */
    val turnos = Semaphore(3)
    fun get(url: String) = cache.get(url)
    fun put(url: String, imagen: androidx.compose.ui.graphics.ImageBitmap) { cache.put(url, imagen) }
}

private fun descargarImagen(url: String): androidx.compose.ui.graphics.ImageBitmap? {
    val connection = (URL(url).openConnection() as HttpURLConnection).apply { connectTimeout = 8000; readTimeout = 15000; instanceFollowRedirects = false }
    try {
        if (connection.responseCode != 200) return null
        val bytes = connection.inputStream.use { input ->
            val out = java.io.ByteArrayOutputStream(); val buffer = ByteArray(8192); var total = 0
            while (true) { val n = input.read(buffer); if (n < 0) break; total += n; require(total <= 2_000_000); out.write(buffer, 0, n) }
            out.toByteArray()
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } finally { connection.disconnect() }
}

@Composable
internal fun RemoteLibraryImage(url:String?, description:String, modifier:Modifier=Modifier, emojiRespaldo: String = "📖", escala: ContentScale = ContentScale.Fit) {
    var bitmap by remember(url) { mutableStateOf(url?.let(CachePortadas::get)) }
    var retry by remember(url) { mutableIntStateOf(0) }
    var fallo by remember(url) { mutableStateOf(false) }
    LaunchedEffect(url, retry) {
        if (url.isNullOrBlank() || bitmap != null) return@LaunchedEffect
        fallo = false
        // Hasta 3 intentos, esperando un poco más cada vez.
        for (intento in 0 until 3) {
            val imagen = CachePortadas.turnos.withPermit { withContext(Dispatchers.IO) { runCatching { descargarImagen(url) }.getOrNull() } }
            if (imagen != null) { CachePortadas.put(url, imagen); bitmap = imagen; return@LaunchedEffect }
            delay(700L * (intento + 1))
        }
        fallo = true
    }
    Box(modifier.background(Brush.linearGradient(listOf(Color(0xFFE5DCFF), Color(0xFFFFE6EC), Color(0xFFD8F7EF)))), contentAlignment = Alignment.Center) {
        bitmap?.let { Image(it, contentDescription = description, modifier = Modifier.fillMaxSize(), contentScale = escala) }
            ?: Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(emojiRespaldo, fontSize = 40.sp)
                if (fallo) Text("↻", color = LibraryViolet, fontSize = 22.sp, fontWeight = FontWeight.Black,
                    modifier = Modifier.clip(CircleShape).clickable { retry++ }.padding(horizontal = 10.dp))
                else if (!url.isNullOrBlank()) CircularProgressIndicator(Modifier.size(22.dp), color = LibraryViolet, strokeWidth = 2.dp)
            }
    }
}

@Composable
private fun ChipFiltro(texto: String, total: Int, elegido: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = elegido, onClick = onClick, enabled = total > 0 || elegido,
        label = { Text("$texto · $total", fontWeight = if (elegido) FontWeight.Black else FontWeight.Medium) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = LibraryViolet, selectedLabelColor = Color.White,
            containerColor = Color.White, labelColor = LibraryInk,
        ),
    )
}


/** Tipo de texto en palabras de niño, con su dibujito. */
internal fun tipoDeTexto(tipo: String): Pair<String, String> = when (tipo.uppercase()) {
    "POEMA" -> "🎵" to "Poema"
    "INSTRUCTIVO" -> "🛠️" to "Instructivo"
    "ANUNCIO", "AFICHE" -> "📣" to "Anuncio"
    "NOTICIA" -> "📰" to "Noticia"
    "CARTA" -> "✉️" to "Carta"
    "FABULA", "FÁBULA" -> "🦊" to "Fábula"
    "LEYENDA" -> "🌙" to "Leyenda"
    else -> "📖" to "Cuento"
}
