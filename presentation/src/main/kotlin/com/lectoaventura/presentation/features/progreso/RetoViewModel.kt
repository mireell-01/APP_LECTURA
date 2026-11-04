package com.lectoaventura.presentation.features.progreso

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.lectoaventura.domain.features.progreso.*
import java.util.concurrent.Executors

class RetoViewModel(private val repository: RetoRepository) : ViewModel() {
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var studentId: String? = null
    private var generation = 0
    private var destroyed = false
    var estado by mutableStateOf(EstadoReto()); private set

    fun cambiarEstudiante(id: String?) {
        if (id == studentId) return
        generation++
        studentId = id
        estado = EstadoReto(estudianteId = id)
    }

    fun cargar() {
        if (studentId == null || destroyed) return
        val current = ++generation
        estado = estado.copy(cargando = true, error = null)
        executor.execute {
            val result = runCatching { repository.obtener() }
            main.post {
                if (!destroyed && current == generation) estado = result.fold(
                    onSuccess = { EstadoReto(reto = it, estudianteId = studentId) },
                    onFailure = { estado.copy(cargando = false, error = (it as? FalloReto)?.detalle ?: "No pudimos cargar el reto del día.") },
                )
            }
        }
    }

    fun responder(opcionIds: List<String>, onCompletado: () -> Unit = {}) {
        val reto = estado.reto ?: return
        if (estado.enviando || reto.estado == "COMPLETADO" || opcionIds.isEmpty()) return
        val current = generation
        estado = estado.copy(enviando = true, resultado = null, error = null)
        executor.execute {
            val result = runCatching { repository.responder(reto.itemId, opcionIds) }
            main.post {
                if (!destroyed && current == generation) {
                    estado = result.fold(
                        onSuccess = { respuesta ->
                            if (respuesta.completado) onCompletado()
                            estado.copy(
                                reto = reto.copy(estado = if (respuesta.completado) "COMPLETADO" else reto.estado),
                                resultado = respuesta, enviando = false,
                            )
                        },
                        onFailure = { estado.copy(enviando = false, error = (it as? FalloReto)?.detalle ?: "No pudimos enviar tu respuesta.") },
                    )
                }
            }
        }
    }

    override fun onCleared() { destroyed = true; generation++; main.removeCallbacksAndMessages(null); executor.shutdownNow() }
}
