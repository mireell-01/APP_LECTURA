package com.lectoaventura.domain.features.escuela

data class AulaDocente(val id:String,val nombre:String,val grado:Int,val anioLectivo:Int,val codigo:String,val estado:String,val institucion:String,val estudiantes:Int)
data class InstitucionDocente(val id:String,val nombre:String)
data class ConsentimientoInstitucional(val id:String,val institucionId:String,val versionPolitica:String)
data class EstudianteAula(val id:String,val alias:String,val avatarCodigo:String,val estado:String,val habilidades:List<com.lectoaventura.domain.features.progreso.HabilidadLector>,val pendientesRevision:Int)
data class RespuestaDocente(val id:String,val estudianteId:String,val alias:String,val titulo:String,val enunciado:String,val contenido:Map<String,String>,val pistasUsadas:Int,val habilidad:String,val versionId:String)
data class RubricaDocente(val nivel:Int,val nombre:String,val descripcion:String)
data class AsignacionDocente(val id:String,val titulo:String,val fechaLimite:String,val estado:String,val destinatarios:Int,val completadas:Int)
data class EstadoEscuela(val aulas:List<AulaDocente> = emptyList(),val instituciones:List<InstitucionDocente> = emptyList(),val consentimientos:List<ConsentimientoInstitucional> = emptyList(),val estudiantes:List<EstudianteAula> = emptyList(),val respuestas:List<RespuestaDocente> = emptyList(),val rubrica:List<RubricaDocente> = emptyList(),val asignaciones:List<AsignacionDocente> = emptyList(),val cargando:Boolean = false,val error:String? = null,val mensaje:String? = null,val asignando:Boolean = false)
data class NuevaAula(val id:String,val institucionId:String,val consentimientoId:String,val nombre:String,val grado:Int,val anioLectivo:Int)
data class NuevoEstudianteAula(val id:String,val alias:String,val anioNacimiento:Int,val mesNacimiento:Int,val avatarCodigo:String,val pin:String)
data class NuevaAsignacion(val id:String,val versionId:String,val titulo:String,val fechaLimite:String,val estudianteIds:List<String>)
interface EscuelaRepository {
    fun contexto(): Pair<List<InstitucionDocente>,List<ConsentimientoInstitucional>>
    fun listar(): List<AulaDocente>
    fun detalle(id:String): Triple<List<EstudianteAula>,List<RubricaDocente>,List<AsignacionDocente>>
    fun crear(input:NuevaAula):String
    fun matricular(aulaId:String,input:NuevoEstudianteAula)
    fun asignar(aulaId:String,input:NuevaAsignacion)
    fun pendientes(aulaId:String):Pair<List<RespuestaDocente>,List<RubricaDocente>>
    fun valorar(respuestaId:String,nivel:Int,retroalimentacion:String)
}
