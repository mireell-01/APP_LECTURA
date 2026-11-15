package com.lectoaventura.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import com.lectoaventura.application.shared.ComprobarServicio
import com.lectoaventura.data.network.HttpServicioRepository
import com.lectoaventura.domain.shared.EstadoServicio
import java.util.concurrent.Executors
import com.lectoaventura.presentation.LectoAventuraApp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModel
import com.lectoaventura.presentation.features.iam.viewmodels.AccesoViewModel
import com.lectoaventura.data.features.iam.repositories.HttpAccesoAdultoRepository
import com.lectoaventura.data.features.iam.repositories.HttpAccesoEstudianteRepository
import com.lectoaventura.data.features.iam.repositories.DispositivoFamiliarSeguro
import com.lectoaventura.data.features.iam.repositories.SesionRefreshCifrada
import com.lectoaventura.presentation.features.iam.viewmodels.EstudianteViewModel
import com.lectoaventura.data.features.aventura.HttpAventuraRepository
import com.lectoaventura.data.features.aventura.HttpAventuraProgresoRepository
import com.lectoaventura.domain.features.iam.AventuraEducativa
import com.lectoaventura.domain.features.iam.MapaAventura
import com.lectoaventura.data.features.biblioteca.HttpBibliotecaRepository
import com.lectoaventura.domain.features.biblioteca.CuentoBiblioteca
import com.lectoaventura.domain.features.biblioteca.EstadoBiblioteca
import com.lectoaventura.data.features.lectura.HttpLecturaRepository
import com.lectoaventura.presentation.features.lectura.viewmodels.LecturaViewModel
import com.lectoaventura.presentation.features.lectura.screens.LecturaInteractivaScreen
import androidx.compose.runtime.LaunchedEffect
import com.lectoaventura.data.features.progreso.HttpProgresoRepository
import com.lectoaventura.presentation.features.progreso.ProgresoViewModel
import com.lectoaventura.data.features.progreso.HttpPasaporteRepository
import com.lectoaventura.presentation.features.progreso.PasaporteViewModel
import com.lectoaventura.data.features.progreso.HttpRetoRepository
import com.lectoaventura.presentation.features.progreso.RetoViewModel
import com.lectoaventura.data.features.escuela.HttpEscuelaRepository
import com.lectoaventura.presentation.features.escuela.EscuelaViewModel
import com.lectoaventura.data.features.diagnostico.HttpDiagnosticoRepository
import com.lectoaventura.presentation.features.diagnostico.DiagnosticoViewModel
import com.lectoaventura.data.features.asistente.HttpAsistenteRepository
import com.lectoaventura.data.features.asistente.HttpActivacionAsistenteRepository
import com.lectoaventura.presentation.features.asistente.AsistenteViewModel
import com.lectoaventura.presentation.features.asistente.ActivacionAsistenteViewModel
import com.lectoaventura.presentation.features.asistente.AsistentePanel
import com.lectoaventura.presentation.features.asistente.ActivacionAsistentePanel
import com.lectoaventura.data.features.progreso.HttpAvatarRepository
import com.lectoaventura.presentation.features.progreso.AvatarViewModel

class ServiciosEstudianteViewModel(val acceso: HttpAccesoEstudianteRepository) : ViewModel()
class ServiciosAdultoViewModel(val acceso: HttpAccesoAdultoRepository) : ViewModel()

