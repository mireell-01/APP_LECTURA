package com.lectoaventura.data.features.biblioteca

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import kotlin.test.*

class HttpBibliotecaRepositoryTest {
    private fun withServer(block: (MockWebServer, HttpBibliotecaRepository) -> Unit) {
        val server=MockWebServer(); server.start()
        try { block(server,HttpBibliotecaRepository(server.url("/api/v1").toString())) } finally { server.shutdown() }
    }

    @Test fun `catalogo interpreta cuento publicado y aplica filtros`() = withServer { server, repository ->
        server.enqueue(MockResponse().setBody("""{"cuentos":[{"versionId":"12345678-1234-1234-1234-123456789012","id":"12345678-1234-1234-1234-123456789011","titulo":"Semilla","autor":"Autora","rangoEdad":"R1","dificultad":1,"tematica":"Naturaleza","tipoTexto":"CUENTO","portada":"/biblioteca/imagenes/12345678-1234-1234-1234-123456789010.webp"}]}"""))
        val story=repository.listar(edad=6,dificultad=1).single()
        assertEquals("Semilla",story.titulo); assertEquals("R1",story.rangoEdad)
        assertEquals("http://${server.hostName.lowercase()}:${server.port}/api/v1/biblioteca/imagenes/12345678-1234-1234-1234-123456789010.webp",story.portada)
        assertEquals("/api/v1/biblioteca?edad=6&dificultad=1",server.takeRequest().path)
    }

    @Test fun `detalle incluye parrafos y URL accesible de imagen`() = withServer { server, repository ->
        val id="12345678-1234-1234-1234-123456789012"
        server.enqueue(MockResponse().setBody("""{"versionId":"$id","id":"12345678-1234-1234-1234-123456789011","titulo":"Semilla","autor":"Autora","rangoEdad":"R1","dificultad":1,"tematica":"Naturaleza","tipoTexto":"CUENTO","parrafos":["Primer párrafo","Segundo párrafo"],"imagenes":[{"url":"/biblioteca/imagenes/12345678-1234-1234-1234-123456789010.webp","textoAlternativo":"Una semilla","uso":"PORTADA"}]}"""))
        val story=repository.detalle(id)
        assertEquals(listOf("Primer párrafo","Segundo párrafo"),story.parrafos)
        assertEquals("Una semilla",story.imagenes.single().textoAlternativo)
        assertEquals("/api/v1/biblioteca/$id",server.takeRequest().path)
    }

    @Test fun `edad fuera de rango se rechaza y respuestas HTTP fallidas se propagan`() = withServer { server, repository ->
        assertFailsWith<IllegalArgumentException> { repository.listar(edad=13) }
        server.enqueue(MockResponse().setResponseCode(503))
        assertFailsWith<IllegalStateException> { repository.listar() }
    }
}
