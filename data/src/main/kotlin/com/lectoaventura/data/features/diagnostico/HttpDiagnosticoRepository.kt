package com.lectoaventura.data.features.diagnostico

import com.lectoaventura.data.features.aventura.readLimitedTo
import com.lectoaventura.data.features.iam.repositories.HttpAccesoEstudianteRepository
import com.lectoaventura.domain.features.diagnostico.*
import com.lectoaventura.domain.features.iam.ErrorEstudiante
import com.lectoaventura.domain.features.iam.ResultadoEstudiante
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

class HttpDiagnosticoRepository(
    private val baseUrl: String,
    private val acceso: HttpAccesoEstudianteRepository,
) : DiagnosticoRepository {
    override fun iniciar(): ResumenDiagnostico = synchronized(acceso) {
        resumen(request("POST", "/diagnosticos", null, true))
    }

    override fun siguiente(id: String): ResumenDiagnostico = synchronized(acceso) {
        resumen(request("GET", "/diagnosticos/${uuid(id)}/siguiente-item", null, true))
    }

    override fun responder(
        id: String,
        itemId: String,
        opciones: List<String>,
        clave: String,
    ): ResultadoRespuestaDiagnostico = synchronized(acceso) {
        val body = JSONObject()
            .put("itemId", uuid(itemId))
            .put("contenido", JSONObject().put("opcionIds", JSONArray(opciones.map(::uuid))))
            .put("idempotencyKey", uuid(clave))
        val root = request("POST", "/diagnosticos/${uuid(id)}/respuestas", body, true)
        ResultadoRespuestaDiagnostico(
            correcta = root.getBoolean("correcta"),
            retroalimentacion = root.getString("retroalimentacion"),
            respondidos = root.optInt("respondidos"),
            total = root.optInt("total"),
        )
    }

    override fun pausar(id: String): ResumenDiagnostico = synchronized(acceso) {
        resumen(request("POST", "/diagnosticos/${uuid(id)}/pausar", JSONObject(), true))
    }

    override fun finalizar(id: String): ResumenDiagnostico = synchronized(acceso) {
        resumen(request("POST", "/diagnosticos/${uuid(id)}/finalizar", JSONObject(), true))
    }

    private fun request(method: String, path: String, body: JSONObject?, canRefresh: Boolean): JSONObject {
        var token = acceso.tokenParaLectura()
        if (token == null && canRefresh) {
            val renewed = acceso.renovar()
            if (renewed is ResultadoEstudiante.Correcto) token = acceso.tokenParaLectura()
            if (renewed is ResultadoEstudiante.Fallo && renewed.error == ErrorEstudiante.SIN_CONEXION)
                throw FalloDiagnostico("No pudimos recuperar tu sesión. Vuelve a intentarlo.")
        }
        if (token == null) throw FalloDiagnostico("Vuelve a iniciar sesión para abrir el diagnóstico.")
        val connection = (URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 5000
            readTimeout = 12000
            instanceFollowRedirects = false
            useCaches = false
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer $token")
            body?.let {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        try {
            body?.let { connection.outputStream.use { out -> out.write(it.toString().toByteArray(Charsets.UTF_8)) } }
            val status = connection.responseCode
            if (status == 401 && canRefresh) {
                val renewed = acceso.renovar()
                if (renewed is ResultadoEstudiante.Correcto) return request(method, path, body, false)
            }
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.use { String(it.readLimitedTo(1_000_000), Charsets.UTF_8) }.orEmpty()
            if (status !in 200..299) {
                val message = runCatching {
                    val error = JSONObject(raw)
                    error.optString("message").ifBlank { error.optString("detail") }
                }.getOrDefault("")
                throw FalloDiagnostico(
                    when (status) {
                        400 -> "No pudimos guardar esta respuesta. Revísala e inténtalo otra vez."
                        401, 403 -> "Vuelve a iniciar sesión para abrir el diagnóstico."
                        404 -> "No encontramos el diagnóstico. Vuelve a entrar."
                        409 -> message.ifBlank { "Responde el ítem que aparece en pantalla." }
                        429 -> "Espera un momento y vuelve a intentarlo."
                        503 -> message.ifBlank { "El banco de preguntas necesita validación antes de iniciar." }
                        else -> "No pudimos cargar el diagnóstico. Comprueba la conexión e inténtalo de nuevo."
                    },
                    sinBanco = status == 503,
                )
            }
            return JSONObject(raw)
        } catch (error: FalloDiagnostico) {
            throw error
        } catch (_: IOException) {
            throw FalloDiagnostico("No pudimos conectar. Vuelve a intentarlo.")
        } catch (_: Exception) {
            throw FalloDiagnostico("No pudimos interpretar el diagnóstico. Vuelve a intentarlo.")
        } finally {
            connection.disconnect()
        }
    }

    private fun resumen(root: JSONObject): ResumenDiagnostico {
        val item = root.optJSONObject("item")?.let { value ->
            val context = value.getJSONArray("contexto")
            val options = value.getJSONArray("opciones")
            require(context.length() <= 200 && options.length() in 2..30)
            ItemDiagnostico(
                id = uuid(value.getString("itemId")),
                habilidad = value.getString("habilidad"),
                numero = value.getInt("numero"),
                titulo = value.getString("titulo"),
                contexto = (0 until context.length()).map { index ->
                    val line = context.getJSONObject(index)
                    ContextoDiagnostico(line.getInt("parrafo"), line.getString("texto"))
                },
                instrucciones = value.getString("instrucciones"),
                enunciado = value.getString("enunciado"),
                opciones = (0 until options.length()).map { index ->
                    val option = options.getJSONObject(index)
                    OpcionDiagnostico(uuid(option.getString("id")), option.getString("texto"))
                },
                multiple = value.getBoolean("multiple"),
            )
        }
        val skillsJson = root.optJSONArray("habilidades") ?: JSONArray()
        require(skillsJson.length() <= 5)
        val skills = (0 until skillsJson.length()).map { index ->
            val skill = skillsJson.getJSONObject(index)
            HabilidadDiagnostico(
                codigo = skill.getString("codigo"),
                nombre = skill.getString("nombre"),
                items = skill.getInt("items"),
                correctas = skill.getDouble("correctas").toInt(),
                valor = skill.getDouble("valor").also { require(it.isFinite() && it in 0.0..100.0) },
                nivel = skill.getString("nivel"),
                etiqueta = skill.getString("etiqueta"),
            )
        }
        return ResumenDiagnostico(
            id = uuid(root.getString("id")),
            estado = root.getString("estado"),
            rangoEdad = root.getString("rangoEdad"),
            total = root.getInt("total"),
            respondidos = root.getInt("respondidos"),
            finalizado = root.getBoolean("finalizado"),
            item = item,
            habilidades = skills,
        )
    }

    private fun uuid(value: String): String = value.also {
        require(it.matches(Regex("[a-fA-F0-9]{8}(-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12}")))
    }
}
