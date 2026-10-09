package com.lectoaventura.domain.shared

sealed interface EstadoServicio {
    data object Disponible : EstadoServicio
    data object NoDisponible : EstadoServicio
}

fun interface ServicioRepository {
    /** Operación de red bloqueante: ejecutar fuera del hilo principal. */
    fun comprobar(): EstadoServicio
}
