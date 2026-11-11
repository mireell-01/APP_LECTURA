package com.lectoaventura.data.features.iam.repositories

import com.lectoaventura.domain.features.iam.*
import com.lectoaventura.domain.features.progreso.HabilidadLector
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

/** El Bearer se obtiene del adaptador de acceso, nunca de la interfaz. */
internal class HttpGestionIamRepository(private val baseUrl: String, private val token: () -> String?, private val dispositivo: DispositivoFamiliarStore) : GestionIamRepository {
    private class FalloHttp(val status: Int, val code: String) : Exception()
    override fun ejecutar(solicitud: SolicitudIam): ResultadoIam = try {
        val datos = when (val s = solicitud) {
            SolicitudIam.ConsultarSolicitudes -> {
                val array = JSONArray(request("datos-personales", "GET"))
                require(array.length() <= 100)
                fun link(path: String): String {
                    require(Regex("datos-personales/[a-fA-F0-9-]{36}/(json|pdf)\\?vence=[0-9]{10}&firma=[a-f0-9]{64}").matches(path))
                    return baseUrl.trimEnd('/') + "/" + path
                }
                DatosIam(solicitudes = (0 until array.length()).map { i ->
                    val row = array.getJSONObject(i); val links = row.optJSONObject("descargas")
                    SolicitudDatosIam(row.getString("id"), row.getString("tipo"), row.getString("estado"),
                        links?.getString("json")?.let(::link), links?.getString("pdf")?.let(::link))
                })
            }
            SolicitudIam.VincularDispositivo -> {
                val result = JSONObject(post("dispositivos-familiares", JSONObject()))
                val vinculo = result.getString("dispositivoToken")
                require(Regex("[a-f0-9]{64}").matches(vinculo))
                dispositivo.guardar(vinculo)
                DatosIam("Celular vinculado durante 30 días. Cierra tu sesión y toca «🏠 Leer en casa con mi PIN».")
            }
            SolicitudIam.DesvincularDispositivo -> {
                dispositivo.borrar()
                DatosIam("Vinculación eliminada de esta aplicación. Para leer en casa será necesario vincular de nuevo.")
            }
            is SolicitudIam.Registro -> {
                val result = JSONObject(post("auth/registro", JSONObject().put("nombre", s.nombre.trim()).put("email", s.correo.trim())
                    .put("password", s.password).put("rol", s.rol.name), false))
                DatosIam(if (result.getString("estado") == "ACTIVA")
                    "Cuenta creada. Ya puedes iniciar sesión con tu correo y contraseña."
                else "Cuenta creada. Verifica tu correo para poder entrar.")
            }
            is SolicitudIam.Verificar -> {
                post("auth/verificar-correo", JSONObject().put("token", s.token), false)
                DatosIam("Correo verificado. Ya puedes iniciar sesión.")
            }
            is SolicitudIam.Recuperar -> {
                post("auth/recuperar", JSONObject().put("email", s.correo.trim()), false)
                DatosIam("Si el correo corresponde a una cuenta activa, recibirás instrucciones para recuperar el acceso.")
            }
            is SolicitudIam.ReenviarVerificacion -> {
                post("auth/reenviar-verificacion", JSONObject().put("email", s.correo.trim()), false)
                DatosIam("Si la cuenta está pendiente de verificación, recibirá un nuevo enlace.")
            }
            is SolicitudIam.Restablecer -> {
                post("auth/restablecer", JSONObject().put("token", s.token).put("password", s.password), false)
                DatosIam("Contraseña actualizada. Inicia sesión con la nueva contraseña.")
            }
            SolicitudIam.Consultar -> {
                val perfiles = JSONArray(request("estudiantes", "GET"))
                val consentimientos = JSONArray(request("consentimientos", "GET"))
                require(perfiles.length() <= 1000 && consentimientos.length() <= 1000)
                val progresosFamiliares = try {
                    val resultado = JSONObject(request("yo/familia/perfiles-progreso", "GET"))
                    val filas = resultado.getJSONArray("perfiles")
                    require(filas.length() <= 6)
                    (0 until filas.length()).map { i ->
                        val fila = filas.getJSONObject(i)
                        val habilidadesJson = fila.getJSONArray("habilidades")
                        require(habilidadesJson.length() == 5)
                        val habilidades = (0 until habilidadesJson.length()).map { j ->
                            val h = habilidadesJson.getJSONObject(j)
                            val valor = h.getDouble("valor")
                            require(valor.isFinite() && valor in 0.0..100.0)
                            val items = h.getInt("itemsContados")
                            require(items >= 0)
                            HabilidadLector(h.getString("codigo"), h.getString("nombre"), valor, items,
                                if (h.isNull("nivel")) null else h.getString("nivel"),
                                h.getString("etiqueta"), h.getBoolean("aReforzar"))
                        }
                        require(habilidades.map { it.codigo }.toSet() == setOf("LIT", "INF", "VOC", "CRI", "ARG"))
                        val resumen = fila.getJSONObject("resumen")
                        val lecturas = resumen.getInt("lecturasCompletadas")
                        require(lecturas >= 0)
                        val tiempoLectura = resumen.optLong("tiempoLectura7DiasSegundos", 0L)
                        require(tiempoLectura in 0L..604800L)
                        val recomendacionesJson = fila.optJSONArray("recomendacionesAcompanamiento") ?: JSONArray()
                        require(recomendacionesJson.length() <= 5)
                        val recomendaciones = (0 until recomendacionesJson.length()).map { j ->
                            val recomendacion = recomendacionesJson.getJSONObject(j)
                            val codigo = recomendacion.getString("codigo")
                            require(codigo in setOf("LIT", "INF", "VOC", "CRI", "ARG"))
                            val consejo = recomendacion.getString("consejo")
                            require(consejo.isNotBlank() && consejo.length <= 500)
                            RecomendacionAcompanamientoFamiliar(
                                codigo,
                                recomendacion.getString("habilidad"),
                                consejo,
                            )
                        }
                        require(recomendaciones.map { it.codigo }.toSet().size == recomendaciones.size)
                        ProgresoPerfilFamiliar(fila.getString("id"), fila.getString("alias"),
                            fila.getString("avatarCodigo"), habilidades, lecturas, tiempoLectura, recomendaciones)
                    }
                } catch (e: FalloHttp) {
                    if (e.status == 403) emptyList() else throw e
                }
                DatosIam(perfiles = (0 until perfiles.length()).map { i -> perfiles.getJSONObject(i).let {
                    PerfilGestionIam(it.getString("id"), it.getString("alias"), it.getString("avatarCodigo"), it.getString("estado"))
                } }, consentimientos = (0 until consentimientos.length()).map { i -> consentimientos.getJSONObject(i).let {
                    ConsentimientoIam(it.getString("id"), it.getString("tipo"), it.getString("versionPolitica"), it.getBoolean("revocado"))
                } }, progresosFamiliares = progresosFamiliares)
            }
            is SolicitudIam.Consentir -> {
                val body = JSONObject().put("tipo", s.tipo).put("versionPolitica", s.version.trim())
                    .put("medio", "APP_ANDROID").put("evidenciaUri", s.evidencia.trim()).put("aceptado", s.aceptado)
                if (s.institucion.isNotEmpty()) body.put("institucionId", s.institucion)
                post("consentimientos", body)
                DatosIam("Consentimiento registrado. Puedes crear un perfil con esta autorización.")
            }
            is SolicitudIam.Revocar -> {
                request("consentimientos/${s.id}", "DELETE")
                DatosIam("Consentimiento revocado. Los perfiles asociados ya no pueden acceder.")
            }
            is SolicitudIam.CrearPerfil -> {
                post("estudiantes", JSONObject().put("alias", s.alias.trim()).put("anioNacimiento", s.anio)
                    .put("mesNacimiento", s.mes).put("avatarCodigo", s.avatar).put("pin", s.pin).put("consentimientoId", s.consentimiento))
                DatosIam("¡Perfil creado! Guarda el PIN en un lugar seguro. Ahora toca «Vincular este celular para leer en casa».")
            }
            is SolicitudIam.VincularCuentaEstudiante -> {
                post("estudiantes/vincular-cuenta", JSONObject().put("usuario", s.usuario.trim().lowercase())
                    .put("versionPolitica", s.versionPolitica.trim()).put("aceptado", s.aceptado))
                DatosIam("Cuenta vinculada. El estudiante puede seguir entrando con su usuario y contraseña; la recuperación llegará a tu correo verificado.")
            }
            is SolicitudIam.CambiarPin -> {
                post("estudiantes/${s.id}/restablecer-pin", JSONObject().put("pin", s.pin))
                DatosIam("PIN actualizado. Las sesiones anteriores del estudiante quedaron cerradas.")
            }
            is SolicitudIam.ConfigurarMfa -> {
                val result = JSONObject(post("auth/mfa/configurar", JSONObject().put("password", s.password)))
                DatosIam("Añade esta clave a tu autenticador y confirma el código de seis dígitos.", secretoMfa = result.getString("secreto"))
            }
            is SolicitudIam.ActivarMfa -> {
                val result = JSONObject(post("auth/mfa/verificar", JSONObject().put("codigo", s.codigo))).getJSONArray("codigosRecuperacion")
                require(result.length() == 8)
                DatosIam("MFA activado. Guarda estos códigos: solo se muestran una vez. Después vuelve a iniciar sesión.",
                    codigosRecuperacion = (0 until result.length()).map { result.getString(it) })
            }
            is SolicitudIam.Exportar -> {
                post("estudiantes/${s.id}/exportar", JSONObject())
                DatosIam("Solicitud de exportación registrada. Consulta Solicitudes y descargas para ver cuándo estén listos el JSON y el PDF.")
            }
            is SolicitudIam.Eliminar -> {
                request("estudiantes/${s.id}", "DELETE")
                DatosIam("Solicitud de eliminación registrada. El acceso del perfil está suspendido; la eliminación de sus datos sigue pendiente.")
            }
        }
        ResultadoIam.Correcto(datos)
    } catch (e: FalloHttp) {
        val mensaje = when (e.code) {
            "EMAIL_EXISTENTE" -> "Este correo ya está registrado. Puedes recuperar el acceso."
            "TOKEN_INVALIDO" -> "El código ya se utilizó o venció. Solicita uno nuevo."
            "PASSWORD_DEBIL", "PASSWORD_INVALIDO" -> "Utiliza una contraseña de 10 a 128 caracteres que no sea común."
            "PIN_INVALIDO", "PIN_DEBIL" -> "Elige otro PIN: evita números repetidos, secuencias y el año de nacimiento."
            "EDAD_INVALIDA", "NACIMIENTO_INVALIDO" -> "Revisa el año y el mes de nacimiento."
            "LIMITE_PERFILES" -> "Esta cuenta ya tiene el máximo de seis perfiles."
            "CONSENTIMIENTO_INVALIDO" -> "Selecciona una autorización propia y vigente."
            "MFA_ACTIVO" -> "El autenticador ya está activado en esta cuenta."
            "MFA_INVALIDO" -> "El código del autenticador no es válido. Revisa la hora y vuelve a intentarlo."
            else -> when (e.status) {
                401 -> "No se pudo autorizar la operación. Revisa tu contraseña o vuelve a iniciar sesión."
                403 -> "Tu cuenta no tiene autorización para esta operación."
                429 -> "Demasiados intentos. Espera un momento y vuelve a intentarlo."
                400 -> "Revisa los datos y vuelve a intentarlo."
                else -> "No se pudo completar la operación. Vuelve a intentarlo."
            }
        }
        ResultadoIam.Fallo(mensaje, e.status == 401 && solicitud !is SolicitudIam.ConfigurarMfa)
    } catch (_: java.io.IOException) {
        ResultadoIam.Fallo("No pudimos conectar con el servidor. Revisa la conexión y vuelve a intentarlo.")
    } catch (_: Exception) {
        ResultadoIam.Fallo("La respuesta no es válida. Vuelve a intentarlo.")
    }

