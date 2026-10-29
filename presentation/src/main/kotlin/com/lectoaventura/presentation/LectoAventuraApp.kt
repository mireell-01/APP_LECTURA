package com.lectoaventura.presentation

import androidx.compose.runtime.Composable
import com.lectoaventura.presentation.features.iam.screens.CuentaEstudianteScreen
import com.lectoaventura.domain.features.iam.AventuraEducativa
import androidx.compose.runtime.key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.lectoaventura.presentation.features.iam.screens.AccesoEstudianteScreen
import com.lectoaventura.presentation.features.iam.state.EstadoEstudiante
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
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lectoaventura.domain.features.iam.*
import com.lectoaventura.domain.features.biblioteca.CuentoBiblioteca
import com.lectoaventura.domain.features.biblioteca.EstadoBiblioteca
import com.lectoaventura.presentation.features.iam.screens.FormularioIam
import com.lectoaventura.presentation.features.iam.screens.FormularioIamScreen
import com.lectoaventura.presentation.features.iam.screens.PanelIamScreen
import com.lectoaventura.presentation.features.iam.state.EstadoGestionIam

@Composable
fun LectoAventuraApp(
    estadoServicio: String = "",
    onReintentar: () -> Unit = {},
    estadoAcceso: EstadoAcceso = EstadoAcceso(),
    onEntrar: (String, String, String) -> Unit = { _, _, _ -> },
    onSalir: () -> Unit = {},
    onLimpiarAcceso: () -> Unit = {},
    estudiante: EstadoEstudiante = EstadoEstudiante(),
    onElegirPerfil: (String) -> Unit = {},
    onEntrarEstudiante: (String) -> Unit = {},
    onVolverEstudiante: () -> Boolean = { true },
    onLimpiarEstudiante: () -> Unit = {},
    onSalirEstudiante: () -> Unit = {},
    gestionIam: EstadoGestionIam = EstadoGestionIam(),
    onGestionIam: (SolicitudIam) -> Unit = {},
    onLimpiarGestion: () -> Unit = {},
    onBuscarFamilia: () -> Unit = {},
    onAccederCuenta: (String, String, Int?) -> Unit = { _, _, _ -> },
    onRecuperarEstudiante: (String) -> Unit = {},
    aventura: AventuraEducativa = AventuraEducativa(),
    cargandoAventura: Boolean = false,
    errorAventura: String? = null,
    onReintentarAventura: () -> Unit = {},
    biblioteca: EstadoBiblioteca = EstadoBiblioteca(),
    edadBiblioteca: Int? = null,
    dificultadBiblioteca: Int? = null,
    onFiltroBiblioteca: (Int?, Int?) -> Unit = { _, _ -> },
    cuentoAbierto: CuentoBiblioteca? = null,
    cargandoDetalleCuento: Boolean = false,
    errorDetalleCuento: String? = null,
    onAbrirCuento: (String) -> Unit = {},
    onCerrarCuento: () -> Unit = {},
    onReintentarDetalle: () -> Unit = {},
    lecturaInteractiva: (@Composable () -> Unit)? = null,
) {
    var formularioIam by remember { mutableStateOf<FormularioIam?>(null) }
    var acceso by rememberSaveable { mutableStateOf<String?>(null) }
    var avisoModulo by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = acceso != null && acceso != "ESTUDIANTE" && estadoAcceso.sesion == null) {
        if (!estadoAcceso.cargando) { acceso = null; onLimpiarAcceso() }
    }
    LectoAventuraTheme {
        val sesion = estadoAcceso.sesion
        val sesionEstudiante = estudiante.sesion
        if (sesionEstudiante != null) {
            key(sesionEstudiante.perfil.id) {
                if (lecturaInteractiva != null) lecturaInteractiva() else
                InicioScreen(onSeleccionar = { avisoModulo = true }, perfilEstudiante = sesionEstudiante.perfil,
                    aventura = aventura, cargandoAventura = cargandoAventura,
                    errorAventura = errorAventura, onReintentarAventura = onReintentarAventura,
                    biblioteca = biblioteca, edadBiblioteca = edadBiblioteca, dificultadBiblioteca = dificultadBiblioteca,
                    onFiltroBiblioteca = onFiltroBiblioteca, cuentoAbierto = cuentoAbierto,
                    cargandoDetalleCuento = cargandoDetalleCuento, errorDetalleCuento = errorDetalleCuento,
                    onAbrirCuento = onAbrirCuento, onCerrarCuento = onCerrarCuento, onReintentarDetalle = onReintentarDetalle,
                    cerrandoSesion = estudiante.cargando, onSalirEstudiante = { acceso = null; onSalirEstudiante() })
            }
        } else if (acceso == "FAMILIAR") {
            val sesionFamiliar = estadoAcceso.sesion
            when {
                sesionFamiliar != null -> PanelIamScreen(sesionFamiliar, gestionIam, onGestionIam, onLimpiarGestion) {
                    acceso = null
                    onSalir()
                    onLimpiarEstudiante()
                }
                formularioIam != null -> FormularioIamScreen(formularioIam!!, RolAdulto.FAMILIAR, gestionIam,
                    onEnviar = onGestionIam, onVolver = { formularioIam = null; onLimpiarGestion() })
                else -> AccesoScreen("FAMILIAR", onVolver = { acceso = null; onLimpiarAcceso() },
                    estado = estadoAcceso, onEntrar = onEntrar, onFormulario = { formularioIam = it })
            }
        } else {
            CuentaEstudianteScreen(estudiante, onAccederCuenta, onLimpiarEstudiante, onRecuperarEstudiante) {
                formularioIam = null
                acceso = "FAMILIAR"
            }
        }
        if (avisoModulo) AlertDialog(onDismissRequest = { avisoModulo = false },
            title = { Text("¡Ya estás dentro!") },
            text = { Text("Tu acceso está listo. Las lecturas, actividades y logros se habilitarán en los siguientes módulos.") },
            confirmButton = { TextButton(onClick = { avisoModulo = false }) { Text("Entendido") } })
    }
}

@Composable
private fun LoginScreen(
    onSeleccionar: (String) -> Unit,
    estadoServicio: String,
    onReintentar: () -> Unit,
    mensajeAcceso: String?,
) {
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Spacer(Modifier.height(24.dp))
            Text("LectoAventura", style = MaterialTheme.typography.headlineLarge)
            Text("Iniciar sesión", style = MaterialTheme.typography.headlineMedium)
            Text("Entra con tu perfil de estudiante para comenzar a leer.")
            listOf(
                "ESTUDIANTE" to "Soy estudiante",
            ).forEach { (tipo, nombre) ->
                Button(onClick = { onSeleccionar(tipo) }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                    Text(nombre)
                }
            }
            mensajeAcceso?.let { Text(it) }
            if (estadoServicio.isNotEmpty()) {
                Text(estadoServicio, style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = onReintentar, enabled = estadoServicio != "Comprobando conexión…") {
                    Text("Comprobar conexión")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LectoAventuraPreview() {
    LectoAventuraApp()
}
