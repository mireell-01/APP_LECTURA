package com.lectoaventura.domain.features.iam

data class PerfilEstudiante(val id: String, val alias: String, val avatarCodigo: String)
data class AulaAcceso(val codigo: String, val nombre: String, val perfiles: List<PerfilEstudiante>, val familiar: Boolean = false)
data class SesionEstudiante(val perfil: PerfilEstudiante, val duracionSegundos: Int)
data class AventuraEducativa(val mundos: List<MundoEducativo> = emptyList())
data class MundoEducativo(val id: String, val nombre: String, val orden: Int, val misiones: List<MisionEducativa>)
data class MisionEducativa(val id: String, val titulo: String, val orden: Int, val lecturas: List<LecturaEducativa>)
data class MapaAventura(val mundos: List<EstadoMundoAventura> = emptyList())
data class EstadoMundoAventura(val id: String, val estado: String, val misiones: List<EstadoMisionAventura>)
data class EstadoMisionAventura(
    val id: String,
    val estado: String,
    val totalLecturas: Int,
    val lecturasCompletadas: Int,
    val asignadaPorDocente: Boolean = false,
)
data class LecturaEducativa(val id: String, val versionId: String, val titulo: String, val rangoEdad: String,
    val dificultad: Int, val tipoTexto: String, val tematica: String, val parrafos: List<String>)

enum class ErrorEstudiante {
    USUARIO_OCUPADO, DATOS_INVALIDOS,
    CODIGO_INVALIDO, AULA_NO_DISPONIBLE, PIN_INVALIDO, CREDENCIALES_INVALIDAS,
    PIN_BLOQUEADO, DEMASIADOS_INTENTOS, SIN_CONEXION, RESPUESTA_INVALIDA, SESION_VENCIDA,
}

sealed interface ResultadoEstudiante<out T> {
    data class Correcto<T>(val valor: T) : ResultadoEstudiante<T>
    data class Fallo(val error: ErrorEstudiante) : ResultadoEstudiante<Nothing>
}

interface AccesoEstudianteRepository {
    fun registrar(usuario: String, password: String, edad: Int): ResultadoEstudiante<Unit> = ResultadoEstudiante.Fallo(ErrorEstudiante.RESPUESTA_INVALIDA)
    fun entrarCuenta(usuario: String, password: String): ResultadoEstudiante<SesionEstudiante> = ResultadoEstudiante.Fallo(ErrorEstudiante.RESPUESTA_INVALIDA)
    fun solicitarRecuperacion(usuario: String): ResultadoEstudiante<Unit> = ResultadoEstudiante.Fallo(ErrorEstudiante.RESPUESTA_INVALIDA)
    /** Operaciones bloqueantes; tokens y PIN nunca se exponen en el estado de UI. */
    fun buscarAula(codigo: String): ResultadoEstudiante<AulaAcceso>
    fun buscarFamilia(): ResultadoEstudiante<AulaAcceso> = ResultadoEstudiante.Fallo(ErrorEstudiante.CREDENCIALES_INVALIDAS)
    fun entrarFamilia(estudianteId: String, pin: String): ResultadoEstudiante<SesionEstudiante> = ResultadoEstudiante.Fallo(ErrorEstudiante.CREDENCIALES_INVALIDAS)
    fun renovar(): ResultadoEstudiante<SesionEstudiante> = ResultadoEstudiante.Fallo(ErrorEstudiante.SESION_VENCIDA)
    fun haySesionPersistida(): Boolean = false
    fun entrar(codigo: String, estudianteId: String, pin: String): ResultadoEstudiante<SesionEstudiante>
    fun salir(): Boolean
    fun olvidarSesion()
}
