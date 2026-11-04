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
data class EstadoPasaporte(
    val pasaporte: PasaporteLector? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val estudianteId: String? = null,
)
interface PasaporteRepository { fun obtener(): PasaporteLector }
class FalloPasaporte(val detalle: String) : RuntimeException(detalle)
