package com.lectoaventura.data.features.progreso

import com.lectoaventura.data.features.aventura.readLimitedTo
import com.lectoaventura.data.features.iam.repositories.HttpAccesoEstudianteRepository
import com.lectoaventura.domain.features.iam.ErrorEstudiante
import com.lectoaventura.domain.features.iam.ResultadoEstudiante
import com.lectoaventura.domain.features.progreso.*
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

class HttpPasaporteRepository(private val baseUrl: String, private val acceso: HttpAccesoEstudianteRepository) : PasaporteRepository {
    override fun obtener(): PasaporteLector = synchronized(acceso) { request(true) }

    override fun liga(): LigaAula? = synchronized(acceso) { runCatching { pedirLiga(true) }.getOrNull() }

    override fun miAula(): MiAula? = synchronized(acceso) {
        runCatching { pedirJson("GET", "/yo/aula", null, true) }.getOrNull()
            ?.takeIf { it.first in 200..299 }?.second?.let(::aMiAula)
    }

    override fun unirmeAula(codigo: String): MiAula = synchronized(acceso) {
        val (estado, cuerpo) = try { pedirJson("POST", "/yo/aula/solicitud", JSONObject().put("codigoAula", codigo.trim().uppercase()), true) }
            catch (_: IOException) { throw FalloPasaporte("No pudimos conectar. Vuelve a intentarlo.") }
        if (estado in 200..299 && cuerpo != null) return aMiAula(cuerpo)
        throw FalloPasaporte(when (estado) {
            400 -> "El código tiene 6 letras y números. Revísalo con tu docente."
            404 -> "No encontramos un aula con ese código. Revísalo con tu docente."
            409 -> cuerpo?.optString("detail")?.takeIf { it.isNotBlank() } ?: "Ya estás en un aula."
            401, 403 -> "Vuelve a iniciar sesión."
            else -> "No se pudo enviar la solicitud. Vuelve a intentarlo."
        })
    }

    override fun tareasDelAula(): TareasDelAula? = synchronized(acceso) {
        val cuerpo = runCatching { pedirJson("GET", "/yo/tareas", null, true) }.getOrNull()?.takeIf { it.first in 200..299 }?.second ?: return@synchronized null
        runCatching {
            val lista = cuerpo.getJSONArray("tareas")
            val tareas = (0 until minOf(lista.length(), 10)).map { i -> lista.getJSONObject(i).let { t ->
                TareaAlumno(t.getString("id"), t.getString("titulo"), t.optString("versionId").takeIf { !t.isNull("versionId") && it.isNotBlank() },
                    t.optString("misionId").takeIf { !t.isNull("misionId") && it.isNotBlank() }, t.getString("fechaLimite"), t.getBoolean("completada"))
            } }
            val mensaje = cuerpo.optJSONObject("mensaje")?.let { MensajeDocente(it.getString("id"), it.getString("texto").take(140), it.getString("creadoEn")) }
            TareasDelAula(tareas, mensaje)
        }.getOrNull()
    }

    override fun marcarMensajeLeido(id: String) { synchronized(acceso) { runCatching { pedirJson("POST", "/yo/mensajes/$id/leido", JSONObject(), true) } } }

    private fun aMiAula(json: JSONObject) = MiAula(json.getString("estado"), json.optString("aula").takeIf { !json.isNull("aula") && it.isNotBlank() })

    /** Pide una ruta del estudiante y devuelve el estado HTTP y el cuerpo (si es JSON). */
    private fun pedirJson(metodo: String, ruta: String, cuerpo: JSONObject?, canRefresh: Boolean): Pair<Int, JSONObject?> {
        var token = acceso.tokenParaLectura()
        if (token == null && canRefresh && acceso.renovar() is ResultadoEstudiante.Correcto) token = acceso.tokenParaLectura()
        if (token == null) return 401 to null
        val connection = (URL(baseUrl.trimEnd('/') + ruta).openConnection() as HttpURLConnection).apply {
            requestMethod = metodo; connectTimeout = 5000; readTimeout = 10000
            instanceFollowRedirects = false; useCaches = false
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer $token")
            cuerpo?.let { doOutput = true; setRequestProperty("Content-Type", "application/json; charset=utf-8")
                outputStream.use { o -> o.write(it.toString().toByteArray(Charsets.UTF_8)) } }
        }
        try {
            val estado = connection.responseCode
            if (estado == 401 && canRefresh && acceso.renovar() is ResultadoEstudiante.Correcto) return pedirJson(metodo, ruta, cuerpo, false)
            val flujo = if (estado in 200..299) connection.inputStream else connection.errorStream
            val texto = flujo?.use { String(it.readLimitedTo(50_000), Charsets.UTF_8) }
            return estado to texto?.let { runCatching { JSONObject(it) }.getOrNull() }
        } finally { connection.disconnect() }
    }

