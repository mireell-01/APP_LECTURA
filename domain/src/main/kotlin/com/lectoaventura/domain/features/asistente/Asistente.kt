package com.lectoaventura.domain.features.asistente

/** RF-072 a RF-074: guía socrática durante la lectura. Las respuestas siempre las decide el servidor. */
data class TurnoAsistente(val emisor: String, val texto: String)
data class ConversacionAsistente(val disponible: Boolean, val restantes: Int, val turnos: List<TurnoAsistente>)
data class RespuestaAsistente(val texto: String, val restantes: Int, val filtrado: Boolean, val cerrada: Boolean)
enum class AtajoAsistente(val texto: String) {
    NO_ENTIENDO("No entiendo la pregunta"),
    DONDE_BUSCO("¿Dónde busco?"),
    PALABRA("¿Qué significa una palabra?"),
    COMO_EMPIEZO("¿Cómo empiezo?"),
}
class FalloAsistente(val detalle: String) : Exception(detalle)
interface AsistenteRepository {
    fun estado(sesionId: String): ConversacionAsistente
    fun enviar(sesionId: String, mensaje: String?, atajo: AtajoAsistente?): RespuestaAsistente
}

/** RF-072: la familia o la docente activan el asistente para cada estudiante. */
data class EstudianteAsistente(val id: String, val alias: String, val avatarCodigo: String, val activo: Boolean)
data class ActivacionAsistente(val plataformaHabilitada: Boolean, val estudiantes: List<EstudianteAsistente>)
interface ActivacionAsistenteRepository {
    fun familia(): ActivacionAsistente
    fun cambiarFamilia(estudianteId: String, activo: Boolean)
    fun aula(aulaId: String): ActivacionAsistente
    fun cambiarAula(aulaId: String, activo: Boolean, estudianteIds: List<String>?): ActivacionAsistente
}
