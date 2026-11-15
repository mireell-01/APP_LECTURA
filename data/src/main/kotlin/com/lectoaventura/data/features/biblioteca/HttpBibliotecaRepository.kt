package com.lectoaventura.data.features.biblioteca

import com.lectoaventura.domain.features.biblioteca.CuentoBiblioteca
import com.lectoaventura.domain.features.biblioteca.ImagenCuento
import com.lectoaventura.data.features.aventura.readLimitedTo
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class HttpBibliotecaRepository(private val baseUrl: String) {
    fun listar(edad: Int? = null, dificultad: Int? = null): List<CuentoBiblioteca> {
        require(baseUrl.isNotBlank())
        require(edad == null || edad in 6..12)
        require(dificultad == null || dificultad in 1..5)
        val query = listOfNotNull(edad?.let { "edad=$it" }, dificultad?.let { "dificultad=$it" }).joinToString("&")
        val url = URL(baseUrl.trimEnd('/') + "/biblioteca" + if (query.isEmpty()) "" else "?$query")
        val root = request(url)
        val cuentos = root.getJSONArray("cuentos")
        require(cuentos.length() <= 100)
        return (0 until cuentos.length()).map { index -> parse(cuentos.getJSONObject(index)) }
    }

    fun detalle(versionId: String): CuentoBiblioteca {
        require(versionId.matches(Regex("[0-9a-fA-F-]{36}")))
        val root = request(URL(baseUrl.trimEnd('/') + "/biblioteca/$versionId"))
        val paragraphs = root.getJSONArray("parrafos")
        require(paragraphs.length() <= 400)
        val images = root.getJSONArray("imagenes")
        require(images.length() <= 30)
        return parse(root).copy(
            parrafos = (0 until paragraphs.length()).map { paragraphs.getString(it) },
            imagenes = (0 until images.length()).map { i ->
                val image = images.getJSONObject(i)
                ImagenCuento(resolve(image.getString("url")), image.getString("textoAlternativo"), image.getString("uso"))
            },
        )
    }

    private fun parse(json: JSONObject): CuentoBiblioteca = CuentoBiblioteca(
        versionId = json.getString("versionId"), id = json.getString("id"),
        titulo = json.getString("titulo"), autor = json.optString("autor", "Equipo LectoAventura"),
        rangoEdad = json.getString("rangoEdad"), dificultad = json.getInt("dificultad"),
        tematica = json.getString("tematica"), tipoTexto = json.getString("tipoTexto"),
        portada = json.optString("portada").takeIf { it.isNotBlank() && it != "null" }?.let(::resolve),
        valor = json.optString("valor").takeIf { !json.isNull("valor") && it.isNotBlank() }?.take(60),
        valorEmoji = json.optString("valorEmoji").takeIf { !json.isNull("valorEmoji") && it.isNotBlank() }?.take(16),
    )

    private fun resolve(uri: String): String = if (uri.startsWith("http://") || uri.startsWith("https://")) uri else baseUrl.trimEnd('/') + "/" + uri.trimStart('/')

    private fun request(url: URL): JSONObject {
        require(url.protocol in setOf("http", "https") && url.userInfo == null)
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 5000; readTimeout = 10000
            instanceFollowRedirects = false; useCaches = false
            setRequestProperty("Accept", "application/json")
        }
        try {
            val status = connection.responseCode
            if (status !in 200..299) throw IllegalStateException("La biblioteca respondió con error HTTP $status")
            val bytes = connection.inputStream.use { it.readLimitedTo(1_000_000) }
            return JSONObject(String(bytes, Charsets.UTF_8))
        } finally { connection.disconnect() }
    }
}
