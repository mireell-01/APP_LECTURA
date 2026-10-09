package com.lectoaventura.presentation.features.iam.screens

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

/** Formularios de RF-003 y contexto previo de RF-007; sin autenticación local. */
@Composable
fun AccesoScreen(
    tipo: String,
    onVolver: () -> Unit,
    estado: EstadoAcceso = EstadoAcceso(),
    onEntrar: (String, String, String) -> Unit = { _, _, _ -> },
) {
    // Las credenciales solo viven en memoria; no se guardan en el estado restaurable.
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var codigoMfa by remember { mutableStateOf("") }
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
                "ESTUDIANTE" -> "Comienza tu aventura"
                "DOCENTE" -> "Acceso docente"
                else -> "Acceso familiar"
            }, style = MaterialTheme.typography.headlineMedium)
            if (tipo == "ESTUDIANTE") {
                Text("Escribe el código de aula que te dio tu docente. Después podrás elegir tu avatar y escribir tu PIN.")
                OutlinedTextField(
                    value = codigo,
                    onValueChange = { codigo = it; aviso = null },
                    label = { Text("Código de aula") },
                    singleLine = true, isError = enviado && codigo.isBlank(),
                    supportingText = { if (enviado && codigo.isBlank()) Text("Escribe el código de tu aula.") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(onClick = {
                    enviado = true
                    if (codigo.isNotBlank()) aviso = "Todavía no podemos comprobar tu aula. El servicio de acceso está pendiente de conexión."
                }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Buscar mi aula") }
                Text("¿Lees desde casa? Pide a tu familiar que entre con su cuenta y vincule este dispositivo.")
            } else {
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
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true, isError = enviado && contrasena.isEmpty(),
                    supportingText = { if (enviado && contrasena.isEmpty()) Text("Escribe tu contraseña.") },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (estado.requiereMfa) {
                    OutlinedTextField(
                        value = codigoMfa,
                        onValueChange = { if (it.length <= 6 && it.all { c -> c in '0'..'9' }) codigoMfa = it },
                        label = { Text("Código del autenticador") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        enabled = !estado.cargando,
                        isError = enviado && codigoMfa.length != 6,
                        supportingText = { if (enviado && codigoMfa.length != 6) Text("Escribe los seis dígitos.") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Button(onClick = {
                    enviado = true
                    if (correoValido && contrasena.isNotEmpty() && (!estado.requiereMfa || codigoMfa.length == 6)) {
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
        }
    }
}
