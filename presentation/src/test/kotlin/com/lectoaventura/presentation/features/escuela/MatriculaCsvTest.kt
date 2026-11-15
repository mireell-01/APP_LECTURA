package com.lectoaventura.presentation.features.escuela

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MatriculaCsvTest {
    @Test
    fun leeFilasEscritasSinEncabezadoYConAvataresConTilde() {
        val filas = filasCsvMatricula("Luna, 2018, 4, búho\n\nMateo;2017;11;Colibrí\nSofía, 2018, 7")
        assertEquals(listOf("Luna", "Mateo", "Sofía"), filas.map { it.alias })
        assertEquals(listOf("BUHO", "COLIBRI", ""), filas.map { it.avatar })
        assertEquals(
            "alias,anioNacimiento,mesNacimiento,avatarCodigo\nLuna,2018,4,BUHO\nMateo,2017,11,COLIBRI\nSofía,2018,7,",
            csvMatricula(filas),
        )
    }

    @Test
    fun ignoraElEncabezadoYMarcaColumnasDeMas() {
        val filas = filasCsvMatricula("alias,anioNacimiento,mesNacimiento,avatarCodigo\nAna,2018,1,OSO,extra")
        assertEquals(1, filas.size)
        assertTrue(csvMatricula(filas).endsWith("Ana,2018,1,OSO,?"))
    }

    @Test
    fun elPinAutomaticoEsDificilDeAdivinar() {
        repeat(500) {
            val pin = pinSeguro(2018)
            assertEquals(4, pin.length)
            assertTrue(pin.all(Char::isDigit))
            assertFalse(pin.toSet().size == 1 || "01234567890123456789".contains(pin) || "98765432109876543210".contains(pin) || pin == "2018")
        }
    }
}
