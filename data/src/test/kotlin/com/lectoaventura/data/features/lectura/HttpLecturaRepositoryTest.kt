package com.lectoaventura.data.features.lectura

import com.lectoaventura.data.features.iam.repositories.HttpAccesoEstudianteRepository
import com.lectoaventura.domain.features.iam.ResultadoEstudiante
import com.lectoaventura.domain.features.lectura.*
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.json.JSONObject
import kotlin.test.*

class HttpLecturaRepositoryTest {
    private val id="01900000-0000-7000-8000-000000000001"
    private val key="01900000-0000-7000-8000-000000000002"
    private fun snapshot()="""{"id":"$id","versionId":"$id","titulo":"Cuento","rangoEdad":"R2","estado":"EN_CURSO","prediccion":"Creo que ayudarán","reflexion":null,"oraciones":[{"id":"$id","orden":1,"parrafo":1,"texto":"Los niños ayudaron."}],"imagenes":[{"url":"/biblioteca/imagenes/$id.webp","textoAlternativo":"Ilustración interior","uso":"ILUSTRACION"}],"actividadActual":null,"ultimoResultado":null,"avance":{"respondidas":1,"total":1},"resumen":{"pendientesRevision":1}}"""
    private fun withServer(block:(MockWebServer,HttpLecturaRepository,HttpAccesoEstudianteRepository)->Unit){
        val s=MockWebServer();s.start()
        try{
            val auth=HttpAccesoEstudianteRepository(s.url("/api/v1").toString())
            s.enqueue(MockResponse().setBody("""{"tokenType":"Bearer","accessToken":"token-ficticio-test","expiresIn":900,"usuario":{"id":"$id","tipo":"ESTUDIANTE","roles":["ESTUDIANTE"]}}"""))
            s.enqueue(MockResponse().setBody("""{"id":"$id","tipo":"ESTUDIANTE","alias":"Prueba","avatarCodigo":"BUHO"}"""))
            assertIs<ResultadoEstudiante.Correcto<*>>(auth.entrarCuenta("ficticio","SoloPrueba8"));s.takeRequest();s.takeRequest()
            block(s,HttpLecturaRepository(s.url("/api/v1").toString(),auth),auth)
        }finally{s.shutdown()}
    }
    @Test fun `inicio autenticado envia clave idempotente y recupera imagen interior`()=withServer{server,repo,_->
        server.enqueue(MockResponse().setResponseCode(201).setBody(snapshot()))
        val state=repo.abrir(id,key)
        assertEquals("Ilustración interior",state.imagenes.single().textoAlternativo)
        assertEquals("ILUSTRACION",state.imagenes.single().uso)
        assertTrue(state.imagenes.single().url.startsWith(server.url("/api/v1/biblioteca/imagenes/").toString()))
        val request=server.takeRequest();assertEquals("Bearer token-ficticio-test",request.getHeader("Authorization"))
        assertEquals(key,JSONObject(request.body.readUtf8()).getString("idempotencyKey"))
    }
    @Test fun `guardar respuesta distingue opinion pendiente de respuesta incorrecta`()=withServer{server,repo,_->
        val payload="""{"sesion":${snapshot()},"resultado":{"correcta":null,"cerrada":true,"intentos":1,"pistasUsadas":0,"retroalimentacion":"Guardada para revisión","explicacionModelada":false}}"""
        server.enqueue(MockResponse().setResponseCode(201).setBody(payload))
        val result=repo.responder(id,id,key,RespuestaLectura(texto="Mi opinión",justificacion="Mi razón"))
        assertNull(result.resultado.correcta);assertTrue(result.resultado.cerrada)
        val request=server.takeRequest();val body=JSONObject(request.body.readUtf8())
        assertEquals(key,body.getString("idempotencyKey"));assertEquals("Mi opinión",body.getJSONObject("contenido").getString("texto"))
    }
    @Test fun `fallo temporal permite repetir el mismo envio sin nueva clave`()=withServer{server,repo,_->
        server.enqueue(MockResponse().setResponseCode(503));server.enqueue(MockResponse().setBody(snapshot()))
        assertTrue(assertFailsWith<FalloLectura>{repo.abrir(id,key)}.reintentable)
        repo.abrir(id,key)
        assertEquals(JSONObject(server.takeRequest().body.readUtf8()).getString("idempotencyKey"),JSONObject(server.takeRequest().body.readUtf8()).getString("idempotencyKey"))
    }
    @Test fun `rechaza sesion vencida y contenido no interpretable`()=withServer{server,repo,_->
        server.enqueue(MockResponse().setBody("no-json"));assertTrue(assertFailsWith<FalloLectura>{repo.obtener(id)}.reintentable)
        server.enqueue(MockResponse().setResponseCode(401));assertFalse(assertFailsWith<FalloLectura>{repo.obtener(id)}.reintentable)
    }
    @Test fun `cerrar sesion impide reutilizar autorizacion en lectura`()=withServer{server,repo,auth->
        server.enqueue(MockResponse().setResponseCode(204));assertTrue(auth.salir());server.takeRequest()
        val before=server.requestCount
        assertFailsWith<FalloLectura>{repo.obtener(id)};assertEquals(before,server.requestCount)
    }
    @Test fun `rechaza redireccion y limite de respuesta se mantiene en Android 11`()=withServer{server,repo,_->
        server.enqueue(MockResponse().setResponseCode(302).addHeader("Location","https://example.invalid"))
        assertFailsWith<FalloLectura>{repo.obtener(id)}
        server.enqueue(MockResponse().setBody("x".repeat(1_000_001)))
        assertFailsWith<FalloLectura>{repo.obtener(id)}
    }
    @Test fun `recupera parrafo de pista tambien al reabrir la sesion`()=withServer{server,repo,_->
        val feedback=JSONObject().put("correcta",false).put("cerrada",false).put("intentos",2).put("pistasUsadas",2)
            .put("retroalimentacion","Busca lo que hicieron juntos.").put("explicacionModelada",false)
            .put("referenciaTexto","Vuelve al párrafo 1.")
            .put("parrafosApoyo",org.json.JSONArray().put(JSONObject().put("parrafo",1).put("texto","Los niños ayudaron.")))
        server.enqueue(MockResponse().setBody(JSONObject(snapshot()).put("ultimoResultado",feedback).toString()))
        val restored=repo.obtener(id).ultimoResultado!!
        assertEquals(2,restored.pistasUsadas)
        assertEquals(ParrafoApoyo(1,"Los niños ayudaron."),restored.parrafosApoyo.single())
    }
    @Test fun `repositorios nuevos recuperan sesion persistida y ultimo avance confirmado`() {
        val server=MockWebServer();server.start()
        val store=com.lectoaventura.data.features.iam.FakeTokenStore().apply { guardar("estudiante","lectura_refresh=${"a".repeat(64)}") }
        try {
            server.enqueue(MockResponse().addHeader("Set-Cookie","lectura_refresh=${"b".repeat(64)}; HttpOnly").setBody("""{"tokenType":"Bearer","accessToken":"restaurado","expiresIn":900,"usuario":{"id":"$id","tipo":"ESTUDIANTE","roles":["ESTUDIANTE"]}}"""))
            server.enqueue(MockResponse().setBody("""{"id":"$id","tipo":"ESTUDIANTE","alias":"Prueba","avatarCodigo":"BUHO"}"""))
            server.enqueue(MockResponse().setBody(snapshot()))
            val auth=HttpAccesoEstudianteRepository(server.url("/api/v1").toString(),sesiones=store)
            val fresh=HttpLecturaRepository(server.url("/api/v1").toString(),auth)
            assertEquals(1,fresh.abrir(id,key).respondidas)
            assertEquals("/api/v1/auth/refresh",server.takeRequest().path);server.takeRequest()
            assertEquals("Bearer restaurado",server.takeRequest().getHeader("Authorization"))
            assertEquals("lectura_refresh=${"b".repeat(64)}",store.leer("estudiante"))
        } finally { server.shutdown() }
    }
    @Test fun `lectura espera una renovacion concurrente y usa la identidad confirmada`()=withServer{server,repo,auth->
        fun login(token:String,cookie:Char)=MockResponse().addHeader("Set-Cookie","lectura_refresh=${cookie.toString().repeat(64)}; HttpOnly")
            .setBody("""{"tokenType":"Bearer","accessToken":"$token","expiresIn":900,"usuario":{"id":"$id","tipo":"ESTUDIANTE","roles":["ESTUDIANTE"]}}""")
        fun me()=MockResponse().setBody("""{"id":"$id","tipo":"ESTUDIANTE","alias":"Prueba","avatarCodigo":"BUHO"}""")
        server.enqueue(login("primero",'a'));server.enqueue(me())
        assertIs<ResultadoEstudiante.Correcto<*>>(auth.entrarCuenta("ficticio","SoloPrueba8"));server.takeRequest();server.takeRequest()
        server.enqueue(login("renovado",'b').setBodyDelay(300,java.util.concurrent.TimeUnit.MILLISECONDS));server.enqueue(me());server.enqueue(MockResponse().setBody(snapshot()))
        val pool=java.util.concurrent.Executors.newFixedThreadPool(2)
        try {
            val renewing=pool.submit(java.util.concurrent.Callable { auth.renovar() })
            assertEquals("/api/v1/auth/refresh",server.takeRequest().path)
            val reading=pool.submit(java.util.concurrent.Callable { repo.obtener(id) })
            assertIs<ResultadoEstudiante.Correcto<*>>(renewing.get(15,java.util.concurrent.TimeUnit.SECONDS))
            assertEquals(id,reading.get(15,java.util.concurrent.TimeUnit.SECONDS).id)
            assertEquals("/api/v1/auth/me",server.takeRequest().path)
            assertEquals("Bearer renovado",server.takeRequest().getHeader("Authorization"))
        } finally { pool.shutdownNow() }
    }
    @Test fun `renueva ante 401 y repite exactamente la respuesta con la misma clave`()=withServer{server,repo,auth->
        fun login(token:String,cookie:Char)=MockResponse().addHeader("Set-Cookie","lectura_refresh=${cookie.toString().repeat(64)}; HttpOnly")
            .setBody("""{"tokenType":"Bearer","accessToken":"$token","expiresIn":900,"usuario":{"id":"$id","tipo":"ESTUDIANTE","roles":["ESTUDIANTE"]}}""")
        fun me()=MockResponse().setBody("""{"id":"$id","tipo":"ESTUDIANTE","alias":"Prueba","avatarCodigo":"BUHO"}""")
        server.enqueue(login("primero",'a'));server.enqueue(me())
        assertIs<ResultadoEstudiante.Correcto<*>>(auth.entrarCuenta("ficticio","SoloPrueba8"));server.takeRequest();server.takeRequest()
        server.enqueue(MockResponse().setResponseCode(401));server.enqueue(login("renovado",'b'));server.enqueue(me())
        server.enqueue(MockResponse().setBody("""{"sesion":${snapshot()},"resultado":{"correcta":null,"cerrada":true,"intentos":1,"pistasUsadas":0,"retroalimentacion":"Guardada","explicacionModelada":false}}"""))
        repo.responder(id,id,key,RespuestaLectura(texto="Mi idea"))
        val first=server.takeRequest();val refresh=server.takeRequest();server.takeRequest();val retry=server.takeRequest()
        assertEquals("/api/v1/auth/refresh",refresh.path)
        assertEquals("lectura_refresh=${"a".repeat(64)}",refresh.getHeader("Cookie"))
        assertEquals(first.body.readUtf8(),retry.body.readUtf8())
        assertEquals("Bearer renovado",retry.getHeader("Authorization"))
    }
}
