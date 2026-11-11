package com.lectoaventura.presentation.features.progreso

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.lectoaventura.domain.features.progreso.*
import java.util.concurrent.Executors

class ProgresoViewModel(private val repository: ProgresoRepository) : ViewModel() {
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var studentId: String? = null
    private var generation = 0
    private var destroyed = false
    var estado by mutableStateOf(EstadoProgreso()); private set

    fun cambiarEstudiante(id: String?) {
        if (id == studentId) return
        generation++
        studentId = id
        estado = EstadoProgreso(estudianteId = id)
    }

    fun cargar() {
        if (studentId == null || destroyed) return
        val current = ++generation
        estado = estado.copy(cargando = true, error = null)
        executor.execute {
            val result = runCatching { repository.obtener() }
            main.post {
                if (!destroyed && current == generation) estado = result.fold(
                    onSuccess = { EstadoProgreso(perfil = it, estudianteId = studentId) },
                    onFailure = { estado.copy(cargando = false, error = (it as? FalloProgreso)?.detalle ?: "No pudimos cargar tu progreso. Vuelve a intentarlo.") },
                )
            }
        }
    }

    override fun onCleared() { destroyed = true; generation++; main.removeCallbacksAndMessages(null); executor.shutdownNow() }
}
