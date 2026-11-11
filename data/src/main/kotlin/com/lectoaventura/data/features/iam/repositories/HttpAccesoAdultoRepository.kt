package com.lectoaventura.data.features.iam.repositories

import com.lectoaventura.domain.features.iam.*
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

class HttpAccesoAdultoRepository(
    private val baseUrl: String,
    dispositivo: DispositivoFamiliarStore? = null,
    private val sesiones: AlmacenTokenRefresh? = null,
) : AccesoAdultoRepository, GestionIamRepository {
    @Volatile private var accessToken: String? = null
    @Volatile private var refreshCookie: String? = null
    private val gestion = HttpGestionIamRepository(baseUrl, { accessToken }, dispositivo ?: DispositivoFamiliarEnMemoria())
    @Synchronized fun tokenParaGestion(): String? = accessToken
    override fun ejecutar(solicitud: SolicitudIam): ResultadoIam = gestion.ejecutar(solicitud)

    override fun entrar(correo: String, contrasena: String, codigoMfa: String): ResultadoAcceso {
        sesiones?.borrar("adulto")
        olvidarSesion()
        val body = JSONObject().put("email", correo).put("password", contrasena)
        if (codigoMfa.isNotEmpty()) body.put(if (codigoMfa.length == 24) "codigoRecuperacion" else "codigoMfa", codigoMfa)
        return solicitarSesion("auth/login", body)
    }

    override fun renovar(): ResultadoAcceso {
        val cookie = refreshCookie ?: sesiones?.leer("adulto") ?: return ResultadoAcceso.Fallo(ErrorAcceso.CREDENCIALES_INVALIDAS)
        refreshCookie = cookie
        return solicitarSesion("auth/refresh", JSONObject(), cookie)
    }

    override fun haySesionPersistida(): Boolean = sesiones?.leer("adulto") != null

    private fun solicitarSesion(path: String, body: JSONObject, cookie: String? = null): ResultadoAcceso {
        if (baseUrl.isBlank()) return ResultadoAcceso.Fallo(ErrorAcceso.SIN_CONEXION)
        var connection: HttpURLConnection? = null
        return try {
            connection = abrir(path)
            cookie?.let { connection.setRequestProperty("Cookie", it) }
            val bytes = body.toString().toByteArray(Charsets.UTF_8)
            connection.doOutput = true
            // El cuerpo es pequeño: conservar el buffer permite leer errores HTTP 401
            // sin que HttpURLConnection los trate como reintentos de autenticación.
            connection.outputStream.use { it.write(bytes) }
            val status = connection.responseCode
            val stream = if (status == 200) connection.inputStream else connection.errorStream
            val content = stream?.use {
                val buffer = ByteArray(16_385)
                var total = 0
                while (total < buffer.size) {
                    val read = it.read(buffer, total, buffer.size - total)
                    if (read == -1) break
                    total += read
                }
                require(total <= 16_384)
                String(buffer, 0, total, Charsets.UTF_8)
            }.orEmpty()
            if (status != 200) {
                if (cookie != null) {
                    olvidarSesion()
                    if (status == 401 || status == 403) sesiones?.borrar("adulto")
                }
                val code = runCatching { JSONObject(content).optString("title") }.getOrDefault("")
                val error = when {
                    code == "MFA_REQUERIDO" -> ErrorAcceso.MFA_REQUERIDO
                    code == "CORREO_NO_VERIFICADO" -> ErrorAcceso.CORREO_NO_VERIFICADO
                    status == 429 -> ErrorAcceso.DEMASIADOS_INTENTOS
                    status == 401 || status == 403 -> ErrorAcceso.CREDENCIALES_INVALIDAS
                    status == 400 -> ErrorAcceso.DATOS_INVALIDOS
                    else -> ErrorAcceso.SIN_CONEXION
                }
                ResultadoAcceso.Fallo(error)
            } else {
                val json = JSONObject(content)
                val usuario = json.getJSONObject("usuario")
                require(usuario.getString("tipo") == "ADULTO")
                require(json.getString("tokenType") == "Bearer")
                val token = json.getString("accessToken")
                val id = usuario.getString("id")
                val duracion = json.getInt("expiresIn")
                require(token.isNotBlank() && !token.contains('\r') && !token.contains('\n') && id.isNotBlank() && duracion in 1..900)
                val rolesJson = usuario.getJSONArray("roles")
                val roles = (0 until rolesJson.length()).mapNotNull { index ->
                    RolAdulto.entries.firstOrNull { it.name == rolesJson.getString(index) }
                }.toSet()
                accessToken = token
                val nuevoCookie = connection.headerFields.entries.firstOrNull { it.key.equals("Set-Cookie", true) }?.value
                    ?.map { it.substringBefore(';') }?.firstOrNull { Regex("lectura_refresh=[a-f0-9]{64}").matches(it) }
                if (sesiones != null && nuevoCookie == null) {
                    if (cookie != null) sesiones.borrar("adulto")
                    salir()
                    return ResultadoAcceso.Fallo(ErrorAcceso.RESPUESTA_INVALIDA)
                }
                refreshCookie = nuevoCookie
                if (nuevoCookie != null) sesiones?.guardar("adulto", nuevoCookie)
                if (roles.isEmpty()) {
                    salir()
                    ResultadoAcceso.Fallo(ErrorAcceso.ROL_NO_COMPATIBLE)
                } else ResultadoAcceso.Correcto(SesionAdulto(id, roles, duracion))
            }
        } catch (_: java.io.IOException) {
            if (cookie != null) olvidarSesion()
            ResultadoAcceso.Fallo(ErrorAcceso.SIN_CONEXION)
        } catch (_: Exception) {
            olvidarSesion()
            ResultadoAcceso.Fallo(ErrorAcceso.RESPUESTA_INVALIDA)
        } finally {
            connection?.disconnect()
        }
    }

    override fun salir(): Boolean {
        val token = accessToken
        if (token == null) {
            sesiones?.borrar("adulto")
            olvidarSesion()
            return true
        }
        var connection: HttpURLConnection? = null
        return try {
            connection = abrir("auth/logout")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.responseCode == 204
        } catch (_: Exception) {
            false
        } finally {
            connection?.disconnect()
            olvidarSesion()
            sesiones?.borrar("adulto")
        }
    }

    override fun olvidarSesion() { accessToken = null; refreshCookie = null }

    private fun abrir(path: String): HttpURLConnection {
        val url = URL(baseUrl.trimEnd('/') + "/" + path)
        require(url.protocol in setOf("http", "https") && url.userInfo == null)
        return (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 5_000
            readTimeout = 5_000
            instanceFollowRedirects = false
            useCaches = false
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
        }
    }
}
