package com.lectoaventura.data.features.aventura

import com.lectoaventura.domain.features.iam.*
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
            require(connection.responseCode == 200)
            val bytes = connection.inputStream.use { it.readNBytes(1_000_001) }
            require(bytes.size <= 1_000_000)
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
}
