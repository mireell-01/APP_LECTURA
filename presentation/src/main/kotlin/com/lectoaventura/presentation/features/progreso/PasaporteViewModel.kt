package com.lectoaventura.presentation.features.progreso

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.lectoaventura.domain.features.progreso.*
import java.util.concurrent.Executors

class PasaporteViewModel(private val repository: PasaporteRepository) : ViewModel() {
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var studentId: String? = null
    private var generation = 0
    private var destroyed = false
    var estado by mutableStateOf(EstadoPasaporte()); private set

    fun cambiarEstudiante(id: String?) {
        if (id == studentId) return
        generation++
        studentId = id
        estado = EstadoPasaporte(estudianteId = id)
    }

    fun cargar() {
        if (studentId == null || destroyed) return
        val current = ++generation
        estado = estado.copy(cargando = true, error = null)
        executor.execute {
            val result = runCatching { repository.obtener() }
            val liga = repository.liga()
            val miAula = repository.miAula()
            val delAula = repository.tareasDelAula()
            main.post {
                if (!destroyed && current == generation) estado = result.fold(
                    onSuccess = { EstadoPasaporte(it, liga = liga, miAula = miAula, estudianteId = studentId,
                        tareas = delAula?.tareas ?: emptyList(), mensajeDocente = delAula?.mensaje) },
                    onFailure = { estado.copy(cargando = false, error = (it as? FalloPasaporte)?.detalle ?: "No pudimos cargar tu pasaporte.") },
                )
            }
        }
    }

    /** Envía la solicitud para unirse al aula con el código de la docente. */
    fun unirmeAula(codigo: String) {
        if (studentId == null || destroyed || estado.enviandoAula) return
        val current = generation
        estado = estado.copy(enviandoAula = true, mensajeAula = null)
        executor.execute {
            val result = runCatching { repository.unirmeAula(codigo) }
            main.post {
                if (!destroyed && current == generation) estado = result.fold(
                    onSuccess = { estado.copy(miAula = it, enviandoAula = false,
                        mensajeAula = "¡Listo! Tu docente debe aceptarte en «${it.aula.orEmpty()}».") },
                    onFailure = { estado.copy(enviandoAula = false, mensajeAula = (it as? FalloPasaporte)?.detalle ?: "No se pudo enviar la solicitud.") },
                )
            }
        }
    }

    /** El niño cierra el mensaje de su docente: se oculta enseguida y se marca como leído. */
    fun mensajeLeido(id: String) {
        if (estado.mensajeDocente?.id != id || destroyed) return
        estado = estado.copy(mensajeDocente = null)
        executor.execute { repository.marcarMensajeLeido(id) }
    }

    override fun onCleared() { destroyed = true; generation++; main.removeCallbacksAndMessages(null); executor.shutdownNow() }
}
