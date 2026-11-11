package com.lectoaventura.presentation.features.iam.viewmodels

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.lectoaventura.application.features.iam.usecases.BuscarAula
import com.lectoaventura.application.features.iam.usecases.EntrarEstudiante
import com.lectoaventura.domain.features.iam.*
import com.lectoaventura.presentation.features.iam.state.EstadoEstudiante
import java.util.concurrent.Executors

class EstudianteViewModel(private val repository: AccesoEstudianteRepository) : ViewModel() {
    private val buscar = BuscarAula(repository)
    private val entrar = EntrarEstudiante(repository)
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    @Volatile private var cerrado = false
    private var venceEn = 0L
    private var ultimaActividad = 0L
    private var inactividadMs = 600000L
    private var revision = 0
    var estado by mutableStateOf(EstadoEstudiante())
        private set
    private val expirar = Runnable {
        revision++
        venceEn = 0L
        executor.execute { repository.salir() }
        estado = EstadoEstudiante(mensaje = "Tu sesión terminó. Ingresa con tu usuario y contraseña.")
    }
    private val renovar = Runnable { renovarSesion() }
    init { if (repository.haySesionPersistida()) restaurarSesion() }

    /** El avatar confirmado por el servidor se refleja de inmediato en la sesión abierta. */
    fun actualizarAvatar(codigo: String) {
        val sesion = estado.sesion ?: return
        estado = estado.copy(sesion = sesion.copy(perfil = sesion.perfil.copy(avatarCodigo = codigo)))
    }

    private fun restaurarSesion() {
        if (estado.cargando || estado.sesion != null || !repository.haySesionPersistida()) return
        estado = EstadoEstudiante(cargando = true)
        executor.execute {
            val result = repository.renovar()
            if (cerrado) { repository.olvidarSesion(); return@execute }
            publicar {
                when (result) {
                    is ResultadoEstudiante.Correcto -> {
                        revision++
                        inactividadMs = 1800000L
                        ultimaActividad = SystemClock.elapsedRealtime()
                        estado = EstadoEstudiante(sesion = result.valor)
                        registrarActividad()
                        programarRenovacion(result.valor.duracionSegundos)
                    }
                    is ResultadoEstudiante.Fallo -> estado = EstadoEstudiante(
                        mensaje = if (result.error == ErrorEstudiante.SIN_CONEXION)
                            "No pudimos comprobar tu sesión. Revisa tu conexión y vuelve a intentarlo."
                        else "Tu sesión terminó. Ingresa con tu usuario y contraseña.",
                    )
                }
            }
        }
    }

    fun registrarActividad() {
        if (estado.sesion == null) return
        if (ultimaActividad > 0 && SystemClock.elapsedRealtime() - ultimaActividad >= inactividadMs) { expirar.run(); return }
        ultimaActividad = SystemClock.elapsedRealtime()
        main.removeCallbacks(expirar)
        main.postDelayed(expirar, inactividadMs)
    }

    private fun programarRenovacion(segundos: Int) {
        val duracion = minOf((segundos - 30).coerceAtLeast(1) * 1000L, inactividadMs - 30000L)
        venceEn = SystemClock.elapsedRealtime() + duracion
        main.removeCallbacks(renovar)
        main.postDelayed(renovar, duracion)
    }

    private fun renovarSesion() {
        if (estado.sesion == null) return
        if (SystemClock.elapsedRealtime() - ultimaActividad >= inactividadMs) { expirar.run(); return }
        if (estado.cargando) { main.postDelayed(renovar, 1000L); return }
        val actual = revision
        estado = estado.copy(cargando = true)
        executor.execute {
            val result = repository.renovar()
            if (cerrado) { repository.olvidarSesion(); return@execute }
            publicar {
                if (actual != revision) return@publicar
                when (result) {
                    is ResultadoEstudiante.Correcto -> {
                        estado = estado.copy(sesion = result.valor, cargando = false)
                        programarRenovacion(result.valor.duracionSegundos)
                    }
                    is ResultadoEstudiante.Fallo -> {
                        if (result.error == ErrorEstudiante.SIN_CONEXION) {
                            estado = estado.copy(cargando = false, mensaje = "No pudimos comprobar tu sesión. Revisa tu conexión.")
                            venceEn = SystemClock.elapsedRealtime() + 30000L
                            main.postDelayed(renovar, 30000L)
                        } else expirar.run()
                    }
                }
            }
        }
    }

