package com.lectoaventura.presentation.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.lectoaventura.presentation.R

/** Ojo para mostrar u ocultar una contraseña o un PIN mientras se escribe. */
@Composable
fun BotonVerClave(visible: Boolean, enabled: Boolean = true, onCambiar: () -> Unit) {
    IconButton(onClick = onCambiar, enabled = enabled) {
        Icon(
            painter = painterResource(if (visible) R.drawable.ic_password_hide else R.drawable.ic_password_show),
            contentDescription = if (visible) "Ocultar" else "Mostrar",
        )
    }
}

fun transformacionClave(visible: Boolean): VisualTransformation =
    if (visible) VisualTransformation.None else PasswordVisualTransformation()
