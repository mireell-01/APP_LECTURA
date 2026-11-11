package com.lectoaventura.data.features.asistente

import com.lectoaventura.data.features.iam.repositories.HttpAccesoEstudianteRepository
import com.lectoaventura.domain.features.asistente.*
import com.lectoaventura.domain.features.iam.ResultadoEstudiante
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.json.JSONObject
import kotlin.test.*

class HttpAsistenteRepositoryTest {
    private val id = "01900000-0000-7000-8000-000000000001"
    private fun withServer(block: (MockWebServer, HttpAsistenteRepository) -> Unit) {
        val s = MockWebServer(); s.start()
        try {
            val auth = HttpAccesoEstudianteRepository(s.url("/api/v1").toString())
            s.enqueue(MockResponse().setBody("""{"tokenType":"Bearer","accessToken":"token-ficticio-test","expiresIn":900,"usuario":{"id":"$id","tipo":"ESTUDIANTE","roles":["ESTUDIANTE"]}}"""))
            s.enqueue(MockResponse().setBody("""{"id":"$id","tipo":"ESTUDIANTE","alias":"Prueba","avatarCodigo":"BUHO"}"""))
            assertIs<ResultadoEstudiante.Correcto<*>>(auth.entrarCuenta("ficticio", "SoloPrueba8")); s.takeRequest(); s.takeRequest()
            block(s, HttpAsistenteRepository(s.url("/api/v1").toString(), auth))
        } finally { s.shutdown() }
    }

    @Test fun `consulta la conversacion de la lectura con la sesion del estudiante`() = withServer { server, repo ->
        server.enqueue(MockResponse().setBody("""{"disponible":true,"intercambios":1,"restantes":9,"turnos":[{"emisor":"ESTUDIANTE","texto":"¿Dónde busco?"},{"emisor":"ASISTENTE","texto":"Vuelve a leer con calma."}]}"""))
        val state = repo.estado(id)
        assertTrue(state.disponible); assertEquals(9, state.restantes); assertEquals("ASISTENTE", state.turnos.last().emisor)
        val request = server.takeRequest()
        assertEquals("/api/v1/sesiones-lectura/$id/asistente", request.path)
        assertEquals("Bearer token-ficticio-test", request.getHeader("Authorization"))
    }

    @Test fun `envia un atajo o un mensaje y recibe el cierre amable`() = withServer { server, repo ->
        server.enqueue(MockResponse().setResponseCode(201).setBody("""{"texto":"Leamos la pregunta despacio.","restantes":3,"filtrado":false,"cerrada":false}"""))
        assertEquals(3, repo.enviar(id, null, AtajoAsistente.NO_ENTIENDO).restantes)
        assertEquals("NO_ENTIENDO", JSONObject(server.takeRequest().body.readUtf8()).getString("atajo"))
        server.enqueue(MockResponse().setResponseCode(201).setBody("""{"texto":"¡Hoy ya conversamos 10 veces!","restantes":0,"filtrado":false,"cerrada":true}"""))
        assertTrue(repo.enviar(id, "x".repeat(400), null).cerrada)
        assertEquals(300, JSONObject(server.takeRequest().body.readUtf8()).getString("mensaje").length)
    }

    @Test fun `un asistente desactivado o caido no se confunde con la lectura`() = withServer { server, repo ->
        server.enqueue(MockResponse().setResponseCode(403))
        assertTrue(assertFailsWith<FalloAsistente> { repo.enviar(id, "hola", null) }.detalle.contains("no está activado"))
        server.enqueue(MockResponse().setResponseCode(503))
        assertTrue(assertFailsWith<FalloAsistente> { repo.estado(id) }.detalle.contains("seguir leyendo"))
        assertFailsWith<IllegalArgumentException> { repo.estado("no-es-uuid") }
    }
}
