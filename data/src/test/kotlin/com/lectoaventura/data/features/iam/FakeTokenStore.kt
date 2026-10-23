package com.lectoaventura.data.features.iam

import com.lectoaventura.data.features.iam.repositories.AlmacenTokenRefresh

internal class FakeTokenStore : AlmacenTokenRefresh {
    private val values = mutableMapOf<String, String>()
    override fun leer(tipo: String): String? = values[tipo]
    override fun guardar(tipo: String, cookie: String) { values[tipo] = cookie }
    override fun borrar(tipo: String) { values.remove(tipo) }
}