    fun buscarAula(codigo: String) {
        if (estado.cargando || estado.sesion != null) return
        estado = EstadoEstudiante(cargando = true)
        executor.execute {
            val result = buscar(codigo)
            publicar {
                estado = when (result) {
                    is ResultadoEstudiante.Correcto -> EstadoEstudiante(aula = result.valor)
                    is ResultadoEstudiante.Fallo -> EstadoEstudiante(mensaje = mensaje(result.error))
                }
            }
        }
    }

    fun buscarFamilia() {
        if (estado.cargando || estado.sesion != null) return
        estado = EstadoEstudiante(cargando = true)
        executor.execute {
            val result = repository.buscarFamilia()
            publicar {
                estado = when (result) {
                    is ResultadoEstudiante.Correcto -> EstadoEstudiante(aula = result.valor)
                    is ResultadoEstudiante.Fallo -> EstadoEstudiante(mensaje = when (result.error) {
                        ErrorEstudiante.SIN_CONEXION -> "No pudimos conectar con el servidor. Revisa la conexión y vuelve a intentarlo."
                        else -> "Este celular todavía no está vinculado. Pide a tu familiar que entre con su cuenta y toque «Vincular este celular»."
                    })
                }
            }
        }
    }

    fun seleccionarPerfil(id: String) {
        if (estado.cargando || estado.sesion != null) return
        val perfil = estado.aula?.perfiles?.find { it.id == id } ?: return
        estado = estado.copy(perfil = perfil, mensaje = null)
    }
    fun accederCuenta(usuario: String, password: String, edad: Int?) {
        if (estado.cargando || estado.sesion != null) return
        val nombre = usuario.trim().lowercase(java.util.Locale.ROOT)
        if (!Regex("^[a-z0-9_]{3,30}$").matches(nombre) || password.isEmpty() || password.length > 128 ||
            (edad != null && (edad !in 6..12 || password.length < 8))) {
            estado = EstadoEstudiante(mensaje = "Revisa tu usuario, contraseña y edad.")
            return
        }
        estado = EstadoEstudiante(cargando = true)
        executor.execute {
            val registro = if (edad != null) repository.registrar(nombre, password, edad) else null
            if (registro is ResultadoEstudiante.Fallo) {
                publicar { estado = EstadoEstudiante(mensaje = mensaje(registro.error)) }
                return@execute
            }
            val result = repository.entrarCuenta(nombre, password)
            if (cerrado) { repository.olvidarSesion(); return@execute }
            publicar {
                when (result) {
                    is ResultadoEstudiante.Correcto -> {
                        estado = EstadoEstudiante(sesion = result.valor)
                        inactividadMs = 1800000L
                        ultimaActividad = 0L
                        registrarActividad()
                        programarRenovacion(result.valor.duracionSegundos)
                    }
                    is ResultadoEstudiante.Fallo -> estado = EstadoEstudiante(mensaje =
                        (if (edad != null) "Cuenta creada. Vuelve a iniciar sesión. " else "") + mensaje(result.error))
                }
            }
        }
    }

    fun solicitarRecuperacion(usuario: String) {
        val nombre = usuario.trim().lowercase(java.util.Locale.ROOT)
        if (estado.cargando || !Regex("^[a-z0-9_]{3,30}$").matches(nombre)) {
            estado = estado.copy(mensaje = "Escribe tu nombre de usuario.")
            return
        }
        estado = estado.copy(cargando = true, mensaje = null)
        executor.execute {
            val result = repository.solicitarRecuperacion(nombre)
            publicar {
                estado = EstadoEstudiante(mensaje = when (result) {
                    is ResultadoEstudiante.Correcto -> "Si tu cuenta está vinculada, enviamos instrucciones a tu adulto responsable."
                    is ResultadoEstudiante.Fallo -> if (result.error == ErrorEstudiante.SIN_CONEXION)
                        "No pudimos conectar. Revisa la conexión y vuelve a intentarlo."
                    else "No pudimos completar la solicitud. Vuelve a intentarlo."
                })
            }
        }
    }

