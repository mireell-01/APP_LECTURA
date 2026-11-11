package com.lectoaventura.presentation.features.escuela

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.lectoaventura.domain.features.escuela.*
import java.util.UUID
import java.time.Instant
import java.time.temporal.ChronoUnit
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
        val missions = repository.misionesDisponibles(id)
        val requests = runCatching { repository.solicitudes(id) }.getOrDefault(emptyList())
        current.copy(
            solicitudes = requests,
            estudiantes = detail.first,
            rubrica = detail.second,
            asignaciones = detail.third,
            misionesAsignables = missions,
            respuestas = pending.first,
            detalleEstudiante = null,
            informeImportacion = null,
            mensaje = null,
        )
    }

    /** La docente acepta o rechaza a un niño que pidió unirse; luego se recarga el aula. */
    fun decidirSolicitud(aulaId: String, solicitudId: String, aceptar: Boolean) = operar { current ->
        val alias = current.solicitudes.firstOrNull { it.id == solicitudId }?.alias.orEmpty()
        repository.decidirSolicitud(solicitudId, aceptar)
        val detail = repository.detalle(aulaId)
        current.copy(
            estudiantes = detail.first, asignaciones = detail.third,
            solicitudes = runCatching { repository.solicitudes(aulaId) }.getOrDefault(emptyList()),
            aulas = runCatching { repository.listar() }.getOrDefault(current.aulas),
            mensaje = if (aceptar) "$alias ya está en tu aula." else "Solicitud de $alias rechazada.", error = null,
        )
    }

    fun historialEstudiante(aulaId: String, estudianteId: String) = operar { current ->
        current.copy(
            detalleEstudiante = repository.historialEstudiante(aulaId, estudianteId),
            mensaje = null,
        )
    }

    fun archivarAula(aulaId: String) {
        operar { current ->
            repository.archivar(aulaId)
            current.copy(aulas = repository.listar(), estudiantes = emptyList(), mensaje = "Aula archivada.", error = null)
        }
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

    fun matricular(aulaId: String, alias: String, nacimiento: Int, mes: Int, pin: String, avatar: String) {
        val anioActual = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        val aviso = when {
            alias.trim().length < 2 -> "Escribe un alias de al menos 2 letras."
            nacimiento !in (anioActual - 13)..(anioActual - 5) || mes !in 1..12 -> "Revisa el año y el mes: la edad debe estar entre 5 y 13 años."
            pin.length != 4 -> "El PIN debe tener 4 números."
            pin.toSet().size == 1 || "01234567890123456789".contains(pin) || "98765432109876543210".contains(pin) || pin == nacimiento.toString() ->
                "Ese PIN es fácil de adivinar. Evita números repetidos (1111), seguidos (1234) y el año de nacimiento."
            else -> null
        }
        if (aviso != null) { estado = estado.copy(error = aviso, mensaje = null); return }
        operar { current ->
            val aula = current.aulas.firstOrNull { it.id == aulaId }
                ?: error("Actualiza las aulas antes de matricular estudiantes.")
            repository.matricular(
                aulaId,
                NuevoEstudianteAula(UUID.randomUUID().toString(), alias.trim(), nacimiento, mes, avatar, pin),
            )
            val refreshedClassrooms = runCatching { repository.listar() }.getOrNull()
            val refreshedStudents = runCatching { repository.detalle(aulaId).first }.getOrNull()
            current.copy(
                aulas = refreshedClassrooms ?: current.aulas,
                estudiantes = refreshedStudents ?: current.estudiantes,
                tarjetasAcceso = current.tarjetasAcceso + TarjetaAccesoDocente(alias.trim(), avatar, aula.codigo, aula.nombre, pin),
                mensaje = if (refreshedStudents != null)
                    "Estudiante matriculado. Su tarjeta de acceso está lista para imprimir."
                else
                    "Estudiante matriculado y tarjeta lista. Actualiza el aula para ver la lista.",
                error = null,
            )
        }
    }

    fun limpiarTarjetasAcceso() {
        estado = estado.copy(tarjetasAcceso = emptyList())
    }

    fun importarCsv(aulaId: String, contenido: String) = operar { current ->
        val aula = current.aulas.firstOrNull { it.id == aulaId }
            ?: error("Actualiza las aulas antes de importar estudiantes.")
        val result = repository.importarCsv(aulaId, contenido)
        val refreshedClassrooms = runCatching { repository.listar() }.getOrNull()
        val refreshedStudents = runCatching { repository.detalle(aulaId).first }.getOrNull()
        current.copy(
            aulas = refreshedClassrooms ?: current.aulas,
            estudiantes = refreshedStudents ?: current.estudiantes,
            tarjetasAcceso = current.tarjetasAcceso + result.credenciales.map {
                TarjetaAccesoDocente(it.alias, it.avatarCodigo, aula.codigo, aula.nombre, it.pin)
            },
            informeImportacion = InformeImportacionCsv(result.credenciales.size, result.rechazadas),
            mensaje = if (refreshedStudents != null)
                "Importación lista: ${result.credenciales.size} estudiantes matriculados y ${result.rechazadas.size} filas rechazadas."
            else
                "Importación lista y tarjetas conservadas. Actualiza el aula para ver a los estudiantes.",
            error = null,
        )
    }

    fun asignar(aulaId: String, versionId: String, titulo: String, estudiantes: List<String>) {
        if (estudiantes.isEmpty()) {
            estado = estado.copy(error = "Selecciona al menos un estudiante.")
            return
        }
        val limite = Instant.now().plus(7, ChronoUnit.DAYS).toString()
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

    fun asignarMision(aulaId: String, misionId: String, titulo: String, estudiantes: List<String>) {
        if (estudiantes.isEmpty()) {
            estado = estado.copy(error = "Selecciona al menos un estudiante.")
            return
        }
        val limite = Instant.now().plus(7, ChronoUnit.DAYS).toString()
        operar { current ->
            repository.asignar(
                aulaId,
                NuevaAsignacion(UUID.randomUUID().toString(), null, titulo, limite, estudiantes, misionId),
            )
            val aulas = repository.listar()
            val detail = repository.detalle(aulaId)
            current.copy(
                aulas = aulas,
                asignaciones = detail.third,
                mensaje = "Misión asignada por siete días.",
                error = null,
            )
        }
    }

    /** RF-075: pide un borrador de comentario; solo rellena el campo, la docente decide qué guardar. */
    fun sugerirComentario(respuestaId: String, onTexto: (String) -> Unit) {
        executor.execute {
            val r = runCatching { repository.borradorRetroalimentacion(respuestaId) }
            main.post { if (!destroyed) r.onSuccess { if (it.isNotBlank()) onTexto(it) }.onFailure { estado = estado.copy(error = mensaje(it)) } }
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
