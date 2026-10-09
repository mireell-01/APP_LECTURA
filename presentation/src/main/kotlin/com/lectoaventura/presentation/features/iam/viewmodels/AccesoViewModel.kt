package com.lectoaventura.presentation.features.iam.viewmodels

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.lectoaventura.application.features.iam.usecases.EntrarAdulto
import com.lectoaventura.application.features.iam.usecases.SalirAdulto
import com.lectoaventura.domain.features.iam.AccesoAdultoRepository
import com.lectoaventura.domain.features.iam.ErrorAcceso
import com.lectoaventura.domain.features.iam.ResultadoAcceso
import com.lectoaventura.presentation.features.iam.state.EstadoAcceso
import java.util.concurrent.Executors

/** Retiene la sesión en memoria al rotar; nunca guarda tokens en estado de Android. */
class AccesoViewModel(private val repository: AccesoAdultoRepository) : ViewModel() {
    private val entrar = EntrarAdulto(repository)
    private val salir = SalirAdulto(repository)
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    @Volatile private var cerrado = false
    var estado by mutableStateOf(EstadoAcceso())
        private set
    private val expirar = Runnable {
        repository.olvidarSesion()
        estado = EstadoAcceso(mensaje = "Tu sesión terminó. Vuelve a entrar.")
    }

    fun iniciar(correo: String, contrasena: String, codigoMfa: String) {
        if (estado.cargando || estado.sesion != null) return
        estado = estado.copy(cargando = true, mensaje = null)
        executor.execute {
            val resultado = entrar(correo, contrasena, codigoMfa)
            if (cerrado) {
                repository.olvidarSesion()
                return@execute
            }
            publicar {
                when (resultado) {
                    is ResultadoAcceso.Correcto -> {
                        estado = EstadoAcceso(sesion = resultado.sesion)
                        main.removeCallbacks(expirar)
                        main.postDelayed(expirar, resultado.sesion.duracionSegundos * 1000L)
                    }
                    is ResultadoAcceso.Fallo -> estado = EstadoAcceso(
                        mensaje = mensaje(resultado.error),
                        requiereMfa = estado.requiereMfa || resultado.error == ErrorAcceso.MFA_REQUERIDO,
                    )
                }
            }
        }
    }

    fun cerrarSesion() {
        if (estado.cargando) return
        main.removeCallbacks(expirar)
        estado = estado.copy(cargando = true, mensaje = null)
        executor.execute {
            val revocada = salir()
            publicar {
                estado = EstadoAcceso(mensaje = if (revocada) "Sesión cerrada." else
                    "Saliste de este dispositivo. No pudimos confirmar el cierre en el servidor.")
            }
        }
    }

    fun limpiarError() {
        if (!estado.cargando && estado.sesion == null) estado = EstadoAcceso()
    }

    private fun publicar(block: () -> Unit) {
        if (!cerrado) main.post { if (!cerrado) block() }
    }

    override fun onCleared() {
        cerrado = true
        main.removeCallbacksAndMessages(null)
        repository.olvidarSesion()
        executor.shutdownNow()
    }

    private fun mensaje(error: ErrorAcceso): String = when (error) {
        ErrorAcceso.DATOS_INVALIDOS -> "Revisa el correo, la contraseña y el código de verificación."
        ErrorAcceso.CREDENCIALES_INVALIDAS -> "El correo o la contraseña no son correctos."
        ErrorAcceso.CORREO_NO_VERIFICADO -> "Verifica tu correo antes de entrar."
        ErrorAcceso.MFA_REQUERIDO -> "Escribe el código de seis dígitos de tu autenticador."
        ErrorAcceso.DEMASIADOS_INTENTOS -> "Has hecho varios intentos. Espera antes de volver a entrar."
        ErrorAcceso.SIN_CONEXION -> "No pudimos conectar. Vuelve a intentarlo."
        ErrorAcceso.RESPUESTA_INVALIDA -> "No pudimos completar el acceso. Vuelve a intentarlo."
        ErrorAcceso.ROL_NO_COMPATIBLE -> "Esta cuenta no tiene acceso como docente o familiar."
    }
}
