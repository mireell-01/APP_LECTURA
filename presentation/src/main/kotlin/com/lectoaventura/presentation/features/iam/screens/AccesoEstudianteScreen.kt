package com.lectoaventura.presentation.features.iam.screens

import com.lectoaventura.presentation.components.BotonVerClave
import com.lectoaventura.presentation.components.transformacionClave
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lectoaventura.presentation.features.iam.state.EstadoEstudiante
import java.util.Locale

@Composable
fun AccesoEstudianteScreen(estado: EstadoEstudiante, onVolver: () -> Unit,
    onBuscar: () -> Unit, onSeleccionar: (String) -> Unit, onEntrar: (String) -> Unit,
    accesoDirecto: Boolean = false, onVincular: (() -> Unit)? = null,
    modoAula: Boolean = false, onBuscarAula: (String) -> Unit = {}) {
    BackHandler(enabled = !accesoDirecto || estado.perfil != null) { if (!estado.cargando) onVolver() }
    LaunchedEffect(Unit) { if (!modoAula) onBuscar() }
    // En el colegio, el niño escribe el código de aula impreso en su tarjeta.
    var codigoAula by remember { mutableStateOf("") }
    // El acceso infantil usa el celular vinculado por la familia; no solicita un código escolar.
    var pin by remember(estado.perfil?.id) { mutableStateOf("") }
    var verPin by remember { mutableStateOf(false) }
    val enviarPin = {
        if (!estado.cargando && pin.length == 4) {
            val enviado = pin; pin = ""; onEntrar(enviado)
        }
    }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.imePadding().verticalScroll(rememberScrollState()).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)) {
            if (!accesoDirecto || estado.perfil != null) {
                TextButton(onClick = { pin = ""; onVolver() }, enabled = !estado.cargando) { Text("‹ Volver") }
            }
            val perfilesVisibles = estado.aula
            val paso = if (estado.perfil != null) 2 else 1
            Text("TU AVENTURA EMPIEZA AQUÍ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(if (estado.perfil == null) "Iniciar sesión" else "Tu llave mágica", style = MaterialTheme.typography.headlineLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("1 · Elige tu avatar", "2 · Tu PIN").forEachIndexed { index, label ->
                    Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier
                        .background(if (index + 1 == paso) MaterialTheme.colorScheme.primaryContainer else Color(0xFFF0EEFF), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 8.dp))
                }
            }
            if (modoAula && estado.aula == null && estado.perfil == null) {
                Text("🏫 Escribe el código de tu aula. Está en la tarjeta que te dio tu docente.")
                OutlinedTextField(value = codigoAula, onValueChange = { value ->
                    codigoAula = value.uppercase().filter { it in "ABCDEFGHJKMNPQRSTUVWXYZ23456789" }.take(6)
                }, label = { Text("Código de aula (6 letras y números)") }, singleLine = true, enabled = !estado.cargando,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { if (codigoAula.length == 6) onBuscarAula(codigoAula) }))
                Button(onClick = { onBuscarAula(codigoAula) }, enabled = !estado.cargando && codigoAula.length == 6,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) { Text("Buscar mi aula", fontWeight = FontWeight.Bold) }
            } else if (estado.perfil == null) {
                Text("Toca tu avatar para continuar hacia tu aventura de lectura.")
                if (perfilesVisibles?.perfiles.isNullOrEmpty() && !estado.cargando && estado.mensaje == null) {
                    Text(if (modoAula) "Tu aula «${estado.aula?.nombre.orEmpty()}» todavía no tiene estudiantes. Pide a tu docente que te matricule."
                        else "Tu familia aún no ha creado tu perfil en este celular. Pídele que entre con su cuenta y lo cree.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp)
                }
                if (!perfilesVisibles?.perfiles.isNullOrEmpty()) {
                    perfilesVisibles?.perfiles?.forEach { perfil ->
                        OutlinedCard(onClick = { onSeleccionar(perfil.id) }, enabled = !estado.cargando,
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text(avatarEstudiante(perfil.avatarCodigo), fontSize = 32.sp)
                                Column(Modifier.weight(1f)) {
                                    Text(perfil.alias, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("Tu aventura de lectura", fontSize = 12.sp)
                                }
                                Text("›", fontSize = 28.sp)
                            }
                        }
                    }
                }
                if (!estado.cargando && !estado.mensaje.isNullOrBlank()) {
                    // Si el celular no está vinculado, el familiar puede hacerlo desde aquí mismo.
                    if (onVincular != null) Button(onClick = onVincular, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
                        Text("👪 Soy el familiar · Vincular este celular", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = onBuscar, modifier = Modifier.fillMaxWidth()) { Text("Volver a intentar") }
                }
            } else {
                    Text(requireNotNull(estado.aula).nombre, style = MaterialTheme.typography.titleLarge)
                    val perfil = requireNotNull(estado.perfil)
                    Text("${avatarEstudiante(perfil.avatarCodigo)}  ${perfil.alias}", style = MaterialTheme.typography.headlineMedium)
                    Text("Escribe tu PIN de cuatro números para abrir tu camino de lectura.")
                    OutlinedTextField(value = pin, onValueChange = { value ->
                        if (value.length <= 4 && value.all { it in '0'..'9' }) pin = value
                    }, label = { Text("PIN de 4 números") }, singleLine = true, enabled = !estado.cargando,
                        visualTransformation = transformacionClave(verPin), modifier = Modifier.fillMaxWidth(),
                        trailingIcon = { BotonVerClave(verPin, !estado.cargando) { verPin = !verPin } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { enviarPin() }))
                    Button(onClick = { enviarPin() }, enabled = !estado.cargando && pin.length == 4,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) { Text("Entrar a mi aventura") }
                    Text("¿Olvidaste tu PIN? Pide a tu familiar que lo restablezca.", fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (estado.cargando) Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(24.dp)); Text("Un momento…")
            }
            estado.mensaje?.let { message ->
                Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(16.dp)) {
                    Text(message, Modifier.padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite },
                        color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }
    }
}

internal fun avatarEstudiante(codigo: String): String = when {
    codigo.contains("BUHO") -> "🦉"
    codigo.contains("GATO") -> "🐱"
    codigo.contains("ZORRO") -> "🦊"
    codigo.contains("DRAGON") -> "🐲"
    codigo.contains("ROBOT") -> "🤖"
    codigo.contains("ESTRELLA") -> "⭐"
    codigo.contains("COLIBRI") -> "🐦"
    codigo.contains("CONEJO") -> "🐰"
    codigo.contains("OSO") -> "🐻"
    codigo.contains("UNICORNIO") -> "🦄"
    codigo.contains("LEON") -> "🦁"
    codigo.contains("PANDA") -> "🐼"
    codigo.contains("TORTUGA") -> "🐢"
    else -> "🧭"
}
