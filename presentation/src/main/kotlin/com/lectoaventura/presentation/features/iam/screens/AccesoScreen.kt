package com.lectoaventura.presentation.features.iam.screens

import com.lectoaventura.presentation.components.BotonVerClave
import com.lectoaventura.presentation.components.transformacionClave
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.lectoaventura.presentation.features.iam.state.EstadoAcceso
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

/** Acceso adulto RF-003. El flujo infantil vive en AccesoEstudianteScreen. */
@Composable
fun AccesoScreen(
    tipo: String,
    onVolver: () -> Unit,
    estado: EstadoAcceso = EstadoAcceso(),
    onEntrar: (String, String, String) -> Unit = { _, _, _ -> },
    onFormulario: (FormularioIam) -> Unit = {},
) {
    // Las credenciales solo viven en memoria; no se guardan en el estado restaurable.
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var verContrasena by remember { mutableStateOf(false) }
    var codigoMfa by remember { mutableStateOf("") }
    var usarRecuperacion by remember { mutableStateOf(false) }
    var enviado by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<String?>(null) }
    val correoValido = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(correo.trim())
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TextButton(onClick = onVolver, enabled = !estado.cargando) { Text("Volver") }
            Text(when (tipo) {
                "DOCENTE" -> "Acceso docente"
                else -> "Acceso familiar"
            }, style = MaterialTheme.typography.headlineMedium)
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Entra con tu cuenta para acompañar el aprendizaje.")
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it; aviso = null },
                    label = { Text("Correo electrónico") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    enabled = !estado.cargando,
                    singleLine = true, isError = enviado && !correoValido,
                    supportingText = { if (enviado && !correoValido) Text("Revisa tu correo electrónico.") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = contrasena,
                    onValueChange = { contrasena = it; aviso = null },
                    label = { Text("Contraseña") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    enabled = !estado.cargando,
                    visualTransformation = transformacionClave(verContrasena),
                    trailingIcon = { BotonVerClave(verContrasena, !estado.cargando) { verContrasena = !verContrasena } },
                    singleLine = true, isError = enviado && contrasena.isEmpty(),
                    supportingText = { if (enviado && contrasena.isEmpty()) Text("Escribe tu contraseña.") },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (estado.requiereMfa) {
                    TextButton(onClick = { usarRecuperacion = !usarRecuperacion; codigoMfa = "" }, enabled = !estado.cargando) {
                        Text(if (usarRecuperacion) "Usar autenticador" else "Usar código de recuperación")
                    }
                    OutlinedTextField(
                        value = codigoMfa,
                        onValueChange = { if (it.length <= (if (usarRecuperacion) 24 else 6) && it.all { c -> c in '0'..'9' || (usarRecuperacion && c in 'a'..'f') }) codigoMfa = it },
                        label = { Text(if (usarRecuperacion) "Código de recuperación" else "Código del autenticador") },
                        keyboardOptions = KeyboardOptions(keyboardType = if (usarRecuperacion) KeyboardType.Password else KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        enabled = !estado.cargando,
                        isError = enviado && codigoMfa.length != (if (usarRecuperacion) 24 else 6),
                        supportingText = { Text(if (usarRecuperacion) "Código de 24 caracteres, de un solo uso." else "Escribe los seis dígitos.") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Button(onClick = {
                    enviado = true
                    if (correoValido && contrasena.isNotEmpty() && (!estado.requiereMfa || codigoMfa.length == (if (usarRecuperacion) 24 else 6))) {
                        onEntrar(correo.trim(), contrasena, codigoMfa)
                    }
                }, enabled = !estado.cargando,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                    Text(if (estado.cargando) "Entrando…" else "Entrar")
                }
            }
            estado.mensaje?.let {
                Text(it, color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            }
            aviso?.let { Card(Modifier.fillMaxWidth()) { Text(it, Modifier.padding(16.dp)) } }
            TextButton(onClick = { onFormulario(FormularioIam.REGISTRO) }, enabled = !estado.cargando) { Text("Crear una cuenta") }
            TextButton(onClick = { onFormulario(FormularioIam.VERIFICAR) }, enabled = !estado.cargando) { Text("Verificar mi correo") }
            TextButton(onClick = { onFormulario(FormularioIam.REENVIAR) }, enabled = !estado.cargando) { Text("Reenviar correo de verificación") }
            TextButton(onClick = { onFormulario(FormularioIam.RECUPERAR) }, enabled = !estado.cargando) { Text("Olvidé mi contraseña") }
            TextButton(onClick = { onFormulario(FormularioIam.RESTABLECER) }, enabled = !estado.cargando) { Text("Ya tengo un código de recuperación") }
        }
    }
}
