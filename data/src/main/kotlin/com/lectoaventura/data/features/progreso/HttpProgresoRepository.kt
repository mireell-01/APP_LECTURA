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

class HttpProgresoRepository(private val baseUrl: String, private val acceso: HttpAccesoEstudianteRepository) : ProgresoRepository {
    override fun obtener(): PerfilLector = synchronized(acceso) { request(true) }

    private fun request(canRefresh: Boolean): PerfilLector {
        var token = acceso.tokenParaLectura()
        if (token == null && canRefresh) token = renovar()
        if (token == null) throw FalloProgreso("Vuelve a iniciar sesión para consultar tu progreso.")
        val connection = (URL(baseUrl.trimEnd('/') + "/yo/perfil-lector").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 5000; readTimeout = 10000
            instanceFollowRedirects = false; useCaches = false
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer $token")
        }
        try {
            val status = connection.responseCode
            if (status == 401 && canRefresh && renovar() != null) return request(false)
            if (status !in 200..299) throw FalloProgreso(when (status) {
                401,403 -> "Vuelve a iniciar sesión para consultar tu progreso."
                429 -> "Espera un momento y vuelve a intentarlo."
                else -> "No pudimos cargar tu progreso. Vuelve a intentarlo."
            })
            val j = JSONObject(connection.inputStream.use { String(it.readLimitedTo(1_000_000), Charsets.UTF_8) })
            val skills = j.getJSONArray("habilidades"); require(skills.length() == 5)
            val habilidades = (0 until skills.length()).map {
                val h = skills.getJSONObject(it)
                val value = h.getDouble("valor"); require(value.isFinite() && value in 0.0..100.0)
                val count = h.getInt("itemsContados"); require(count >= 0)
                HabilidadLector(h.getString("codigo"), h.getString("nombre"), value, count,
                    if(h.isNull("nivel")) null else h.getString("nivel"), h.getString("etiqueta"), h.getBoolean("aReforzar"))
            }
            require(habilidades.map { it.codigo }.toSet() == setOf("LIT","INF","VOC","CRI","ARG"))
            val summary = j.getJSONObject("resumen")
            val recommendations = j.getJSONArray("recomendaciones"); require(recommendations.length() <= 3)
            val recomendaciones = (0 until recommendations.length()).map {
                val r = recommendations.getJSONObject(it)
                val version = r.getString("versionId")
                require(version.matches(Regex("[a-fA-F0-9]{8}(-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12}")))
                RecomendacionLector(r.getString("id"), version, r.getString("titulo"), r.getString("motivo"))
            }
            return PerfilLector(habilidades, summary.getInt("lecturasCompletadas"), summary.getInt("actividadesValoradas"),
                summary.getInt("pendientesRevision"), recomendaciones)
        } catch (error: FalloProgreso) { throw error }
        catch (_: IOException) { throw FalloProgreso("No pudimos conectar. Tu avance guardado sigue disponible cuando vuelva la conexión.") }
        catch (_: Exception) { throw FalloProgreso("No pudimos interpretar tu progreso. Vuelve a intentarlo.") }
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
