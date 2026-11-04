package com.lectoaventura.data.features.progreso

import com.lectoaventura.data.features.aventura.readLimitedTo
import com.lectoaventura.data.features.iam.repositories.HttpAccesoEstudianteRepository
import com.lectoaventura.domain.features.iam.ErrorEstudiante
import com.lectoaventura.domain.features.iam.ResultadoEstudiante
import com.lectoaventura.domain.features.progreso.*
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

class HttpRetoRepository(private val baseUrl: String, private val acceso: HttpAccesoEstudianteRepository) : RetoRepository {
    override fun obtener(): RetoDelDia = synchronized(acceso) { request("GET", "", null, true).let(::reto) }

    override fun responder(itemId: String, opcionIds: List<String>): ResultadoReto = synchronized(acceso) {
        val content = JSONObject().put("opcionIds", JSONArray(opcionIds))
        val body = JSONObject().put("itemId", uuid(itemId)).put("contenido", content)
        val result = request("POST", "/respuestas", body, true)
        ResultadoReto(
            result.getBoolean("correcta"), result.getBoolean("completado"),
            result.optInt("puntosOtorgados"), if (result.has("retroalimentacion")) result.optString("retroalimentacion") else null,
        )
    }

    private fun request(method: String, path: String, body: JSONObject?, canRefresh: Boolean): JSONObject {
        var token = acceso.tokenParaLectura()
        if (token == null && canRefresh) {
            val renewed = acceso.renovar()
            if (renewed is ResultadoEstudiante.Correcto) token = acceso.tokenParaLectura()
            if (renewed is ResultadoEstudiante.Fallo && renewed.error == ErrorEstudiante.SIN_CONEXION)
                throw FalloReto("No pudimos recuperar tu sesión. Reintenta cuando vuelva la conexión.")
        }
        if (token == null) throw FalloReto("Vuelve a iniciar sesión para abrir tu reto.")
        val connection = (URL(baseUrl.trimEnd('/') + "/yo/reto-del-dia" + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method; connectTimeout = 5000; readTimeout = 12000
            instanceFollowRedirects = false; useCaches = false
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer $token")
            body?.let { doOutput = true; setRequestProperty("Content-Type", "application/json; charset=utf-8") }
        }
        try {
            body?.let { connection.outputStream.use { out -> out.write(it.toString().toByteArray(Charsets.UTF_8)) } }
            val status = connection.responseCode
            if (status == 401 && canRefresh) {
                val renewed = acceso.renovar()
                if (renewed is ResultadoEstudiante.Correcto) return request(method, path, body, false)
            }
            if (status !in 200..299) throw FalloReto(when (status) {
                400 -> "Revisa la opción que elegiste."
                401, 403 -> "Vuelve a iniciar sesión para abrir tu reto."
                429 -> "Espera un momento y vuelve a intentarlo."
                503 -> "Todavía no hay una actividad publicada para tu reto del día."
                else -> "No pudimos guardar tu reto. Vuelve a intentarlo."
            })
            return JSONObject(connection.inputStream.use { String(it.readLimitedTo(500_000), Charsets.UTF_8) })
        } catch (error: FalloReto) { throw error }
        catch (_: IOException) { throw FalloReto("No pudimos conectar. Vuelve a intentarlo.") }
        catch (_: Exception) { throw FalloReto("No pudimos interpretar tu reto.") }
        finally { connection.disconnect() }
    }

    private fun reto(root: JSONObject): RetoDelDia {
        val context = root.getJSONArray("contexto"); require(context.length() <= 80)
        val activity = root.getJSONObject("actividad")
        val options = activity.getJSONArray("opciones"); require(options.length() in 2..30)
        return RetoDelDia(
            uuid(root.getString("id")), root.getString("fecha"), root.getString("estado"),
            root.getString("habilidad"), root.getString("titulo"),
            (0 until context.length()).map { i ->
                val line = context.getJSONObject(i)
                ContextoReto(uuid(line.getString("id")), line.getString("texto"))
            }, uuid(activity.getString("itemId")), activity.getString("enunciado"),
            activity.getString("instrucciones"), activity.getBoolean("multiple"),
            (0 until options.length()).map { i ->
                val option = options.getJSONObject(i)
                OpcionReto(uuid(option.getString("id")), option.getString("texto"))
            },
        )
    }

    private fun uuid(value: String): String = value.also {
        require(it.matches(Regex("[a-fA-F0-9]{8}(-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12}")))
    }
}
