package com.lectoaventura.domain.features.iam

import com.lectoaventura.domain.features.progreso.HabilidadLector

data class ConsentimientoIam(val id: String, val tipo: String, val version: String, val revocado: Boolean)
data class PerfilGestionIam(val id: String, val alias: String, val avatar: String, val estado: String)
data class RecomendacionAcompanamientoFamiliar(val codigo: String, val habilidad: String, val consejo: String)
data class ProgresoPerfilFamiliar(
    val id: String,
    val alias: String,
    val avatar: String,
    val habilidades: List<HabilidadLector>,
    val lecturasCompletadas: Int,
    val tiempoLectura7DiasSegundos: Long = 0,
    val recomendacionesAcompanamiento: List<RecomendacionAcompanamientoFamiliar> = emptyList(),
)
data class SolicitudDatosIam(val id: String, val tipo: String, val estado: String, val jsonUrl: String? = null, val pdfUrl: String? = null)

sealed interface SolicitudIam {
    data class Registro(val nombre: String, val correo: String, val password: String, val rol: RolAdulto) : SolicitudIam
    data class Verificar(val token: String) : SolicitudIam
    data class Recuperar(val correo: String) : SolicitudIam
    data class ReenviarVerificacion(val correo: String) : SolicitudIam
    data class Restablecer(val token: String, val password: String) : SolicitudIam
    data object Consultar : SolicitudIam
    data object ConsultarSolicitudes : SolicitudIam
    data object VincularDispositivo : SolicitudIam
    data object DesvincularDispositivo : SolicitudIam
    data class Consentir(val tipo: String, val version: String, val evidencia: String, val institucion: String, val aceptado: Boolean) : SolicitudIam
    data class Revocar(val id: String) : SolicitudIam
    data class CrearPerfil(val alias: String, val anio: Int, val mes: Int, val avatar: String, val pin: String, val consentimiento: String) : SolicitudIam
    data class VincularCuentaEstudiante(val usuario: String, val versionPolitica: String, val aceptado: Boolean) : SolicitudIam
    data class CambiarPin(val id: String, val pin: String) : SolicitudIam
    data class ConfigurarMfa(val password: String) : SolicitudIam
    data class ActivarMfa(val codigo: String) : SolicitudIam
    data class Exportar(val id: String) : SolicitudIam
    data class Eliminar(val id: String) : SolicitudIam
}

data class DatosIam(
    val mensaje: String = "",
    val perfiles: List<PerfilGestionIam>? = null,
    val progresosFamiliares: List<ProgresoPerfilFamiliar>? = null,
    val consentimientos: List<ConsentimientoIam>? = null,
    val secretoMfa: String? = null,
    val codigosRecuperacion: List<String>? = null,
    val solicitudes: List<SolicitudDatosIam>? = null,
)
sealed interface ResultadoIam {
    data class Correcto(val datos: DatosIam) : ResultadoIam
    data class Fallo(val mensaje: String, val sesionVencida: Boolean = false) : ResultadoIam
}
interface GestionIamRepository {
    fun ejecutar(solicitud: SolicitudIam): ResultadoIam
}

interface DispositivoFamiliarStore {
    fun guardar(token: String)
    fun leer(): String?
    fun borrar()
}
