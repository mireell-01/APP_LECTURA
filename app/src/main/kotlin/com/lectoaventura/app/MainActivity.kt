package com.lectoaventura.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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

class MainActivity : ComponentActivity() {
    private val networkExecutor = Executors.newSingleThreadExecutor()
    private var estadoServicio by mutableStateOf("Comprobando conexión…")
    private lateinit var accesoViewModel: AccesoViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        accesoViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass == AccesoViewModel::class.java)
                @Suppress("UNCHECKED_CAST")
                return AccesoViewModel(HttpAccesoAdultoRepository(BuildConfig.API_BASE_URL)) as T
            }
        })[AccesoViewModel::class.java]
        enableEdgeToEdge()
        setContent {
            Box(modifier = Modifier.safeDrawingPadding()) {
                LectoAventuraApp(
                    estadoServicio = estadoServicio,
                    onReintentar = ::comprobarServicio,
                    estadoAcceso = accesoViewModel.estado,
                    onEntrar = accesoViewModel::iniciar,
                    onSalir = accesoViewModel::cerrarSesion,
                    onLimpiarAcceso = accesoViewModel::limpiarError,
                )
            }
        }
        comprobarServicio()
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

    override fun onDestroy() {
        networkExecutor.shutdownNow()
        super.onDestroy()
    }
}
