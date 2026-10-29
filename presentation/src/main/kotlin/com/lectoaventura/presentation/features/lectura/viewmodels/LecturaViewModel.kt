package com.lectoaventura.presentation.features.lectura.viewmodels

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.lectoaventura.domain.features.lectura.*
import java.util.UUID
import java.util.concurrent.Executors

data class EstadoLectura(val abierta: Boolean=false, val cargando: Boolean=false, val sesion: SesionLectura?=null,
    val resultado: ResultadoLectura?=null, val error: String?=null, val puedeReintentar: Boolean=false)

class LecturaViewModel(private val repository: LecturaRepository) : ViewModel() {
    private val executor=Executors.newSingleThreadExecutor()
    private val main=Handler(Looper.getMainLooper())
    private var generacion=0
    private var pendiente: (() -> EstadoLectura)?=null
    private var destruido=false
    var estado by mutableStateOf(EstadoLectura()); private set
    fun abrir(versionId: String, repetir: Boolean=false) {
        if (estado.cargando) return
        generacion++
        estado=EstadoLectura(abierta=true)
        val key=UUID.randomUUID().toString()
        ejecutar { EstadoLectura(abierta=true,sesion=repository.abrir(versionId,key,repetir)) }
    }
    fun predecir(texto: String) { val s=estado.sesion ?: return; ejecutar { EstadoLectura(abierta=true,sesion=repository.predecir(s.id,texto)) } }
    fun responder(respuesta: RespuestaLectura) {
        val s=estado.sesion ?: return; val item=s.actividad ?: return
        val key=UUID.randomUUID().toString()
        ejecutar { val r=repository.responder(s.id,item.id,key,respuesta); EstadoLectura(abierta=true,sesion=r.sesion,resultado=r.resultado) }
    }
    fun finalizar(texto: String) { val s=estado.sesion ?: return; ejecutar { EstadoLectura(abierta=true,sesion=repository.finalizar(s.id,texto)) } }
    fun continuar() { estado=estado.copy(resultado=null) }
    fun cerrar() { generacion++; pendiente=null; estado=EstadoLectura() }
    fun reintentar() { pendiente?.let(::ejecutar) }
    private fun ejecutar(operacion: () -> EstadoLectura) {
        if (estado.cargando) return
        pendiente=operacion // Conserva la misma clave ante pérdida de la respuesta HTTP.
        val revision=generacion
        estado=estado.copy(cargando=true,error=null,puedeReintentar=false)
        executor.execute {
            val r=runCatching(operacion)
            main.post {
                if (!destruido && revision==generacion) {
                    r.onSuccess { pendiente=null; estado=it }.onFailure {
                        val retry=(it as? FalloLectura)?.reintentable ?: true
                        if (!retry) pendiente=null
                        estado=estado.copy(cargando=false,error=(it as? FalloLectura)?.detalle ?: "No pudimos completar la lectura. Vuelve a intentarlo.",puedeReintentar=retry)
                    }
                }
            }
        }
    }
    override fun onCleared() { destruido=true; main.removeCallbacksAndMessages(null); executor.shutdownNow() }
}
