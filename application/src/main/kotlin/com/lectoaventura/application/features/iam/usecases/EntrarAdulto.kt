package com.lectoaventura.application.features.iam.usecases

import com.lectoaventura.domain.features.iam.AccesoAdultoRepository
import com.lectoaventura.domain.features.iam.ErrorAcceso
import com.lectoaventura.domain.features.iam.ResultadoAcceso

/** @requisito RF-003 */
class EntrarAdulto(private val repository: AccesoAdultoRepository) {
    operator fun invoke(correo: String, contrasena: String, codigoMfa: String = ""): ResultadoAcceso {
        val email = correo.trim()
        if (email.length > 254 || !Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(email) ||
            contrasena.isEmpty() || contrasena.length > 128 ||
            (codigoMfa.isNotEmpty() && !Regex("^([0-9]{6}|[a-f0-9]{24})$").matches(codigoMfa))) {
            return ResultadoAcceso.Fallo(ErrorAcceso.DATOS_INVALIDOS)
        }
        return repository.entrar(email, contrasena, codigoMfa)
    }
}

/** @requisito RF-010 */
class SalirAdulto(private val repository: AccesoAdultoRepository) {
    operator fun invoke(): Boolean = repository.salir()
}
