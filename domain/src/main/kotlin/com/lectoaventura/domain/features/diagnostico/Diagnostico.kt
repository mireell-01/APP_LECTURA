package com.lectoaventura.domain.features.diagnostico

data class OpcionDiagnostico(val id: String, val texto: String)
data class ContextoDiagnostico(val parrafo: Int, val texto: String)
data class ItemDiagnostico(
    val id: String,
    val habilidad: String,
    val numero: Int,
    val titulo: String,
    val contexto: List<ContextoDiagnostico>,
    val instrucciones: String,
    val enunciado: String,
    val opciones: List<OpcionDiagnostico>,
    val multiple: Boolean,
)
data class HabilidadDiagnostico(
    val codigo: String,
    val nombre: String,
    val items: Int,
    val correctas: Int,
    val valor: Double,
    val nivel: String,
    val etiqueta: String,
)
data class ResumenDiagnostico(
    val id: String,
    val estado: String,
    val rangoEdad: String,
    val total: Int,
    val respondidos: Int,
    val finalizado: Boolean,
    val item: ItemDiagnostico? = null,
    val habilidades: List<HabilidadDiagnostico> = emptyList(),
)
data class ResultadoRespuestaDiagnostico(
    val correcta: Boolean,
    val retroalimentacion: String,
    val respondidos: Int,
    val total: Int,
)
data class EstadoDiagnostico(
    val resumen: ResumenDiagnostico? = null,
    val respuesta: ResultadoRespuestaDiagnostico? = null,
    val seleccionadas: Set<String> = emptySet(),
    val cargando: Boolean = false,
    val error: String? = null,
    val noDisponible: Boolean = false,
    val aviso: String? = null,
    val visible: Boolean = false,
    val claveRespuestaPendiente: String? = null,
)
interface DiagnosticoRepository {
    fun iniciar(): ResumenDiagnostico
    fun siguiente(id: String): ResumenDiagnostico
    fun responder(id: String, itemId: String, opciones: List<String>, clave: String): ResultadoRespuestaDiagnostico
    fun pausar(id: String): ResumenDiagnostico
    fun finalizar(id: String): ResumenDiagnostico
}
class FalloDiagnostico(val detalle: String, val sinBanco: Boolean = false) : RuntimeException(detalle)
