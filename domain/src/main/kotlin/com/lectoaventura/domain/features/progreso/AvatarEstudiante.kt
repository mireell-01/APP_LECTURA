package com.lectoaventura.domain.features.progreso

/** Avatares que el estudiante puede elegir; coinciden con la lista que acepta el servidor. */
val AVATARES_ESTUDIANTE = listOf("BUHO", "ZORRO", "CONEJO", "OSO", "GATO", "COLIBRI", "DRAGON", "ROBOT", "UNICORNIO", "LEON", "PANDA", "TORTUGA")

interface AvatarRepository {
    fun cambiar(codigo: String): String
}
