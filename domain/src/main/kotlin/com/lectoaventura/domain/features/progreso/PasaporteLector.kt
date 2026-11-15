package com.lectoaventura.domain.features.progreso

data class InsigniaLector(val codigo: String, val nombre: String, val descripcion: String)
data class MundoCompletado(val id: String, val codigo: String, val nombre: String, val orden: Int)
data class PasaporteLector(
    val puntos: Int,
    val nivelLector: Int,
    val puntosSiguienteNivel: Int,
    val lecturasCompletadas: Int,
    val diasRacha: Int,
    val mejorRacha: Int,
    val insignias: List<InsigniaLector>,
    val mundosCompletados: List<MundoCompletado>,
)
/** Un puesto de la liga semanal del aula: solo alias, avatar y puntos; «soyYo» marca al niño. */
data class PuestoLiga(val posicion: Int, val alias: String, val avatarCodigo: String, val puntos: Int, val soyYo: Boolean)
/** Liga semanal con los compañeros del aula; sin aula, «enAula» es falso y no hay participantes. */
data class LigaAula(val enAula: Boolean, val aula: String?, val participantes: List<PuestoLiga>)
/** Aula del niño: EN_AULA, PENDIENTE (esperando a la docente), RECHAZADA o SIN_AULA. */
data class MiAula(val estado: String, val aula: String?)
/** Tarea que la docente asignó al niño: un cuento (versionId) o una misión. */
data class TareaAlumno(val id: String, val titulo: String, val versionId: String?, val misionId: String?, val fechaLimite: String, val completada: Boolean)
/** Mensaje de ánimo de la docente que el niño aún no leyó. */
data class MensajeDocente(val id: String, val texto: String, val creadoEn: String)
data class TareasDelAula(val tareas: List<TareaAlumno>, val mensaje: MensajeDocente?)
data class EstadoPasaporte(
    val pasaporte: PasaporteLector? = null,
    val liga: LigaAula? = null,
    val miAula: MiAula? = null,
    val enviandoAula: Boolean = false,
    val mensajeAula: String? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val estudianteId: String? = null,
    val tareas: List<TareaAlumno> = emptyList(),
    val mensajeDocente: MensajeDocente? = null,
)
interface PasaporteRepository {
    fun obtener(): PasaporteLector
    /** Liga semanal del aula; null si no se pudo consultar. */
    fun liga(): LigaAula? = null
    /** Aula actual o estado de la solicitud para unirse; null si no se pudo consultar. */
    fun miAula(): MiAula? = null
    /** Pide unirse al aula con el código de la docente; ella acepta o rechaza. */
    fun unirmeAula(codigo: String): MiAula = throw FalloPasaporte("No se pudo enviar la solicitud.")
    /** Tareas de la docente y su último mensaje; null si no se pudo consultar. */
    fun tareasDelAula(): TareasDelAula? = null
    /** Marca como leído el mensaje de la docente. */
    fun marcarMensajeLeido(id: String) {}
}
class FalloPasaporte(val detalle: String) : RuntimeException(detalle)
