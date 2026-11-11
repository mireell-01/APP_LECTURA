package com.lectoaventura.data.features.asistente

import com.lectoaventura.data.features.aventura.readLimitedTo
import com.lectoaventura.data.features.iam.repositories.HttpAccesoAdultoRepository
import com.lectoaventura.domain.features.asistente.*
import com.lectoaventura.domain.features.iam.ResultadoAcceso
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** RF-072: activación del asistente por la familia o la docente, con la sesión adulta. */
class HttpActivacionAsistenteRepository(private val base: String, private val acceso: HttpAccesoAdultoRepository) : ActivacionAsistenteRepository {
    override fun familia() = activacion(request("GET", "familia/asistente"))
    override fun cambiarFamilia(estudianteId: String, activo: Boolean) {
        request("PUT", "familia/estudiantes/${uuid(estudianteId)}/asistente", JSONObject().put("activo", activo))
    }
    override fun aula(aulaId: String) = activacion(request("GET", "aulas/${uuid(aulaId)}/asistente"))
    override fun cambiarAula(aulaId: String, activo: Boolean, estudianteIds: List<String>?): ActivacionAsistente {
        val body = JSONObject().put("activo", activo)
        estudianteIds?.let { ids -> body.put("estudianteIds", JSONArray(ids.map(::uuid))) }
        return activacion(request("PUT", "aulas/${uuid(aulaId)}/asistente", body))
    }
    private fun activacion(j: JSONObject): ActivacionAsistente {
        val rows = j.getJSONArray("estudiantes"); require(rows.length() <= 100)
        return ActivacionAsistente(j.getBoolean("plataformaHabilitada"), (0 until rows.length()).map {
            val x = rows.getJSONObject(it)
            EstudianteAsistente(x.getString("id"), x.getString("alias"), x.getString("avatarCodigo"), x.getBoolean("activo"))
        })
    }
    private fun uuid(value: String): String = value.also { require(it.matches(Regex("[a-fA-F0-9]{8}(-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12}"))) }
    private fun request(method: String, path: String, body: JSONObject? = null): JSONObject = synchronized(acceso) {
        fun token(refresh: Boolean): String? = if (refresh) acceso.renovar().let { if (it is ResultadoAcceso.Correcto) acceso.tokenParaGestion() else null } else acceso.tokenParaGestion()
        fun fetch(current: String): Pair<Int, JSONObject?> {
            val connection = (URL(base.trimEnd('/') + "/" + path).openConnection() as HttpURLConnection).apply {
                requestMethod = method; connectTimeout = 5000; readTimeout = 12000; instanceFollowRedirects = false; useCaches = false
                setRequestProperty("Accept", "application/json"); setRequestProperty("Authorization", "Bearer $current")
                body?.let { doOutput = true; setRequestProperty("Content-Type", "application/json; charset=utf-8"); outputStream.use { o -> o.write(it.toString().toByteArray(Charsets.UTF_8)) } }
            }
            try {
                val status = connection.responseCode
                if (status !in 200..299) return status to null
                return status to JSONObject(connection.inputStream.use { String(it.readLimitedTo(1_000_000), Charsets.UTF_8) })
            } finally { connection.disconnect() }
        }
        var current = token(false) ?: token(true) ?: throw IllegalStateException("Tu sesión terminó. Vuelve a entrar.")
        var (status, result) = fetch(current)
        if (status == 401) {
            current = token(true) ?: throw IllegalStateException("Tu sesión terminó. Vuelve a entrar.")
            fetch(current).let { status = it.first; result = it.second }
        }
        result ?: throw IllegalStateException(when (status) {
            403 -> "Tu cuenta no puede cambiar el asistente."
            404 -> "El estudiante o el aula ya no están disponibles."
            409 -> "El aula está archivada y es de solo lectura."
            429 -> "Espera un momento y vuelve a intentarlo."
            else -> "No se pudo actualizar el asistente. Comprueba la conexión."
        })
    }
}