    fun iniciar(pin: String) {
        if (estado.cargando || estado.sesion != null) return
        val aula = estado.aula ?: return
        val perfil = estado.perfil ?: return
        estado = estado.copy(cargando = true, mensaje = null)
        executor.execute {
            val result = entrar(aula, perfil.id, pin)
            if (cerrado) { repository.olvidarSesion(); return@execute }
            publicar {
                when (result) {
                    is ResultadoEstudiante.Correcto -> {
                        estado = estado.copy(cargando = false, sesion = result.valor, mensaje = null)
                        inactividadMs = if (aula.familiar) 1800000L else 600000L
                        ultimaActividad = 0L
                        registrarActividad()
                        programarRenovacion(result.valor.duracionSegundos)
                    }
                    is ResultadoEstudiante.Fallo -> estado = estado.copy(cargando = false, mensaje = mensaje(result.error))
                }
            }
        }
    }

    fun volver(): Boolean {
        if (estado.cargando || estado.sesion != null) return false
        return when {
            estado.perfil != null -> { estado = estado.copy(perfil = null, mensaje = null); false }
            estado.aula != null -> { estado = EstadoEstudiante(); false }
            else -> { estado = EstadoEstudiante(); true }
        }
    }

    fun limpiar() { if (!estado.cargando && estado.sesion == null) estado = EstadoEstudiante() }

    /** Handler usa uptime: comprobar también el tiempo transcurrido durante el reposo. */
    fun comprobarVigencia() {
        if (estado.sesion == null) {
            if (!estado.cargando && repository.haySesionPersistida()) restaurarSesion()
            return
        }
        if (SystemClock.elapsedRealtime() - ultimaActividad >= inactividadMs) expirar.run()
        else if (venceEn > 0 && SystemClock.elapsedRealtime() >= venceEn) renovarSesion()
    }

    fun cerrarSesion() {
        if (estado.cargando) return
        main.removeCallbacks(expirar)
        main.removeCallbacks(renovar)
        revision++
        venceEn = 0L
        estado = estado.copy(cargando = true, mensaje = null)
        executor.execute {
            val revocada = repository.salir()
            publicar { estado = EstadoEstudiante(mensaje = if (revocada) "Sesión cerrada." else
                "Saliste de este celular. No pudimos confirmar el cierre en el servidor.") }
        }
    }

    private fun publicar(block: () -> Unit) { if (!cerrado) main.post { if (!cerrado) block() } }
    override fun onCleared() {
        cerrado = true
        main.removeCallbacksAndMessages(null)
        repository.olvidarSesion()
        executor.shutdownNow()
    }

    private fun mensaje(error: ErrorEstudiante): String = when (error) {
        ErrorEstudiante.USUARIO_OCUPADO -> "Ese usuario ya está registrado. Elige otro o inicia sesión."
        ErrorEstudiante.DATOS_INVALIDOS -> "Revisa tu usuario, contraseña y edad."
        ErrorEstudiante.CODIGO_INVALIDO -> "Escribe el código de aula de seis letras o números que te dio tu docente."
        ErrorEstudiante.AULA_NO_DISPONIBLE -> "No encontramos un aula activa con ese código. Revísalo con tu docente."
        ErrorEstudiante.PIN_INVALIDO -> "Tu PIN debe tener cuatro números."
        ErrorEstudiante.CREDENCIALES_INVALIDAS -> "Usuario o contraseña incorrectos. Si intentaste varias veces, espera 15 minutos."
        ErrorEstudiante.PIN_BLOQUEADO -> "Tu perfil está bloqueado por varios intentos. Espera 15 minutos o pide ayuda a tu docente."
        ErrorEstudiante.DEMASIADOS_INTENTOS -> "Hubo muchos intentos seguidos. Espera un minuto y vuelve a intentarlo."
        ErrorEstudiante.SIN_CONEXION -> "No pudimos conectar. Revisa tu conexión y vuelve a intentarlo."
        ErrorEstudiante.RESPUESTA_INVALIDA -> "No pudimos completar el acceso. Vuelve a intentarlo."
        ErrorEstudiante.SESION_VENCIDA -> "Tu sesión terminó. Vuelve a entrar."
    }
}
