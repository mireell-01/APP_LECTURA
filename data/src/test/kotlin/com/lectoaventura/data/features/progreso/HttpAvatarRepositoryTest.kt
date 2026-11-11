package com.lectoaventura.data.features.progreso

import com.lectoaventura.data.features.iam.repositories.HttpAccesoEstudianteRepository
import com.lectoaventura.domain.features.iam.ResultadoEstudiante
import com.lectoaventura.domain.features.progreso.FalloProgreso
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.json.JSONObject
import kotlin.test.*

class HttpAvatarRepositoryTest {
    private val id = "01900000-0000-7000-8000-000000000001"

    @Test fun `guarda solo avatares permitidos con la sesion del estudiante`() {
        val s = MockWebServer(); s.start()
        try {
            val auth = HttpAccesoEstudianteRepository(s.url("/api/v1").toString())
            s.enqueue(MockResponse().setBody("""{"tokenType":"Bearer","accessToken":"token-ficticio-test","expiresIn":900,"usuario":{"id":"$id","tipo":"ESTUDIANTE","roles":["ESTUDIANTE"]}}"""))
            s.enqueue(MockResponse().setBody("""{"id":"$id","tipo":"ESTUDIANTE","alias":"Prueba","avatarCodigo":"BUHO"}"""))
            assertIs<ResultadoEstudiante.Correcto<*>>(auth.entrarCuenta("ficticio", "SoloPrueba8")); s.takeRequest(); s.takeRequest()
            val repo = HttpAvatarRepository(s.url("/api/v1").toString(), auth)
            s.enqueue(MockResponse().setBody("""{"avatarCodigo":"PANDA"}"""))
            assertEquals("PANDA", repo.cambiar("PANDA"))
            val request = s.takeRequest()
            assertEquals("PUT", request.method); assertEquals("/api/v1/yo/avatar", request.path)
            assertEquals("Bearer token-ficticio-test", request.getHeader("Authorization"))
            assertEquals("PANDA", JSONObject(request.body.readUtf8()).getString("avatarCodigo"))
            assertFailsWith<IllegalArgumentException> { repo.cambiar("FOTO_REAL") }
            s.enqueue(MockResponse().setResponseCode(500))
            assertFailsWith<FalloProgreso> { repo.cambiar("LEON") }
        } finally { s.shutdown() }
    }
}
