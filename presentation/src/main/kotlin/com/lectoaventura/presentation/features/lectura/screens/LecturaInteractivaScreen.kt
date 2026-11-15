package com.lectoaventura.presentation.features.lectura.screens

import com.lectoaventura.presentation.components.ColoresBoton
import com.lectoaventura.presentation.components.BotonJuego
import com.lectoaventura.presentation.components.tituloVisible
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Alignment
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.domain.features.lectura.*
import com.lectoaventura.presentation.features.lectura.viewmodels.EstadoLectura
import com.lectoaventura.presentation.features.inicio.screens.RemoteLibraryImage
import com.lectoaventura.presentation.components.OpcionRespuesta
import com.lectoaventura.presentation.components.Confeti
import com.lectoaventura.presentation.components.BotonDictar
import com.lectoaventura.presentation.components.BotonEscuchar
import com.lectoaventura.presentation.components.rememberLectorVoz
import com.lectoaventura.presentation.components.SonidoAlMostrar
import com.lectoaventura.presentation.components.entradaConRebote
import com.lectoaventura.presentation.R
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import kotlin.math.roundToInt

private val Ink=Color(0xFF210951)
private val Violet=Color(0xFF6428F5)
private val Paper=Color(0xFFF0EEFF)

@Composable
fun LecturaInteractivaScreen(estado: EstadoLectura, onVolver: ()->Unit, onReintentar: ()->Unit,
    onPrediccion: (String)->Unit, onResponder: (RespuestaLectura)->Unit, onContinuar: ()->Unit,
    onFinalizar: (String)->Unit, onRepetir: (String)->Unit, asistente: @Composable ()->Unit = {}) {
    BackHandler(onBack=onVolver)
    val s=estado.sesion
    val enabled=!estado.cargando && !estado.puedeReintentar
    // Se decide aquí si el niño está leyendo el texto, para mostrar el título junto a la portada.
    var leyendo by rememberSaveable(s?.id,s?.actividad?.id) { mutableStateOf(s?.actividad?.momento!="ANTES") }
    val portada=s?.imagenes?.firstOrNull { it.uso=="PORTADA" }
    val conPortada=s!=null && portada!=null && estado.resultado==null && s.estado !in setOf("FINALIZADA","ABANDONADA") &&
        (s.prediccion==null || leyendo)
    val scrollState=rememberScrollState()
    val keyboard=LocalSoftwareKeyboardController.current
    LaunchedEffect(estado.resultado) {
        if(estado.resultado!=null) {
            keyboard?.hide()
            scrollState.scrollTo(0)
        }
    }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFEDE6FF), Paper, Color(0xFFFFF7EC)))).verticalScroll(scrollState).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        TextButton(onClick=onVolver) { Text("‹ Volver a mis cuentos",color=Violet,fontWeight=FontWeight.Black,fontSize=16.sp) }
        if(!conPortada) Text(s?.titulo?.let(::tituloVisible) ?: "Preparamos tu aventura…",fontSize=28.sp,lineHeight=33.sp,fontWeight=FontWeight.Black,color=Ink)
        if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth(),color=Violet)
        estado.error?.let { Text(it,color=MaterialTheme.colorScheme.error); if(estado.puedeReintentar) BotonJuego(onClick=onReintentar,enabled=!estado.cargando,modifier=Modifier.fillMaxWidth(),color=ColoresBoton.Naranja){Text("Volver a intentar el envío")} }
        if (s!=null) {
            BarraLectura(s.respondidas, s.total)
            when {
                s.estado=="ABANDONADA" -> { Text("Esta lectura estuvo pausada más de siete días. Puedes empezar de nuevo."); BotonJuego(onClick={onRepetir(s.versionId)},enabled=enabled,modifier=Modifier.fillMaxWidth()){Text("Empezar de nuevo")} }
                s.estado=="FINALIZADA" -> {
                    SonidoAlMostrar(R.raw.sonido_final, s.id)
                    Box(Modifier.fillMaxWidth().entradaConRebote(s.id)) {
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFFFFF0C2), Color(0xFFFFFBF0)))).padding(18.dp),
                            verticalArrangement=Arrangement.spacedBy(12.dp)) {
                            Image(painterResource(R.drawable.ilu_trofeo),contentDescription="Trofeo de lectura",
                                modifier=Modifier.fillMaxWidth().aspectRatio(2f).clip(RoundedCornerShape(22.dp)))
                            Text("¡Terminaste tu aventura!",fontSize=27.sp,fontWeight=FontWeight.Black,color=Violet)
                            s.valor?.let { MensajeCuento(it) }
                            Text("🌱 Al principio pensabas: ${s.prediccion}",color=Ink,fontSize=17.sp,lineHeight=24.sp)
                            Text("🌟 Ahora piensas: ${s.reflexion}",color=Ink,fontSize=17.sp,lineHeight=24.sp)
                            if(s.pendientesRevision>0) Text("Tus ideas y opiniones quedaron guardadas para revisión. No tienen una única respuesta correcta.",color=Ink)
                            BotonJuego(onClick=onVolver,modifier=Modifier.fillMaxWidth(),color=ColoresBoton.Verde){Text("Volver a mis cuentos ➜")}
                            TextButton(onClick={onRepetir(s.versionId)},enabled=enabled){Text("🔁 Leer y explorar otra vez",color=Violet,fontWeight=FontWeight.Bold)}
                        }
                        Confeti(s.id, Modifier.matchParentSize(), 60)
                    }
                }
                s.prediccion==null -> {
                    Text("Antes de leer",fontWeight=FontWeight.Bold,fontSize=22.sp,color=Violet)
                    portada?.let { PortadaConTitulo(it.url,it.textoAlternativo,tituloVisible(s.titulo),s.valor) }
                    Text("Mira el título y la portada. ¿Qué crees que sucederá?",fontSize=19.sp,color=Ink)
                    TextoLibre("Mi predicción",enabled,"prediccion-${s.id}","Guardar y empezar a leer",onPrediccion)
                }
                estado.resultado!=null -> {
                    val r=estado.resultado
                    ResultadoRespuesta(r,enabled,onContinuar) { ApoyoDePista(r) }
                }
                else -> LecturaEnCurso(s,enabled,leyendo,{ leyendo=it },onResponder,onFinalizar)
            }
            // RF-072: el asistente acompaña la lectura abierta; si falla, la lectura sigue igual.
            if (s.estado=="INICIADA" || s.estado=="EN_CURSO") asistente()
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** Avance de la lectura con estrellas: cada actividad resuelta llena la barra. */
@Composable
private fun BarraLectura(respondidas: Int, total: Int) {
    val avance = if (total == 0) 0f else respondidas.toFloat() / total
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("⭐ $respondidas de $total actividades", color = Ink, fontWeight = FontWeight.Black, fontSize = 15.sp)
        Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(50)).background(Color(0xFFE7E1F5))) {
            Box(Modifier.fillMaxWidth(avance.coerceIn(0f, 1f)).fillMaxHeight().clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(Color(0xFFFFC928), Color(0xFF2BC27A)))))
        }
    }
}

