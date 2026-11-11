package com.lectoaventura.presentation.components

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

/** RF-050: voz del propio teléfono en español; no envía el texto a ningún servicio de la app. */
class LectorVoz internal constructor() {
    internal var tts: TextToSpeech? = null
    internal var lista = false
    var hablando by mutableStateOf(false); internal set
    var disponible by mutableStateOf(true); internal set

    fun leer(texto: String) {
        val motor = tts ?: return
        if (!lista || texto.isBlank()) return
        motor.stop()
        // Frases cortas para que el niño pueda seguir la lectura con calma.
        texto.split(Regex("(?<=[.!?¿¡:])\\s+")).filter { it.isNotBlank() }.forEachIndexed { i, frase ->
            motor.speak(frase, if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD, null, "frase-$i")
        }
        hablando = true
    }

    fun detener() { tts?.stop(); hablando = false }
}

@Composable
fun rememberLectorVoz(): LectorVoz {
    val context = LocalContext.current
    val lector = remember { LectorVoz() }
    DisposableEffect(Unit) {
        lector.tts = TextToSpeech(context.applicationContext) { estado ->
            val motor = lector.tts
            if (estado != TextToSpeech.SUCCESS || motor == null) { lector.disponible = false; return@TextToSpeech }
            val idioma = listOf(Locale("es", "PE"), Locale("es", "419"), Locale("es", "ES"), Locale("es"))
                .firstOrNull { motor.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE }
            if (idioma == null) { lector.disponible = false; return@TextToSpeech }
            motor.language = idioma
            motor.setSpeechRate(0.9f)
            motor.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) { if (motor.isSpeaking.not()) lector.hablando = false }
                @Deprecated("Requerido por versiones anteriores de Android")
                override fun onError(utteranceId: String?) { lector.hablando = false }
            })
            lector.lista = true
        }
        onDispose { lector.tts?.stop(); lector.tts?.shutdown(); lector.tts = null }
    }
    return lector
}

/** Botón «Escuchar»: lee el texto en voz alta o lo detiene. */
@Composable
fun BotonEscuchar(lector: LectorVoz, texto: String, etiqueta: String = "🔊 Escuchar", modifier: Modifier = Modifier) {
    if (!lector.disponible) return
    OutlinedButton(onClick = { if (lector.hablando) lector.detener() else lector.leer(texto) },
        shape = RoundedCornerShape(50), modifier = modifier.heightIn(min = 46.dp)) {
        Text(if (lector.hablando) "⏹ Detener" else etiqueta, fontWeight = FontWeight.Bold, color = Color(0xFF6428F5))
    }
}

/** RF-049: dictado con el reconocedor de voz del teléfono; el niño revisa el texto antes de enviarlo. */
@Composable
fun BotonDictar(onTexto: (String) -> Unit, enabled: Boolean = true, modifier: Modifier = Modifier) {
    var sinDictado by remember { mutableStateOf(false) }
    val lanzador = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        if (r.resultCode == Activity.RESULT_OK)
            r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let(onTexto)
    }
    OutlinedButton(onClick = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-PE")
            .putExtra(RecognizerIntent.EXTRA_PROMPT, "Di tu idea en voz alta")
        try { lanzador.launch(intent) } catch (_: ActivityNotFoundException) { sinDictado = true }
    }, enabled = enabled && !sinDictado, shape = RoundedCornerShape(50), modifier = modifier.heightIn(min = 46.dp)) {
        Text(if (sinDictado) "🎤 Dictado no disponible" else "🎤 Dictar", fontWeight = FontWeight.Bold, color = Color(0xFF6428F5))
    }
}