    private fun pedirLiga(canRefresh: Boolean): LigaAula? {
        var token = acceso.tokenParaLectura()
        if (token == null && canRefresh && acceso.renovar() is ResultadoEstudiante.Correcto) token = acceso.tokenParaLectura()
        if (token == null) return null
        val connection = (URL(baseUrl.trimEnd('/') + "/yo/liga").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 5000; readTimeout = 10000
            instanceFollowRedirects = false; useCaches = false
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer $token")
        }
        try {
            val status = connection.responseCode
            if (status == 401 && canRefresh && acceso.renovar() is ResultadoEstudiante.Correcto) return pedirLiga(false)
            if (status !in 200..299) return null
            val root = JSONObject(connection.inputStream.use { String(it.readLimitedTo(100_000), Charsets.UTF_8) })
            val lista = root.getJSONArray("participantes"); require(lista.length() <= 45)
            return LigaAula(root.getBoolean("enAula"), root.optString("aula").takeIf { root.has("aula") && !root.isNull("aula") },
                (0 until lista.length()).map { i ->
                    val item = lista.getJSONObject(i)
                    PuestoLiga(item.getInt("posicion"), item.getString("alias"), item.getString("avatarCodigo"),
                        item.getInt("puntos"), item.getBoolean("soyYo"))
                })
        } finally { connection.disconnect() }
    }

    private fun request(canRefresh: Boolean): PasaporteLector {
        var token = acceso.tokenParaLectura()
        if (token == null && canRefresh) {
            val renewed = acceso.renovar()
            if (renewed is ResultadoEstudiante.Correcto) token = acceso.tokenParaLectura()
            if (renewed is ResultadoEstudiante.Fallo && renewed.error == ErrorEstudiante.SIN_CONEXION)
                throw FalloPasaporte("No pudimos recuperar tu sesión. Reintenta cuando vuelva la conexión.")
        }
        if (token == null) throw FalloPasaporte("Vuelve a iniciar sesión para consultar tus logros.")
        val connection = (URL(baseUrl.trimEnd('/') + "/yo/pasaporte").openConnection() as HttpURLConnection).apply {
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
            if (status !in 200..299) throw FalloPasaporte(when (status) {
                401, 403 -> "Vuelve a iniciar sesión para consultar tus logros."
                429 -> "Espera un momento y vuelve a intentarlo."
                else -> "No pudimos cargar tu pasaporte. Vuelve a intentarlo."
            })
            val root = JSONObject(connection.inputStream.use { String(it.readLimitedTo(250_000), Charsets.UTF_8) })
            val streak = root.getJSONObject("racha")
            val badges = root.getJSONArray("insignias"); require(badges.length() <= 100)
            val worlds = root.getJSONArray("mundosCompletados"); require(worlds.length() <= 5)
            val level = root.getInt("nivelLector")
            val points = root.getInt("puntos")
            val next = root.getInt("puntosSiguienteNivel")
            require(points >= 0 && level >= 0 && next > points || (level == 0 && points == 0))
            return PasaporteLector(
                points, level, next, root.getInt("lecturasCompletadas"),
                streak.getInt("diasActuales"), streak.getInt("mejorRacha"),
                (0 until badges.length()).map { i ->
                    val item = badges.getJSONObject(i)
                    InsigniaLector(item.getString("codigo"), item.getString("nombre"), item.getString("descripcion"))
                },
                (0 until worlds.length()).map { i ->
                    val item = worlds.getJSONObject(i)
                    MundoCompletado(item.getString("id"), item.getString("codigo"), item.getString("nombre"), item.getInt("orden"))
                },
            )
        } catch (error: FalloPasaporte) { throw error }
        catch (_: IOException) { throw FalloPasaporte("No pudimos conectar. Vuelve a intentarlo.") }
        catch (_: Exception) { throw FalloPasaporte("No pudimos interpretar tu pasaporte.") }
        finally { connection.disconnect() }
    }
}
