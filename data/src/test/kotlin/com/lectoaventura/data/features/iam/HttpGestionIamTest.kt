package com.lectoaventura.data.features.iam

import com.lectoaventura.data.features.iam.repositories.HttpAccesoAdultoRepository
import com.lectoaventura.data.features.iam.repositories.HttpAccesoEstudianteRepository
import com.lectoaventura.domain.features.iam.*
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.json.JSONObject
import kotlin.test.*

class HttpGestionIamTest {
    private val id = "12345678-1234-1234-1234-123456789012"
    private fun server(block: (MockWebServer, HttpAccesoAdultoRepository) -> Unit) {
        val s = MockWebServer(); s.start()
        try { block(s, HttpAccesoAdultoRepository(s.url("/api/v1").toString())) } finally { s.shutdown() }
    }
    private fun login(token: String = "acceso", cookie: String = "a".repeat(64)) = MockResponse().setBody(
        """{"accessToken":"$token","tokenType":"Bearer","expiresIn":900,"usuario":{"id":"$id","tipo":"ADULTO","roles":["FAMILIAR"]}}""")
        .addHeader("Set-Cookie", "lectura_refresh=$cookie; Path=/api/v1/auth; HttpOnly; SameSite=Strict")

    @Test fun `registro no envia bearer y mantiene password exacta`() = server { s, r ->
        s.enqueue(MockResponse().setResponseCode(201).setBody("""{"estado":"PENDIENTE_VERIFICACION"}"""))
        assertIs<ResultadoIam.Correcto>(r.ejecutar(SolicitudIam.Registro(" Madre ", " a@b.pe ", " frase segura ", RolAdulto.FAMILIAR)))
        val req = s.takeRequest(); val body = JSONObject(req.body.readUtf8())
        assertEquals("/api/v1/auth/registro", req.path); assertNull(req.getHeader("Authorization"))
        assertEquals("Madre", body.getString("nombre")); assertEquals(" frase segura ", body.getString("password"))
        assertEquals("FAMILIAR", body.getString("rol"))
    }
    @Test fun `registro activo permite iniciar sesion sin pedir correo de verificacion`() = server { s, r ->
        s.enqueue(MockResponse().setResponseCode(201).setBody("""{"estado":"ACTIVA"}"""))
        val result = assertIs<ResultadoIam.Correcto>(r.ejecutar(SolicitudIam.Registro("Madre", "a@b.pe", "frase segura", RolAdulto.FAMILIAR)))
        assertEquals("Cuenta creada. Ya puedes iniciar sesión con tu correo y contraseña.", result.datos.mensaje)
    }
    @Test fun `consulta protegida no sale sin sesion y no mezcla consentimientos ajenos`() = server { s, r ->
        assertTrue(assertIs<ResultadoIam.Fallo>(r.ejecutar(SolicitudIam.Consultar)).sesionVencida)
        assertEquals(0, s.requestCount)
        s.enqueue(login()); s.enqueue(MockResponse().setBody("[]"))
        s.enqueue(MockResponse().setBody("""[{"id":"$id","tipo":"PARENTAL","versionPolitica":"1","revocado":false}]"""))
        s.enqueue(MockResponse().setBody("""{"perfiles":[]}"""))
        r.entrar("a@b.pe", "password", ""); s.takeRequest()
        val result = assertIs<ResultadoIam.Correcto>(r.ejecutar(SolicitudIam.Consultar))
        assertTrue(result.datos.perfiles!!.isEmpty()); assertEquals(id, result.datos.consentimientos!!.single().id)
        val perfiles = s.takeRequest(); assertEquals("GET", perfiles.method)
        assertEquals("Bearer acceso", perfiles.getHeader("Authorization"))
        val consentimientos = s.takeRequest(); assertEquals("/api/v1/consentimientos", consentimientos.path)
        assertEquals("Bearer acceso", consentimientos.getHeader("Authorization"))
        val progreso = s.takeRequest(); assertEquals("/api/v1/yo/familia/perfiles-progreso", progreso.path)
        assertEquals("Bearer acceso", progreso.getHeader("Authorization"))
    }
    @Test fun `renovacion rota cookie y logout elimina toda la sesion`() = server { s, r ->
        s.enqueue(login()); s.enqueue(login("nuevo", "b".repeat(64))); s.enqueue(MockResponse().setResponseCode(204))
        r.entrar("a@b.pe", "password", ""); s.takeRequest()
        assertIs<ResultadoAcceso.Correcto>(r.renovar())
        val req = s.takeRequest()
        assertEquals("/api/v1/auth/refresh", req.path); assertEquals("lectura_refresh=" + "a".repeat(64), req.getHeader("Cookie"))
        assertTrue(r.salir()); assertEquals("Bearer nuevo", s.takeRequest().getHeader("Authorization"))
        assertIs<ResultadoAcceso.Fallo>(r.renovar()); assertEquals(3, s.requestCount)
    }
    @Test fun `MFA de recuperacion usa campo separado y no codigo TOTP`() = server { s, r ->
        s.enqueue(login())
        r.entrar("a@b.pe", "password", "d".repeat(24))
        val body = JSONObject(s.takeRequest().body.readUtf8())
        assertEquals("d".repeat(24), body.getString("codigoRecuperacion")); assertFalse(body.has("codigoMfa"))
    }
    @Test fun `revocacion y solicitud no se presentan como borrado completado`() = server { s, r ->
        s.enqueue(login()); r.entrar("a@b.pe", "password", ""); s.takeRequest()
        s.enqueue(MockResponse().setResponseCode(204)); s.enqueue(MockResponse().setResponseCode(202).setBody("{}"))
        assertIs<ResultadoIam.Correcto>(r.ejecutar(SolicitudIam.Revocar(id)))
        assertEquals("DELETE", s.takeRequest().method)
        val result = assertIs<ResultadoIam.Correcto>(r.ejecutar(SolicitudIam.Eliminar(id)))
        assertTrue(result.datos.mensaje.contains("pendiente")); assertEquals("/api/v1/estudiantes/$id", s.takeRequest().path)
    }
    @Test fun `contexto familiar no revela token al estado y se valida en servidor`() {
        val s = MockWebServer(); s.start()
        var saved: String? = null
        val store = object : DispositivoFamiliarStore {
            override fun leer() = saved
            override fun guardar(token: String) { saved = token }
            override fun borrar() { saved = null }
        }
        try {
            val r = HttpAccesoAdultoRepository(s.url("/api/v1").toString(), store)
            val e = HttpAccesoEstudianteRepository(s.url("/api/v1").toString(), store)
            assertIs<ResultadoEstudiante.Fallo>(e.buscarFamilia()); assertEquals(0, s.requestCount)
            s.enqueue(login()); s.enqueue(MockResponse().setResponseCode(201).setBody("""{"dispositivoToken":"${"d".repeat(64)}"}"""))
            s.enqueue(MockResponse().setBody("""{"nombre":"Casa","perfiles":[{"id":"$id","alias":"Luna","avatarCodigo":"BUHO"}]}"""))
            r.entrar("a@b.pe", "password", ""); s.takeRequest()
            assertIs<ResultadoIam.Correcto>(r.ejecutar(SolicitudIam.VincularDispositivo)); s.takeRequest()
            val result = assertIs<ResultadoEstudiante.Correcto<AulaAcceso>>(e.buscarFamilia())
            assertTrue(result.valor.familiar); assertEquals("", result.valor.codigo)
            val body = JSONObject(s.takeRequest().body.readUtf8()); assertEquals(saved, body.getString("dispositivoToken"))
            r.ejecutar(SolicitudIam.DesvincularDispositivo); assertNull(saved)
        } finally { s.shutdown() }
    }
    @Test fun `redireccion y respuestas enormes no se aceptan como exito`() = server { s, r ->
        s.enqueue(MockResponse().setResponseCode(302).addHeader("Location", s.url("/otro")))
        assertIs<ResultadoIam.Fallo>(r.ejecutar(SolicitudIam.Recuperar("a@b.pe"))); assertEquals(1, s.requestCount)
        s.enqueue(MockResponse().setBody("x".repeat(131073)))
        assertIs<ResultadoIam.Fallo>(r.ejecutar(SolicitudIam.Verificar("a".repeat(64))))
    }
}
