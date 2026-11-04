package com.lectoaventura.presentation.features.escuela

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.lectoaventura.domain.features.escuela.*
import java.util.UUID
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.concurrent.Executors

class EscuelaViewModel(private val repository: EscuelaRepository) : ViewModel() {
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var generation = 0
    private var destroyed = false
    var estado by mutableStateOf(EstadoEscuela())
        private set

    fun cargar() {
        val current = ++generation
        estado = EstadoEscuela(cargando = true)
        executor.execute {
            val result = runCatching { val context = repository.contexto(); Triple(context, repository.listar(), Unit) }
            main.post {
                if (!destroyed && generation == current) estado = result.fold(
                    { EstadoEscuela(aulas = it.second, instituciones = it.first.first, consentimientos = it.first.second) },
                    { EstadoEscuela(error = mensaje(it)) },
                )
            }
        }
    }

    fun detalle(id: String) = operar { current ->
        val detail = repository.detalle(id)
        val pending = repository.pendientes(id)
        current.copy(
            estudiantes = detail.first,
            rubrica = detail.second,
            asignaciones = detail.third,
            respuestas = pending.first,
            mensaje = null,
        )
    }

    fun crearAula(institucion: InstitucionDocente?, consentimiento: ConsentimientoInstitucional?, nombre: String, grado: Int, anio: Int) {
        if (institucion == null || consentimiento == null) { estado = estado.copy(error = "Tu cuenta aún no tiene institución y autorización vigentes vinculadas."); return }
        val id = UUID.randomUUID().toString()
        operar { current ->
            val code = repository.crear(NuevaAula(id, institucion.id, consentimiento.id, nombre, grado, anio))
            val aulas = repository.listar()
            current.copy(aulas = aulas, mensaje = "Aula creada. Código: $code", error = null)
        }
    }

    fun matricular(aulaId: String, alias: String, nacimiento: Int, mes: Int, pin: String) {
        if (alias.isBlank() || pin.length != 4) { estado = estado.copy(error = "Completa el alias y un PIN de cuatro dígitos."); return }
        operar { current ->
            repository.matricular(
                aulaId,
                NuevoEstudianteAula(UUID.randomUUID().toString(), alias.trim(), nacimiento, mes, "BUHO", pin),
            )
            val data = repository.detalle(aulaId)
            current.copy(estudiantes = data.first, mensaje = "Estudiante matriculado.", error = null)
        }
    }

    fun asignar(aulaId: String, versionId: String, titulo: String, estudiantes: List<String>) {
        if (estudiantes.isEmpty()) {
            estado = estado.copy(error = "Selecciona al menos un estudiante.")
            return
        }
        val limite = LocalDate.now(ZoneOffset.UTC).plusDays(7).atStartOfDay().toInstant(ZoneOffset.UTC).toString()
        operar { current ->
            repository.asignar(
                aulaId,
                NuevaAsignacion(UUID.randomUUID().toString(), versionId, titulo, limite, estudiantes),
            )
            val aulas = repository.listar()
            val detail = repository.detalle(aulaId)
            current.copy(
                aulas = aulas,
                asignaciones = detail.third,
                mensaje = "Lectura asignada por siete días.",
                error = null,
            )
        }
    }

    fun valorar(respuestaId: String, nivel: Int, comentario: String, aulaId: String) = operar { current ->
        repository.valorar(respuestaId, nivel, comentario)
        val pending = repository.pendientes(aulaId)
        val data = repository.detalle(aulaId)
        current.copy(
            estudiantes = data.first,
            rubrica = data.second,
            asignaciones = data.third,
            respuestas = pending.first,
            mensaje = "Respuesta valorada; el progreso del estudiante se actualizó.",
            error = null,
        )
    }

    private fun operar(block: (EstadoEscuela) -> EstadoEscuela) {
        if (destroyed || estado.cargando) return
        val current = generation
        val previous = estado
        estado = previous.copy(cargando = true, error = null, mensaje = null)
        executor.execute {
            val result = runCatching { block(previous) }
            main.post {
                if (!destroyed && generation == current) {
                    estado = result.fold(
                        { it.copy(cargando = false) },
                        { previous.copy(cargando = false, error = mensaje(it)) },
                    )
                }
            }
        }
    }
    private fun mensaje(t: Throwable) =
        t.message ?: "No pudimos completar la operación. Comprueba la conexión."

    fun limpiarSesion() {
        generation++
        estado = EstadoEscuela()
    }

    override fun onCleared() {
        destroyed = true
        generation++
        main.removeCallbacksAndMessages(null)
        executor.shutdownNow()
    }
}
