package com.lectoaventura.presentation.features.iam.state

import com.lectoaventura.domain.features.iam.SesionAdulto

data class EstadoAcceso(
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val requiereMfa: Boolean = false,
    val sesion: SesionAdulto? = null,
)
