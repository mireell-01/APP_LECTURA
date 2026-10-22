package com.lectoaventura.application.features.iam

import com.lectoaventura.application.features.iam.usecases.GestionarIam
import com.lectoaventura.domain.features.iam.*
import kotlin.test.*

class GestionarIamTest {
    private var solicitudes = mutableListOf<SolicitudIam>()
    private val useCase = GestionarIam(object : GestionIamRepository {
        override fun ejecutar(solicitud: SolicitudIam): ResultadoIam {
            solicitudes.add(solicitud); return ResultadoIam.Correcto(DatosIam())
        }
    })
    @Test fun `no registra cuentas incompletas ni pierde espacios de contrasena`() {
        assertIs<ResultadoIam.Fallo>(useCase(SolicitudIam.Registro("A", "x", "corta", RolAdulto.FAMILIAR)))
        assertTrue(solicitudes.isEmpty())
        val solicitud = SolicitudIam.Registro("Familia", "familia@example.com", " Una frase segura ", RolAdulto.FAMILIAR)
        assertIs<ResultadoIam.Correcto>(useCase(solicitud))
        assertEquals(solicitud, solicitudes.single())
    }
    @Test fun `consentimiento exige aceptacion expresa y contexto correcto`() {
        val s = SolicitudIam.Consentir("PARENTAL", "1", "Documento-123", "", false)
        assertIs<ResultadoIam.Fallo>(useCase(s))
        assertIs<ResultadoIam.Fallo>(useCase(s.copy(aceptado = true, institucion = "no-corresponde")))
        assertIs<ResultadoIam.Correcto>(useCase(s.copy(aceptado = true)))
    }
    @Test fun `PIN conserva ceros iniciales y rechaza digitos unicode`() {
        val id = "12345678-1234-1234-1234-123456789012"
        assertIs<ResultadoIam.Fallo>(useCase(SolicitudIam.CambiarPin(id, "１２３４")))
        assertIs<ResultadoIam.Fallo>(useCase(SolicitudIam.CambiarPin("../otro", "0592")))
        val s = SolicitudIam.CambiarPin(id, "0592")
        assertIs<ResultadoIam.Correcto>(useCase(s)); assertEquals(s, solicitudes.single())
    }
    @Test fun `tokens de correo y MFA se validan antes de enviar`() {
        assertIs<ResultadoIam.Fallo>(useCase(SolicitudIam.Verificar("enlace")))
        assertIs<ResultadoIam.Fallo>(useCase(SolicitudIam.ActivarMfa("12345")))
        assertIs<ResultadoIam.Correcto>(useCase(SolicitudIam.Verificar("a".repeat(64))))
    }
}
