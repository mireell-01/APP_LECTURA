package com.lectoaventura.presentation.features.iam.state

import com.lectoaventura.domain.features.iam.*

data class EstadoGestionIam(
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val error: Boolean = false,
    val completadas: Int = 0,
    val perfiles: List<PerfilGestionIam> = emptyList(),
    val progresosFamiliares: List<ProgresoPerfilFamiliar> = emptyList(),
    val consentimientos: List<ConsentimientoIam> = emptyList(),
    val secretoMfa: String? = null,
    val codigosRecuperacion: List<String>? = null,
    val solicitudes: List<SolicitudDatosIam> = emptyList(),
)
