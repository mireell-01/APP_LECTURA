package com.lectoaventura.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class OpcionRespuestaTest {
    @get:Rule val compose = createComposeRule()

    @Test fun radio_selecciona_desde_texto_y_extremo_de_la_fila() {
        val selected = mutableStateOf("")
        var calls = 0
        compose.setContent {
            MaterialTheme { Column {
                listOf("En la hoja de plátano", "En una pared").forEach { text ->
                    OpcionRespuesta(text, selected.value == text, { selected.value = text; calls++ })
                }
            } }
        }
        compose.onNodeWithText("En la hoja de plátano").performTouchInput { click(Offset(width - 4f, centerY)) }
        compose.onNodeWithText("En la hoja de plátano").assertIsSelected()
        compose.onNodeWithText("En una pared").performClick()
        compose.onNodeWithText("En la hoja de plátano").assertIsNotSelected()
        compose.onNodeWithText("En una pared").assertIsSelected()
        compose.runOnIdle { assertEquals(2, calls) }
    }

    @Test fun seleccion_multiple_alterna_una_vez_por_toque_en_fila_o_indicador() {
        val selected = mutableStateOf(false)
        var calls = 0
        compose.setContent { MaterialTheme {
            OpcionRespuesta("Organizar una limpieza", selected.value,
                { selected.value = !selected.value; calls++ }, multiple = true)
        } }
        val option = compose.onNodeWithText("Organizar una limpieza")
        option.performTouchInput { click(Offset(width - 4f, centerY)) }
        option.assertIsOn()
        option.performTouchInput { click(Offset(24f, centerY)) }
        option.assertIsOff()
        option.performClick()
        option.assertIsOn()
        compose.runOnIdle { assertEquals(3, calls) }
    }

    @Test fun respuesta_deshabilitada_no_cambia_mientras_se_guarda() {
        var calls = 0
        compose.setContent { MaterialTheme {
            OpcionRespuesta("Esperar a la comunidad", false, { calls++ }, enabled = false)
        } }
        compose.onNodeWithText("Esperar a la comunidad").assertIsNotEnabled()
            .performTouchInput { click(Offset(width - 4f, centerY)) }
        compose.runOnIdle { assertEquals(0, calls) }
    }
}
