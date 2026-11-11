package com.lectoaventura.data.features.progreso

import com.lectoaventura.data.features.aventura.readLimitedTo
import com.lectoaventura.data.features.iam.repositories.HttpAccesoEstudianteRepository
import com.lectoaventura.domain.features.iam.ErrorEstudiante
import com.lectoaventura.domain.features.iam.ResultadoEstudiante
import com.lectoaventura.domain.features.progreso.*
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class HttpAvatarRepository(private val baseUrl: String, private val acceso: HttpAccesoEstudianteRepository) : AvatarRepository {
    override fun cambiar(codigo: String): String = synchronized(acceso) {
        require(codigo in AVATARES_ESTUDIANTE)
        request(codigo, true)
    }

    private fun request(codigo: String, canRefresh: Boolean): String {
        var token = acceso.tokenParaLectura()
        if (token == null && canRefresh) token = renovar()
        if (token == null) throw FalloProgreso("Vuelve a iniciar sesión para cambiar tu avatar.")
        val connection = (URL(baseUrl.trimEnd('/') + "/yo/avatar").openConnection() as HttpURLConnection).apply {
            requestMethod = "PUT"; connectTimeout = 5000; readTimeout = 10000
            instanceFollowRedirects = false; useCaches = false; doOutput = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Authorization", "Bearer $token")
        }
        try {
            connection.outputStream.use { it.write(JSONObject().put("avatarCodigo", codigo).toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            if (status == 401 && canRefresh && renovar() != null) return request(codigo, false)
            if (status !in 200..299) throw FalloProgreso(if (status == 429) "Espera un momento y vuelve a intentarlo." else "No pudimos guardar tu avatar. Vuelve a intentarlo.")
            val saved = JSONObject(connection.inputStream.use { String(it.readLimitedTo(10_000), Charsets.UTF_8) }).getString("avatarCodigo")
            require(saved in AVATARES_ESTUDIANTE)
            return saved
        } catch (error: FalloProgreso) { throw error }
        catch (_: IOException) { throw FalloProgreso("No pudimos conectar. Tu avatar anterior sigue guardado.") }
        catch (_: Exception) { throw FalloProgreso("No pudimos guardar tu avatar. Vuelve a intentarlo.") }
        finally { connection.disconnect() }
    }

    private fun renovar(): String? {
        val result = acceso.renovar()
        if (result is ResultadoEstudiante.Correcto) return acceso.tokenParaLectura()
        if (result is ResultadoEstudiante.Fallo && result.error == ErrorEstudiante.SIN_CONEXION)
            throw FalloProgreso("No pudimos recuperar tu sesión. Reintenta cuando vuelva la conexión.")
        return null
    }
}
