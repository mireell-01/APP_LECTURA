package com.lectoaventura.presentation.components

private val PREFIJOS_TECNICOS = listOf("[DEMO TÉCNICO MISIONES]", "DEMO ·")

/**
 * Los títulos de la base de exposición conservan su marca DEMO, que usan la semilla y los
 * verificadores; la app muestra solo el nombre del cuento o la misión.
 */
fun tituloVisible(titulo: String): String {
    var limpio = titulo.trim()
    PREFIJOS_TECNICOS.forEach { prefijo -> if (limpio.startsWith(prefijo)) limpio = limpio.removePrefix(prefijo).trim() }
    return limpio.ifEmpty { titulo }
}

/** Las misiones creadas por pruebas automáticas no se muestran a estudiantes ni docentes. */
fun esFixtureTecnico(titulo: String): Boolean = titulo.trim().startsWith("[Fixture]")
