package com.lectoaventura.domain.features.lectura

import com.lectoaventura.domain.features.biblioteca.ImagenCuento

data class OracionLectura(val id: String, val orden: Int, val parrafo: Int, val texto: String)
data class OpcionLectura(val id: String, val texto: String)
data class ActividadLectura(
    val id: String, val momento: String, val tipo: String, val modalidad: String,
    val habilidad: String, val enunciado: String, val instrucciones: String,
    val opciones: List<OpcionLectura>, val multiple: Boolean,
    val requiereJustificacion: Boolean, val justificaciones: List<OpcionLectura>,
)
data class ParrafoApoyo(val parrafo: Int, val texto: String)
data class ResultadoLectura(val correcta: Boolean?, val cerrada: Boolean, val intentos: Int,
    val pistasUsadas: Int, val retroalimentacion: String, val explicacionModelada: Boolean,
    val referenciaTexto: String? = null, val parrafosApoyo: List<ParrafoApoyo> = emptyList())
/** Valor que enseña el cuento; la moraleja y la pregunta llegan al terminar de leer. */
data class ValorCuento(val nombre: String, val emoji: String, val moraleja: String?, val pregunta: String?)
data class SesionLectura(
    val id: String, val versionId: String, val titulo: String, val rangoEdad: String, val estado: String,
    val prediccion: String?, val reflexion: String?, val oraciones: List<OracionLectura>,
    val imagenes: List<ImagenCuento>, val actividad: ActividadLectura?,
    val respondidas: Int, val total: Int, val pendientesRevision: Int,
    val ultimoResultado: ResultadoLectura?,
    val valor: ValorCuento? = null,
)
data class RespuestaLectura(val opcionIds: List<String> = emptyList(), val oracionIds: List<String> = emptyList(),
    val texto: String = "", val justificacion: String = "", val justificacionOpcionId: String? = null)
data class EnvioLectura(val sesion: SesionLectura, val resultado: ResultadoLectura)
class FalloLectura(val detalle: String, val reintentable: Boolean) : Exception(detalle)
interface LecturaRepository {
    fun abrir(versionId: String, clave: String, repetir: Boolean = false): SesionLectura
    fun obtener(id: String): SesionLectura
    fun predecir(id: String, texto: String): SesionLectura
    fun responder(id: String, itemId: String, clave: String, respuesta: RespuestaLectura): EnvioLectura
    fun finalizar(id: String, texto: String): SesionLectura
}
