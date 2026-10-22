package com.lectoaventura.application.features.iam

import com.lectoaventura.application.features.iam.usecases.*
import com.lectoaventura.domain.features.iam.*
import kotlin.test.*

class AccesoEstudianteTest {
    private val perfil = PerfilEstudiante("01900000-0000-7000-8000-000000000001", "Luna", "BUHO")
    private val aula = AulaAcceso("ABC234", "Tercero", listOf(perfil))
    private inner class Fake : AccesoEstudianteRepository {
        var calls = 0
        var code = ""
        var pinReceived = ""
        override fun buscarAula(codigo: String): ResultadoEstudiante<AulaAcceso> {
            calls++; code = codigo; return ResultadoEstudiante.Correcto(aula)
        }
        override fun entrar(codigo: String, estudianteId: String, pin: String): ResultadoEstudiante<SesionEstudiante> {
            calls++; pinReceived = pin; return ResultadoEstudiante.Correcto(SesionEstudiante(perfil, 900))
        }
        override fun salir() = true
        override fun olvidarSesion() = Unit
    }
    @Test fun `normaliza el codigo y rechaza caracteres ambiguos antes de consultar`() {
        val repo = Fake()
        assertIs<ResultadoEstudiante.Correcto<*>>(BuscarAula(repo)(" abc234 "))
        assertEquals("ABC234", repo.code)
        for (code in listOf("", "ABC23", "ABC230", "ABC23I", "<aula>"))
            assertEquals(ResultadoEstudiante.Fallo(ErrorEstudiante.CODIGO_INVALIDO), BuscarAula(repo)(code))
        assertEquals(1, repo.calls)
    }
    @Test fun `no envia PIN incompleto o perfil ajeno y conserva ceros iniciales`() {
        val repo = Fake()
        val login = EntrarEstudiante(repo)
        for (pin in listOf("", "123", "12345", "１２３４", "1a34"))
            assertEquals(ResultadoEstudiante.Fallo(ErrorEstudiante.PIN_INVALIDO), login(aula, perfil.id, pin))
        assertEquals(ResultadoEstudiante.Fallo(ErrorEstudiante.CREDENCIALES_INVALIDAS), login(aula, "ajeno", "0582"))
        assertEquals(0, repo.calls)
        assertIs<ResultadoEstudiante.Correcto<*>>(login(aula, perfil.id, "0582"))
        assertEquals("0582", repo.pinReceived)
    }
}
