package com.lectoaventura.data.network

import com.lectoaventura.domain.shared.EstadoServicio
import com.lectoaventura.domain.shared.ServicioRepository
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

class HttpServicioRepository(baseUrl: String) : ServicioRepository {
    private val endpoint = URL(baseUrl.trimEnd('/') + "/health")

    init {
        require(endpoint.protocol == "http" || endpoint.protocol == "https")
        require(endpoint.userInfo == null) { "La URL no debe incluir credenciales" }
    }

    override fun comprobar(): EstadoServicio {
        var connection: HttpURLConnection? = null
        return try {
            connection = endpoint.openConnection() as HttpURLConnection
            connection.apply {
                requestMethod = "GET"
                connectTimeout = 5_000
                readTimeout = 5_000
                instanceFollowRedirects = false
                useCaches = false
                setRequestProperty("Accept", "application/json")
            }
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                EstadoServicio.NoDisponible
            } else {
                val body = connection.inputStream.use { stream ->
                    // El health es pequeño; no aceptar respuestas ilimitadas.
                    val bytes = ByteArray(4097)
                    var total = 0
                    while (total < bytes.size) {
                        val count = stream.read(bytes, total, bytes.size - total)
                        if (count == -1) break
                        total += count
                    }
                    require(total <= 4096)
                    String(bytes, 0, total, Charsets.UTF_8)
                }
                val json = JSONObject(body)
                if (json.optString("status") == "ok" && json.optString("service") == "backend-lectura") {
                    EstadoServicio.Disponible
                } else EstadoServicio.NoDisponible
            }
        } catch (_: Exception) {
            EstadoServicio.NoDisponible
        } finally {
            connection?.disconnect()
        }
    }
}
