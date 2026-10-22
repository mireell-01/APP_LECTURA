package com.lectoaventura.data.features.aventura

import java.io.ByteArrayInputStream
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ReadLimitedToTest {
    @Test
    fun `acepta una respuesta de exactamente un mega byte`() {
        val expected = ByteArray(1_000_000) { (it % 251).toByte() }

        val actual = ByteArrayInputStream(expected).use { it.readLimitedTo(1_000_000) }

        assertContentEquals(expected, actual)
    }

    @Test
    fun `rechaza una respuesta mayor al limite leyendo solo un byte adicional`() {
        val input = ByteArrayInputStream(ByteArray(20))

        assertFailsWith<IllegalArgumentException> { input.readLimitedTo(10) }

        assertEquals(9, input.available())
    }
}