@Composable
private fun LecturaEnCurso(s: SesionLectura, enabled: Boolean, leyendo: Boolean, cambiarLeyendo: (Boolean)->Unit,
    onResponder: (RespuestaLectura)->Unit,onFinalizar: (String)->Unit) {
    val item=s.actividad
    val momento=when(item?.momento){"ANTES"->"Antes de leer";"DURANTE"->"Mientras leemos";else->"Después de leer"}
    Text(momento,fontWeight=FontWeight.Bold,fontSize=22.sp,color=Violet)
    val voz=rememberLectorVoz()
    if(leyendo) {
        val paragraphs=s.oraciones.groupBy { it.parrafo }.values.toList()
        val illustrations=s.imagenes.filter { it.uso=="ILUSTRACION" }
        s.imagenes.firstOrNull { it.uso=="PORTADA" }?.let { PortadaConTitulo(it.url,it.textoAlternativo,tituloVisible(s.titulo),s.valor) }
        BotonEscuchar(voz,s.oraciones.joinToString(" "){it.texto},"🔊 Escuchar el cuento")
        paragraphs.forEachIndexed { index, sentences ->
            val highlighted=s.ultimoResultado?.takeIf { !it.cerrada }?.parrafosApoyo?.any { it.parrafo==sentences.first().parrafo }==true
            Text(sentences.joinToString(" "){it.texto},fontSize=21.sp,lineHeight=32.sp,color=Ink,
                modifier=if(highlighted) Modifier.fillMaxWidth().background(Color(0xFFFFF0B8),RoundedCornerShape(12.dp)).padding(12.dp) else Modifier)
            // Las ilustraciones interiores se muestran entre párrafos, sin recortarlas.
            if(index==paragraphs.size/2) illustrations.forEach { RemoteLibraryImage(it.url,it.textoAlternativo,Modifier.fillMaxWidth().aspectRatio(1.35f)) }
        }
        BotonJuego(onClick={cambiarLeyendo(false)},enabled=enabled,modifier=Modifier.fillMaxWidth(),color=ColoresBoton.Verde){Text(if(item==null) "✅ Ya terminé de leer" else "🔎 Ir a la pregunta")}
    } else if(item!=null) {
        TextButton(onClick={cambiarLeyendo(true)},enabled=s.oraciones.isNotEmpty()){Text("Volver al texto")}
        s.ultimoResultado?.takeIf { !it.cerrada }?.let { PistaDestacada(it.pistasUsadas,it.retroalimentacion,Violet); ApoyoDePista(it) }
        BotonEscuchar(voz,item.enunciado+" "+item.opciones.joinToString(". "){it.texto},"🔊 Escuchar la pregunta")
        key(item.id) { Actividad(item,s,enabled,onResponder) }
    } else {
        Text("Antes pensabas: ${s.prediccion}",color=Ink,fontSize=18.sp)
        Text("¿Qué pasó al final? ¿Qué cambió en tu idea y qué aprendiste?",color=Ink,fontSize=20.sp)
        TextoLibre("Mi reflexión",enabled,"reflexion-${s.id}","Guardar y terminar",onFinalizar)
    }
}

