package com.lectoaventura.data.features.progreso

import com.lectoaventura.data.features.iam.repositories.HttpAccesoEstudianteRepository
import com.lectoaventura.domain.features.progreso.FalloProgreso
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.json.JSONArray
import org.json.JSONObject
import kotlin.test.*

class HttpProgresoRepositoryTest {
    private val id = "01900000-0000-7000-8000-000000000001"
    private fun profile(): JSONObject {
        val skills = JSONArray()
        listOf("LIT","INF","VOC","CRI","ARG").forEach { code ->
            skills.put(JSONObject().put("codigo",code).put("nombre",code).put("valor",30)
                .put("itemsContados",1).put("nivel",JSONObject.NULL).put("etiqueta","Aún descubriendo").put("aReforzar",false))
        }
        return JSONObject().put("habilidades",skills)
            .put("resumen",JSONObject().put("lecturasCompletadas",1).put("actividadesValoradas",5).put("pendientesRevision",2))
            .put("recomendaciones",JSONArray().put(JSONObject().put("id",id).put("versionId",id).put("titulo","Cuento").put("motivo","Practica lectura")))
    }
    private fun withServer(block:(MockWebServer,HttpProgresoRepository,HttpAccesoEstudianteRepository)->Unit) {
        val server = MockWebServer(); server.start()
        try {
            val auth = HttpAccesoEstudianteRepository(server.url("/api/v1").toString())
            server.enqueue(MockResponse().setBody("""{"tokenType":"Bearer","accessToken":"token-progreso-test","expiresIn":900,"usuario":{"id":"$id","tipo":"ESTUDIANTE","roles":["ESTUDIANTE"]}}"""))
            server.enqueue(MockResponse().setBody("""{"id":"$id","tipo":"ESTUDIANTE","alias":"Prueba","avatarCodigo":"BUHO"}"""))
            auth.entrarCuenta("ficticio","SoloPrueba8"); server.takeRequest(); server.takeRequest()
            block(server,HttpProgresoRepository(server.url("/api/v1").toString(),auth),auth)
        } finally { server.shutdown() }
    }
    @Test fun `consulta solo el perfil de la sesion y distingue nivel aun no declarado`() = withServer { server,repo,_ ->
        server.enqueue(MockResponse().setBody(profile().toString()))
        val result = repo.obtener()
        assertEquals(5,result.habilidades.size); assertNull(result.habilidades.first().nivel)
        assertEquals(2,result.pendientesRevision); assertEquals(id,result.recomendaciones.single().versionId)
        val request = server.takeRequest()
        assertEquals("/api/v1/yo/perfil-lector",request.path)
        assertEquals("Bearer token-progreso-test",request.getHeader("Authorization"))
    }
    @Test fun `rechaza porcentajes corruptos y habilidades duplicadas`() = withServer { server,repo,_ ->
        val invalid = profile(); invalid.getJSONArray("habilidades").getJSONObject(0).put("valor",120)
        server.enqueue(MockResponse().setBody(invalid.toString())); assertFailsWith<FalloProgreso>{repo.obtener()}
        val duplicate = profile(); duplicate.getJSONArray("habilidades").getJSONObject(1).put("codigo","LIT")
        server.enqueue(MockResponse().setBody(duplicate.toString())); assertFailsWith<FalloProgreso>{repo.obtener()}
    }
    @Test fun `cerrar sesion impide consultar progreso de la cuenta anterior`() = withServer { server,repo,auth ->
        server.enqueue(MockResponse().setResponseCode(204)); auth.salir(); server.takeRequest()
        val count = server.requestCount
        assertFailsWith<FalloProgreso>{repo.obtener()}; assertEquals(count,server.requestCount)
    }
    @Test fun `no sigue redirecciones con el token y permite reintentar fallos del servidor`() = withServer { server,repo,_ ->
        server.enqueue(MockResponse().setResponseCode(302).addHeader("Location","https://example.invalid"))
        assertFailsWith<FalloProgreso>{repo.obtener()}
        server.enqueue(MockResponse().setResponseCode(503)); assertFailsWith<FalloProgreso>{repo.obtener()}
        server.enqueue(MockResponse().setBody(profile().toString())); assertEquals(5,repo.obtener().habilidades.size)
    }
}
