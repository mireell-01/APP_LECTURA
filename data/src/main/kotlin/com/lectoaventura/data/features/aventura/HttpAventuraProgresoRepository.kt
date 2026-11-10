package com.lectoaventura.data.features.aventura

import com.lectoaventura.data.features.iam.repositories.HttpAccesoEstudianteRepository
import com.lectoaventura.domain.features.iam.*
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

class HttpAventuraProgresoRepository(
    private val baseUrl: String,
    private val acceso: HttpAccesoEstudianteRepository,
) {
    fun cargar(): MapaAventura = synchronized(acceso) { request(true) }

    private fun request(canRefresh: Boolean): MapaAventura {
        var token = acceso.tokenParaLectura()
        if (token == null && canRefresh) {
            val refreshed = acceso.renovar()
            if (refreshed is ResultadoEstudiante.Correcto) token = acceso.tokenParaLectura()
            if (refreshed is ResultadoEstudiante.Fallo && refreshed.error == ErrorEstudiante.SIN_CONEXION)
                throw IllegalStateException("No pudimos recuperar tu sesión. Reintenta cuando vuelva la conexión.")
        }
        if (token == null) throw IllegalStateException("Vuelve a iniciar sesión para consultar tu aventura.")
        val connection = (URL(baseUrl.trimEnd('/') + "/aventura/mapa").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 5000; readTimeout = 10000
            instanceFollowRedirects = false; useCaches = false
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer $token")
        }
        try {
            val status = connection.responseCode
            if (status == 401 && canRefresh) {
                val renewed = acceso.renovar()
                if (renewed is ResultadoEstudiante.Correcto) return request(false)
            }
            if (status !in 200..299) throw IllegalStateException(
                when (status) {
                    401, 403 -> "Vuelve a iniciar sesión para consultar tu aventura."
                    409 -> "Completa el reto inicial para abrir el mapa de aventura."
                    429 -> "Espera un momento y vuelve a intentarlo."
                    else -> "No pudimos cargar el mapa de aventura. Vuelve a intentarlo."
                },
            )
            val root = JSONObject(connection.inputStream.use { String(it.readLimitedTo(250_000), Charsets.UTF_8) })
            val worlds = root.getJSONArray("mundos")
            require(worlds.length() <= 5)
            return MapaAventura((0 until worlds.length()).map { wi ->
                val world = worlds.getJSONObject(wi)
                val missions = world.getJSONArray("misiones")
                require(missions.length() <= 200)
                EstadoMundoAventura(world.getString("id"), world.getString("estado"), (0 until missions.length()).map { mi ->
                    val mission = missions.getJSONObject(mi)
                    EstadoMisionAventura(
                        mission.getString("id"), mission.optString("estado", "PENDIENTE"),
                        mission.optInt("totalLecturas"), mission.optInt("lecturasCompletadas"),
                        mission.optBoolean("asignadaPorDocente"),
                    )
                })
            })
        } catch (error: IllegalStateException) { throw error }
        catch (_: IOException) { throw IllegalStateException("No pudimos conectar. Vuelve a intentarlo.") }
        catch (_: Exception) { throw IllegalStateException("No pudimos interpretar el mapa de aventura.") }
        finally { connection.disconnect() }
    }
}
