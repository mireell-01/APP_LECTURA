package com.lectoaventura.presentation.features.diagnostico

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.lectoaventura.domain.features.diagnostico.*
import java.util.UUID
import java.util.concurrent.Executors

class DiagnosticoViewModel(private val repository: DiagnosticoRepository) : ViewModel() {
    var estado by mutableStateOf(EstadoDiagnostico())
        private set
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var estudianteId: String? = null
    @Volatile private var cerrado = false

    fun cambiarEstudiante(id: String?) {
        if (estudianteId == id) return
        estudianteId = id
        estado = EstadoDiagnostico()
        if (id != null) cargarInicio()
    }

    fun reanudar() {
        val id = estado.resumen?.id ?: return
        ejecutar {
            val summary = repository.siguiente(id)
            EstadoDiagnostico(resumen = summary, visible = true)
        }
    }

    fun intentar() {
        if (estudianteId != null) cargarInicio()
    }

    fun seleccionar(optionId: String, multiple: Boolean) {
        val current = estado
        val next = if (optionId in current.seleccionadas) current.seleccionadas - optionId
        else if (multiple) current.seleccionadas + optionId else setOf(optionId)
        estado = current.copy(seleccionadas = next)
    }

    fun responder() {
        val summary = estado.resumen ?: return
        val item = summary.item ?: return
        if (estado.cargando || estado.seleccionadas.isEmpty()) return
        val choice = estado.seleccionadas.toList()
        val key = estado.claveRespuestaPendiente ?: UUID.randomUUID().toString()
        val previous = estado.copy(claveRespuestaPendiente = key)
        estado = previous
        ejecutar {
            val response = repository.responder(summary.id, item.id, choice, key)
            val updated = summary.copy(respondidos = response.respondidos, item = null)
            previous.copy(
                resumen = updated,
                respuesta = response,
                seleccionadas = emptySet(),
                claveRespuestaPendiente = null,
                cargando = false,
                visible = true,
            )
        }
    }

    fun continuar() {
        val summary = estado.resumen ?: return
        if (summary.respondidos >= summary.total) {
            estado = estado.copy(respuesta = null)
            finalizar()
            return
        }
        val previous = estado
        ejecutar {
            val next = repository.siguiente(summary.id)
            previous.copy(resumen = next, respuesta = null, seleccionadas = emptySet(), visible = true)
        }
    }

    fun pausar() {
        val id = estado.resumen?.id ?: return
        ejecutar {
            val paused = repository.pausar(id)
            EstadoDiagnostico(
                resumen = paused,
                aviso = "Guardamos tus respuestas. Puedes continuar el diagnóstico desde aquí.",
                visible = false,
            )
        }
    }

    fun cerrarAviso() {
        estado = estado.copy(aviso = null, error = null, noDisponible = false)
    }

    fun cerrarPantalla() {
        estado = estado.copy(visible = false)
    }

    private fun cargarInicio() {
        ejecutar {
            val summary = repository.iniciar()
            if (summary.finalizado) {
                EstadoDiagnostico(
                    resumen = summary,
                    aviso = "Tu diagnóstico inicial ya está completo.",
                )
            } else {
                val current = repository.siguiente(summary.id)
                EstadoDiagnostico(resumen = current, visible = true)
            }
        }
    }

    private fun finalizar() {
        val id = estado.resumen?.id ?: return
        ejecutar {
            val completed = repository.finalizar(id)
            EstadoDiagnostico(
                resumen = completed,
                aviso = "Reto completado. Tu aventura ya tiene tu nivel inicial.",
                visible = true,
            )
        }
    }

    private fun ejecutar(operation: () -> EstadoDiagnostico) {
        if (estado.cargando) return
        estado = estado.copy(cargando = true, error = null, noDisponible = false)
        executor.execute {
            val result = try {
                Result.success(operation())
            } catch (error: FalloDiagnostico) {
                Result.failure(error)
            } catch (_: Exception) {
                Result.failure(FalloDiagnostico("No pudimos completar el diagnóstico. Vuelve a intentarlo."))
            }
            if (!cerrado) main.post {
                if (cerrado) return@post
                estado = result.fold(
                    onSuccess = { it.copy(cargando = false, error = null, noDisponible = false) },
                    onFailure = { error ->
                        val failure = error as? FalloDiagnostico
                        estado.copy(
                            cargando = false,
                            error = failure?.detalle ?: "No pudimos completar el diagnóstico. Vuelve a intentarlo.",
                            noDisponible = failure?.sinBanco == true,
                            visible = if (failure?.sinBanco == true) false else estado.visible,
                        )
                    },
                )
            }
        }
    }

    override fun onCleared() {
        cerrado = true
        executor.shutdownNow()
        super.onCleared()
    }
}
