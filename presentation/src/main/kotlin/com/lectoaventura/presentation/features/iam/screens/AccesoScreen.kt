package com.lectoaventura.presentation.features.iam.screens

import com.lectoaventura.presentation.components.BotonVerClave
import com.lectoaventura.presentation.components.transformacionClave
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lectoaventura.presentation.components.BotonJuego
import com.lectoaventura.presentation.components.ColoresBoton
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
    var masOpciones by remember { mutableStateOf(false) }
    fun entrar() {
        enviado = true
        if (correoValido && contrasena.isNotEmpty() && (!estado.requiereMfa || codigoMfa.length == (if (usarRecuperacion) 24 else 6))) {
            onEntrar(correo.trim(), contrasena, codigoMfa)
        }
    }
    Surface(Modifier.fillMaxSize(), color = Color(0xFFF0EEFF)) {
        Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())) {
            // Cabecera compacta, igual que la del estudiante.
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF7080FF), Color(0xFF4C22EF), Color(0xFF8353FF))))
                .statusBarsPadding().padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onVolver, enabled = !estado.cargando) { Text("‹", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black) }
                Text(if (tipo == "DOCENTE") "🍎" else "👪", fontSize = 40.sp)
                Column(Modifier.weight(1f)) {
                    Text(if (tipo == "DOCENTE") "Acceso docente" else "Acceso familiar", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Text("Acompaña a tus lectores", color = Color(0xFFFFD447), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Column(Modifier.fillMaxWidth().widthIn(max = 560.dp).padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = RoundedCornerShape(26.dp), color = Color.White, border = BorderStroke(2.dp, Color(0xFFE2D6FF)), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = correo,
                            onValueChange = { correo = it; aviso = null },
                            label = { Text("✉️ Correo electrónico") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            enabled = !estado.cargando, shape = RoundedCornerShape(18.dp),
                            singleLine = true, isError = enviado && !correoValido,
                            supportingText = if (enviado && !correoValido) ({ Text("Revisa tu correo electrónico.") }) else null,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = contrasena,
                            onValueChange = { contrasena = it; aviso = null },
                            label = { Text("🔑 Contraseña") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            enabled = !estado.cargando, shape = RoundedCornerShape(18.dp),
                            visualTransformation = transformacionClave(verContrasena),
                            trailingIcon = { BotonVerClave(verContrasena, !estado.cargando) { verContrasena = !verContrasena } },
                            singleLine = true, isError = enviado && contrasena.isEmpty(),
                            supportingText = if (enviado && contrasena.isEmpty()) ({ Text("Escribe tu contraseña.") }) else null,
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
                        estado.mensaje?.let {
                            Text("⚠️ $it", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth().background(Color(0xFFFFE9EC), RoundedCornerShape(14.dp)).padding(12.dp)
                                    .semantics { liveRegion = LiveRegionMode.Polite })
                        }
                        BotonJuego(onClick = ::entrar, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth(), alto = 54.dp, tamanoTexto = 20) {
                            Text(if (estado.cargando) "Entrando…" else "Entrar ➜")
                        }
                    }
                }
                aviso?.let { Card(Modifier.fillMaxWidth()) { Text(it, Modifier.padding(16.dp)) } }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BotonJuego(onClick = { onFormulario(FormularioIam.REGISTRO) }, enabled = !estado.cargando, modifier = Modifier.weight(1f),
                        color = ColoresBoton.Oro, alto = 54.dp, tamanoTexto = 14) { Text("✨ Crear\nmi cuenta", lineHeight = 17.sp) }
                    BotonJuego(onClick = { onFormulario(FormularioIam.RECUPERAR) }, enabled = !estado.cargando, modifier = Modifier.weight(1f),
                        color = ColoresBoton.Blanco, alto = 54.dp, tamanoTexto = 14) { Text("🤔 Olvidé mi\ncontraseña", lineHeight = 17.sp) }
                }
                // Lo que se usa poco queda guardado en «Más opciones».
                TextButton(onClick = { masOpciones = !masOpciones }, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) {
                    Text(if (masOpciones) "Menos opciones ▲" else "Más opciones ▼", color = Color(0xFF6428F5), fontWeight = FontWeight.Bold)
                }
                if (masOpciones) Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White)) {
                    TextButton(onClick = { onFormulario(FormularioIam.VERIFICAR) }, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) { Text("✅ Verificar mi correo") }
                    TextButton(onClick = { onFormulario(FormularioIam.REENVIAR) }, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) { Text("📨 Reenviar correo de verificación") }
                    TextButton(onClick = { onFormulario(FormularioIam.RESTABLECER) }, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) { Text("🔐 Ya tengo un código de recuperación") }
                }
            }
        }
    }
}
