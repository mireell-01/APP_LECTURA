package com.lectoaventura.data.features.aventura

import com.lectoaventura.domain.features.iam.*
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

class HttpAventuraRepository(private val baseUrl: String) {
    fun cargar(): AventuraEducativa {
        require(baseUrl.isNotBlank())
        val url = URL(baseUrl.trimEnd('/') + "/contenido/aventura")
        require(url.protocol in setOf("http", "https") && url.userInfo == null)
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 5000; readTimeout = 8000
            instanceFollowRedirects = false; useCaches = false
            setRequestProperty("Accept", "application/json")
        }
        try {
            require(connection.responseCode == HttpURLConnection.HTTP_OK)
            val bytes = connection.inputStream.use { it.readLimitedTo(MAX_RESPUESTA_BYTES) }
            val root = JSONObject(String(bytes, Charsets.UTF_8))
            val worlds = root.getJSONArray("mundos")
            require(worlds.length() <= 20)
            return AventuraEducativa((0 until worlds.length()).map { wi ->
                val world = worlds.getJSONObject(wi)
                val missions = world.getJSONArray("misiones")
                require(missions.length() <= 200)
                MundoEducativo(world.getString("id"), world.getString("nombre"), world.getInt("orden"),
                    (0 until missions.length()).map { mi ->
                        val mission = missions.getJSONObject(mi)
                        val readings = mission.getJSONArray("lecturas")
                        require(readings.length() <= 500)
                        MisionEducativa(mission.getString("id"), mission.getString("titulo"), mission.getInt("orden"),
                            (0 until readings.length()).map { ri ->
                                val reading = readings.getJSONObject(ri)
                                val paragraphs = reading.getJSONArray("parrafos")
                                require(paragraphs.length() <= 400)
                                LecturaEducativa(reading.getString("id"), reading.getString("versionId"), reading.getString("titulo"),
                                    reading.getString("rangoEdad"), reading.getInt("dificultad"), reading.getString("tipoTexto"),
                                    reading.getString("tematica"), (0 until paragraphs.length()).map(paragraphs::getString))
                            })
                    })
            })
        } finally { connection.disconnect() }
    }

    private companion object {
        const val MAX_RESPUESTA_BYTES = 1_000_000
    }
}

internal fun InputStream.readLimitedTo(maxBytes: Int): ByteArray {
    require(maxBytes >= 0)
    val output = ByteArrayOutputStream(minOf(maxBytes, 8_192))
    val buffer = ByteArray(8_192)
    var total = 0
    while (true) {
        val cantidad = read(buffer, 0, minOf(buffer.size, maxBytes - total + 1))
        if (cantidad < 0) return output.toByteArray()
        if (cantidad == 0) {
            val byte = read()
            if (byte < 0) return output.toByteArray()
            if (++total > maxBytes) throw IllegalArgumentException("Respuesta excede el límite permitido")
            output.write(byte)
        } else {
            total += cantidad
            if (total > maxBytes) throw IllegalArgumentException("Respuesta excede el límite permitido")
            output.write(buffer, 0, cantidad)
        }
    }
}
