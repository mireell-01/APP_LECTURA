package com.lectoaventura.domain.features.biblioteca

data class CuentoBiblioteca(
    val versionId: String,
    val id: String,
    val titulo: String,
    val autor: String,
    val rangoEdad: String,
    val dificultad: Int,
    val tematica: String,
    val tipoTexto: String,
    val portada: String?,
    val parrafos: List<String> = emptyList(),
    val imagenes: List<ImagenCuento> = emptyList(),
)

data class ImagenCuento(val url: String, val textoAlternativo: String, val uso: String)

data class EstadoBiblioteca(
    val cuentos: List<CuentoBiblioteca> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
)
