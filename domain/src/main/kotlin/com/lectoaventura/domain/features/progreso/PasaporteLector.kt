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
data class EstadoPasaporte(
    val pasaporte: PasaporteLector? = null,
    val liga: LigaAula? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val estudianteId: String? = null,
)
interface PasaporteRepository {
    fun obtener(): PasaporteLector
    /** Liga semanal del aula; null si no se pudo consultar. */
    fun liga(): LigaAula? = null
}
class FalloPasaporte(val detalle: String) : RuntimeException(detalle)
