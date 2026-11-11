package com.lectoaventura.presentation.features.inicio.screens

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
        Text("Lecturas por edad", color = LibraryInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(null to "Todas", "R1" to "6–7 años", "R2" to "8–9 años", "R3" to "10–12 años").forEach { (value, label) ->
                val total = conDificultad.count { value == null || it.rangoEdad == value }
                ChipFiltro(label, total, edad == value) { edad = value }
            }
        }
        Text("Dificultad", color = LibraryInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
                Card(onClick = { onAbrir(cuento) }, shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        RemoteLibraryImage(cuento.portada, "Portada: ${tituloVisible(cuento.titulo)}", Modifier.width(108.dp).height(140.dp).clip(RoundedCornerShape(16.dp)))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(tituloVisible(cuento.titulo), color = LibraryInk, fontSize = 19.sp, lineHeight = 23.sp, fontWeight = FontWeight.Black)
                            Text(cuento.tematica, color = LibraryViolet, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("${labelEdad(cuento.rangoEdad)} · Dificultad ${cuento.dificultad}", color = LibraryMuted, fontSize = 13.sp)
                            Text("Por ${cuento.autor}", color = LibraryMuted, fontSize = 13.sp)
                            Button(onClick = { onAbrir(cuento) }, shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = LibraryViolet),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)) {
                                Text("📖 Leer cuento", fontWeight = FontWeight.Black, fontSize = 16.sp)
                            }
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
        Text("${cuento.autor} · ${cuento.tematica} · ${labelEdad(cuento.rangoEdad)}", color=LibraryMuted, fontSize=15.sp)
        cuento.imagenes.forEach { image -> RemoteLibraryImage(image.url, image.textoAlternativo, Modifier.fillMaxWidth().heightIn(max=360.dp).clip(RoundedCornerShape(22.dp))) }
        cuento.parrafos.forEach { Text(it, color=LibraryInk, fontSize=20.sp, lineHeight=31.sp) }
        Text("Fin de la historia ✨", color=LibraryViolet, fontSize=18.sp, fontWeight=FontWeight.Bold)
        if (error != null) Text(error, color=LibraryMuted)
    }
}

@Composable
internal fun RemoteLibraryImage(url:String?, description:String, modifier:Modifier=Modifier) {
    var bitmap by remember(url) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    var retry by remember(url) { mutableIntStateOf(0) }
    var loading by remember(url) { mutableStateOf(true) }
    LaunchedEffect(url,retry) {
        loading = true
        bitmap = withContext(Dispatchers.IO) {
            if (url.isNullOrBlank()) null else runCatching {
                val connection=(URL(url).openConnection() as HttpURLConnection).apply { connectTimeout=5000; readTimeout=8000; instanceFollowRedirects=false }
                try { require(connection.responseCode==200); val bytes=connection.inputStream.use { input ->
                    val out=java.io.ByteArrayOutputStream(); val buffer=ByteArray(8192); var total=0
                    while(true){val n=input.read(buffer);if(n<0)break;total+=n;require(total<=200_000);out.write(buffer,0,n)};out.toByteArray()
                }; BitmapFactory.decodeByteArray(bytes,0,bytes.size)?.asImageBitmap() } finally { connection.disconnect() }
            }.getOrNull()
        }
        loading = false
    }
    Box(modifier.background(Brush.linearGradient(listOf(Color(0xFFE5DCFF),Color(0xFFD8F7EF)))), contentAlignment=Alignment.Center) {
        bitmap?.let { Image(it, contentDescription=description, modifier=Modifier.fillMaxSize(), contentScale=ContentScale.Fit) }
            ?: Column(horizontalAlignment=Alignment.CenterHorizontally) {
                Text("📖", fontSize=42.sp, color=LibraryViolet)
                if (!loading && !url.isNullOrBlank()) TextButton(onClick={retry++}) { Text("Reintentar imagen") }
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

private fun labelEdad(value:String)=when(value){"R1"->"6–7 años";"R2"->"8–9 años";else->"10–12 años"}
