package com.lectoaventura.domain.features.iam

enum class RolAdulto { DOCENTE, FAMILIAR }

data class SesionAdulto(val usuarioId: String, val roles: Set<RolAdulto>, val duracionSegundos: Int)

enum class ErrorAcceso {
    DATOS_INVALIDOS, CREDENCIALES_INVALIDAS, CORREO_NO_VERIFICADO, MFA_REQUERIDO,
    DEMASIADOS_INTENTOS, SIN_CONEXION, RESPUESTA_INVALIDA, ROL_NO_COMPATIBLE,
}

sealed interface ResultadoAcceso {
    data class Correcto(val sesion: SesionAdulto) : ResultadoAcceso
    data class Fallo(val error: ErrorAcceso) : ResultadoAcceso
}

interface AccesoAdultoRepository {
    /** Operaciones bloqueantes. El adaptador mantiene los secretos fuera de la UI. */
    fun entrar(correo: String, contrasena: String, codigoMfa: String): ResultadoAcceso
    fun renovar(): ResultadoAcceso = ResultadoAcceso.Fallo(ErrorAcceso.CREDENCIALES_INVALIDAS)
    fun haySesionPersistida(): Boolean = false
    /** Borra la sesión local incluso si no es posible revocarla en el servidor. */
    fun salir(): Boolean
    fun olvidarSesion()
}
