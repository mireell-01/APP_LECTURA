package com.lectoaventura.data.features.escuela

import com.lectoaventura.data.features.aventura.readLimitedTo
import com.lectoaventura.data.features.iam.repositories.HttpAccesoAdultoRepository
import com.lectoaventura.domain.features.escuela.*
import com.lectoaventura.domain.features.progreso.HabilidadLector
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class HttpEscuelaRepository(private val base:String,private val acceso:HttpAccesoAdultoRepository):EscuelaRepository {
    private fun request(method:String,path:String,body:JSONObject?=null):JSONObject=synchronized(acceso) {
        var token=acceso.tokenParaGestion() ?: run {
            val refreshed=acceso.renovar()
            if(refreshed is com.lectoaventura.domain.features.iam.ResultadoAcceso.Correcto) acceso.tokenParaGestion() else null
        } ?: error("Tu sesión terminó. Vuelve a entrar.")
        fun fetch(current:String):JSONObject {
            val connection=(URL(base.trimEnd('/')+"/"+path).openConnection() as HttpURLConnection).apply {
                requestMethod=method;connectTimeout=5000;readTimeout=12000;instanceFollowRedirects=false;useCaches=false
                setRequestProperty("Accept","application/json");setRequestProperty("Authorization","Bearer $current")
                body?.let { doOutput=true;setRequestProperty("Content-Type","application/json; charset=utf-8");outputStream.use{o->o.write(it.toString().toByteArray(Charsets.UTF_8))} }
            }
            try {
                val status=connection.responseCode
                if(status==401) throw IllegalStateException("La sesión necesita actualizarse.")
                if(status !in 200..299) throw IllegalStateException(when(status){403->"No tienes permiso para esta aula.";404->"El aula o la respuesta ya no están disponibles.";409->"El registro cambió. Actualiza la pantalla e inténtalo de nuevo.";429->"Espera un momento y vuelve a intentarlo.";else->"No se pudo completar la operación. Comprueba la conexión."})
                return if(status==204) JSONObject() else JSONObject(connection.inputStream.use{String(it.readLimitedTo(1_000_000),Charsets.UTF_8)})
            } finally { connection.disconnect() }
        }
        try { fetch(token) } catch(e:IllegalStateException) {
            if(e.message!="La sesión necesita actualizarse.") throw e
            token=acceso.renovar().let{if(it is com.lectoaventura.domain.features.iam.ResultadoAcceso.Correcto) acceso.tokenParaGestion() else null} ?: throw IllegalStateException("Tu sesión terminó. Vuelve a entrar.")
            fetch(token)
        }
    }
    private fun JSONObject.array(key:String):JSONArray=getJSONArray(key)
    override fun contexto():Pair<List<InstitucionDocente>,List<ConsentimientoInstitucional>> {
        val j=request("GET","aulas/contexto")
        val i=j.array("instituciones").let{(0 until it.length()).map{n->it.getJSONObject(n).let{x->InstitucionDocente(x.getString("id"),x.getString("nombre"))}}}
        val c=j.array("consentimientos").let{(0 until it.length()).map{n->it.getJSONObject(n).let{x->ConsentimientoInstitucional(x.getString("id"),x.getString("institucionId"),x.getString("versionPolitica"))}}}
        return i to c
    }
    override fun listar()=request("GET","aulas").array("aulas").let{a->(0 until a.length()).map{a.getJSONObject(it).let{x->AulaDocente(x.getString("id"),x.getString("nombre"),x.getInt("grado"),x.getInt("anioLectivo"),x.getString("codigo"),x.getString("estado"),x.getString("institucion"),x.getInt("estudiantes"))}}}
    private fun skill(x:JSONObject)=HabilidadLector(x.getString("codigo"),x.getString("nombre"),x.getDouble("valor"),x.getInt("itemsContados"),if(x.isNull("nivel"))null else x.getString("nivel"),x.getString("etiqueta"),x.getBoolean("aReforzar"))
    override fun detalle(id:String):Triple<List<EstudianteAula>,List<RubricaDocente>,List<AsignacionDocente>> {
        val j=request("GET","aulas/$id");val students=j.array("estudiantes").let{a->(0 until a.length()).map{a.getJSONObject(it).let{x->EstudianteAula(x.getString("id"),x.getString("alias"),x.getString("avatarCodigo"),x.getString("estado"),x.getJSONArray("habilidades").let{hs->(0 until hs.length()).map{skill(hs.getJSONObject(it))}},x.getJSONObject("resumen").getInt("pendientesRevision"))}}}
        val assignments=j.array("asignaciones").let{a->(0 until a.length()).map{a.getJSONObject(it).let{x->AsignacionDocente(x.getString("id"),x.getString("titulo"),x.getString("fechaLimite"),x.getString("estado"),x.getInt("destinatarios"),x.optInt("completadas"))}}}
        return Triple(students,rubric(j),assignments)
    }
    private fun rubric(j:JSONObject)=j.getJSONArray("rubrica").let{a->(0 until a.length()).map{a.getJSONObject(it).let{x->RubricaDocente(x.getInt("nivel"),x.getString("nombre"),x.getString("descripcion"))}}}
    override fun crear(input:NuevaAula)=request("POST","aulas",JSONObject().put("id",input.id).put("institucionId",input.institucionId).put("consentimientoId",input.consentimientoId).put("nombre",input.nombre).put("grado",input.grado).put("anioLectivo",input.anioLectivo)).getString("codigo")
    override fun matricular(aulaId:String,input:NuevoEstudianteAula){request("POST","aulas/$aulaId/estudiantes",JSONObject().put("id",input.id).put("alias",input.alias).put("anioNacimiento",input.anioNacimiento).put("mesNacimiento",input.mesNacimiento).put("avatarCodigo",input.avatarCodigo).put("pin",input.pin))}
    override fun asignar(aulaId:String,input:NuevaAsignacion){request("POST","aulas/$aulaId/asignaciones",JSONObject().put("id",input.id).put("versionId",input.versionId).put("titulo",input.titulo).put("fechaLimite",input.fechaLimite).put("estudianteIds",JSONArray(input.estudianteIds)))}
    override fun pendientes(aulaId:String):Pair<List<RespuestaDocente>,List<RubricaDocente>> {
        val j=request("GET","aulas/$aulaId/respuestas-abiertas");val answers=j.array("respuestas").let{a->(0 until a.length()).map{a.getJSONObject(it).let{x->val content=x.getJSONObject("contenido");val values=linkedMapOf<String,String>();listOf("texto","justificacion").forEach{k->if(!content.isNull(k))values[k]=content.getString(k)};RespuestaDocente(x.getString("id"),x.getString("estudianteId"),x.getString("alias"),x.getString("titulo"),x.getString("enunciado"),values,x.getInt("pistasUsadas"),x.getString("habilidad"),x.getString("versionId"))}}}
        return answers to rubric(j)
    }
    override fun valorar(respuestaId:String,nivel:Int,retroalimentacion:String){request("POST","respuestas/$respuestaId/valoracion",JSONObject().put("nivel",nivel).put("retroalimentacion",retroalimentacion))}
}
