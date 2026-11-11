package com.lectoaventura.presentation.features.iam.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.presentation.R
import com.lectoaventura.presentation.features.iam.state.EstadoEstudiante

private val Ink = Color(0xFF210951)
private val Violet = Color(0xFF6428F5)
private val Muted = Color(0xFF8065B0)
private val Paper = Color(0xFFF0EEFF)
private val Gold = Color(0xFFFFD447)

@Composable
fun CuentaEstudianteScreen(estado: EstadoEstudiante, onAcceder: (String, String, Int?) -> Unit, onLimpiar: () -> Unit, onRecuperar: (String) -> Unit = {}, onConfigurarAdulto: () -> Unit = {}, onAccesoDocente: () -> Unit = {}, onLeerEnCasa: () -> Unit = {}, onEntrarAula: () -> Unit = {}) {
    var registro by rememberSaveable { mutableStateOf(false) }
    var recuperar by rememberSaveable { mutableStateOf(false) }
    var usuario by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mostrarPassword by remember { mutableStateOf(false) }
    var edad by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    fun cambiarFormulario() {
        if (!estado.cargando) { registro = !registro; password = ""; mostrarPassword = false; error = null; onLimpiar() }
    }
    fun enviar() {
        if (estado.cargando) return
        val nombre = usuario.trim().lowercase(java.util.Locale.ROOT)
        val numero = edad.toIntOrNull()
        error = when {
            !Regex("^[a-z0-9_]{3,30}$").matches(nombre) -> "Escribe tu usuario: de 3 a 30 letras, números o guion bajo."
            recuperar -> null
            password.length !in (if (registro) 8 else 1)..128 -> if (registro) "Tu contraseña necesita al menos 8 caracteres." else "Escribe tu contraseña."
            registro && (numero == null || numero !in 6..12) -> "La edad debe estar entre 6 y 12 años."
            else -> null
        }
        if (error == null) {
            if (recuperar) onRecuperar(nombre) else onAcceder(nombre, password, if (registro) numero else null)
            password = ""
            mostrarPassword = false
        }
    }
    BackHandler(enabled = registro || recuperar) {
        if (!estado.cargando) { if (recuperar) { recuperar = false; error = null; onLimpiar() } else cambiarFormulario() }
    }
    Surface(Modifier.fillMaxSize(), color = Paper) {
        Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF7080FF), Color(0xFF4C22EF), Color(0xFF8353FF))))
                .padding(horizontal = 24.dp, vertical = 28.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Image(painterResource(R.drawable.ilu_hero_buho), contentDescription = "Búho lector de LectoAventura",
                        modifier = Modifier.fillMaxWidth().heightIn(max = 170.dp))
                    Text("LectoAventura", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    Text(if (registro) "¡Crea tu cuenta de lector!" else if (recuperar) "Recuperemos tu acceso" else "¿Quién va a leer hoy?",
                        color = Gold, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                }
            }
            Column(Modifier.fillMaxWidth().widthIn(max = 560.dp).padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (!registro && !recuperar) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BotonRol("🧒", "Estudiante", true, Modifier.weight(1f)) {}
                    BotonRol("👪", "Familia", false, Modifier.weight(1f), enabled = !estado.cargando, onClick = onConfigurarAdulto)
                    BotonRol("🍎", "Docente", false, Modifier.weight(1f), enabled = !estado.cargando, onClick = onAccesoDocente)
                }
                Surface(shape = RoundedCornerShape(26.dp), color = Color.White, border = BorderStroke(2.dp, Color(0xFFE2D6FF)), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(if (registro) "Solo necesitas un usuario, una contraseña y tu edad." else if (recuperar) "Tu adulto responsable recibirá instrucciones en su correo." else "Escribe tu usuario y tu contraseña.",
                            color = Ink, fontSize = 16.sp)
                        OutlinedTextField(value = usuario, onValueChange = { usuario = it.trim().lowercase(java.util.Locale.ROOT); error = null },
                            label = { Text("👤 Usuario") }, singleLine = true, enabled = !estado.cargando, shape = RoundedCornerShape(18.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = if (recuperar) ImeAction.Done else ImeAction.Next),
                            keyboardActions = KeyboardActions(onDone = { enviar() }),
                            supportingText = { if (registro) Text("De 3 a 30 letras, números o guion bajo. No uses tu nombre completo.") },
                            modifier = Modifier.fillMaxWidth())
                        if (!recuperar) OutlinedTextField(value = password, onValueChange = { password = it; error = null },
                            label = { Text("🔑 Contraseña") }, singleLine = true, enabled = !estado.cargando, shape = RoundedCornerShape(18.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = if (registro) ImeAction.Next else ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { enviar() }),
                            visualTransformation = if (mostrarPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { mostrarPassword = !mostrarPassword }, enabled = !estado.cargando) {
                                    Icon(
                                        painter = painterResource(if (mostrarPassword) R.drawable.ic_password_hide else R.drawable.ic_password_show),
                                        contentDescription = if (mostrarPassword) "Ocultar contraseña" else "Mostrar contraseña",
                                    )
                                }
                            },
                            supportingText = { if (registro) Text("Al menos 8 caracteres.") }, modifier = Modifier.fillMaxWidth())
                        if (registro) {
                            Text("¿Cuántos años tienes?", color = Ink, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                (6..12).forEach { n ->
                                    val elegido = edad == n.toString()
                                    Box(Modifier.weight(1f).height(46.dp).clip(RoundedCornerShape(14.dp))
                                        .background(if (elegido) Violet else Color(0xFFEBDFFF))
                                        .clickable(enabled = !estado.cargando, role = Role.RadioButton) { edad = n.toString(); error = null },
                                        contentAlignment = Alignment.Center) {
                                        Text("$n", color = if (elegido) Color.White else Ink, fontWeight = FontWeight.Black, fontSize = 17.sp)
                                    }
                                }
                            }
                        }
                        (error ?: estado.mensaje)?.let {
                            Text("⚠️ $it", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth().background(Color(0xFFFFE9EC), RoundedCornerShape(14.dp)).padding(12.dp))
                        }
                        BotonPrincipal(
                            if (estado.cargando) "Un momento…" else if (recuperar) "Enviar instrucciones ✉️" else if (registro) "¡Crear mi cuenta! ✨" else "¡Entrar a leer! ➜",
                            enabled = !estado.cargando, onClick = ::enviar,
                        )
                        if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Violet)
                    }
                }
                if (!recuperar) OutlinedButton(onClick = ::cambiarFormulario, enabled = !estado.cargando, shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(2.dp, Violet), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                    Text(if (registro) "Ya tengo cuenta · Entrar" else "✨ Soy nuevo · Crear mi cuenta", color = Violet, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                if (!registro && !recuperar) OutlinedButton(onClick = onLeerEnCasa, enabled = !estado.cargando, shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(2.dp, Violet), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                    Text("🏠 Leer en casa con mi PIN", color = Violet, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                if (!registro && !recuperar) OutlinedButton(onClick = onEntrarAula, enabled = !estado.cargando, shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(2.dp, Violet), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                    Text("🏫 Entrar con el código de mi aula", color = Violet, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                if (!registro && !recuperar) TextButton(onClick = { recuperar = true; password = ""; mostrarPassword = false; error = null; onLimpiar() },
                    enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) {
                    Text("🤔 Olvidé mi contraseña", color = Muted)
                }
                if (recuperar) TextButton(onClick = { recuperar = false; error = null; onLimpiar() }, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) {
                    Text("‹ Volver para entrar", color = Violet, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BotonRol(emoji: String, texto: String, seleccionado: Boolean, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Column(modifier.heightIn(min = 96.dp).shadow(if (seleccionado) 6.dp else 2.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
        .background(if (seleccionado) Violet else Color.White)
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick).padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(emoji, fontSize = 32.sp)
        Text(texto, color = if (seleccionado) Color.White else Ink, fontWeight = FontWeight.Black, fontSize = 15.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun BotonPrincipal(texto: String, enabled: Boolean, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = 58.dp).shadow(if (enabled) 5.dp else 0.dp, CircleShape).clip(CircleShape)
        .background(if (enabled) Brush.verticalGradient(listOf(Color(0xFF9E60FF), Color(0xFF6324F5), Color(0xFF4B13DE)))
            else Brush.verticalGradient(listOf(Color(0xFFBDB3D9), Color(0xFFBDB3D9))))
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center) {
        Text(texto, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
    }
}
