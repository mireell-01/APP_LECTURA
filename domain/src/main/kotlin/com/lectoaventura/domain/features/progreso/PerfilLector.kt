package com.lectoaventura.domain.features.progreso

data class HabilidadLector(
    val codigo: String, val nombre: String, val valor: Double, val itemsContados: Int,
    val nivel: String?, val etiqueta: String, val aReforzar: Boolean,
)
data class RecomendacionLector(val id: String, val versionId: String, val titulo: String, val motivo: String)
data class PerfilLector(
    val habilidades: List<HabilidadLector>, val lecturasCompletadas: Int,
    val actividadesValoradas: Int, val pendientesRevision: Int,
    val recomendaciones: List<RecomendacionLector>,
)
data class EstadoProgreso(val perfil: PerfilLector? = null, val cargando: Boolean = false, val error: String? = null, val estudianteId: String? = null)
interface ProgresoRepository { fun obtener(): PerfilLector }
class FalloProgreso(val detalle: String) : RuntimeException(detalle)
