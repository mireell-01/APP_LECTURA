package com.lectoaventura.presentation.features.asistente

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.lectoaventura.domain.features.asistente.*
import java.util.concurrent.Executors

data class EstadoAsistente(val sesionId: String? = null, val disponible: Boolean = false, val abierto: Boolean = false,
    val cargando: Boolean = false, val restantes: Int = 10, val turnos: List<TurnoAsistente> = emptyList(),
    val error: String? = null)

/** RNF-011: un fallo del asistente se muestra en su panel y nunca detiene la lectura. */
class AsistenteViewModel(private val repository: AsistenteRepository) : ViewModel() {
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var generacion = 0
    private var destruido = false
    var estado by mutableStateOf(EstadoAsistente()); private set

    fun cambiarSesion(id: String?) {
        if (id == estado.sesionId) return
        generacion++
        estado = EstadoAsistente(sesionId = id)
        if (id != null) ejecutar { val c = repository.estado(id); estado.copy(disponible = c.disponible, restantes = c.restantes, turnos = c.turnos) }
    }
    fun abrir() { estado = estado.copy(abierto = true, error = null) }
    fun ocultar() { estado = estado.copy(abierto = false) }
    fun preguntar(mensaje: String) {
        val texto = mensaje.trim().take(300)
        if (texto.isNotEmpty()) enviar(texto, null)
    }
    fun atajo(atajo: AtajoAsistente) { enviar(null, atajo) }
    private fun enviar(mensaje: String?, atajo: AtajoAsistente?) {
        val id = estado.sesionId ?: return
        if (estado.restantes <= 0) return
        ejecutar {
            val r = repository.enviar(id, mensaje, atajo)
            val c = repository.estado(id)
            // El cierre del intercambio 11 no se guarda en el servidor: se muestra igual.
            val turnos = if (c.turnos.lastOrNull()?.texto == r.texto) c.turnos else c.turnos + TurnoAsistente("ASISTENTE", r.texto)
            estado.copy(disponible = c.disponible, restantes = r.restantes, turnos = turnos)
        }
    }
    private fun ejecutar(operacion: () -> EstadoAsistente) {
        if (estado.cargando) return
        val revision = generacion
        estado = estado.copy(cargando = true, error = null)
        executor.execute {
            val r = runCatching(operacion)
            main.post {
                if (!destruido && revision == generacion) estado = r.fold(
                    onSuccess = { it.copy(cargando = false) },
                    onFailure = { estado.copy(cargando = false, error = (it as? FalloAsistente)?.detalle ?: "El asistente no respondió. Puedes seguir leyendo.") },
                )
            }
        }
    }
    override fun onCleared() { destruido = true; main.removeCallbacksAndMessages(null); executor.shutdownNow() }
}

data class EstadoActivacion(val clave: String? = null, val cargando: Boolean = false,
    val datos: ActivacionAsistente? = null, val error: String? = null)

/** RF-072: interruptores del asistente para la familia (sus hijos) o la docente (su aula). */
class ActivacionAsistenteViewModel(private val repository: ActivacionAsistenteRepository) : ViewModel() {
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var destruido = false
    var estado by mutableStateOf(EstadoActivacion()); private set

    fun cargarFamilia() = cargar(FAMILIA) { repository.familia() }
    fun cargarAula(aulaId: String) = cargar(AULA + aulaId) { repository.aula(aulaId) }
    fun cambiar(estudianteId: String, activo: Boolean) {
        val clave = estado.clave ?: return
        ejecutar(clave) {
            if (clave == FAMILIA) { repository.cambiarFamilia(estudianteId, activo); repository.familia() }
            else repository.cambiarAula(clave.removePrefix(AULA), activo, listOf(estudianteId))
        }
    }
    fun cambiarTodos(activo: Boolean) {
        val clave = estado.clave?.takeIf { it.startsWith(AULA) } ?: return
        ejecutar(clave) { repository.cambiarAula(clave.removePrefix(AULA), activo, null) }
    }
    fun limpiar() { estado = EstadoActivacion() }
    private fun cargar(clave: String, operacion: () -> ActivacionAsistente) {
        if (estado.clave != clave) estado = EstadoActivacion(clave = clave)
        ejecutar(clave, operacion)
    }
    private fun ejecutar(clave: String, operacion: () -> ActivacionAsistente) {
        if (estado.cargando) return
        estado = estado.copy(cargando = true, error = null)
        executor.execute {
            val r = runCatching(operacion)
            main.post {
                if (!destruido && estado.clave == clave) estado = r.fold(
                    onSuccess = { estado.copy(cargando = false, datos = it) },
                    onFailure = { estado.copy(cargando = false, error = it.message ?: "No se pudo actualizar el asistente.") },
                )
            }
        }
    }
    override fun onCleared() { destruido = true; main.removeCallbacksAndMessages(null); executor.shutdownNow() }
    private companion object { const val FAMILIA = "FAMILIA"; const val AULA = "AULA:" }
}
