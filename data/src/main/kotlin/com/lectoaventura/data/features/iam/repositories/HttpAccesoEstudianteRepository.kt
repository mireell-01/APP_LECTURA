package com.lectoaventura.data.features.iam.repositories

import com.lectoaventura.domain.features.iam.*
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

class HttpAccesoEstudianteRepository(
    private val baseUrl: String,
    private val dispositivo: DispositivoFamiliarStore? = null,
    private val sesiones: AlmacenTokenRefresh? = null,
) : AccesoEstudianteRepository {
    @Volatile private var accessToken: String? = null
    @Synchronized internal fun tokenParaLectura(): String? = accessToken
    @Volatile private var refreshCookie: String? = null
    private var perfilActualId: String? = null
    private class FalloHttp(val error: ErrorEstudiante) : Exception()
    override fun registrar(usuario: String, password: String, edad: Int): ResultadoEstudiante<Unit> = proteger {
        pedir("auth/estudiante/registro", JSONObject().put("usuario", usuario).put("password", password).put("edad", edad), expected = 201)
        Unit
    }
    override fun entrarCuenta(usuario: String, password: String): ResultadoEstudiante<SesionEstudiante> =
        autenticar(JSONObject().put("usuario", usuario).put("password", password), "", "", "auth/estudiante/acceso")

    override fun solicitarRecuperacion(usuario: String): ResultadoEstudiante<Unit> = proteger {
        pedir("auth/estudiante/recuperar", JSONObject().put("usuario", usuario), expected = 202)
        Unit
    }

    override fun buscarAula(codigo: String): ResultadoEstudiante<AulaAcceso> = proteger {
        val json = pedir("auth/estudiante/aula", JSONObject().put("codigoAula", codigo))
        val nombre = json.getString("nombre").also { require(it.isNotBlank() && it.length <= 100) }
        val array = json.getJSONArray("perfiles")
        require(array.length() <= 45)
        val perfiles = (0 until array.length()).map { perfil(array.getJSONObject(it)) }
        require(perfiles.map { it.id }.distinct().size == perfiles.size)
        AulaAcceso(codigo, nombre, perfiles)
    }

    override fun entrar(codigo: String, estudianteId: String, pin: String): ResultadoEstudiante<SesionEstudiante> {
        return autenticar(JSONObject().put("codigoAula", codigo), estudianteId, pin)
    }

    override fun buscarFamilia(): ResultadoEstudiante<AulaAcceso> = proteger {
        val vinculo = dispositivo?.leer() ?: throw FalloHttp(ErrorEstudiante.CREDENCIALES_INVALIDAS)
        val json = pedir("auth/estudiante/familia", JSONObject().put("dispositivoToken", vinculo))
        val array = json.getJSONArray("perfiles")
        require(array.length() <= 6)
        AulaAcceso("", json.getString("nombre"), (0 until array.length()).map { perfil(array.getJSONObject(it)) }, familiar = true)
    }

    override fun entrarFamilia(estudianteId: String, pin: String): ResultadoEstudiante<SesionEstudiante> {
        val vinculo = runCatching { dispositivo?.leer() }.getOrNull() ?: return ResultadoEstudiante.Fallo(ErrorEstudiante.CREDENCIALES_INVALIDAS)
        return autenticar(JSONObject().put("dispositivoToken", vinculo), estudianteId, pin)
    }

    @Synchronized override fun renovar(): ResultadoEstudiante<SesionEstudiante> {
        val cookie = refreshCookie ?: sesiones?.leer("estudiante") ?: return ResultadoEstudiante.Fallo(ErrorEstudiante.SESION_VENCIDA)
        val result = autenticar(JSONObject(), perfilActualId.orEmpty(), "", "auth/refresh", cookie)
        if (result is ResultadoEstudiante.Fallo && result.error in setOf(ErrorEstudiante.CREDENCIALES_INVALIDAS, ErrorEstudiante.SESION_VENCIDA)) {
            sesiones?.borrar("estudiante")
        }
        return result
    }

    override fun haySesionPersistida(): Boolean = sesiones?.leer("estudiante") != null

    @Synchronized private fun autenticar(contexto: JSONObject, estudianteId: String, pin: String, path: String = "auth/estudiante/login", cookie: String? = null): ResultadoEstudiante<SesionEstudiante> {
        if (cookie == null) sesiones?.borrar("estudiante")
        olvidarSesion()
        val result = proteger {
            val body = if (path == "auth/estudiante/acceso") contexto else if (cookie == null) contexto.put("estudianteId", estudianteId).put("pin", pin) else JSONObject()
            val json = pedir(path, body, cookie = cookie)
            val actor = json.getJSONObject("usuario")
            val idConfirmado = actor.getString("id")
            require((estudianteId.isEmpty() || idConfirmado == estudianteId) && actor.getString("tipo") == "ESTUDIANTE")
            val roles = actor.getJSONArray("roles")
            require(roles.length() == 1 && roles.getString(0) == "ESTUDIANTE")
            require(json.getString("tokenType") == "Bearer")
            val token = json.getString("accessToken").also { require(it.isNotBlank() && !it.contains('\r') && !it.contains('\n')) }
            val segundos = json.getInt("expiresIn").also { require(it in 1..900) }
            accessToken = token
            // Datos de identidad confirmados por la sesión, nunca por el perfil tocado en UI.
            val me = pedir("auth/me", token = token)
            require(me.getString("id") == idConfirmado && me.getString("tipo") == "ESTUDIANTE")
            perfilActualId = idConfirmado
            if (sesiones != null && refreshCookie == null) throw FalloHttp(ErrorEstudiante.RESPUESTA_INVALIDA)
            refreshCookie?.let { sesiones?.guardar("estudiante", it) }
            SesionEstudiante(perfil(me), (segundos - 5).coerceAtLeast(1))
        }
        if (result is ResultadoEstudiante.Fallo && cookie == null) salir()
        if (result is ResultadoEstudiante.Fallo && cookie != null && result.error == ErrorEstudiante.RESPUESTA_INVALIDA) {
            sesiones?.borrar("estudiante")
        }
        return result
    }

    @Synchronized override fun salir(): Boolean {
        val token = accessToken
        if (token == null) {
            sesiones?.borrar("estudiante")
            olvidarSesion()
            return true
        }
        return try { pedir("auth/logout", JSONObject(), token, 204); true }
        catch (_: Exception) { false }
        finally { olvidarSesion(); sesiones?.borrar("estudiante") }
    }

    @Synchronized override fun olvidarSesion() { accessToken = null; refreshCookie = null; perfilActualId = null }

    private fun perfil(json: JSONObject): PerfilEstudiante {
        val id = json.getString("id")
        require(Regex("^[a-fA-F0-9]{8}(-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12}$").matches(id))
        val alias = json.getString("alias").also { require(it.isNotBlank() && it.length <= 60) }
        val avatar = json.getString("avatarCodigo").also { require(Regex("^[A-Z0-9_-]{1,60}$").matches(it)) }
        return PerfilEstudiante(id, alias, avatar)
    }

    private fun <T> proteger(block: () -> T): ResultadoEstudiante<T> = try {
        if (baseUrl.isBlank()) throw FalloHttp(ErrorEstudiante.SIN_CONEXION)
        ResultadoEstudiante.Correcto(block())
    } catch (error: FalloHttp) { ResultadoEstudiante.Fallo(error.error) }
    catch (_: IOException) { ResultadoEstudiante.Fallo(ErrorEstudiante.SIN_CONEXION) }
    catch (_: Exception) { ResultadoEstudiante.Fallo(ErrorEstudiante.RESPUESTA_INVALIDA) }

    private fun pedir(path: String, body: JSONObject? = null, token: String? = null, expected: Int = 200, cookie: String? = null): JSONObject {
        val url = URL(baseUrl.trimEnd('/') + "/" + path)
        require(url.protocol in setOf("http", "https") && url.userInfo == null)
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = if (body == null) "GET" else "POST"
            connectTimeout = 5000; readTimeout = 5000; instanceFollowRedirects = false; useCaches = false
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
            token?.let { setRequestProperty("Authorization", "Bearer $it") }
            cookie?.let { setRequestProperty("Cookie", it) }
        }
        try {
            if (body != null) {
                connection.doOutput = true
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val content = stream?.use {
                val bytes = ByteArray(65_537)
                var total = 0
                while (total < bytes.size) {
                    val count = it.read(bytes, total, bytes.size - total)
                    if (count < 0) break
                    total += count
                }
                require(total <= 65_536)
                String(bytes, 0, total, Charsets.UTF_8)
            }.orEmpty()
            if (status != expected) {
                val code = runCatching { JSONObject(content).optString("title") }.getOrDefault("")
                throw FalloHttp(when {
                    status == 409 -> ErrorEstudiante.USUARIO_OCUPADO
                    status == 400 && path in setOf("auth/estudiante/registro", "auth/estudiante/acceso") -> ErrorEstudiante.DATOS_INVALIDOS
                    status == 423 || code == "PIN_BLOQUEADO" -> ErrorEstudiante.PIN_BLOQUEADO
                    status == 429 -> ErrorEstudiante.DEMASIADOS_INTENTOS
                    status == 404 -> ErrorEstudiante.AULA_NO_DISPONIBLE
                    status == 401 && token != null -> ErrorEstudiante.SESION_VENCIDA
                    status == 401 || status == 403 -> ErrorEstudiante.CREDENCIALES_INVALIDAS
                    status == 400 -> ErrorEstudiante.CODIGO_INVALIDO
                    status in 500..599 -> ErrorEstudiante.SIN_CONEXION
                    else -> ErrorEstudiante.RESPUESTA_INVALIDA
                })
            }
            if (path == "auth/estudiante/login" || path == "auth/estudiante/acceso" || path == "auth/refresh") {
                refreshCookie = connection.headerFields.entries.firstOrNull { it.key.equals("Set-Cookie", true) }?.value
                    ?.map { it.substringBefore(';') }?.firstOrNull { Regex("lectura_refresh=[a-f0-9]{64}").matches(it) }
            }
            return if (status == 204) JSONObject() else JSONObject(content)
        } finally { connection.disconnect() }
    }
}
