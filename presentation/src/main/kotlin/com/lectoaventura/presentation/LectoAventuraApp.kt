package com.lectoaventura.presentation

import androidx.compose.runtime.Composable
import com.lectoaventura.presentation.features.iam.screens.CuentaEstudianteScreen
import com.lectoaventura.domain.features.iam.AventuraEducativa
import com.lectoaventura.domain.features.iam.MapaAventura
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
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
import com.lectoaventura.domain.features.progreso.EstadoProgreso
import com.lectoaventura.domain.features.progreso.EstadoPasaporte
import com.lectoaventura.domain.features.progreso.EstadoReto
import com.lectoaventura.domain.features.escuela.EstadoEscuela
import com.lectoaventura.domain.features.escuela.InstitucionDocente
import com.lectoaventura.domain.features.escuela.ConsentimientoInstitucional
import com.lectoaventura.presentation.features.escuela.EscuelaScreen
import com.lectoaventura.domain.features.diagnostico.EstadoDiagnostico
import com.lectoaventura.presentation.features.diagnostico.DiagnosticoScreen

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
    onBuscarAula: (String) -> Unit = {},
    onAccederCuenta: (String, String, Int?) -> Unit = { _, _, _ -> },
    onRecuperarEstudiante: (String) -> Unit = {},
    aventura: AventuraEducativa = AventuraEducativa(),
    mapaAventura: MapaAventura? = null,
    cargandoMapaAventura: Boolean = false,
    errorMapaAventura: String? = null,
    onReintentarMapaAventura: () -> Unit = {},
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
    progreso: EstadoProgreso = EstadoProgreso(),
    onActualizarProgreso: () -> Unit = {},
    pasaporte: EstadoPasaporte = EstadoPasaporte(),
    onActualizarPasaporte: () -> Unit = {},
    onUnirmeAula: (String) -> Unit = {},
    reto: EstadoReto = EstadoReto(),
    onActualizarReto: () -> Unit = {},
    onResponderReto: (List<String>) -> Unit = {},
    escuela: EstadoEscuela = EstadoEscuela(),
    onCargarEscuela: () -> Unit = {},
    onAsignarAula: (String, String, String, List<String>, Int) -> Unit = { _, _, _, _, _ -> },
    onAsignarMisionAula: (String, String, String, List<String>, Int) -> Unit = { _, _, _, _, _ -> },
    onDetalleAula: (String) -> Unit = {},
    onHistorialEstudiante: (String, String) -> Unit = { _, _ -> },
    onLimpiarTarjetasDocente: () -> Unit = {},
    onCrearAula: (InstitucionDocente?, ConsentimientoInstitucional?, String, Int, Int) -> Unit = { _, _, _, _, _ -> },
    onMatricularAula: (String, String, Int, Int, String, String) -> Unit = { _, _, _, _, _, _ -> },
    onArchivarAula: (String) -> Unit = {},
    onDecidirSolicitud: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onImportarCsvAula: (String, String) -> Unit = { _, _ -> },
    onTarjetasAula: (String, List<String>) -> Unit = { _, _ -> },
    onMensajeEstudiante: (String, String, String) -> Unit = { _, _, _ -> },
    onMensajeLeido: (String) -> Unit = {},
    onValorarRespuesta: (String, Int, String, String) -> Unit = { _, _, _, _ -> },
    diagnostico: EstadoDiagnostico = EstadoDiagnostico(),
    onSeleccionarDiagnostico: (String, Boolean) -> Unit = { _, _ -> },
    onResponderDiagnostico: () -> Unit = {},
    onContinuarDiagnostico: () -> Unit = {},
    onPausarDiagnostico: () -> Unit = {},
    onReanudarDiagnostico: () -> Unit = {},
    onReintentarDiagnostico: () -> Unit = {},
    onCerrarDiagnostico: () -> Unit = {},
    onCerrarAvisoDiagnostico: () -> Unit = {},
    panelAsistenteAula: @Composable (String) -> Unit = {},
    panelAsistenteFamilia: @Composable () -> Unit = {},
    avatarGuardando: String? = null,
    errorAvatar: String? = null,
    onElegirAvatar: (String) -> Unit = {},
    onSugerirComentario: (String, (String) -> Unit) -> Unit = { _, _ -> },
) {
    var formularioIam by remember { mutableStateOf<FormularioIam?>(null) }
    // Al crear una cuenta adulta se entra sola. La contraseña vive solo en memoria hasta ese momento.
    var registroPendiente by remember { mutableStateOf<Triple<String, String, Int>?>(null) }
    val enviarFormulario: (SolicitudIam) -> Unit = { solicitud ->
        if (solicitud is SolicitudIam.Registro)
            registroPendiente = Triple(solicitud.correo.trim(), solicitud.password, gestionIam.completadas)
        onGestionIam(solicitud)
    }
    LaunchedEffect(gestionIam.cargando, gestionIam.completadas, gestionIam.error) {
        val pendiente = registroPendiente ?: return@LaunchedEffect
        if (gestionIam.cargando) return@LaunchedEffect
        registroPendiente = null
        if (!gestionIam.error && gestionIam.completadas > pendiente.third) {
            formularioIam = null
            onEntrar(pendiente.first, pendiente.second, "")
        }
    }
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
                if (diagnostico.visible) DiagnosticoScreen(
                    diagnostico,
                    onSeleccionarDiagnostico,
                    onResponderDiagnostico,
                    onContinuarDiagnostico,
                    onPausarDiagnostico,
                    onCerrarDiagnostico,
                ) else if (lecturaInteractiva != null) lecturaInteractiva() else
                InicioScreen(onSeleccionar = { avisoModulo = true }, perfilEstudiante = sesionEstudiante.perfil,
                    aventura = aventura, mapaAventura = mapaAventura,
                    cargandoMapaAventura = cargandoMapaAventura, errorMapaAventura = errorMapaAventura,
                    onReintentarMapaAventura = onReintentarMapaAventura,
                    cargandoAventura = cargandoAventura,
                    errorAventura = errorAventura, onReintentarAventura = onReintentarAventura,
                    biblioteca = biblioteca, edadBiblioteca = edadBiblioteca, dificultadBiblioteca = dificultadBiblioteca,
                    onFiltroBiblioteca = onFiltroBiblioteca, cuentoAbierto = cuentoAbierto,
                    cargandoDetalleCuento = cargandoDetalleCuento, errorDetalleCuento = errorDetalleCuento,
                    onAbrirCuento = onAbrirCuento, onCerrarCuento = onCerrarCuento, onReintentarDetalle = onReintentarDetalle,
                    progreso = progreso.takeIf { it.estudianteId == sesionEstudiante.perfil.id } ?: EstadoProgreso(), onActualizarProgreso = onActualizarProgreso,
                    pasaporte = pasaporte.takeIf { it.estudianteId == sesionEstudiante.perfil.id } ?: EstadoPasaporte(), onActualizarPasaporte = onActualizarPasaporte, onUnirmeAula = onUnirmeAula, onMensajeLeido = onMensajeLeido,
                    reto = reto.takeIf { it.estudianteId == sesionEstudiante.perfil.id } ?: EstadoReto(),
                    onActualizarReto = onActualizarReto, onResponderReto = onResponderReto,
                    diagnosticoPausado = diagnostico.resumen?.estado == "PAUSADO",
                    onReanudarDiagnostico = onReanudarDiagnostico,
                    avatarGuardando = avatarGuardando, errorAvatar = errorAvatar, onElegirAvatar = onElegirAvatar,
                    cerrandoSesion = estudiante.cargando, onSalirEstudiante = { acceso = null; onSalirEstudiante() })
            }
            if ((diagnostico.noDisponible && diagnostico.error != null) || diagnostico.aviso != null && !diagnostico.visible) {
                val paused = diagnostico.resumen?.estado == "PAUSADO"
                AlertDialog(
                    onDismissRequest = onCerrarAvisoDiagnostico,
                    title = { Text(if (paused) "Diagnóstico pausado" else if (diagnostico.noDisponible) "Reto pendiente" else "Diagnóstico") },
                    text = { Text(diagnostico.error ?: diagnostico.aviso.orEmpty()) },
                    confirmButton = {
                        TextButton(onClick = {
                            if (paused) onReanudarDiagnostico()
                            else if (diagnostico.noDisponible) onReintentarDiagnostico()
                            else onCerrarAvisoDiagnostico()
                        }) { Text(if (paused) "Continuar" else if (diagnostico.noDisponible) "Reintentar" else "Entendido") }
                    },
                    dismissButton = if (paused || diagnostico.noDisponible) ({
                        TextButton(onClick = onCerrarAvisoDiagnostico) { Text("Después") }
                    }) else null,
                )
            }
        } else if (acceso == "FAMILIAR") {
            val sesionFamiliar = estadoAcceso.sesion
            when {
                sesionFamiliar != null -> PanelIamScreen(sesionFamiliar, gestionIam, onGestionIam, onLimpiarGestion, panelAsistenteFamilia,
                    onLeerEnCasa = { onSalir(); onLimpiarEstudiante(); acceso = "CASA" }) {
                    acceso = null
                    onSalir()
                    onLimpiarEstudiante()
                }
                formularioIam != null -> FormularioIamScreen(formularioIam!!, RolAdulto.FAMILIAR, gestionIam,
                    onEnviar = enviarFormulario, onVolver = { formularioIam = null; onLimpiarGestion() })
                else -> AccesoScreen("FAMILIAR", onVolver = { acceso = null; onLimpiarAcceso() },
                    estado = estadoAcceso, onEntrar = onEntrar, onFormulario = { formularioIam = it })
            }
    } else if (acceso == "DOCENTE") {
        val docente = estadoAcceso.sesion?.roles?.contains(RolAdulto.DOCENTE) == true
        // Cuando la docente registra la autorización institucional, se recarga su panel de aulas.
        LaunchedEffect(gestionIam.completadas) { if (docente) onCargarEscuela() }
        when {
            docente -> EscuelaScreen(escuela, onCargarEscuela, onDetalleAula, onCrearAula, onMatricularAula, onImportarCsvAula, biblioteca, onAsignarAula, onAsignarMisionAula, onValorarRespuesta, onHistorialEstudiante, onLimpiarTarjetasDocente, panelAsistenteAula, onSugerirComentario,
                onAutorizarInstitucion = { institucionId ->
                    onGestionIam(SolicitudIam.Consentir("INSTITUCIONAL", "menores-v1",
                        "Autorización institucional confirmada por la docente en LectoAventura", institucionId, true))
                },
                mensajeAutorizacion = gestionIam.mensaje, onArchivarAula = onArchivarAula, onDecidirSolicitud = onDecidirSolicitud, onTarjetas = onTarjetasAula, onEnviarMensaje = onMensajeEstudiante) {
                acceso = null; onSalir(); onLimpiarEstudiante()
            }
            estadoAcceso.sesion != null -> Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Esta cuenta no tiene el rol docente.")
                Button(onClick = { acceso = null; onSalir() }) { Text("Volver") }
            }
            formularioIam != null -> FormularioIamScreen(formularioIam!!, RolAdulto.DOCENTE, gestionIam,
                onEnviar = enviarFormulario, onVolver = { formularioIam = null; onLimpiarGestion() })
            else -> AccesoScreen("DOCENTE", onVolver = { acceso = null; onLimpiarAcceso() },
                estado = estadoAcceso, onEntrar = onEntrar, onFormulario = { formularioIam = it })
        }
    } else if (acceso == "AULA") {
        // Estudiantes matriculados por su docente: código de aula de la tarjeta, avatar y PIN.
        AccesoEstudianteScreen(estudiante,
            onVolver = {
                when {
                    estudiante.perfil != null -> onVolverEstudiante()
                    estudiante.aula != null -> onLimpiarEstudiante()
                    else -> { acceso = null; onLimpiarEstudiante() }
                }
            },
            onBuscar = {}, onSeleccionar = onElegirPerfil, onEntrar = onEntrarEstudiante,
            modoAula = true, onBuscarAula = onBuscarAula)
    } else if (acceso == "CASA") {
        // Perfiles creados por la familia: el niño elige su avatar y escribe su PIN en el celular vinculado.
        AccesoEstudianteScreen(estudiante,
            onVolver = { if (estudiante.perfil != null) onVolverEstudiante() else { acceso = null; onLimpiarEstudiante() } },
            onBuscar = onBuscarFamilia, onSeleccionar = onElegirPerfil, onEntrar = onEntrarEstudiante,
            onVincular = { onLimpiarEstudiante(); formularioIam = null; acceso = "FAMILIAR" })
    } else {
        CuentaEstudianteScreen(estudiante, onAccederCuenta, onLimpiarEstudiante, onRecuperarEstudiante,
            onConfigurarAdulto = { formularioIam = null; acceso = "FAMILIAR" },
            onAccesoDocente = { formularioIam = null; acceso = "DOCENTE"; onLimpiarAcceso() },
            onLeerEnCasa = { onLimpiarEstudiante(); acceso = "CASA" },
            onEntrarAula = { onLimpiarEstudiante(); acceso = "AULA" })
        }
        if (avisoModulo) AlertDialog(onDismissRequest = { avisoModulo = false },
            title = { Text("¡Ya estás dentro!") },
            text = { Text("Tu acceso está listo. Explora tus mundos, cuentos y progreso desde el inicio.") },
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
