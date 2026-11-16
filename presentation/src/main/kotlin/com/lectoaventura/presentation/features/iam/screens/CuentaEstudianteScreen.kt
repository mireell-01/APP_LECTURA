package com.lectoaventura.presentation.features.iam.screens

import com.lectoaventura.presentation.components.ColoresBoton
import com.lectoaventura.presentation.components.BotonJuego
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
        // Todo ocupa la pantalla: cabecera arriba, el formulario al centro y un pie abajo (sin espacio vacío al final).
        BoxWithConstraints(Modifier.fillMaxSize().imePadding()) {
        val altoPantalla = maxHeight
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = altoPantalla),
            verticalArrangement = Arrangement.SpaceBetween) {
            // Cabecera compacta: búho al lado del nombre para que todo entre en la pantalla sin bajar.
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF7080FF), Color(0xFF4C22EF), Color(0xFF8353FF))))
                .statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 26.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Image(painterResource(R.drawable.ilu_hero_buho), contentDescription = "Búho lector de LectoAventura",
                    modifier = Modifier.size(width = 118.dp, height = 104.dp))
                Column(Modifier.weight(1f)) {
                    Text("LectoAventura", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                    Text(if (registro) "¡Crea tu cuenta de lector!" else if (recuperar) "Recuperemos tu acceso" else "¿Quién va a leer hoy?",
                        color = Gold, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Column(Modifier.fillMaxWidth().widthIn(max = 560.dp).padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Selector Estudiante | Docente en una sola píldora.
                if (!registro && !recuperar) Row(Modifier.fillMaxWidth().clip(CircleShape).background(Color.White).padding(5.dp)) {
                    SegmentoRol("🧒  Estudiante", true, Modifier.weight(1f)) {}
                    SegmentoRol("🍎  Docente", false, Modifier.weight(1f), enabled = !estado.cargando, onClick = onAccesoDocente)
                }
                Surface(shape = RoundedCornerShape(26.dp), color = Color.White, border = BorderStroke(2.dp, Color(0xFFE2D6FF)), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (registro || recuperar) Text(if (registro) "Solo necesitas un usuario, una contraseña y tu edad." else "Tu adulto responsable recibirá instrucciones en su correo.",
                            color = Ink, fontSize = 15.sp)
                        OutlinedTextField(value = usuario, onValueChange = { usuario = it.trim().lowercase(java.util.Locale.ROOT); error = null },
                            label = { Text("👤 Usuario") }, singleLine = true, enabled = !estado.cargando, shape = RoundedCornerShape(18.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = if (recuperar) ImeAction.Done else ImeAction.Next),
                            keyboardActions = KeyboardActions(onDone = { enviar() }),
                            supportingText = if (registro) ({ Text("De 3 a 30 letras, números o guion bajo. No uses tu nombre completo.") }) else null,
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
                            supportingText = if (registro) ({ Text("Al menos 8 caracteres.") }) else null, modifier = Modifier.fillMaxWidth())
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
                        BotonJuego(onClick = ::enviar, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth(), alto = 54.dp, tamanoTexto = 20) {
                            Text(if (estado.cargando) "Un momento…" else if (recuperar) "Enviar instrucciones ✉️" else if (registro) "¡Crear mi cuenta! ✨" else "¡Entrar a leer! ➜")
                        }
                        if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Violet)
                    }
                }
                // Otras formas de entrar, lado a lado.
                if (!registro && !recuperar) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BotonJuego(onClick = onEntrarAula, enabled = !estado.cargando, modifier = Modifier.weight(1f), color = ColoresBoton.Blanco, alto = 58.dp, tamanoTexto = 14) {
                        Text("🏫 Código\nde mi aula", lineHeight = 17.sp)
                    }
                    BotonJuego(onClick = ::cambiarFormulario, enabled = !estado.cargando, modifier = Modifier.weight(1f), color = ColoresBoton.Oro, alto = 58.dp, tamanoTexto = 14) {
                        Text("✨ Soy nuevo\ncrear cuenta", lineHeight = 17.sp)
                    }
                }
                if (registro) BotonJuego(onClick = ::cambiarFormulario, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth(), color = ColoresBoton.Blanco, tamanoTexto = 16) {
                    Text("Ya tengo cuenta · Entrar")
                }
                if (!registro && !recuperar) TextButton(onClick = { recuperar = true; password = ""; mostrarPassword = false; error = null; onLimpiar() },
                    enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) {
                    Text("🤔 Olvidé mi contraseña", color = Muted, fontWeight = FontWeight.Bold)
                }
                if (recuperar) TextButton(onClick = { recuperar = false; error = null; onLimpiar() }, enabled = !estado.cargando, modifier = Modifier.fillMaxWidth()) {
                    Text("‹ Volver para entrar", color = Violet, fontWeight = FontWeight.Bold)
                }
            }
            PieAcceso("📚 Cada cuento es una nueva aventura")
        }
        }
    }
}

/** Una mitad del selector Estudiante | Docente. */
@Composable
private fun SegmentoRol(texto: String, seleccionado: Boolean, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Box(modifier.clip(CircleShape).background(if (seleccionado) Violet else Color.Transparent)
        .clickable(enabled = enabled, role = Role.Tab, onClick = onClick).padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
        Text(texto, color = if (seleccionado) Color.White else Ink, fontWeight = FontWeight.Black, fontSize = 16.sp)
    }
}
