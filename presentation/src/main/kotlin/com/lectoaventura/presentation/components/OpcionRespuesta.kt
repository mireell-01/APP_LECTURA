package com.lectoaventura.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** La fila completa es un único control accesible; el indicador no duplica el toque. */
@Composable
fun OpcionRespuesta(
    texto: String,
    seleccionada: Boolean,
    onSeleccionar: () -> Unit,
    modifier: Modifier = Modifier,
    multiple: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = if (multiple) {
        Modifier.toggleable(seleccionada, enabled, Role.Checkbox) { onSeleccionar() }
    } else {
        Modifier.selectable(selected = seleccionada, enabled = enabled, role = Role.RadioButton, onClick = onSeleccionar)
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (seleccionada) colors.primaryContainer else colors.surface,
        contentColor = if (seleccionada) colors.onPrimaryContainer else colors.onSurface,
        border = BorderStroke(if (seleccionada) 2.dp else 1.dp,
            if (seleccionada) colors.primary else colors.outlineVariant),
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).then(interaction)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (multiple) Checkbox(checked = seleccionada, onCheckedChange = null, enabled = enabled)
            else RadioButton(selected = seleccionada, onClick = null, enabled = enabled)
            Text(texto, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
