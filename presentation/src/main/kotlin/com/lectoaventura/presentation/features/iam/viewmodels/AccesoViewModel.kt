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
import android.os.SystemClock
import com.lectoaventura.application.features.iam.usecases.GestionarIam
import com.lectoaventura.domain.features.iam.*
import com.lectoaventura.presentation.features.iam.state.EstadoGestionIam

/** Los tokens de acceso viven en memoria; el repositorio cifra la renovación con Android Keystore. */
class AccesoViewModel(private val repository: AccesoAdultoRepository, gestionRepository: GestionIamRepository) : ViewModel() {
    private val gestionar = GestionarIam(gestionRepository)
    var gestion by mutableStateOf(EstadoGestionIam())
        private set
    private var venceEn = 0L
    private var ultimaActividad = 0L
    private var revision = 0
    private val entrar = EntrarAdulto(repository)
    private val salir = SalirAdulto(repository)
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    @Volatile private var cerrado = false
    var estado by mutableStateOf(EstadoAcceso())
        private set
    private val expirar = Runnable {
        revision++
        executor.execute { repository.salir() }
        gestion = EstadoGestionIam()
        venceEn = 0L
        estado = EstadoAcceso(mensaje = "Tu sesión terminó. Vuelve a entrar.")
    }
    private val renovar = Runnable { renovarSesion() }
    init { if (repository.haySesionPersistida()) restaurarSesion() }

    private fun restaurarSesion() {
        if (estado.cargando || estado.sesion != null || !repository.haySesionPersistida()) return
        estado = EstadoAcceso(cargando = true)
        executor.execute {
            val resultado = repository.renovar()
            if (cerrado) { repository.olvidarSesion(); return@execute }
            publicar {
                when (resultado) {
                    is ResultadoAcceso.Correcto -> {
                        gestion = EstadoGestionIam()
                        estado = EstadoAcceso(sesion = resultado.sesion)
                        ultimaActividad = 0L
                        registrarActividad()
                        programarRenovacion(resultado.sesion.duracionSegundos)
                    }
                    is ResultadoAcceso.Fallo -> estado = EstadoAcceso(
                        mensaje = if (resultado.error == ErrorAcceso.SIN_CONEXION)
                            "No pudimos comprobar tu sesión. Revisa tu conexión y vuelve a intentarlo."
                        else "Tu sesión terminó. Vuelve a entrar.",
                    )
                }
            }
        }
    }

    private fun programarRenovacion(segundos: Int) {
        venceEn = SystemClock.elapsedRealtime() + (segundos - 30).coerceAtLeast(1) * 1000L
        main.removeCallbacks(renovar)
        main.postDelayed(renovar, (segundos - 30).coerceAtLeast(1) * 1000L)
    }

    fun registrarActividad() {
        if (estado.sesion == null || gestion.codigosRecuperacion != null) return
        if (ultimaActividad > 0 && SystemClock.elapsedRealtime() - ultimaActividad >= 1800000L) {
            expirar.run(); return
        }
        ultimaActividad = SystemClock.elapsedRealtime()
        main.removeCallbacks(expirar)
        main.postDelayed(expirar, 1800000L)
    }

