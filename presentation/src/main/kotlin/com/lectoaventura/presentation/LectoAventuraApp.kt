package com.lectoaventura.presentation

import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.lectoaventura.presentation.features.iam.screens.AccesoScreen
import com.lectoaventura.presentation.features.iam.screens.SesionScreen
import com.lectoaventura.presentation.features.iam.state.EstadoAcceso
import androidx.compose.ui.tooling.preview.Preview
import com.lectoaventura.presentation.features.inicio.screens.InicioScreen
import com.lectoaventura.presentation.theme.LectoAventuraTheme

@Composable
fun LectoAventuraApp(
    estadoServicio: String = "",
    onReintentar: () -> Unit = {},
    estadoAcceso: EstadoAcceso = EstadoAcceso(),
    onEntrar: (String, String, String) -> Unit = { _, _, _ -> },
    onSalir: () -> Unit = {},
    onLimpiarAcceso: () -> Unit = {},
) {
    var acceso by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler(enabled = acceso != null && estadoAcceso.sesion == null) {
        if (!estadoAcceso.cargando) { acceso = null; onLimpiarAcceso() }
    }
    LectoAventuraTheme {
        val sesion = estadoAcceso.sesion
        if (sesion != null) {
            SesionScreen(sesion, estadoAcceso.cargando, onSalir = { acceso = null; onSalir() })
        } else if (acceso == null) {
            InicioScreen(onSeleccionar = { onLimpiarAcceso(); acceso = it },
                estadoServicio = estadoServicio, onReintentar = onReintentar,
                mensajeAcceso = estadoAcceso.mensaje)
        } else {
            AccesoScreen(tipo = requireNotNull(acceso),
                onVolver = { acceso = null; onLimpiarAcceso() },
                estado = estadoAcceso, onEntrar = onEntrar)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LectoAventuraPreview() {
    LectoAventuraApp()
}
