package com.lectoaventura.data.features.lectura

import com.lectoaventura.data.features.aventura.readLimitedTo
import com.lectoaventura.data.features.iam.repositories.HttpAccesoEstudianteRepository
import com.lectoaventura.domain.features.biblioteca.ImagenCuento
import com.lectoaventura.domain.features.lectura.*
import com.lectoaventura.domain.features.iam.ResultadoEstudiante
import com.lectoaventura.domain.features.iam.ErrorEstudiante
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.IOException

/** El token no se pasa a Compose ni se guarda fuera del almacén de IAM. */
class HttpLecturaRepository(private val baseUrl: String, private val acceso: HttpAccesoEstudianteRepository) : LecturaRepository {
    override fun abrir(versionId: String, clave: String, repetir: Boolean): SesionLectura =
        sesion(request("POST", "", JSONObject().put("versionId", uuid(versionId)).put("idempotencyKey", uuid(clave)).put("repetir", repetir)))
    override fun obtener(id: String) = sesion(request("GET", "/${uuid(id)}"))
    override fun predecir(id: String, texto: String) = sesion(request("PUT", "/${uuid(id)}/prediccion", JSONObject().put("texto", texto)))
    override fun finalizar(id: String, texto: String) = sesion(request("POST", "/${uuid(id)}/finalizar", JSONObject().put("texto", texto)))
    override fun responder(id: String, itemId: String, clave: String, respuesta: RespuestaLectura): EnvioLectura {
        val content = JSONObject().put("opcionIds", JSONArray(respuesta.opcionIds)).put("oracionIds", JSONArray(respuesta.oracionIds))
            .put("texto", respuesta.texto).put("justificacion", respuesta.justificacion)
        respuesta.justificacionOpcionId?.let { content.put("justificacionOpcionId", it) }
        val result = request("POST", "/${uuid(id)}/respuestas", JSONObject().put("itemId", uuid(itemId)).put("idempotencyKey", uuid(clave)).put("contenido", content))
        return EnvioLectura(sesion(result.getJSONObject("sesion")), resultado(result.getJSONObject("resultado")))
    }
    private fun uuid(value: String): String = value.also { require(it.matches(Regex("[a-fA-F0-9]{8}(-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12}"))) }
    private fun request(method: String, path: String, body: JSONObject? = null): JSONObject = synchronized(acceso) {
        requestAuthenticated(method, path, body, true)
    }
    private fun requestAuthenticated(method: String, path: String, body: JSONObject?, canRefresh: Boolean): JSONObject {
        var token = acceso.tokenParaLectura()
        if(token==null && canRefresh) {
            val restored=acceso.renovar()
            if(restored is ResultadoEstudiante.Correcto) token=acceso.tokenParaLectura()
            else if(restored is ResultadoEstudiante.Fallo && restored.error==ErrorEstudiante.SIN_CONEXION)
                throw FalloLectura("No pudimos recuperar la sesión. Reintenta cuando vuelva la conexión.",true)
        }
        if(token==null) throw FalloLectura("Espera a que se recupere tu sesión o vuelve a iniciar sesión.", false)
        val connection = (URL(baseUrl.trimEnd('/') + "/sesiones-lectura" + path).openConnection() as HttpURLConnection).apply {
            requestMethod=method; connectTimeout=5000; readTimeout=10000; instanceFollowRedirects=false; useCaches=false
            setRequestProperty("Accept", "application/json"); setRequestProperty("Authorization", "Bearer $token")
        }
        try {
            body?.let { connection.doOutput=true; connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.use { out -> out.write(it.toString().toByteArray(Charsets.UTF_8)) } }
            val status=connection.responseCode
            if (status==401 && canRefresh) {
                val renewed=acceso.renovar()
                if(renewed is ResultadoEstudiante.Correcto) return requestAuthenticated(method,path,body,false)
                if(renewed is ResultadoEstudiante.Fallo && renewed.error==ErrorEstudiante.SIN_CONEXION)
                    throw FalloLectura("No pudimos renovar la sesión. Reintenta el envío cuando vuelva la conexión.",true)
            }
            if (status !in 200..299) {
                val message=when(status) {
                    400 -> "Revisa tu respuesta: elige las opciones solicitadas y usa hasta 500 caracteres con palabras respetuosas."
                    401 -> "Tu sesión necesita renovarse. Regresa al inicio y vuelve a entrar."
                    403,404 -> "No tienes acceso a esta lectura o ya no está disponible."
                    409 -> "El avance de esta lectura cambió. Vuelve a abrir el cuento para recuperar lo guardado."
                    429 -> "Espera un momento antes de volver a intentarlo."
                    else -> "No pudimos guardar tu avance. Vuelve a intentarlo."
                }
                throw FalloLectura(message,status>=500 || status==429)
            }
            return JSONObject(connection.inputStream.use { String(it.readLimitedTo(1_000_000),Charsets.UTF_8) })
        } catch (e: FalloLectura) { throw e }
        catch (_: IOException) { throw FalloLectura("No pudimos conectar. Tu último avance confirmado sigue guardado; reintenta el envío.", true) }
        catch (_: Exception) { throw FalloLectura("La respuesta del servicio no pudo interpretarse. Reintenta para recuperar el avance.", true) }
        finally { connection.disconnect() }
    }
    private fun JSONObject.textoOpcional(key: String): String? = if (isNull(key)) null else getString(key)
    private fun imagenUrl(uri: String): String {
        require(uri.matches(Regex("/biblioteca/imagenes/[a-fA-F0-9-]{36}\\.webp")))
        return baseUrl.trimEnd('/') + uri
    }
    private fun opciones(array: JSONArray): List<OpcionLectura> {
        require(array.length()<=30)
        return (0 until array.length()).map { val x=array.getJSONObject(it); OpcionLectura(x.getString("id"),x.getString("texto")) }
    }
    private fun resultado(j: JSONObject): ResultadoLectura {
        val support = j.optJSONArray("parrafosApoyo") ?: JSONArray()
        require(support.length() <= 100)
        return ResultadoLectura(if(j.isNull("correcta")) null else j.getBoolean("correcta"),j.getBoolean("cerrada"),j.getInt("intentos"),j.getInt("pistasUsadas"),j.getString("retroalimentacion"),j.getBoolean("explicacionModelada"),
            if(j.has("referenciaTexto")) j.textoOpcional("referenciaTexto") else null,
            (0 until support.length()).map { val p=support.getJSONObject(it); ParrafoApoyo(p.getInt("parrafo"),p.getString("texto")) })
    }
    private fun sesion(j: JSONObject): SesionLectura {
        val sentences=j.getJSONArray("oraciones"); require(sentences.length()<=400)
        val images=j.getJSONArray("imagenes"); require(images.length()<=30)
        val a=j.optJSONObject("actividadActual")
        val activity=a?.let { ActividadLectura(it.getString("id"),it.getString("momento"),it.getString("tipo"),it.getString("modalidad"),it.getString("habilidad"),it.getString("enunciado"),it.getString("instrucciones"),opciones(it.getJSONArray("opciones")),it.getBoolean("multiple"),it.getBoolean("requiereJustificacion"),opciones(it.getJSONArray("justificaciones"))) }
        val progress=j.getJSONObject("avance")
        return SesionLectura(j.getString("id"),j.getString("versionId"),j.getString("titulo"),j.getString("rangoEdad"),j.getString("estado"),j.textoOpcional("prediccion"),j.textoOpcional("reflexion"),
            (0 until sentences.length()).map { val s=sentences.getJSONObject(it); OracionLectura(s.getString("id"),s.getInt("orden"),s.getInt("parrafo"),s.getString("texto")) },
            (0 until images.length()).map { val i=images.getJSONObject(it); ImagenCuento(imagenUrl(i.getString("url")),i.getString("textoAlternativo"),i.getString("uso")) },activity,
            progress.getInt("respondidas"),progress.getInt("total"),j.getJSONObject("resumen").getInt("pendientesRevision"),j.optJSONObject("ultimoResultado")?.let(::resultado),
            j.optJSONObject("valor")?.let { ValorCuento(it.getString("nombre"),it.getString("emoji"),it.textoOpcional("moraleja"),it.textoOpcional("pregunta")) })
    }
}