    private fun renovarSesion() {
        if (estado.sesion == null || gestion.codigosRecuperacion != null) return
        if (SystemClock.elapsedRealtime() - ultimaActividad >= 1800000L) { expirar.run(); return }
        if (estado.cargando) { main.postDelayed(renovar, 1000L); return }
        val actual = revision
        estado = estado.copy(cargando = true)
        executor.execute {
            val resultado = repository.renovar()
            if (cerrado) { repository.olvidarSesion(); return@execute }
            publicar {
                if (actual != revision) return@publicar
                when (resultado) {
                    is ResultadoAcceso.Correcto -> {
                        if (resultado.sesion.usuarioId != estado.sesion?.usuarioId) { expirar.run(); return@publicar }
                        estado = estado.copy(cargando = false, sesion = resultado.sesion)
                        programarRenovacion(resultado.sesion.duracionSegundos)
                    }
                    is ResultadoAcceso.Fallo -> {
                        if (resultado.error == ErrorAcceso.SIN_CONEXION) {
                            estado = estado.copy(cargando = false, mensaje = "No pudimos comprobar tu sesión. Revisa tu conexión.")
                            venceEn = SystemClock.elapsedRealtime() + 30000L
                            main.postDelayed(renovar, 30000L)
                        } else expirar.run()
                    }
                }
            }
        }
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
                        gestion = EstadoGestionIam()
                        estado = EstadoAcceso(sesion = resultado.sesion)
                        ultimaActividad = 0L
                        registrarActividad()
                        programarRenovacion(resultado.sesion.duracionSegundos)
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
        main.removeCallbacks(renovar)
        revision++
        venceEn = 0L
        gestion = EstadoGestionIam()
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

    fun comprobarVigencia() {
        if (estado.sesion == null) {
            if (!estado.cargando && repository.haySesionPersistida()) restaurarSesion()
            return
        }
        if (gestion.codigosRecuperacion != null) return
        if (SystemClock.elapsedRealtime() - ultimaActividad >= 1800000L) expirar.run()
        else if (venceEn > 0 && SystemClock.elapsedRealtime() >= venceEn) renovarSesion()
    }

    fun limpiarGestion() {
        if (!gestion.cargando) gestion = gestion.copy(mensaje = null, secretoMfa = null)
    }

    fun operar(solicitud: SolicitudIam) {
        if (estado.cargando || gestion.cargando) return
        gestion = gestion.copy(cargando = true, mensaje = null, error = false)
        estado = estado.copy(cargando = true)
        val actual = revision
        executor.execute {
            val resultado = gestionar(solicitud)
            val actualizar = resultado is ResultadoIam.Correcto && when (solicitud) {
                is SolicitudIam.Consentir, is SolicitudIam.Revocar, is SolicitudIam.CrearPerfil,
                is SolicitudIam.CambiarPin, is SolicitudIam.Eliminar, is SolicitudIam.VincularCuentaEstudiante -> true
                else -> false
            }
            val lista = if (actualizar) gestionar(SolicitudIam.Consultar) else null
            publicar {
                if (actual != revision) return@publicar
                estado = estado.copy(cargando = false)
                when (resultado) {
                    is ResultadoIam.Fallo -> {
                        if (resultado.sesionVencida) {
                            main.removeCallbacks(expirar)
                            main.removeCallbacks(renovar)
                            expirar.run()
                        } else gestion = gestion.copy(cargando = false, mensaje = resultado.mensaje, error = true)
                    }
                    is ResultadoIam.Correcto -> {
                        val datos = resultado.datos
                        val consulta = (lista as? ResultadoIam.Correcto)?.datos ?: datos
                        gestion = gestion.copy(cargando = false, mensaje = datos.mensaje.ifBlank { null },
                            completadas = gestion.completadas + 1, error = false,
                            perfiles = consulta.perfiles ?: gestion.perfiles,
                            consentimientos = consulta.consentimientos ?: gestion.consentimientos,
                            progresosFamiliares = consulta.progresosFamiliares ?: gestion.progresosFamiliares,
                            secretoMfa = datos.secretoMfa,
                            solicitudes = datos.solicitudes ?: gestion.solicitudes,
                            codigosRecuperacion = datos.codigosRecuperacion)
                        if (lista is ResultadoIam.Fallo) gestion = gestion.copy(mensaje = datos.mensaje + " No se pudo actualizar la lista; pulsa Actualizar.")
                        if (datos.codigosRecuperacion != null) {
                            repository.olvidarSesion()
                            main.removeCallbacks(expirar)
                            venceEn = 0L
                        }
                    }
                }
            }
        }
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