class MainActivity : ComponentActivity() {
    private val networkExecutor = Executors.newSingleThreadExecutor()
    private var estadoServicio by mutableStateOf("Comprobando conexión…")
    private var aventura by mutableStateOf(AventuraEducativa())
    private var mapaAventura by mutableStateOf<MapaAventura?>(null)
    private var cargandoMapaAventura by mutableStateOf(false)
    private var errorMapaAventura by mutableStateOf<String?>(null)
    private var cargandoAventura by mutableStateOf(false)
    private var errorAventura by mutableStateOf<String?>(null)
    private var biblioteca by mutableStateOf(EstadoBiblioteca())
    private var filtroEdadBiblioteca by mutableStateOf<Int?>(null)
    private var filtroDificultadBiblioteca by mutableStateOf<Int?>(null)
    private var cuentoAbierto by mutableStateOf<CuentoBiblioteca?>(null)
    private var versionCuentoSolicitada by mutableStateOf<String?>(null)
    private var cargandoDetalleCuento by mutableStateOf(false)
    private var errorDetalleCuento by mutableStateOf<String?>(null)
    private lateinit var accesoViewModel: AccesoViewModel
    private lateinit var estudianteViewModel: EstudianteViewModel
    private lateinit var lecturaViewModel: LecturaViewModel
    private lateinit var progresoViewModel: ProgresoViewModel
    private lateinit var pasaporteViewModel: PasaporteViewModel
    private lateinit var retoViewModel: RetoViewModel
    private lateinit var escuelaViewModel: EscuelaViewModel
    private lateinit var diagnosticoViewModel: DiagnosticoViewModel
    private lateinit var asistenteViewModel: AsistenteViewModel
    private lateinit var activacionAsistenteViewModel: ActivacionAsistenteViewModel
    private lateinit var avatarViewModel: AvatarViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sesionesSeguras = SesionRefreshCifrada(applicationContext)
        val dispositivoSeguro = DispositivoFamiliarSeguro(applicationContext)
        val serviciosEstudiante = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == ServiciosEstudianteViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return ServiciosEstudianteViewModel(HttpAccesoEstudianteRepository(BuildConfig.API_BASE_URL, dispositivoSeguro, sesionesSeguras)) as T
            }
        })[ServiciosEstudianteViewModel::class.java]
        val serviciosAdulto = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == ServiciosAdultoViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return ServiciosAdultoViewModel(HttpAccesoAdultoRepository(BuildConfig.API_BASE_URL, dispositivoSeguro, sesionesSeguras)) as T
            }
        })[ServiciosAdultoViewModel::class.java]
        accesoViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == AccesoViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return AccesoViewModel(serviciosAdulto.acceso, serviciosAdulto.acceso) as T
            }
        })[AccesoViewModel::class.java]
        estudianteViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == EstudianteViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return EstudianteViewModel(serviciosEstudiante.acceso) as T
            }
        })[EstudianteViewModel::class.java]
        lecturaViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == LecturaViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return LecturaViewModel(HttpLecturaRepository(BuildConfig.API_BASE_URL, serviciosEstudiante.acceso)) as T
            }
        })[LecturaViewModel::class.java]
        progresoViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == ProgresoViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return ProgresoViewModel(HttpProgresoRepository(BuildConfig.API_BASE_URL, serviciosEstudiante.acceso)) as T
            }
        })[ProgresoViewModel::class.java]
        pasaporteViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == PasaporteViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return PasaporteViewModel(HttpPasaporteRepository(BuildConfig.API_BASE_URL, serviciosEstudiante.acceso)) as T
            }
        })[PasaporteViewModel::class.java]
        retoViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == RetoViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return RetoViewModel(HttpRetoRepository(BuildConfig.API_BASE_URL, serviciosEstudiante.acceso)) as T
            }
        })[RetoViewModel::class.java]
        escuelaViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == EscuelaViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return EscuelaViewModel(HttpEscuelaRepository(BuildConfig.API_BASE_URL, serviciosAdulto.acceso)) as T
            }
        })[EscuelaViewModel::class.java]
        diagnosticoViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == DiagnosticoViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return DiagnosticoViewModel(HttpDiagnosticoRepository(BuildConfig.API_BASE_URL, serviciosEstudiante.acceso)) as T
            }
        })[DiagnosticoViewModel::class.java]
        asistenteViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == AsistenteViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return AsistenteViewModel(HttpAsistenteRepository(BuildConfig.API_BASE_URL, serviciosEstudiante.acceso)) as T
            }
        })[AsistenteViewModel::class.java]
        activacionAsistenteViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == ActivacionAsistenteViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return ActivacionAsistenteViewModel(HttpActivacionAsistenteRepository(BuildConfig.API_BASE_URL, serviciosAdulto.acceso)) as T
            }
        })[ActivacionAsistenteViewModel::class.java]
        avatarViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == AvatarViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return AvatarViewModel(HttpAvatarRepository(BuildConfig.API_BASE_URL, serviciosEstudiante.acceso)) as T
            }
        })[AvatarViewModel::class.java]
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        setContent {
            LaunchedEffect(estudianteViewModel.estado.sesion?.perfil?.id) {
                if (estudianteViewModel.estado.sesion == null) lecturaViewModel.cerrar()
            }
            LaunchedEffect(estudianteViewModel.estado.sesion?.perfil?.id, lecturaViewModel.estado.abierta) {
                val estudianteId = estudianteViewModel.estado.sesion?.perfil?.id
                diagnosticoViewModel.cambiarEstudiante(estudianteId)
                progresoViewModel.cambiarEstudiante(estudianteId)
                pasaporteViewModel.cambiarEstudiante(estudianteId)
                retoViewModel.cambiarEstudiante(estudianteId)
                if (estudianteId != null && !lecturaViewModel.estado.abierta) {
                    progresoViewModel.cargar()
                    pasaporteViewModel.cargar()
                    retoViewModel.cargar()
                    cargarMapaAventura(serviciosEstudiante.acceso)
                } else if (estudianteId == null) {
                    mapaAventura = null
                    errorMapaAventura = null
                }
            }
            LaunchedEffect(lecturaViewModel.estado.sesion?.id) {
                asistenteViewModel.cambiarSesion(lecturaViewModel.estado.sesion?.id)
            }
            LaunchedEffect(accesoViewModel.estado.sesion?.usuarioId) {
                if (accesoViewModel.estado.sesion == null) activacionAsistenteViewModel.limpiar()
            }
            LaunchedEffect(diagnosticoViewModel.estado.resumen?.finalizado) {
                if (diagnosticoViewModel.estado.resumen?.finalizado == true) {
                    progresoViewModel.cargar()
                    pasaporteViewModel.cargar()
                    cargarMapaAventura(serviciosEstudiante.acceso)
                }
            }
            Box(modifier = Modifier.safeDrawingPadding()) {
                LectoAventuraApp(
                    estadoServicio = estadoServicio,
                    onReintentar = ::comprobarServicio,
                    estadoAcceso = accesoViewModel.estado,
                    onEntrar = accesoViewModel::iniciar,
                    onSalir = { accesoViewModel.cerrarSesion(); escuelaViewModel.limpiarSesion() },
                    onLimpiarAcceso = accesoViewModel::limpiarError,
                    estudiante = estudianteViewModel.estado,
                    onElegirPerfil = estudianteViewModel::seleccionarPerfil,
                    onEntrarEstudiante = estudianteViewModel::iniciar,
                    onVolverEstudiante = estudianteViewModel::volver,
                    onLimpiarEstudiante = estudianteViewModel::limpiar,
                    onSalirEstudiante = { lecturaViewModel.cerrar(); estudianteViewModel.cerrarSesion() },
                    gestionIam = accesoViewModel.gestion,
                    onGestionIam = accesoViewModel::operar,
                    onLimpiarGestion = accesoViewModel::limpiarGestion,
                    onBuscarFamilia = estudianteViewModel::buscarFamilia,
                    onBuscarAula = estudianteViewModel::buscarAula,
                    onAccederCuenta = estudianteViewModel::accederCuenta,
                    onRecuperarEstudiante = estudianteViewModel::solicitarRecuperacion,
                    aventura = aventura,
                    mapaAventura = mapaAventura,
                    cargandoMapaAventura = cargandoMapaAventura,
                    errorMapaAventura = errorMapaAventura,
                    onReintentarMapaAventura = { cargarMapaAventura(serviciosEstudiante.acceso) },
                    cargandoAventura = cargandoAventura,
                    errorAventura = errorAventura,
                    onReintentarAventura = ::cargarAventura,
                    biblioteca = biblioteca,
                    edadBiblioteca = filtroEdadBiblioteca,
                    dificultadBiblioteca = filtroDificultadBiblioteca,
                    onFiltroBiblioteca = ::cargarBiblioteca,
                    cuentoAbierto = cuentoAbierto,
                    cargandoDetalleCuento = cargandoDetalleCuento,
                    errorDetalleCuento = errorDetalleCuento,
                    onAbrirCuento = { lecturaViewModel.abrir(it) },
                    onCerrarCuento = { cuentoAbierto = null; versionCuentoSolicitada = null; errorDetalleCuento = null },
                    onReintentarDetalle = { versionCuentoSolicitada?.let(::abrirCuento) },
                    progreso = progresoViewModel.estado,
                    onActualizarProgreso = progresoViewModel::cargar,
                    pasaporte = pasaporteViewModel.estado,
                    onActualizarPasaporte = pasaporteViewModel::cargar,
                    onUnirmeAula = pasaporteViewModel::unirmeAula,
                    reto = retoViewModel.estado,
                    onActualizarReto = retoViewModel::cargar,
                    onResponderReto = { opciones -> retoViewModel.responder(opciones) { pasaporteViewModel.cargar() } },
                    escuela = escuelaViewModel.estado,
                    onCargarEscuela = escuelaViewModel::cargar,
                    onAsignarAula = escuelaViewModel::asignar,
                    onAsignarMisionAula = escuelaViewModel::asignarMision,
                    onDetalleAula = escuelaViewModel::detalle,
                    onHistorialEstudiante = escuelaViewModel::historialEstudiante,
                    onLimpiarTarjetasDocente = escuelaViewModel::limpiarTarjetasAcceso,
                    onCrearAula = escuelaViewModel::crearAula,
                    onMatricularAula = escuelaViewModel::matricular,
                    onArchivarAula = escuelaViewModel::archivarAula,
                    onDecidirSolicitud = escuelaViewModel::decidirSolicitud,
                    onImportarCsvAula = escuelaViewModel::importarCsv,
                    onTarjetasAula = escuelaViewModel::emitirTarjetas,
                    onMensajeEstudiante = escuelaViewModel::enviarMensaje,
                    onMensajeLeido = pasaporteViewModel::mensajeLeido,
                    onValorarRespuesta = escuelaViewModel::valorar,
                    onSugerirComentario = escuelaViewModel::sugerirComentario,
                    diagnostico = diagnosticoViewModel.estado,
                    onSeleccionarDiagnostico = diagnosticoViewModel::seleccionar,
                    onResponderDiagnostico = diagnosticoViewModel::responder,
                    onContinuarDiagnostico = diagnosticoViewModel::continuar,
                    onPausarDiagnostico = diagnosticoViewModel::pausar,
                    onReanudarDiagnostico = diagnosticoViewModel::reanudar,
                    onReintentarDiagnostico = diagnosticoViewModel::intentar,
                    onCerrarDiagnostico = diagnosticoViewModel::cerrarPantalla,
                    onCerrarAvisoDiagnostico = diagnosticoViewModel::cerrarAviso,
                    lecturaInteractiva = if (lecturaViewModel.estado.abierta) ({
                        LecturaInteractivaScreen(lecturaViewModel.estado, lecturaViewModel::cerrar,
                            lecturaViewModel::reintentar, lecturaViewModel::predecir, lecturaViewModel::responder,
                            lecturaViewModel::continuar, lecturaViewModel::finalizar, { lecturaViewModel.abrir(it, true) }) {
                            AsistentePanel(asistenteViewModel.estado, asistenteViewModel::abrir, asistenteViewModel::ocultar,
                                asistenteViewModel::preguntar, asistenteViewModel::atajo)
                        }
                    }) else null,
                    panelAsistenteAula = { aulaId ->
                        LaunchedEffect(aulaId) { activacionAsistenteViewModel.cargarAula(aulaId) }
                        ActivacionAsistentePanel(activacionAsistenteViewModel.estado, "",
                            activacionAsistenteViewModel::cambiar, activacionAsistenteViewModel::cambiarTodos) {
                            activacionAsistenteViewModel.cargarAula(aulaId)
                        }
                    },
                    avatarGuardando = avatarViewModel.estado.guardando,
                    errorAvatar = avatarViewModel.estado.error,
                    onElegirAvatar = { codigo -> avatarViewModel.elegir(codigo, estudianteViewModel::actualizarAvatar) },
                    panelAsistenteFamilia = {
                        LaunchedEffect(Unit) { activacionAsistenteViewModel.cargarFamilia() }
                        ActivacionAsistentePanel(activacionAsistenteViewModel.estado, "Asistente de lectura de mis hijos",
                            activacionAsistenteViewModel::cambiar) { activacionAsistenteViewModel.cargarFamilia() }
                    },
                )
            }
        }
        comprobarServicio()
        cargarAventura()
        cargarBiblioteca(null, null)
    }

    override fun onResume() {
        super.onResume()
        if (::estudianteViewModel.isInitialized) estudianteViewModel.comprobarVigencia()
        if (::accesoViewModel.isInitialized) accesoViewModel.comprobarVigencia()
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        if (::accesoViewModel.isInitialized) accesoViewModel.registrarActividad()
        if (::estudianteViewModel.isInitialized) estudianteViewModel.registrarActividad()
    }

    private fun comprobarServicio() {
        if (BuildConfig.API_BASE_URL.isBlank()) {
            estadoServicio = "Servicio aún no disponible."
            return
        }
        estadoServicio = "Comprobando conexión…"
        networkExecutor.execute {
            val estado = ComprobarServicio(HttpServicioRepository(BuildConfig.API_BASE_URL))()
            runOnUiThread {
                if (!isDestroyed && !isFinishing) {
                    estadoServicio = when (estado) {
                        EstadoServicio.Disponible -> "Conexión disponible."
                        EstadoServicio.NoDisponible -> "No pudimos conectar. Puedes volver a intentarlo."
                    }
                }
            }
        }
    }

    private fun cargarAventura() {
        if (cargandoAventura || BuildConfig.API_BASE_URL.isBlank()) return
        cargandoAventura = true
        errorAventura = null
        networkExecutor.execute {
            val resultado = runCatching { HttpAventuraRepository(BuildConfig.API_BASE_URL).cargar() }
            runOnUiThread {
                if (!isDestroyed && !isFinishing) {
                    resultado.onSuccess { aventura = it }.onFailure { errorAventura = "No se pudo cargar el contenido. Comprueba la conexión e inténtalo de nuevo." }
                    cargandoAventura = false
                }
            }
        }
    }

    private fun cargarMapaAventura(acceso: HttpAccesoEstudianteRepository) {
        if (cargandoMapaAventura || BuildConfig.API_BASE_URL.isBlank()) return
        cargandoMapaAventura = true
        errorMapaAventura = null
        networkExecutor.execute {
            val resultado = runCatching { HttpAventuraProgresoRepository(BuildConfig.API_BASE_URL, acceso).cargar() }
            runOnUiThread {
                if (!isDestroyed && !isFinishing) {
                    resultado.onSuccess { mapaAventura = it }
                        .onFailure { errorMapaAventura = it.message ?: "No pudimos cargar el mapa de aventura." }
                    cargandoMapaAventura = false
                }
            }
        }
    }

    private fun cargarBiblioteca(edad: Int?, dificultad: Int?) {
        filtroEdadBiblioteca = edad
        filtroDificultadBiblioteca = dificultad
        biblioteca = biblioteca.copy(cargando = true, error = null)
        networkExecutor.execute {
            val resultado = runCatching { HttpBibliotecaRepository(BuildConfig.API_BASE_URL).listar(edad, dificultad) }
            runOnUiThread {
                if (!isDestroyed && !isFinishing) biblioteca = resultado.fold(
                    onSuccess = { EstadoBiblioteca(cuentos = it) },
                    onFailure = { EstadoBiblioteca(error = "No se pudo cargar la biblioteca. Comprueba tu conexión y vuelve a intentarlo.") },
                )
            }
        }
    }

    private fun abrirCuento(versionId: String) {
        versionCuentoSolicitada = versionId
        cargandoDetalleCuento = true
        errorDetalleCuento = null
        networkExecutor.execute {
            val resultado = runCatching { HttpBibliotecaRepository(BuildConfig.API_BASE_URL).detalle(versionId) }
            runOnUiThread {
                if (!isDestroyed && !isFinishing) {
                    resultado.onSuccess { cuentoAbierto = it }.onFailure { errorDetalleCuento = "No se pudo abrir el cuento. Comprueba tu conexión y vuelve a intentarlo." }
                    cargandoDetalleCuento = false
                }
            }
        }
    }

    override fun onDestroy() {
        networkExecutor.shutdownNow()
        super.onDestroy()
    }
}
