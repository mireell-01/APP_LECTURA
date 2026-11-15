package com.lectoaventura.domain.features.escuela

data class AulaDocente(val id:String,val nombre:String,val grado:Int,val anioLectivo:Int,val codigo:String,val estado:String,val institucion:String,val estudiantes:Int)
data class InstitucionDocente(val id:String,val nombre:String)
data class ConsentimientoInstitucional(val id:String,val institucionId:String,val versionPolitica:String)
data class EstudianteAula(val id:String,val alias:String,val avatarCodigo:String,val estado:String,val habilidades:List<com.lectoaventura.domain.features.progreso.HabilidadLector>,val pendientesRevision:Int,val ultimaLectura:String? = null)
data class RespuestaDocente(val id:String,val estudianteId:String,val alias:String,val titulo:String,val enunciado:String,val contenido:Map<String,String>,val pistasUsadas:Int,val habilidad:String,val versionId:String)
data class RubricaDocente(val nivel:Int,val nombre:String,val descripcion:String)
/** Un niño de una tarea y si ya la terminó. */
data class AlumnoTarea(val alias:String,val avatarCodigo:String,val completada:Boolean)
data class AsignacionDocente(val id:String,val titulo:String,val fechaLimite:String,val estado:String,val destinatarios:Int,val completadas:Int,val alumnos:List<AlumnoTarea> = emptyList())
data class MisionAsignableDocente(val id:String,val titulo:String,val mundo:String)
data class TarjetaAccesoDocente(val alias:String,val avatarCodigo:String,val codigoAula:String,val aula:String,val pin:String)
data class CredencialImportadaDocente(val fila:Int,val id:String,val alias:String,val avatarCodigo:String,val pin:String)
data class FilaRechazadaImportacion(val fila:Int,val alias:String,val motivo:String)
data class ResultadoImportacionCsv(val credenciales:List<CredencialImportadaDocente>,val rechazadas:List<FilaRechazadaImportacion>)
data class InformeImportacionCsv(val creados:Int,val rechazadas:List<FilaRechazadaImportacion>)
data class ActividadDetalleDocente(val id:String,val enunciado:String,val habilidad:String,val correcta:Boolean?,val pistasUsadas:Int,val evidencias:List<String>)
data class SesionDetalleDocente(val id:String,val titulo:String,val estado:String,val iniciadaEn:String,val finalizadaEn:String?,val cantidadRespuestas:Int,val tasaAciertoSinPista:Double?,val pistasUsadas:Int,val respuestas:List<ActividadDetalleDocente>)
data class DetalleEstudianteDocente(val id:String,val alias:String,val sesiones:List<SesionDetalleDocente>)
data class EstadoEscuela(val aulas:List<AulaDocente> = emptyList(),val instituciones:List<InstitucionDocente> = emptyList(),val consentimientos:List<ConsentimientoInstitucional> = emptyList(),val estudiantes:List<EstudianteAula> = emptyList(),val respuestas:List<RespuestaDocente> = emptyList(),val rubrica:List<RubricaDocente> = emptyList(),val asignaciones:List<AsignacionDocente> = emptyList(),val misionesAsignables:List<MisionAsignableDocente> = emptyList(),val detalleEstudiante:DetalleEstudianteDocente? = null,val tarjetasAcceso:List<TarjetaAccesoDocente> = emptyList(),val informeImportacion:InformeImportacionCsv? = null,val cargando:Boolean = false,val error:String? = null,val mensaje:String? = null,val asignando:Boolean = false,val solicitudes:List<SolicitudAula> = emptyList())
/** Un niño con cuenta propia que pidió unirse al aula con su código. */
data class SolicitudAula(val id:String,val alias:String,val avatarCodigo:String,val edad:Int?)
data class NuevaAula(val id:String,val institucionId:String,val consentimientoId:String,val nombre:String,val grado:Int,val anioLectivo:Int)
data class NuevoEstudianteAula(val id:String,val alias:String,val anioNacimiento:Int,val mesNacimiento:Int,val avatarCodigo:String,val pin:String)
data class NuevaAsignacion(val id:String,val versionId:String?,val titulo:String,val fechaLimite:String,val estudianteIds:List<String>,val misionId:String? = null)
interface EscuelaRepository {
    fun contexto(): Pair<List<InstitucionDocente>,List<ConsentimientoInstitucional>>
    fun listar(): List<AulaDocente>
    fun detalle(id:String): Triple<List<EstudianteAula>,List<RubricaDocente>,List<AsignacionDocente>>
    fun historialEstudiante(aulaId:String,estudianteId:String):DetalleEstudianteDocente
    fun misionesDisponibles(aulaId:String):List<MisionAsignableDocente>
    fun crear(input:NuevaAula):String
    fun matricular(aulaId:String,input:NuevoEstudianteAula)
    fun importarCsv(aulaId:String,contenido:String):ResultadoImportacionCsv
    fun asignar(aulaId:String,input:NuevaAsignacion)
    fun pendientes(aulaId:String):Pair<List<RespuestaDocente>,List<RubricaDocente>>
    fun valorar(respuestaId:String,nivel:Int,retroalimentacion:String)
    /** RF-075: borrador sugerido para la docente; ella lo revisa antes de guardarlo. */
    fun borradorRetroalimentacion(respuestaId:String):String = ""
    /** Archiva un aula propia; queda de solo lectura. */
    fun archivar(aulaId:String) {}
    /** Solicitudes pendientes para unirse al aula. */
    fun solicitudes(aulaId:String):List<SolicitudAula> = emptyList()
    /** Acepta (matricula con la misma cuenta) o rechaza una solicitud. */
    fun decidirSolicitud(solicitudId:String,aceptar:Boolean) {}
    /** Tarjetas con PIN nuevo para los estudiantes elegidos; devuelve las tarjetas y cuántos se omitieron. */
    /** Mensaje corto de ánimo para un niño del aula. */
    fun enviarMensaje(aulaId:String,estudianteId:String,texto:String) {}
    fun tarjetasAcceso(aulaId:String,estudianteIds:List<String>):Pair<List<CredencialImportadaDocente>,Int> = emptyList<CredencialImportadaDocente>() to 0
}
