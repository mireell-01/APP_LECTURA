package com.lectoaventura.presentation.features.escuela

import org.junit.Assert.*
import org.junit.Test

class TarjetasLayoutTest {
    @Test fun a4_contiene_ocho_tarjetas_sin_recortar_pin_ni_superponer_textos() {
        for ((width, height) in listOf(595 to 842, 842 to 595)) {
            val cards = distribuirTarjetas(width, height)
            assertEquals(8, cards.size)
            cards.forEachIndexed { index, card ->
                assertTrue(card.left >= 24 && card.top >= 24)
                assertTrue(card.left + card.width <= width - 24)
                assertTrue(card.top + card.height <= height - 24)
                // El PIN tiene su línea base a 138 puntos y debe quedar sobre el pie de tarjeta.
                assertTrue(138f < card.height - 14f)
                assertTrue("Espacio legible para el PIN", card.width - 28f >= 110f)
                cards.drop(index + 1).forEach { other ->
                    assertTrue(card.left + card.width <= other.left || other.left + other.width <= card.left ||
                        card.top + card.height <= other.top || other.top + other.height <= card.top)
                }
            }
        }
    }

    @Test fun papel_demasiado_pequeno_da_un_error_claro() {
        val error = assertThrows(IllegalArgumentException::class.java) { distribuirTarjetas(144, 202) }
        assertTrue(error.message.orEmpty().contains("A4"))
    }
}
