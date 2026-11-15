package com.lectoaventura.presentation.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Colores de los botones de juego. */
object ColoresBoton {
    val Morado = Color(0xFF6A2EF5)
    val Verde = Color(0xFF2BC27A)
    val Oro = Color(0xFFFFC93C)
    val Naranja = Color(0xFFFF8A3D)
    val Blanco = Color.White
}

private fun Color.oscuro(f: Float = 0.72f) = Color(red * f, green * f, blue * f, alpha)
private fun Color.claro(f: Float = 0.18f) = Color(red + (1 - red) * f, green + (1 - green) * f, blue + (1 - blue) * f, alpha)

/**
 * Botón «de juego»: cara de color con un borde inferior más oscuro que se hunde al tocarlo,
 * como en las apps de juegos educativos. Grande, redondeado y fácil de tocar para los niños.
 */
@Composable
fun BotonJuego(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = ColoresBoton.Morado,
    contenido: Color = if (color == ColoresBoton.Blanco || color == ColoresBoton.Oro) Color(0xFF3B1785) else Color.White,
    borde: Color? = null,
    alto: Dp = 52.dp,
    tamanoTexto: Int = 18,
    content: @Composable RowScope.() -> Unit,
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val labio = 5.dp
    val hundido by animateDpAsState(if (presionado && enabled) labio - 1.dp else 0.dp, label = "hundir")
    val cara = if (enabled) color else Color(0xFFD9D3E8)
    val canto = if (enabled) (borde ?: if (color == ColoresBoton.Blanco) Color(0xFFD9CCFF) else color.oscuro()) else Color(0xFFBEB6D3)
    val forma = RoundedCornerShape(20.dp)
    Box(modifier.clickable(interaccion, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)) {
        Box(Modifier.matchParentSize().padding(top = labio).clip(forma).background(canto))
        Row(
            Modifier.fillMaxWidth().padding(bottom = labio).offset(y = hundido).heightIn(min = alto).clip(forma)
                .background(Brush.verticalGradient(listOf(cara.claro(), cara)))
                .then(if (color == ColoresBoton.Blanco) Modifier.border(2.dp, canto, forma) else Modifier)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalContentColor provides if (enabled) contenido else Color(0xFF8A84A3)) {
                ProvideTextStyle(TextStyle(fontWeight = FontWeight.Black, fontSize = tamanoTexto.sp, textAlign = TextAlign.Center), content = { content() })
            }
        }
    }
}
