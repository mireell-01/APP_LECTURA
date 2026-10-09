package com.lectoaventura.application.shared

import com.lectoaventura.domain.shared.ServicioRepository

class ComprobarServicio(private val repository: ServicioRepository) {
    operator fun invoke() = repository.comprobar()
}
