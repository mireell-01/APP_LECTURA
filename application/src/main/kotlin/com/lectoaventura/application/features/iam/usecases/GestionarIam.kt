package com.lectoaventura.application.features.iam.usecases

import com.lectoaventura.domain.features.iam.*

class GestionarIam(private val repository: GestionIamRepository) {
    operator fun invoke(s: SolicitudIam): ResultadoIam {
        fun email(v: String) = v.length <= 254 && Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(v.trim())
        fun token(v: String) = Regex("[a-f0-9]{64}").matches(v)
        fun id(v: String) = Regex("[a-fA-F0-9]{8}(-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12}").matches(v)
        fun pin(v: String) = Regex("[0-9]{4}").matches(v)
        val valido = when (s) {
            is SolicitudIam.Registro -> s.nombre.trim().length in 2..120 && email(s.correo) && s.password.length in 10..128
            is SolicitudIam.Verificar -> token(s.token)
            is SolicitudIam.Recuperar -> email(s.correo)
            is SolicitudIam.ReenviarVerificacion -> email(s.correo)
            is SolicitudIam.Restablecer -> token(s.token) && s.password.length in 10..128
            SolicitudIam.Consultar, SolicitudIam.ConsultarSolicitudes, SolicitudIam.VincularDispositivo, SolicitudIam.DesvincularDispositivo -> true
            is SolicitudIam.Consentir -> s.aceptado && s.version.trim().length in 1..40 && s.evidencia.trim().length in 1..1024 &&
                ((s.tipo == "PARENTAL" && s.institucion.isEmpty()) || (s.tipo == "INSTITUCIONAL" && id(s.institucion)))
            is SolicitudIam.Revocar -> id(s.id)
            is SolicitudIam.CrearPerfil -> s.alias.trim().length in 2..60 && s.anio in 2000..2200 && s.mes in 1..12 &&
                Regex("[A-Z0-9_-]{1,60}").matches(s.avatar) && pin(s.pin) && id(s.consentimiento)
            is SolicitudIam.VincularCuentaEstudiante -> s.aceptado && Regex("^[a-z0-9_]{3,30}$").matches(s.usuario.trim().lowercase()) && Regex("^[A-Za-z0-9._-]{1,40}$").matches(s.versionPolitica)
            is SolicitudIam.CambiarPin -> id(s.id) && pin(s.pin)
            is SolicitudIam.ConfigurarMfa -> s.password.length in 1..128
            is SolicitudIam.ActivarMfa -> Regex("[0-9]{6}").matches(s.codigo)
            is SolicitudIam.Exportar -> id(s.id)
            is SolicitudIam.Eliminar -> id(s.id)
        }
        return if (valido) repository.ejecutar(s) else ResultadoIam.Fallo("Revisa los campos. Completa todos los datos y utiliza el formato indicado.")
    }
}
