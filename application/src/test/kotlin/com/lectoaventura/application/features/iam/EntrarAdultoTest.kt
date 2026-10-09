package com.lectoaventura.application.features.iam

import com.lectoaventura.application.features.iam.usecases.EntrarAdulto
import com.lectoaventura.domain.features.iam.*
import kotlin.test.*

class EntrarAdultoTest {
    private class Repository : AccesoAdultoRepository {
        var llamadas = 0
        var recibido: Triple<String, String, String>? = null
        var resultado: ResultadoAcceso = ResultadoAcceso.Fallo(ErrorAcceso.CREDENCIALES_INVALIDAS)
        override fun entrar(correo: String, contrasena: String, codigoMfa: String): ResultadoAcceso {
            llamadas++
            recibido = Triple(correo, contrasena, codigoMfa)
            return resultado
        }
        override fun salir() = true
        override fun olvidarSesion() {}
    }

    @Test fun `RF-003 entradas invalidas no llegan al servidor`() {
        val repo = Repository()
        val caso = EntrarAdulto(repo)
        listOf(
            Triple("correo", "clave", ""),
            Triple("a@b.pe", "", ""),
            Triple("a@b.pe", "x".repeat(129), ""),
            Triple("a@b.pe", "clave", "12345"),
            Triple("a@b.pe", "clave", "abcdef"),
        ).forEach { (email, password, mfa) ->
            assertEquals(ResultadoAcceso.Fallo(ErrorAcceso.DATOS_INVALIDOS), caso(email, password, mfa))
        }
        assertEquals(0, repo.llamadas)
    }

    @Test fun `RF-003 normaliza solo espacios de correo y conserva secretos`() {
        val repo = Repository()
        EntrarAdulto(repo)(" lector@escuela.pe ", " clave con espacios ", "012345")
        assertEquals(Triple("lector@escuela.pe", " clave con espacios ", "012345"), repo.recibido)
    }

    @Test fun `RF-009 los roles provienen del servidor`() {
        val repo = Repository()
        val sesion = SesionAdulto("id", setOf(RolAdulto.FAMILIAR), 900)
        repo.resultado = ResultadoAcceso.Correcto(sesion)
        assertEquals(ResultadoAcceso.Correcto(sesion), EntrarAdulto(repo)("a@b.pe", "clave"))
    }
}
