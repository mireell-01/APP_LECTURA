package com.lectoaventura.presentation.features.inicio.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lectoaventura.presentation.R

@Composable
fun InicioScreen(
    onSeleccionar: (String) -> Unit,
    modifier: Modifier = Modifier,
    estadoServicio: String = "",
    onReintentar: () -> Unit = {},
    mensajeAcceso: String? = null,
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.inicio_titulo),
                style = MaterialTheme.typography.headlineLarge,
            )
            Text(
                text = stringResource(R.string.inicio_mensaje),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text("¿Cómo quieres entrar?", style = MaterialTheme.typography.titleMedium)
            listOf(
                Triple("ESTUDIANTE", "Soy estudiante", "Explora historias y descubre pistas."),
                Triple("DOCENTE", "Soy docente", "Acompaña a tu aula y sus habilidades lectoras."),
                Triple("FAMILIA", "Soy familiar", "Acompaña la lectura de tus hijos desde casa."),
            ).forEach { (tipo, titulo, descripcion) ->
                OutlinedCard(onClick = { onSeleccionar(tipo) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(titulo, style = MaterialTheme.typography.titleLarge)
                        Text(descripcion)
                    }
                }
            }
            Text("Los perfiles de niños se crean con un adulto responsable.")
            mensajeAcceso?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            if (estadoServicio.isNotEmpty()) {
                Text(estadoServicio, style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onReintentar, enabled = estadoServicio != "Comprobando conexión…") {
                    Text("Comprobar conexión")
                }
            }
        }
    }
}