@Composable
private fun ApoyoDePista(resultado: ResultadoLectura) {
    // La referencia se omite si la pista ya nombra el párrafo; así no se repite la misma indicación.
    resultado.referenciaTexto?.takeUnless { resultado.retroalimentacion.contains("párrafo",ignoreCase=true) || resultado.parrafosApoyo.isNotEmpty() }
        ?.let { Text("📍 $it",color=Violet,fontWeight=FontWeight.Bold) }
    resultado.parrafosApoyo.forEach { paragraph ->
        Column(Modifier.fillMaxWidth().background(Color(0xFFFFF0B8),RoundedCornerShape(12.dp)).padding(12.dp)) {
            Text("📖 Párrafo ${paragraph.parrafo}",color=Ink,fontWeight=FontWeight.Bold)
            Text(paragraph.texto,color=Ink,fontSize=20.sp,lineHeight=29.sp)
        }
    }
}

@Composable
private fun TextoLibre(label: String, enabled: Boolean, key: String, button: String,onSubmit:(String)->Unit) {
    var text by rememberSaveable(key) { mutableStateOf("") }
    BotonDictar({ text=(text+" "+it).trim().take(500) },enabled)
    OutlinedTextField(value=text,onValueChange={if(it.length<=500)text=it},label={Text(label)},enabled=enabled,modifier=Modifier.fillMaxWidth(),minLines=3,supportingText={Text("${text.length}/500 · Evita escribir datos personales")})
    BotonJuego(onClick={onSubmit(text.trim())},enabled=enabled && text.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text(button)}
}

