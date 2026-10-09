package com.lectoaventura.presentation.features.iam.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lectoaventura.domain.features.iam.RolAdulto
import com.lectoaventura.domain.features.iam.SesionAdulto

@Composable
fun SesionScreen(sesion: SesionAdulto, cerrando: Boolean, onSalir: () -> Unit) {
    var rol by remember(sesion) { mutableStateOf(sesion.roles.first()) }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text("LectoAventura", style = MaterialTheme.typography.titleLarge)
            Text(if (rol == RolAdulto.DOCENTE) "Modo escuela" else "Panel familiar",
                style = MaterialTheme.typography.headlineLarge)
            Text("Tu sesión está iniciada.")
            if (sesion.roles.size > 1) {
                Text("Elige cómo quieres acompañar la lectura:")
                sesion.roles.forEach { disponible ->
                    OutlinedButton(onClick = { rol = disponible }, enabled = !cerrando) {
                        Text(if (disponible == RolAdulto.DOCENTE) "Docente" else "Familiar")
                    }
                }
            }
            Text(if (rol == RolAdulto.DOCENTE)
                "Aquí podrás gestionar tus aulas, asignar lecturas y consultar el avance de tus estudiantes. Estas funciones están en preparación."
            else "Aquí podrás gestionar los perfiles de tus hijos y acompañar su avance lector. Estas funciones están en preparación.")
            Button(onClick = onSalir, enabled = !cerrando,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Text(if (cerrando) "Cerrando sesión…" else "Cerrar sesión")
            }
        }
    }
}
