package com.lectoaventura.data.features.iam

import com.lectoaventura.data.features.iam.repositories.HttpAccesoEstudianteRepository
import com.lectoaventura.domain.features.iam.*
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.json.JSONObject
import kotlin.test.*

class HttpAccesoEstudianteRepositoryTest {
    private val id = "01900000-0000-7000-8000-000000000001"
    private fun withServer(block: (MockWebServer, HttpAccesoEstudianteRepository) -> Unit) {
        val server = MockWebServer(); server.start()
        try { block(server, HttpAccesoEstudianteRepository(server.url("/api/v1").toString())) }
        finally { server.shutdown() }
    }
    private fun login() = MockResponse().setBody("""{"tokenType":"Bearer","accessToken":"privado","expiresIn":900,"usuario":{"id":"$id","tipo":"ESTUDIANTE","roles":["ESTUDIANTE"]}}""")
    private fun me(profileId: String = id) = MockResponse().setBody("""{"id":"$profileId","tipo":"ESTUDIANTE","alias":"Luna","avatarCodigo":"BUHO"}""")
    @Test fun `registro envia solamente usuario password y edad y reconoce duplicados`() = withServer { server, repo ->
        server.enqueue(MockResponse().setResponseCode(201).setBody("{}"))
        assertEquals(ResultadoEstudiante.Correcto(Unit), repo.registrar("luna", "ClavePrueba8", 10))
        val request = server.takeRequest()
        assertEquals("/api/v1/auth/estudiante/registro", request.path)
        val body = JSONObject(request.body.readUtf8())
        assertEquals(setOf("usuario", "password", "edad"), body.keys().asSequence().toSet())
        assertEquals(10, body.getInt("edad"))
        server.enqueue(MockResponse().setResponseCode(409).setBody("{}"))
        assertEquals(ResultadoEstudiante.Fallo(ErrorEstudiante.USUARIO_OCUPADO), repo.registrar("luna", "ClavePrueba8", 10))
    }
    @Test fun `acceso con usuario no necesita PIN ni dispositivo familiar y renueva sesion`() = withServer { server, repo ->
        server.enqueue(login().addHeader("Set-Cookie", "lectura_refresh=${"a".repeat(64)}; HttpOnly")); server.enqueue(me())
        server.enqueue(login()); server.enqueue(me())
        assertIs<ResultadoEstudiante.Correcto<SesionEstudiante>>(repo.entrarCuenta("luna", "ClavePrueba8"))
        val request = server.takeRequest()
        assertEquals("/api/v1/auth/estudiante/acceso", request.path)
        assertEquals(setOf("usuario", "password"), JSONObject(request.body.readUtf8()).keys().asSequence().toSet())
        server.takeRequest()
        assertIs<ResultadoEstudiante.Correcto<SesionEstudiante>>(repo.renovar())
        assertEquals("lectura_refresh=${"a".repeat(64)}", server.takeRequest().getHeader("Cookie"))
    }

