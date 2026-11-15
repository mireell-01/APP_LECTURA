package com.lectoaventura.presentation.features.escuela

import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UltimaLecturaTest {
    private val hoy = LocalDate.of(2026, 11, 15)
    private fun hace(dias: Long) = hoy.minusDays(dias).atTime(10, 0).atZone(ZoneId.systemDefault()).toInstant().toString()

    @Test
    fun describeCuandoLeyoPorUltimaVez() {
        assertEquals("😴 Aún no lee", textoUltimaLectura(null, hoy))
        assertEquals("📅 Leyó hoy", textoUltimaLectura(hace(0), hoy))
        assertEquals("📅 Leyó ayer", textoUltimaLectura(hace(1), hoy))
        assertEquals("📅 Leyó hace 8 días", textoUltimaLectura(hace(8), hoy))
    }

    @Test
    fun fechaIlegibleNoRompeLaPantalla() {
        assertNull(diasSinLeer("ayer", hoy))
        assertEquals(7L, diasSinLeer(hace(7), hoy))
    }
}
