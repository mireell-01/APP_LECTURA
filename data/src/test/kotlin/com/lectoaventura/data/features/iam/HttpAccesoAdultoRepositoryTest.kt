package com.lectoaventura.data.features.iam

import com.lectoaventura.data.features.iam.repositories.HttpAccesoAdultoRepository
import com.lectoaventura.domain.features.iam.*
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import java.util.concurrent.TimeUnit
import org.json.JSONObject
import kotlin.test.*

class HttpAccesoAdultoRepositoryTest {
    private fun conServidor(block: (MockWebServer, HttpAccesoAdultoRepository) -> Unit) {
        val server = MockWebServer()
        server.start()
        try {
            block(server, HttpAccesoAdultoRepository(server.url("/api/v1").toString()))
        } finally { server.shutdown() }
    }

    private fun respuestaLogin(rol: String) = MockResponse().setResponseCode(200).setBody(
        """{"accessToken":"token-prueba","tokenType":"Bearer","expiresIn":900,"usuario":{"id":"adulto","tipo":"ADULTO","roles":["$rol"]}}"""
    )

    @Test fun `RF-003 usa contrato login y RF-010 revoca con Bearer`() = conServidor { server, repo ->
        server.enqueue(respuestaLogin("FAMILIAR"))
        server.enqueue(MockResponse().setResponseCode(204))
        assertEquals(ResultadoAcceso.Correcto(SesionAdulto("adulto", setOf(RolAdulto.FAMILIAR), 900)),
            repo.entrar("a@b.pe", " clave ", "012345"))
        val login = assertNotNull(server.takeRequest(1, TimeUnit.SECONDS))
        assertEquals("POST", login.method)
        assertEquals("/api/v1/auth/login", login.path)
        val entrada = JSONObject(login.body.readUtf8())
        assertEquals("a@b.pe", entrada.getString("email"))
        assertEquals(" clave ", entrada.getString("password"))
        assertEquals("012345", entrada.getString("codigoMfa"))
        assertTrue(repo.salir())
        val logout = assertNotNull(server.takeRequest(1, TimeUnit.SECONDS))
        assertEquals("/api/v1/auth/logout", logout.path)
        assertEquals("Bearer token-prueba", logout.getHeader("Authorization"))
        assertTrue(repo.salir())
        assertEquals(2, server.requestCount)
    }

    @Test fun `RF-003 reconoce MFA y rechaza una respuesta de exito incompleta`() = conServidor { server, repo ->
        server.enqueue(MockResponse().setResponseCode(401).setBody("""{"title":"MFA_REQUERIDO"}"""))
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"accessToken":"token-prueba"}"""))
        assertEquals(ResultadoAcceso.Fallo(ErrorAcceso.MFA_REQUERIDO), repo.entrar("a@b.pe", "clave", ""))
        assertEquals(ResultadoAcceso.Fallo(ErrorAcceso.RESPUESTA_INVALIDA), repo.entrar("a@b.pe", "clave", ""))
    }

    @Test fun `RF-009 no admite roles administrativos como experiencia familiar`() = conServidor { server, repo ->
        server.enqueue(respuestaLogin("EDITOR"))
        server.enqueue(MockResponse().setResponseCode(204))
        assertEquals(ResultadoAcceso.Fallo(ErrorAcceso.ROL_NO_COMPATIBLE), repo.entrar("a@b.pe", "clave", ""))
        assertEquals(2, server.requestCount)
    }

    @Test fun `RF-010 olvida el token aunque falle la revocacion remota`() = conServidor { server, repo ->
        server.enqueue(respuestaLogin("DOCENTE"))
        server.enqueue(MockResponse().setResponseCode(503).setBody("{}"))
        assertIs<ResultadoAcceso.Correcto>(repo.entrar("a@b.pe", "clave", ""))
        assertFalse(repo.salir())
        assertTrue(repo.salir())
        assertEquals(2, server.requestCount)
    }

    @Test fun `recupera sesion adulta usando token cifrado y guarda la rotacion`() {
        val server = MockWebServer(); server.start()
        val store = FakeTokenStore().apply { guardar("adulto", "lectura_refresh=${"a".repeat(64)}") }
        try {
            server.enqueue(respuestaLogin("FAMILIAR").addHeader("Set-Cookie", "lectura_refresh=${"b".repeat(64)}; HttpOnly"))
            val repo = HttpAccesoAdultoRepository(server.url("/api/v1").toString(), sesiones = store)
            assertTrue(repo.haySesionPersistida())
            assertIs<ResultadoAcceso.Correcto>(repo.renovar())
            val request = server.takeRequest()
            assertEquals("/api/v1/auth/refresh", request.path)
            assertEquals("lectura_refresh=${"a".repeat(64)}", request.getHeader("Cookie"))
            assertEquals("lectura_refresh=${"b".repeat(64)}", store.leer("adulto"))
        } finally { server.shutdown() }
    }

    @Test fun `token adulto vencido se elimina y no se vuelve a enviar`() {
        val server = MockWebServer(); server.start()
        val store = FakeTokenStore().apply { guardar("adulto", "lectura_refresh=${"a".repeat(64)}") }
        try {
            server.enqueue(MockResponse().setResponseCode(401).setBody("{}"))
            val repo = HttpAccesoAdultoRepository(server.url("/api/v1").toString(), sesiones = store)
            assertIs<ResultadoAcceso.Fallo>(repo.renovar())
            assertNull(store.leer("adulto"))
            assertEquals("lectura_refresh=${"a".repeat(64)}", server.takeRequest().getHeader("Cookie"))
            assertEquals(1, server.requestCount)
        } finally { server.shutdown() }
    }

    @Test fun `cierre adulto elimina token persistido`() {
        val server = MockWebServer(); server.start()
        val store = FakeTokenStore()
        try {
            server.enqueue(respuestaLogin("FAMILIAR").addHeader("Set-Cookie", "lectura_refresh=${"a".repeat(64)}; HttpOnly"))
            server.enqueue(MockResponse().setResponseCode(204))
            val repo = HttpAccesoAdultoRepository(server.url("/api/v1").toString(), sesiones = store)
            assertIs<ResultadoAcceso.Correcto>(repo.entrar("a@b.pe", "clave", "012345"))
            assertNotNull(store.leer("adulto"))
            assertTrue(repo.salir())
            assertNull(store.leer("adulto"))
        } finally { server.shutdown() }
    }
}
