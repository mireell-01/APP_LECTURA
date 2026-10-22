package com.lectoaventura.presentation.features.iam.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.lectoaventura.presentation.features.iam.state.EstadoEstudiante

@Composable
fun CuentaEstudianteScreen(estado: EstadoEstudiante, onAcceder: (String, String, Int?) -> Unit, onLimpiar: () -> Unit) {
    var registro by rememberSaveable { mutableStateOf(false) }
    var usuario by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    fun cambiarFormulario() {
        if (!estado.cargando) { registro = !registro; password = ""; error = null; onLimpiar() }
    }
    BackHandler(enabled = registro) { if (!estado.cargando) cambiarFormulario() }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("LectoAventura", style = MaterialTheme.typography.headlineLarge)
            Text(if (registro) "Crear mi cuenta" else "Iniciar sesión", style = MaterialTheme.typography.headlineMedium)
            Text(if (registro) "Solo necesitas un usuario, una contraseña y tu edad." else "Entra con tu usuario y contraseña para continuar tu aventura.")
            OutlinedTextField(value = usuario, onValueChange = { usuario = it; error = null },
                label = { Text("Usuario") }, singleLine = true, enabled = !estado.cargando,
                supportingText = { Text("De 3 a 30 letras, números o guion bajo. No uses tu nombre completo.") },
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = password, onValueChange = { password = it; error = null },
                label = { Text("Contraseña") }, singleLine = true, enabled = !estado.cargando,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation(),
                supportingText = { if (registro) Text("De 8 a 128 caracteres.") }, modifier = Modifier.fillMaxWidth())
            if (registro) OutlinedTextField(value = edad, onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) edad = it; error = null },
                label = { Text("Edad") }, singleLine = true, enabled = !estado.cargando,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            (error ?: estado.mensaje)?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = {
                val nombre = usuario.trim().lowercase(java.util.Locale.ROOT)
                val numero = edad.toIntOrNull()
                error = when {
                    !Regex("^[a-z0-9_]{3,30}$").matches(nombre) -> "Usa entre 3 y 30 letras, números o guion bajo."
                    password.length !in (if (registro) 8 else 1)..128 -> "Revisa la longitud de tu contraseña."
                    registro && (numero == null || numero !in 1..120) -> "Escribe una edad válida entre 1 y 120 años."
                    else -> null
                }
                if (error == null) { onAcceder(nombre, password, if (registro) numero else null); password = "" }
            }, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Text(if (estado.cargando) "Un momento…" else if (registro) "Registrarme" else "Entrar")
            }
            TextButton(onClick = ::cambiarFormulario, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) {
                Text(if (registro) "Ya tengo cuenta · Iniciar sesión" else "No tengo cuenta · Registrarme")
            }
        }
    }
}
