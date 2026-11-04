package com.lectoaventura.domain.features.progreso

data class OpcionReto(val id: String, val texto: String)
data class ContextoReto(val id: String, val texto: String)
data class RetoDelDia(
    val id: String,
    val fecha: String,
    val estado: String,
    val habilidad: String,
    val titulo: String,
    val contexto: List<ContextoReto>,
    val itemId: String,
    val enunciado: String,
    val instrucciones: String,
    val multiple: Boolean,
    val opciones: List<OpcionReto>,
)
data class ResultadoReto(val correcta: Boolean, val completado: Boolean, val puntosOtorgados: Int, val retroalimentacion: String?)
data class EstadoReto(
    val reto: RetoDelDia? = null,
    val resultado: ResultadoReto? = null,
    val cargando: Boolean = false,
    val enviando: Boolean = false,
    val error: String? = null,
    val estudianteId: String? = null,
)
interface RetoRepository {
    fun obtener(): RetoDelDia
    fun responder(itemId: String, opcionIds: List<String>): ResultadoReto
}
class FalloReto(val detalle: String) : RuntimeException(detalle)
