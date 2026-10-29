package com.lectoaventura.presentation.features.lectura.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.domain.features.lectura.*
import com.lectoaventura.presentation.features.lectura.viewmodels.EstadoLectura
import com.lectoaventura.presentation.features.inicio.screens.RemoteLibraryImage
import kotlin.math.roundToInt

private val Ink=Color(0xFF210951)
private val Violet=Color(0xFF6428F5)
private val Paper=Color(0xFFF0EEFF)

@Composable
fun LecturaInteractivaScreen(estado: EstadoLectura, onVolver: ()->Unit, onReintentar: ()->Unit,
    onPrediccion: (String)->Unit, onResponder: (RespuestaLectura)->Unit, onContinuar: ()->Unit,
    onFinalizar: (String)->Unit, onRepetir: (String)->Unit) {
    BackHandler(onBack=onVolver)
    val s=estado.sesion
    val enabled=!estado.cargando && !estado.puedeReintentar
    Column(Modifier.fillMaxSize().background(Paper).verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        TextButton(onClick=onVolver) { Text("‹ Volver a mis cuentos") }
        Text(s?.titulo ?: "Preparamos tu aventura…",fontSize=27.sp,lineHeight=32.sp,fontWeight=FontWeight.Black,color=Ink)
        if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth(),color=Violet)
        estado.error?.let { Text(it,color=MaterialTheme.colorScheme.error); if(estado.puedeReintentar) Button(onClick=onReintentar,enabled=!estado.cargando){Text("Volver a intentar el envío")} }
        if (s!=null) {
            Text("${s.respondidas} de ${s.total} actividades guardadas",color=Ink)
            when {
                s.estado=="ABANDONADA" -> { Text("Esta lectura estuvo pausada más de siete días. Puedes empezar de nuevo."); Button(onClick={onRepetir(s.versionId)},enabled=enabled){Text("Empezar de nuevo")} }
                s.estado=="FINALIZADA" -> {
                    Text("¡Terminaste tu aventura!",fontSize=25.sp,fontWeight=FontWeight.Bold,color=Violet)
                    Text("Al principio pensabas: ${s.prediccion}",color=Ink)
                    Text("Ahora piensas: ${s.reflexion}",color=Ink)
                    if(s.pendientesRevision>0) Text("Tus ideas y opiniones quedaron guardadas para revisión. No tienen una única respuesta correcta.",color=Ink)
                    Button(onClick=onVolver){Text("Volver a mis cuentos")}
                    TextButton(onClick={onRepetir(s.versionId)},enabled=enabled){Text("Leer y explorar otra vez")}
                }
                s.prediccion==null -> {
                    s.imagenes.firstOrNull { it.uso=="PORTADA" }?.let { RemoteLibraryImage(it.url,it.textoAlternativo,Modifier.fillMaxWidth().aspectRatio(1.35f)) }
                    Text("Antes de leer",fontWeight=FontWeight.Bold,fontSize=22.sp,color=Violet)
                    Text("Mira el título y la portada. ¿Qué crees que sucederá?",fontSize=19.sp,color=Ink)
                    TextoLibre("Mi predicción",enabled,"prediccion-${s.id}","Guardar y empezar a leer",onPrediccion)
                }
                estado.resultado!=null -> {
                    val r=estado.resultado
                    Text(if(r.explicacionModelada) "Descubramos cómo pensarlo" else if(r.correcta==false) "Una pista para explorar" else "Tu respuesta quedó guardada",fontSize=22.sp,fontWeight=FontWeight.Bold,color=Violet)
                    Text(r.retroalimentacion,fontSize=20.sp,lineHeight=29.sp,color=Ink)
                    ApoyoDePista(r)
                    if(r.correcta==false && !r.cerrada) Text("Pista ${r.pistasUsadas} de 3 · Intento ${r.intentos}",color=Ink)
                    Button(onClick=onContinuar){Text(if(r.cerrada) "Continuar" else "Probar otra vez")}
                }
                else -> LecturaEnCurso(s,enabled,onResponder,onFinalizar)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun LecturaEnCurso(s: SesionLectura, enabled: Boolean, onResponder: (RespuestaLectura)->Unit,onFinalizar: (String)->Unit) {
    val item=s.actividad
    var leyendo by rememberSaveable(s.id,item?.id) { mutableStateOf(item?.momento!="ANTES") }
    val momento=when(item?.momento){"ANTES"->"Antes de leer";"DURANTE"->"Mientras leemos";else->"Después de leer"}
    Text(momento,fontWeight=FontWeight.Bold,fontSize=22.sp,color=Violet)
    if(leyendo) {
        val paragraphs=s.oraciones.groupBy { it.parrafo }.values.toList()
        val illustrations=s.imagenes.filter { it.uso=="ILUSTRACION" }
        s.imagenes.firstOrNull { it.uso=="PORTADA" }?.let { RemoteLibraryImage(it.url,it.textoAlternativo,Modifier.fillMaxWidth().aspectRatio(1.35f)) }
        paragraphs.forEachIndexed { index, sentences ->
            val highlighted=s.ultimoResultado?.takeIf { !it.cerrada }?.parrafosApoyo?.any { it.parrafo==sentences.first().parrafo }==true
            Text(sentences.joinToString(" "){it.texto},fontSize=21.sp,lineHeight=32.sp,color=Ink,
                modifier=if(highlighted) Modifier.fillMaxWidth().background(Color(0xFFFFF0B8),RoundedCornerShape(12.dp)).padding(12.dp) else Modifier)
            // Las ilustraciones interiores se muestran entre párrafos, sin recortarlas.
            if(index==paragraphs.size/2) illustrations.forEach { RemoteLibraryImage(it.url,it.textoAlternativo,Modifier.fillMaxWidth().aspectRatio(1.35f)) }
        }
        Button(onClick={leyendo=false},enabled=enabled,modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)){Text(if(item==null) "Ya terminé de leer" else "Explorar la pregunta")}
    } else if(item!=null) {
        TextButton(onClick={leyendo=true},enabled=s.oraciones.isNotEmpty()){Text("Volver al texto")}
        s.ultimoResultado?.takeIf { !it.cerrada }?.let { Text("Pista ${it.pistasUsadas}: ${it.retroalimentacion}",color=Violet); ApoyoDePista(it) }
        key(item.id) { Actividad(item,s,enabled,onResponder) }
    } else {
        Text("Antes pensabas: ${s.prediccion}",color=Ink,fontSize=18.sp)
        Text("¿Qué pasó al final? ¿Qué cambió en tu idea y qué aprendiste?",color=Ink,fontSize=20.sp)
        TextoLibre("Mi reflexión",enabled,"reflexion-${s.id}","Guardar y terminar",onFinalizar)
    }
}

@Composable
private fun ApoyoDePista(resultado: ResultadoLectura) {
    resultado.referenciaTexto?.let { Text(it,color=Violet,fontWeight=FontWeight.Bold) }
    resultado.parrafosApoyo.forEach { paragraph ->
        Column(Modifier.fillMaxWidth().background(Color(0xFFFFF0B8),RoundedCornerShape(12.dp)).padding(12.dp)) {
            Text("Párrafo ${paragraph.parrafo} · Vuelve a explorar",color=Ink,fontWeight=FontWeight.Bold)
            Text(paragraph.texto,color=Ink,fontSize=20.sp,lineHeight=29.sp)
        }
    }
}

@Composable
private fun TextoLibre(label: String, enabled: Boolean, key: String, button: String,onSubmit:(String)->Unit) {
    var text by rememberSaveable(key) { mutableStateOf("") }
    OutlinedTextField(value=text,onValueChange={if(it.length<=500)text=it},label={Text(label)},enabled=enabled,modifier=Modifier.fillMaxWidth(),minLines=3,supportingText={Text("${text.length}/500 · Evita escribir datos personales")})
    Button(onClick={onSubmit(text.trim())},enabled=enabled && text.isNotBlank(),modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)){Text(button)}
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
            FilterChip(selected=option.id in selected,onClick={selected=if(item.multiple) if(option.id in selected)selected-option.id else selected+option.id else listOf(option.id)},enabled=enabled,label={Text(option.texto,fontSize=18.sp)},modifier=Modifier.fillMaxWidth().heightIn(min=52.dp))
        }
        "EVIDENCIA" -> s.oraciones.forEach { sentence ->
            FilterChip(selected=sentence.id in selected,onClick={selected=if(sentence.id in selected)selected-sentence.id else selected+sentence.id},enabled=enabled,label={Text(sentence.texto,fontSize=18.sp)},modifier=Modifier.fillMaxWidth().heightIn(min=52.dp))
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
        "ESCRITURA" -> OutlinedTextField(value=text,onValueChange={if(it.length<=500)text=it},enabled=enabled,label={Text("Mi idea")},modifier=Modifier.fillMaxWidth(),minLines=3,supportingText={Text("${text.length}/500 · Evita datos personales")})
    }
    if(item.requiereJustificacion) {
        Text("¿Por qué piensas eso?",fontWeight=FontWeight.Bold,color=Ink)
        if(s.rangoEdad=="R1") item.justificaciones.forEach { option -> FilterChip(selected=whyId==option.id,onClick={whyId=option.id},enabled=enabled,label={Text(option.texto)},modifier=Modifier.fillMaxWidth()) }
        else OutlinedTextField(value=why,onValueChange={if(it.length<=500)why=it},enabled=enabled,label={Text("Mi razón")},modifier=Modifier.fillMaxWidth(),minLines=2,supportingText={Text("${why.length}/500")})
    }
    val answerReady=when(item.modalidad){"ESCRITURA"->text.isNotBlank();"ORDENAMIENTO"->ordered.isNotEmpty();else->selected.isNotEmpty()}
    val whyReady=!item.requiereJustificacion || if(s.rangoEdad=="R1")whyId!=null else why.isNotBlank()
    Button(onClick={onResponder(RespuestaLectura(opcionIds=if(item.modalidad=="ORDENAMIENTO")ordered else if(item.modalidad=="SELECCION")selected else emptyList(),oracionIds=if(item.modalidad=="EVIDENCIA")selected else emptyList(),texto=text,justificacion=why,justificacionOpcionId=whyId))},enabled=enabled && answerReady && whyReady,modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)){Text("Guardar mi respuesta")}
}
