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
import com.lectoaventura.domain.features.iam.AventuraEducativa
import com.lectoaventura.data.features.biblioteca.HttpBibliotecaRepository
import com.lectoaventura.domain.features.biblioteca.CuentoBiblioteca
import com.lectoaventura.domain.features.biblioteca.EstadoBiblioteca

class MainActivity : ComponentActivity() {
    private val networkExecutor = Executors.newSingleThreadExecutor()
    private var estadoServicio by mutableStateOf("Comprobando conexión…")
    private var aventura by mutableStateOf(AventuraEducativa())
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sesionesSeguras = SesionRefreshCifrada(applicationContext)
        val dispositivoSeguro = DispositivoFamiliarSeguro(applicationContext)
        accesoViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == AccesoViewModel::class.java)
                val repository = HttpAccesoAdultoRepository(BuildConfig.API_BASE_URL, dispositivoSeguro, sesionesSeguras)
                @Suppress("UNCHECKED_CAST")
                return AccesoViewModel(repository, repository) as T
            }
        })[AccesoViewModel::class.java]
        estudianteViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == EstudianteViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return EstudianteViewModel(HttpAccesoEstudianteRepository(BuildConfig.API_BASE_URL, dispositivoSeguro, sesionesSeguras)) as T
            }
        })[EstudianteViewModel::class.java]
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        setContent {
            Box(modifier = Modifier.safeDrawingPadding()) {
                LectoAventuraApp(
                    estadoServicio = estadoServicio,
                    onReintentar = ::comprobarServicio,
                    estadoAcceso = accesoViewModel.estado,
                    onEntrar = accesoViewModel::iniciar,
                    onSalir = accesoViewModel::cerrarSesion,
                    onLimpiarAcceso = accesoViewModel::limpiarError,
                    estudiante = estudianteViewModel.estado,
                    onElegirPerfil = estudianteViewModel::seleccionarPerfil,
                    onEntrarEstudiante = estudianteViewModel::iniciar,
                    onVolverEstudiante = estudianteViewModel::volver,
                    onLimpiarEstudiante = estudianteViewModel::limpiar,
                    onSalirEstudiante = estudianteViewModel::cerrarSesion,
                    gestionIam = accesoViewModel.gestion,
                    onGestionIam = accesoViewModel::operar,
                    onLimpiarGestion = accesoViewModel::limpiarGestion,
                    onBuscarFamilia = estudianteViewModel::buscarFamilia,
                    onAccederCuenta = estudianteViewModel::accederCuenta,
                    onRecuperarEstudiante = estudianteViewModel::solicitarRecuperacion,
                    aventura = aventura,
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
                    onAbrirCuento = ::abrirCuento,
                    onCerrarCuento = { cuentoAbierto = null; versionCuentoSolicitada = null; errorDetalleCuento = null },
                    onReintentarDetalle = { versionCuentoSolicitada?.let(::abrirCuento) },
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
