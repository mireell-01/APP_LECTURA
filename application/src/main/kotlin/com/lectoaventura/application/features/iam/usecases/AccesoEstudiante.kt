package com.lectoaventura.application.features.iam.usecases

import com.lectoaventura.domain.features.iam.*
import java.util.Locale

class BuscarAula(private val repository: AccesoEstudianteRepository) {
    operator fun invoke(codigo: String): ResultadoEstudiante<AulaAcceso> {
        val normalizado = codigo.trim().uppercase(Locale.ROOT)
        if (!Regex("^[ABCDEFGHJKMNPQRSTUVWXYZ23456789]{6}$").matches(normalizado))
            return ResultadoEstudiante.Fallo(ErrorEstudiante.CODIGO_INVALIDO)
        return repository.buscarAula(normalizado)
    }
}

class EntrarEstudiante(private val repository: AccesoEstudianteRepository) {
    operator fun invoke(aula: AulaAcceso, perfilId: String, pin: String): ResultadoEstudiante<SesionEstudiante> {
        if (!Regex("^[0-9]{4}$").matches(pin)) return ResultadoEstudiante.Fallo(ErrorEstudiante.PIN_INVALIDO)
        if ((!aula.familiar && !Regex("^[ABCDEFGHJKMNPQRSTUVWXYZ23456789]{6}$").matches(aula.codigo)) || aula.perfiles.none { it.id == perfilId })
            return ResultadoEstudiante.Fallo(ErrorEstudiante.CREDENCIALES_INVALIDAS)
        // El servidor vuelve a validar matrícula, consentimiento, PIN y bloqueo.
        return if (aula.familiar) repository.entrarFamilia(perfilId, pin) else repository.entrar(aula.codigo, perfilId, pin)
    }
}