    @Test fun `consulta por POST y acepta aula vacia sin inventar perfiles`() = withServer { server, repo ->
        server.enqueue(MockResponse().setBody("""{"nombre":"Tercero","perfiles":[]}"""))
        assertEquals(ResultadoEstudiante.Correcto(AulaAcceso("ABC234", "Tercero", emptyList())), repo.buscarAula("ABC234"))
        val req = server.takeRequest()
        assertEquals("POST", req.method)
        assertEquals("/api/v1/auth/estudiante/aula", req.path)
        assertEquals("ABC234", JSONObject(req.body.readUtf8()).getString("codigoAula"))
    }
    @Test fun `renovacion infantil conserva identidad y rota cookie sin reenviar PIN`() = withServer { server, repo ->
        server.enqueue(login().addHeader("Set-Cookie", "lectura_refresh=${"a".repeat(64)}; HttpOnly")); server.enqueue(me())
        server.enqueue(login().addHeader("Set-Cookie", "lectura_refresh=${"b".repeat(64)}; HttpOnly")); server.enqueue(me())
        server.enqueue(MockResponse().setResponseCode(204))
        assertIs<ResultadoEstudiante.Correcto<SesionEstudiante>>(repo.entrar("ABC234", id, "0582"))
        server.takeRequest(); server.takeRequest()
        assertIs<ResultadoEstudiante.Correcto<SesionEstudiante>>(repo.renovar())
        val request = server.takeRequest()
        assertEquals("/api/v1/auth/refresh", request.path)
        assertEquals("lectura_refresh=${"a".repeat(64)}", request.getHeader("Cookie"))
        assertEquals(0, JSONObject(request.body.readUtf8()).length())
        server.takeRequest()
        assertTrue(repo.salir()); server.takeRequest()
        assertIs<ResultadoEstudiante.Fallo>(repo.renovar()); assertEquals(5, server.requestCount)
    }
    @Test fun `login confirma identidad con me y revoca Bearer sin exponerlo en sesion`() = withServer { server, repo ->
        server.enqueue(login()); server.enqueue(me()); server.enqueue(MockResponse().setResponseCode(204))
        val result = repo.entrar("ABC234", id, "0582")
        assertEquals(ResultadoEstudiante.Correcto(SesionEstudiante(PerfilEstudiante(id, "Luna", "BUHO"), 895)), result)
        val req = server.takeRequest()
        assertEquals("0582", JSONObject(req.body.readUtf8()).getString("pin"))
        assertEquals("/api/v1/auth/estudiante/login", req.path)
        assertEquals("Bearer privado", server.takeRequest().getHeader("Authorization"))
        assertTrue(repo.salir())
        assertEquals("Bearer privado", server.takeRequest().getHeader("Authorization"))
        assertTrue(repo.salir()); assertEquals(3, server.requestCount)
    }
    @Test fun `rechaza identidad distinta y revoca la sesion parcial`() = withServer { server, repo ->
        server.enqueue(login()); server.enqueue(me("01900000-0000-7000-8000-000000000002")); server.enqueue(MockResponse().setResponseCode(204))
        assertEquals(ResultadoEstudiante.Fallo(ErrorEstudiante.RESPUESTA_INVALIDA), repo.entrar("ABC234", id, "5826"))
        assertTrue(repo.salir()); assertEquals(3, server.requestCount)
    }
    @Test fun `traduce bloqueo limites y aulas inexistentes`() = withServer { server, repo ->
        listOf(423 to ErrorEstudiante.PIN_BLOQUEADO, 429 to ErrorEstudiante.DEMASIADOS_INTENTOS,
            401 to ErrorEstudiante.CREDENCIALES_INVALIDAS, 404 to ErrorEstudiante.AULA_NO_DISPONIBLE).forEach { (status, error) ->
            server.enqueue(MockResponse().setResponseCode(status).setBody("{}"))
            assertEquals(ResultadoEstudiante.Fallo(error), repo.entrar("ABC234", id, "5826"))
        }
    }
    @Test fun `rechaza respuesta excesiva y redireccion sin enviar credenciales al destino`() = withServer { server, repo ->
        server.enqueue(MockResponse().setBody(" ".repeat(65_537)))
        assertEquals(ResultadoEstudiante.Fallo(ErrorEstudiante.RESPUESTA_INVALIDA), repo.buscarAula("ABC234"))
        server.enqueue(MockResponse().setResponseCode(307).setHeader("Location", server.url("/otro")))
        assertEquals(ResultadoEstudiante.Fallo(ErrorEstudiante.RESPUESTA_INVALIDA), repo.entrar("ABC234", id, "5826"))
        assertEquals(2, server.requestCount)
    }
    @Test fun `borra token local aunque falle cierre remoto`() = withServer { server, repo ->
        server.enqueue(login()); server.enqueue(me()); server.enqueue(MockResponse().setResponseCode(503))
        assertIs<ResultadoEstudiante.Correcto<*>>(repo.entrar("ABC234", id, "5826"))
        assertFalse(repo.salir()); assertTrue(repo.salir()); assertEquals(3, server.requestCount)
    }

    @Test fun `restaura sesion guardada y rota el token de renovacion`() {
        val server = MockWebServer(); server.start()
        val store = FakeTokenStore().apply { guardar("estudiante", "lectura_refresh=${"a".repeat(64)}") }
        try {
            server.enqueue(login().addHeader("Set-Cookie", "lectura_refresh=${"b".repeat(64)}; HttpOnly; SameSite=Strict"))
            server.enqueue(me())
            val repo = HttpAccesoEstudianteRepository(server.url("/api/v1").toString(), sesiones = store)
            assertTrue(repo.haySesionPersistida())
            assertIs<ResultadoEstudiante.Correcto<SesionEstudiante>>(repo.renovar())
            assertEquals("lectura_refresh=${"a".repeat(64)}", server.takeRequest().getHeader("Cookie"))
            server.takeRequest()
            assertEquals("lectura_refresh=${"b".repeat(64)}", store.leer("estudiante"))
        } finally { server.shutdown() }
    }

    @Test fun `rechaza token persistido vencido y lo elimina sin reutilizarlo`() {
        val server = MockWebServer(); server.start()
        val store = FakeTokenStore().apply { guardar("estudiante", "lectura_refresh=${"a".repeat(64)}") }
        try {
            server.enqueue(MockResponse().setResponseCode(401).setBody("{}"))
            val repo = HttpAccesoEstudianteRepository(server.url("/api/v1").toString(), sesiones = store)
            assertEquals(ResultadoEstudiante.Fallo(ErrorEstudiante.CREDENCIALES_INVALIDAS), repo.renovar())
            assertNull(store.leer("estudiante"))
            assertEquals("lectura_refresh=${"a".repeat(64)}", server.takeRequest().getHeader("Cookie"))
            assertEquals(1, server.requestCount)
        } finally { server.shutdown() }
    }

    @Test fun `cierre de sesion borra el token persistido`() {
        val server = MockWebServer(); server.start()
        val store = FakeTokenStore()
        try {
            server.enqueue(login().addHeader("Set-Cookie", "lectura_refresh=${"a".repeat(64)}; HttpOnly"))
            server.enqueue(me())
            server.enqueue(MockResponse().setResponseCode(204))
            val repo = HttpAccesoEstudianteRepository(server.url("/api/v1").toString(), sesiones = store)
            assertIs<ResultadoEstudiante.Correcto<*>>(repo.entrarCuenta("luna", "ClavePrueba8"))
            assertNotNull(store.leer("estudiante"))
            assertTrue(repo.salir())
            assertNull(store.leer("estudiante"))
        } finally { server.shutdown() }
    }
}