@Composable
private fun Actividad(item: ActividadLectura,s: SesionLectura,enabled:Boolean,onResponder:(RespuestaLectura)->Unit) {
    var selected by rememberSaveable(item.id) { mutableStateOf(listOf<String>()) }
    var ordered by rememberSaveable(item.id) { mutableStateOf(item.opciones.map{it.id}) }
    var text by rememberSaveable(item.id) { mutableStateOf("") }
    var why by rememberSaveable(item.id) { mutableStateOf("") }
    var whyId by rememberSaveable(item.id) { mutableStateOf<String?>(null) }
    Text(when(item.habilidad){"LIT"->"Busco información";"INF"->"Descubro lo que se puede deducir";"CRI"->"Pienso y doy mi opinión";"ARG"->"Explico mis razones";else->"Exploro la lectura"},color=Violet)
    Text(item.enunciado,fontSize=22.sp,lineHeight=29.sp,fontWeight=FontWeight.Bold,color=Ink)
    Text(item.instrucciones,color=Ink)
    when(item.modalidad) {
        "SELECCION" -> item.opciones.forEach { option ->
            OpcionRespuesta(texto=option.texto,seleccionada=option.id in selected,multiple=item.multiple,onSeleccionar={selected=if(item.multiple) if(option.id in selected)selected-option.id else selected+option.id else listOf(option.id)},enabled=enabled)
        }
        "EVIDENCIA" -> s.oraciones.forEach { sentence ->
            OpcionRespuesta(texto=sentence.texto,seleccionada=sentence.id in selected,multiple=true,onSeleccionar={selected=if(sentence.id in selected)selected-sentence.id else selected+sentence.id},enabled=enabled)
        }
        "ORDENAMIENTO" -> {
            Text("Mantén pulsado un paso y arrástralo, o usa los botones Subir y Bajar.",color=Ink)
            ordered.forEachIndexed { index, id ->
                var height by remember(id) { mutableIntStateOf(80) }
                fun move(target:Int) { val next=ordered.toMutableList(); val from=next.indexOf(id); if(from>=0){next.removeAt(from);next.add(target.coerceIn(0,next.size),id);ordered=next} }
                Card(Modifier.fillMaxWidth().onSizeChanged{height=it.height}.pointerInput(id,ordered,enabled){
                    if(enabled){var distance=0f; detectDragGesturesAfterLongPress(onDragStart={distance=0f},onDrag={change,amount->change.consume();distance+=amount.y},onDragEnd={move(index+(distance/height.coerceAtLeast(1)).roundToInt())})}
                },shape=RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${index+1}. ${item.opciones.first{it.id==id}.texto}",fontSize=18.sp,color=Ink)
                        Row { TextButton(onClick={move(index-1)},enabled=enabled && index>0){Text("Subir")};TextButton(onClick={move(index+1)},enabled=enabled && index<ordered.lastIndex){Text("Bajar")} }
                    }
                }
            }
        }
        "ESCRITURA" -> { BotonDictar({ text=(text+" "+it).trim().take(500) },enabled); OutlinedTextField(value=text,onValueChange={if(it.length<=500)text=it},enabled=enabled,label={Text("Mi idea")},modifier=Modifier.fillMaxWidth(),minLines=3,supportingText={Text("${text.length}/500 · Evita datos personales")}) }
    }
    if(item.requiereJustificacion) {
        Text("¿Por qué piensas eso?",fontWeight=FontWeight.Bold,color=Ink)
        if(s.rangoEdad=="R1") item.justificaciones.forEach { option -> OpcionRespuesta(texto=option.texto,seleccionada=whyId==option.id,onSeleccionar={whyId=option.id},enabled=enabled) }
        else { BotonDictar({ why=(why+" "+it).trim().take(500) },enabled); OutlinedTextField(value=why,onValueChange={if(it.length<=500)why=it},enabled=enabled,label={Text("Mi razón")},modifier=Modifier.fillMaxWidth(),minLines=2,supportingText={Text("${why.length}/500")}) }
    }
    val answerReady=when(item.modalidad){"ESCRITURA"->text.isNotBlank();"ORDENAMIENTO"->ordered.isNotEmpty();else->selected.isNotEmpty()}
    val whyReady=!item.requiereJustificacion || if(s.rangoEdad=="R1")whyId!=null else why.isNotBlank()
    BotonJuego(onClick={onResponder(RespuestaLectura(opcionIds=if(item.modalidad=="ORDENAMIENTO")ordered else if(item.modalidad=="SELECCION")selected else emptyList(),oracionIds=if(item.modalidad=="EVIDENCIA")selected else emptyList(),texto=text,justificacion=why,justificacionOpcionId=whyId))},enabled=enabled && answerReady && whyReady,modifier=Modifier.fillMaxWidth(),color=ColoresBoton.Verde){Text(if(item.modalidad=="ESCRITURA") "💾 Guardar mi idea" else "✔️ Comprobar")}
}

/** Portada del cuento con su título justo debajo, en una misma tarjeta. */
@Composable
private fun PortadaConTitulo(url: String, alternativo: String, titulo: String, valor: ValorCuento? = null) {
    Column(Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color.White)) {
        RemoteLibraryImage(url, alternativo, Modifier.fillMaxWidth().aspectRatio(1.45f))
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(titulo, fontSize = 25.sp, lineHeight = 30.sp, fontWeight = FontWeight.Black, color = Ink)
            // El valor que enseña el cuento, visible desde la portada.
            valor?.let { Text("💛 Hoy aprendemos: ${it.emoji} ${it.nombre}", color = Color(0xFFB8304F), fontSize = 15.sp, fontWeight = FontWeight.Black,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFFFE6EC)).padding(horizontal = 12.dp, vertical = 6.dp)) }
        }
    }
}

/** «El mensaje del cuento»: el valor, la moraleja y una pregunta para la vida del niño. */
@Composable
private fun MensajeCuento(valor: ValorCuento) {
    Column(Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp))
        .background(Brush.verticalGradient(listOf(Color(0xFFFFF3F6), Color.White))).border(2.dp, Color(0xFFFFC2D1), RoundedCornerShape(24.dp))
        .padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("🌟 El mensaje del cuento", color = Color(0xFFB8304F), fontSize = 19.sp, fontWeight = FontWeight.Black)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(valor.emoji, fontSize = 40.sp)
            Text(valor.nombre, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Black)
        }
        valor.moraleja?.let { Text("«$it»", color = Ink, fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold) }
        valor.pregunta?.let {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFFF1EAFF)).padding(12.dp)) {
                Text("💭 Para pensar", color = Violet, fontSize = 14.sp, fontWeight = FontWeight.Black)
                Text(it, color = Ink, fontSize = 17.sp, lineHeight = 24.sp)
            }
        }
    }
}