    private fun post(path: String, body: JSONObject, auth: Boolean = true) = request(path, "POST", body, auth)
    private fun request(path: String, method: String, body: JSONObject? = null, auth: Boolean = true): String {
        if (baseUrl.isBlank()) throw java.io.IOException()
        val bearer = if (auth) token() ?: throw FalloHttp(401, "SESION_INVALIDA") else null
        val url = URL(baseUrl.trimEnd('/') + "/" + path)
        require(url.protocol in setOf("https", "http") && url.userInfo == null)
        val c = url.openConnection() as HttpURLConnection
        try {
            c.requestMethod = method
            c.connectTimeout = 5000; c.readTimeout = 5000
            c.instanceFollowRedirects = false; c.useCaches = false
            c.setRequestProperty("Accept", "application/json")
            if (bearer != null) {
                require(!bearer.contains('\r') && !bearer.contains('\n'))
                c.setRequestProperty("Authorization", "Bearer $bearer")
            }
            if (body != null) {
                c.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                c.doOutput = true
                c.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
            val status = c.responseCode
            val stream = if (status in 200..299) c.inputStream else c.errorStream
            val content = stream?.use {
                val buffer = ByteArray(131073)
                var n = 0
                while (n < buffer.size) { val read = it.read(buffer, n, buffer.size - n); if (read == -1) break; n += read }
                require(n <= 131072)
                String(buffer, 0, n, Charsets.UTF_8)
            }.orEmpty()
            if (status !in 200..299) throw FalloHttp(status, runCatching { JSONObject(content).optString("title") }.getOrDefault(""))
            require(status == 200 || status == 201 || status == 202 || status == 204)
            return content
        } finally { c.disconnect() }
    }
}
