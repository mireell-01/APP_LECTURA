package com.lectoaventura.presentation.features.iam.state

import com.lectoaventura.domain.features.iam.*

data class EstadoEstudiante(
    val cargando: Boolean = false,
    val aula: AulaAcceso? = null,
    val perfil: PerfilEstudiante? = null,
    val sesion: SesionEstudiante? = null,
    val mensaje: String? = null,
)
