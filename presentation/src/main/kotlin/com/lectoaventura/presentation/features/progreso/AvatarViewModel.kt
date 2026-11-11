package com.lectoaventura.presentation.features.progreso

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.lectoaventura.domain.features.progreso.AvatarRepository
import com.lectoaventura.domain.features.progreso.FalloProgreso
import java.util.concurrent.Executors

data class EstadoAvatar(val guardando: String? = null, val error: String? = null)

class AvatarViewModel(private val repository: AvatarRepository) : ViewModel() {
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var destruido = false
    var estado by mutableStateOf(EstadoAvatar()); private set

    fun elegir(codigo: String, onGuardado: (String) -> Unit) {
        if (estado.guardando != null) return
        estado = EstadoAvatar(guardando = codigo)
        executor.execute {
            val r = runCatching { repository.cambiar(codigo) }
            main.post {
                if (destruido) return@post
                r.onSuccess { estado = EstadoAvatar(); onGuardado(it) }
                    .onFailure { estado = EstadoAvatar(error = (it as? FalloProgreso)?.detalle ?: "No pudimos guardar tu avatar.") }
            }
        }
    }
    override fun onCleared() { destruido = true; main.removeCallbacksAndMessages(null); executor.shutdownNow() }
}
