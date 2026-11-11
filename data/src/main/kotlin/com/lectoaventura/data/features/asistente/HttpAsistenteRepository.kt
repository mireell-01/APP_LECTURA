package com.lectoaventura.data.features.asistente

import com.lectoaventura.data.features.aventura.readLimitedTo
import com.lectoaventura.data.features.iam.repositories.HttpAccesoEstudianteRepository
import com.lectoaventura.domain.features.asistente.*
import com.lectoaventura.domain.features.iam.ErrorEstudiante
import com.lectoaventura.domain.features.iam.ResultadoEstudiante
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** El token queda en el almacén de IAM; la conversación se guarda solo en el servidor. */
class HttpAsistenteRepository(private val baseUrl: String, private val acceso: HttpAccesoEstudianteRepository) : AsistenteRepository {
    override fun estado(sesionId: String): ConversacionAsistente {
        val j = request("GET", "/${uuid(sesionId)}/asistente")
        val turns = j.getJSONArray("turnos"); require(turns.length() <= 40)
        return ConversacionAsistente(j.getBoolean("disponible"), j.getInt("restantes"),
            (0 until turns.length()).map { val t = turns.getJSONObject(it); TurnoAsistente(t.getString("emisor"), t.getString("texto")) })
    }
    override fun enviar(sesionId: String, mensaje: String?, atajo: AtajoAsistente?): RespuestaAsistente {
        val body = JSONObject()
        atajo?.let { body.put("atajo", it.name) } ?: body.put("mensaje", requireNotNull(mensaje).take(300))
        val j = request("POST", "/${uuid(sesionId)}/asistente/turnos", body)
        return RespuestaAsistente(j.getString("texto"), j.getInt("restantes"), j.getBoolean("filtrado"), j.getBoolean("cerrada"))
    }
    private fun uuid(value: String): String = value.also { require(it.matches(Regex("[a-fA-F0-9]{8}(-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12}"))) }
    private fun request(method: String, path: String, body: JSONObject? = null): JSONObject = synchronized(acceso) {
        requestAuthenticated(method, path, body, true)
    }
    private fun requestAuthenticated(method: String, path: String, body: JSONObject?, canRefresh: Boolean): JSONObject {
        var token = acceso.tokenParaLectura()
        if (token == null && canRefresh) {
            val restored = acceso.renovar()
            if (restored is ResultadoEstudiante.Correcto) token = acceso.tokenParaLectura()
            else if (restored is ResultadoEstudiante.Fallo && restored.error == ErrorEstudiante.SIN_CONEXION)
                throw FalloAsistente("No pudimos conectar con el asistente. Puedes seguir leyendo.")
        }
        if (token == null) throw FalloAsistente("Vuelve a iniciar sesión para usar el asistente.")
        val connection = (URL(baseUrl.trimEnd('/') + "/sesiones-lectura" + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method; connectTimeout = 5000; readTimeout = 10000; instanceFollowRedirects = false; useCaches = false
            setRequestProperty("Accept", "application/json"); setRequestProperty("Authorization", "Bearer $token")
        }
        try {
            body?.let { connection.doOutput = true; connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.use { out -> out.write(it.toString().toByteArray(Charsets.UTF_8)) } }
            val status = connection.responseCode
            if (status == 401 && canRefresh && acceso.renovar() is ResultadoEstudiante.Correcto)
                return requestAuthenticated(method, path, body, false)
            if (status !in 200..299) throw FalloAsistente(when (status) {
                400 -> "Escribe tu pregunta con hasta 300 caracteres."
                403 -> "El asistente no está activado para ti. Pídeselo a tu familia o docente."
                404 -> "Esta lectura ya no está disponible."
                409 -> "Esta lectura ya terminó."
                429 -> "Espera un momento antes de volver a preguntar."
                else -> "El asistente no respondió. Puedes seguir leyendo y volver a intentarlo."
            })
            return JSONObject(connection.inputStream.use { String(it.readLimitedTo(200_000), Charsets.UTF_8) })
        } catch (e: FalloAsistente) { throw e }
        catch (_: IOException) { throw FalloAsistente("No pudimos conectar con el asistente. Puedes seguir leyendo.") }
        catch (_: Exception) { throw FalloAsistente("La respuesta del asistente no pudo interpretarse.") }
        finally { connection.disconnect() }
    }
}
