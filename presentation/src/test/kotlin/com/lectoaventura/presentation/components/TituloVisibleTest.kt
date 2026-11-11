package com.lectoaventura.presentation.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TituloVisibleTest {
    @Test fun quita_marcas_tecnicas_y_conserva_titulos_normales() {
        assertEquals("La huella junto al porche", tituloVisible("[DEMO TÉCNICO MISIONES] La huella junto al porche"))
        assertEquals("El puente de papel", tituloVisible("DEMO · El puente de papel"))
        assertEquals("La semilla que quería conocer el bosque", tituloVisible("La semilla que quería conocer el bosque"))
        assertEquals("DEMO ·", tituloVisible("DEMO ·"))
    }

    @Test fun reconoce_misiones_de_pruebas_automaticas() {
        assertTrue(esFixtureTecnico("[Fixture] M7 teacher"))
        assertFalse(esFixtureTecnico("Cuentos para explorar"))
    }
}
