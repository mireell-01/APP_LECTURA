package com.lectoaventura.presentation.features.iam.screens

import com.lectoaventura.presentation.components.BotonVerClave
import com.lectoaventura.presentation.components.transformacionClave
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.lectoaventura.domain.features.iam.*
import com.lectoaventura.presentation.features.iam.state.EstadoGestionIam

enum class FormularioIam(val titulo: String) {
    REGISTRO("Crear cuenta"), VERIFICAR("Verificar correo"), REENVIAR("Reenviar verificación"), RECUPERAR("Recuperar acceso"),
    RESTABLECER("Nueva contraseña"), CONSENTIMIENTO("Registrar autorización"), PERFIL("Crear perfil"),
    VINCULAR_CUENTA("Vincular cuenta de estudiante"),
    PIN("Cambiar PIN"), MFA("Activar autenticador")
}

@Composable
internal fun MensajeIam(estado: EstadoGestionIam) {
    estado.mensaje?.let { Text(it, color = if (estado.error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
    if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
}

@Composable
fun FormularioIamScreen(formulario: FormularioIam, rol: RolAdulto, estado: EstadoGestionIam,
    perfil: PerfilGestionIam? = null, onEnviar: (SolicitudIam) -> Unit, onVolver: () -> Unit, onListo: () -> Unit = {}) {
    // Contraseñas, códigos y PIN no se guardan en Bundle ni almacenamiento local.
    val campos = remember(formulario) { mutableStateMapOf("version" to "menores-v1") }
    var aceptado by remember(formulario) { mutableStateOf(false) }
    var consentimiento by remember { mutableStateOf("") }
    var avatar by remember { mutableStateOf("BUHO") }
    var aviso by remember { mutableStateOf<String?>(null) }
    val visibles = remember(formulario) { mutableStateMapOf<String, Boolean>() }
    var envios by remember { mutableIntStateOf(estado.completadas) }
    LaunchedEffect(estado.completadas) {
        if (estado.completadas > envios) {
            campos.clear(); aceptado = false; envios = estado.completadas
            // Al terminar un paso se vuelve al panel, donde se ve el resultado y el paso siguiente.
            if (formulario in listOf(FormularioIam.CONSENTIMIENTO, FormularioIam.PERFIL, FormularioIam.VINCULAR_CUENTA, FormularioIam.PIN)) onListo()
        }
    }
    BackHandler { if (!estado.cargando) onVolver() }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.imePadding().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            TextButton(onClick = onVolver, enabled = !estado.cargando) { Text("Volver") }
            Text(formulario.titulo, style = MaterialTheme.typography.headlineMedium)
            @Composable fun campo(clave: String, etiqueta: String, secreto: Boolean = false, numeros: Boolean = false, max: Int = 128) {
                OutlinedTextField(value = campos[clave].orEmpty(), onValueChange = {
                    if (it.length <= max && (!numeros || it.all { c -> c in '0'..'9' })) campos[clave] = it
                    aviso = null
                }, label = { Text(etiqueta) }, singleLine = true, enabled = !estado.cargando,
                    keyboardOptions = KeyboardOptions(keyboardType = if (numeros) KeyboardType.NumberPassword else if (secreto) KeyboardType.Password else if (clave == "email") KeyboardType.Email else KeyboardType.Text),
                    visualTransformation = if (secreto) transformacionClave(visibles[clave] == true) else VisualTransformation.None,
                    trailingIcon = if (secreto) ({ BotonVerClave(visibles[clave] == true, !estado.cargando) { visibles[clave] = visibles[clave] != true } }) else null,
                    modifier = Modifier.fillMaxWidth())
            }
            when (formulario) {
                FormularioIam.REGISTRO -> {
                    Text(if (rol == RolAdulto.DOCENTE) "Cuenta docente" else "Cuenta familiar")
                    campo("nombre", "Tu nombre", max = 120); campo("email", "Correo electrónico", max = 254)
                    Text("Elige una contraseña de 10 a 128 caracteres. Evita contraseñas comunes.")
                    campo("password", "Contraseña", true); campo("confirmar", "Repite la contraseña", true)
                }
                FormularioIam.RECUPERAR, FormularioIam.REENVIAR -> campo("email", "Correo electrónico", max = 254)
                FormularioIam.VERIFICAR, FormularioIam.RESTABLECER -> {
                    Text("Copia el código de verificación recibido en tu correo. Solo se puede utilizar una vez.")
                    campo("token", "Código del correo", true, max = 64)
                    if (formulario == FormularioIam.RESTABLECER) {
                        Text("La nueva contraseña debe tener entre 10 y 128 caracteres.")
                        campo("password", "Nueva contraseña", true); campo("confirmar", "Repite la contraseña", true)
                    }
                }
                FormularioIam.CONSENTIMIENTO -> {
                    if (rol == RolAdulto.FAMILIAR) {
                        Text("Aviso para familias · menores-v1", style = MaterialTheme.typography.titleMedium)
                        Text("LectoAventura guarda solo un alias, la edad en años, el avatar, un PIN protegido y su avance lector. No pedimos apellidos, fotos ni documentos del niño o la niña. Puedes pedir sus datos, eliminarlos o retirar esta autorización cuando quieras desde tu cuenta.")
                        Row { Checkbox(checked = aceptado, onCheckedChange = { aceptado = it }, enabled = !estado.cargando)
                            Text("Soy su adulto responsable, leí el aviso y autorizo que use LectoAventura.") }
                    } else {
                        Text("Registra la autorización del responsable antes de crear el perfil. Conserva el documento o comprobante al que corresponde esta referencia.")
                        Text("Autorización institucional")
                        campo("version", "Versión de la política aceptada", max = 40)
                        campo("evidencia", "Referencia del documento de autorización", max = 1024)
                        campo("institucion", "Identificador de tu institución", max = 36)
                        Row { Checkbox(checked = aceptado, onCheckedChange = { aceptado = it }, enabled = !estado.cargando)
                            Text("Confirmo que cuento con la autorización indicada para el tratamiento de los datos del estudiante.") }
                    }
                }
                FormularioIam.VINCULAR_CUENTA -> {
                    Text("Escribe el usuario de la cuenta ya creada por el estudiante. No se cambiará su contraseña, perfil ni avatar.")
                    campo("usuario", "Usuario del estudiante", max = 30)
                    Text("Aviso para familias · menores-v1")
                    Text("Se guardan el usuario, la contraseña protegida, la edad en años, el avatar y el registro del consentimiento. El correo del adulto se almacena en su cuenta y se usa para verificarla y enviar instrucciones de recuperación. Desde la cuenta familiar puedes solicitar acceso o eliminación de los datos y revocar este consentimiento.")
                    Row { Checkbox(checked = aceptado, onCheckedChange = { aceptado = it }, enabled = !estado.cargando)
                        Text("Confirmo que soy su adulto responsable, he leído este aviso y doy mi consentimiento para vincular la cuenta y gestionar su recuperación de acceso.") }
                }
                FormularioIam.PERFIL -> {
                    Text("Usa un alias. No incluyas apellidos, documento de identidad ni correo del menor.")
                    campo("alias", "Alias del estudiante", max = 60)
                    campo("anio", "Año de nacimiento", numeros = true, max = 4)
                    campo("mes", "Mes de nacimiento (1 a 12)", numeros = true, max = 2)
                    Text("El registro admite estudiantes de 5 a 13 años.")
                    Text("Elige un avatar")
                    listOf("BUHO", "GATO", "ZORRO", "DRAGON", "ROBOT", "COLIBRI").chunked(3).forEach { fila ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { fila.forEach { codigo ->
                            FilterChip(selected = avatar == codigo, onClick = { avatar = codigo }, enabled = !estado.cargando,
                                label = { Text(avatarEstudiante(codigo) + " " + codigo.lowercase()) })
                        } }
                    }
                    val vigentes = estado.consentimientos.filter { !it.revocado }
                    // La autorización vigente se elige sola; solo se pregunta si hay más de una.
                    LaunchedEffect(vigentes.map { it.id }) {
                        if (vigentes.none { it.id == consentimiento }) consentimiento = vigentes.firstOrNull()?.id.orEmpty()
                    }
                    when {
                        vigentes.isEmpty() -> Text("Primero da tu autorización desde «Mi cuenta».", color = MaterialTheme.colorScheme.error)
                        vigentes.size == 1 -> Text("✅ Con tu autorización registrada.")
                        else -> {
                            Text("Elige la autorización para este perfil")
                            vigentes.forEach { c ->
                                FilterChip(selected = consentimiento == c.id, onClick = { consentimiento = c.id }, enabled = !estado.cargando,
                                    label = { Text("${c.tipo.lowercase()} · ${c.version} · ${c.id.takeLast(6)}") })
                            }
                        }
                    }
                    campo("pin", "PIN de cuatro dígitos", true, true, 4)
                    campo("confirmarPin", "Repite el PIN", true, true, 4)
                    Text("Evita números repetidos, secuencias y el año de nacimiento.")
                }
                FormularioIam.PIN -> {
                    Text("Nuevo PIN para ${perfil?.alias.orEmpty()}. Se cerrarán sus sesiones anteriores.")
                    campo("pin", "Nuevo PIN", true, true, 4); campo("confirmarPin", "Repite el PIN", true, true, 4)
                    Text("Evita números repetidos, secuencias y el año de nacimiento.")
                }
                FormularioIam.MFA -> {
                    if (estado.secretoMfa == null) {
                        Text("Protege tu cuenta con una aplicación autenticadora. Confirma tu contraseña para comenzar.")
                        campo("password", "Contraseña actual", true)
                    } else {
                        Text("Introduce esta clave manualmente en tu autenticador como código temporal (TOTP).")
                        SelectionContainer { Text(requireNotNull(estado.secretoMfa)) }
                        campo("codigo", "Código de seis dígitos", true, true, 6)
                    }
                }
            }
            MensajeIam(estado)
            aviso?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(enabled = !estado.cargando, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp), onClick = {
                fun v(k: String) = campos[k].orEmpty()
                if (formulario in listOf(FormularioIam.REGISTRO, FormularioIam.RESTABLECER) && v("password") != v("confirmar")) {
                    aviso = "Las contraseñas no coinciden."; return@Button
                }
                if (formulario == FormularioIam.PERFIL) {
                    // Se revisa aquí para decir exactamente qué corregir antes de enviar.
                    val anio = v("anio").toIntOrNull(); val mes = v("mes").toIntOrNull()
                    val hoy = java.util.Calendar.getInstance()
                    val meses = if (anio == null || mes == null) -1 else (hoy.get(java.util.Calendar.YEAR) - anio) * 12 + hoy.get(java.util.Calendar.MONTH) + 1 - mes
                    aviso = when {
                        v("alias").trim().length < 2 -> "Escribe un alias de al menos 2 letras."
                        anio == null || mes == null || mes !in 1..12 -> "Escribe el año (por ejemplo 2018) y el mes de nacimiento (1 a 12)."
                        meses !in 60..167 -> "La edad debe estar entre 5 y 13 años. Revisa el año y el mes."
                        consentimiento.isBlank() -> "Primero da tu autorización desde «Mi cuenta»."
                        else -> null
                    }
                    if (aviso != null) return@Button
                }
                if (formulario in listOf(FormularioIam.PIN, FormularioIam.PERFIL)) {
                    val pin = v("pin")
                    aviso = when {
                        pin.length != 4 -> "El PIN debe tener 4 números."
                        pin != v("confirmarPin") -> "Los PIN no coinciden."
                        pin.toSet().size == 1 || "01234567890123456789".contains(pin) || "98765432109876543210".contains(pin) ->
                            "Ese PIN es fácil de adivinar. Evita números repetidos (1111) y seguidos (1234)."
                        pin == v("anio") -> "No uses el año de nacimiento como PIN."
                        else -> null
                    }
                    if (aviso != null) return@Button
                }
                val solicitud = when (formulario) {
                    FormularioIam.REGISTRO -> SolicitudIam.Registro(v("nombre"), v("email"), v("password"), rol)
                    FormularioIam.VERIFICAR -> SolicitudIam.Verificar(v("token").trim())
                    FormularioIam.RECUPERAR -> SolicitudIam.Recuperar(v("email"))
                    FormularioIam.REENVIAR -> SolicitudIam.ReenviarVerificacion(v("email"))
                    FormularioIam.RESTABLECER -> SolicitudIam.Restablecer(v("token").trim(), v("password"))
                    FormularioIam.CONSENTIMIENTO -> SolicitudIam.Consentir(if (rol == RolAdulto.FAMILIAR) "PARENTAL" else "INSTITUCIONAL", v("version").ifBlank { "menores-v1" },
                        v("evidencia").ifBlank { "Aceptación digital del aviso para familias en LectoAventura" }, v("institucion").trim(), aceptado)
                    FormularioIam.PERFIL -> SolicitudIam.CrearPerfil(v("alias"), v("anio").toIntOrNull() ?: 0, v("mes").toIntOrNull() ?: 0, avatar, v("pin"), consentimiento)
                    FormularioIam.VINCULAR_CUENTA -> SolicitudIam.VincularCuentaEstudiante(v("usuario"), "menores-v1", aceptado)
                    FormularioIam.PIN -> SolicitudIam.CambiarPin(perfil?.id.orEmpty(), v("pin"))
                    FormularioIam.MFA -> if (estado.secretoMfa == null) SolicitudIam.ConfigurarMfa(v("password")) else SolicitudIam.ActivarMfa(v("codigo"))
                }
                onEnviar(solicitud)
                listOf("password", "confirmar", "pin", "confirmarPin", "token", "codigo").forEach { campos.remove(it) }
            }) { Text(if (estado.cargando) "Procesando…" else "Continuar") }
        }
    }
}

@Composable
fun PanelIamScreen(sesion: SesionAdulto, estado: EstadoGestionIam, onEnviar: (SolicitudIam) -> Unit,
    onLimpiar: () -> Unit, panelAsistente: @Composable () -> Unit = {}, onLeerEnCasa: () -> Unit = {}, onSalir: () -> Unit) {
    // Vincular el celular y pasar directo a la elección de avatar del niño.
    var vinculando by remember { mutableStateOf(false) }
    var crearTrasAutorizar by remember { mutableStateOf(false) }
    var vinculado by remember(sesion.usuarioId) { mutableStateOf(false) }
    LaunchedEffect(estado.cargando, estado.completadas, estado.error) {
        if (vinculando && !estado.cargando) { vinculado = !estado.error; vinculando = false }
    }
    var formulario by remember { mutableStateOf<FormularioIam?>(null) }
    var perfil by remember { mutableStateOf<PerfilGestionIam?>(null) }
    var rol by remember(sesion.usuarioId) { mutableStateOf(sesion.roles.first()) }
    var confirmar by remember { mutableStateOf<SolicitudIam?>(null) }
    val uriHandler = LocalUriHandler.current
    var errorDescarga by remember { mutableStateOf(false) }
    LaunchedEffect(sesion.usuarioId) { onEnviar(SolicitudIam.Consultar) }
    val codigos = estado.codigosRecuperacion
    if (codigos != null) {
        Surface(Modifier.fillMaxSize()) { Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text("Códigos de recuperación", style = MaterialTheme.typography.headlineMedium)
            Text("MFA está activado. Guarda estos códigos en un lugar privado. Cada uno sirve una sola vez si pierdes tu autenticador.")
            SelectionContainer { Text(codigos.joinToString("\n")) }
            Button(onClick = onSalir) { Text("Ya los guardé. Volver a entrar") }
        } }
        BackHandler { }
        return
    }
    formulario?.let { form ->
        FormularioIamScreen(form, rol, estado, perfil, onEnviar, onVolver = { formulario = null; onLimpiar() }, onListo = { formulario = null })
        return
    }
    fun abrir(form: FormularioIam) { onLimpiar(); formulario = form }
    // Tras autorizar desde la bienvenida, se abre directamente el formulario del perfil.
    val hayAutorizacion = estado.consentimientos.any { !it.revocado }
    LaunchedEffect(hayAutorizacion, formulario) {
        if (crearTrasAutorizar && hayAutorizacion && formulario == null) { crearTrasAutorizar = false; abrir(FormularioIam.PERFIL) }
    }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Mi cuenta", style = MaterialTheme.typography.headlineLarge)
            OutlinedButton(onClick = onSalir, enabled = !estado.cargando) { Text("Cerrar sesión") }
            Text(if (rol == RolAdulto.FAMILIAR) "Identidad y acceso · Familia" else "Identidad y acceso · Docente")
            if (sesion.roles.size > 1) sesion.roles.forEach { r -> FilterChip(selected = rol == r, onClick = { rol = r }, label = { Text(r.name.lowercase()) }) }
            MensajeIam(estado)
            if (rol == RolAdulto.FAMILIAR && estado.perfiles.isEmpty() && !estado.cargando) {
                // Una familia nueva elige el camino según la edad: cuenta propia (mayores) o perfil con PIN (pequeños).
                val autorizado = estado.consentimientos.any { !it.revocado }
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("¡Te damos la bienvenida! 👋", style = MaterialTheme.typography.titleLarge)
                        Text("Tú no lees en su lugar: acompañas. Elige cómo lee tu hijo o hija:")
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("🧒 Ya tiene su cuenta · 8 a 12 años", style = MaterialTheme.typography.titleMedium)
                                Text("Entra con su usuario y contraseña. Vincúlala para ver su avance; no cambiaremos su contraseña.")
                                Button(onClick = { abrir(FormularioIam.VINCULAR_CUENTA) }, enabled = !estado.cargando,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Vincular su cuenta") }
                            }
                        }
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("🐣 Aún no usa contraseñas · 6 y 7 años", style = MaterialTheme.typography.titleMedium)
                                Text("Le creas un perfil con su avatar y un PIN de 4 números. Lee en este celular con «🏠 Leer en casa con mi PIN».")
                                OutlinedButton(onClick = { if (autorizado) abrir(FormularioIam.PERFIL) else { crearTrasAutorizar = true; abrir(FormularioIam.CONSENTIMIENTO) } },
                                    enabled = !estado.cargando, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                                    Text(if (autorizado) "Crear su perfil con PIN" else "Autorizar y crear su perfil")
                                }
                            }
                        }
                        Text("Después verás aquí sus cuentos terminados, su tiempo de lectura, sus habilidades e ideas para ayudarle en casa.")
                    }
                }
            }
            OutlinedButton(onClick = { onEnviar(SolicitudIam.Consultar) }, enabled = !estado.cargando) { Text("Actualizar") }
            Text("Perfiles", style = MaterialTheme.typography.titleLarge)
            if (estado.perfiles.isEmpty()) Text("Todavía no hay perfiles para mostrar.")
            estado.perfiles.forEach { p -> Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${avatarEstudiante(p.avatar)} ${p.alias}", style = MaterialTheme.typography.titleMedium)
                    Text(if (p.estado == "ACTIVO") "Perfil activo" else "Perfil suspendido")
                    if (rol == RolAdulto.FAMILIAR && p.estado == "ACTIVO") {
                        val progreso = estado.progresosFamiliares.firstOrNull { it.id == p.id }
                        Text("Avance lector", style = MaterialTheme.typography.titleSmall)
                        if (progreso == null) {
                            Text("El avance estará disponible cuando el perfil tenga actividad.")
                        } else {
                            Text("${progreso.lecturasCompletadas} cuentos terminados")
                            val minutosLectura = (progreso.tiempoLectura7DiasSegundos + 30) / 60
                            Text("Tiempo estimado en los últimos 7 días: $minutosLectura min")
                            Text("Se calcula entre abrir y terminar cuentos y puede incluir pausas.", style = MaterialTheme.typography.bodySmall)
                            progreso.habilidades.forEach { habilidad ->
                                Text("${habilidad.nombre} · ${habilidad.valor.toInt()}%")
                                LinearProgressIndicator(
                                    progress = { (habilidad.valor / 100.0).toFloat() },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            if (progreso.recomendacionesAcompanamiento.isNotEmpty()) {
                                Text("Ideas para acompañar en casa", style = MaterialTheme.typography.titleSmall)
                                progreso.recomendacionesAcompanamiento.forEach { recomendacion ->
                                    Card(Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(recomendacion.habilidad, style = MaterialTheme.typography.labelLarge)
                                            Text(recomendacion.consejo)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    TextButton(onClick = { perfil = p; abrir(FormularioIam.PIN) }, enabled = !estado.cargando) { Text("Cambiar PIN") }
                    TextButton(onClick = { confirmar = SolicitudIam.Exportar(p.id) }, enabled = !estado.cargando) { Text("Solicitar mis datos") }
                    TextButton(onClick = { confirmar = SolicitudIam.Eliminar(p.id) }, enabled = !estado.cargando) { Text("Solicitar eliminación") }
                }
            } }
            if (rol == RolAdulto.FAMILIAR && estado.perfiles.any { it.estado == "ACTIVO" }) {
                // Cómo entra el niño: celular vinculado + avatar + PIN.
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("📱 ¿Cómo entra a leer?", style = MaterialTheme.typography.titleMedium)
                        Text("Si tiene usuario y contraseña, entra con ellos en «Estudiante». Si tiene perfil con PIN:")
                        if (!vinculado) {
                            Text("1. Toca «Vincular este celular» (una sola vez; dura 30 días).")
                            Text("2. Toca «Que entre a leer ahora»: tu sesión se cierra y tu hijo o hija elige su avatar y escribe su PIN.")
                            Button(onClick = { vinculando = true; onEnviar(SolicitudIam.VincularDispositivo) }, enabled = !estado.cargando,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("📱 Vincular este celular") }
                        } else {
                            Text("✅ Celular vinculado. Ya puede entrar con su avatar y su PIN.")
                            Button(onClick = onLeerEnCasa, enabled = !estado.cargando,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("🏠 Que entre a leer ahora") }
                        }
                    }
                }
            }
            Button(onClick = { abrir(FormularioIam.PERFIL) }, enabled = !estado.cargando && estado.consentimientos.any { !it.revocado }) { Text("Crear perfil") }
            if (rol == RolAdulto.FAMILIAR) panelAsistente()
            Text("Consentimientos", style = MaterialTheme.typography.titleLarge)
            if (estado.consentimientos.isEmpty()) Text("Registra una autorización antes de crear perfiles.")
            estado.consentimientos.forEach { c -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                Text("${c.tipo.lowercase()} · ${c.version} · ${c.id.takeLast(6)}")
                Text(if (c.revocado) "Revocado" else "Vigente")
                if (!c.revocado) TextButton(onClick = { confirmar = SolicitudIam.Revocar(c.id) }, enabled = !estado.cargando) { Text("Revocar autorización") }
            } } }
            OutlinedButton(onClick = { abrir(FormularioIam.CONSENTIMIENTO) }, enabled = !estado.cargando) { Text("Registrar autorización") }
            OutlinedButton(onClick = { abrir(FormularioIam.MFA) }, enabled = !estado.cargando) { Text("Configurar autenticador") }
            OutlinedButton(onClick = { onEnviar(SolicitudIam.ConsultarSolicitudes) }, enabled = !estado.cargando) { Text("Solicitudes y descargas") }
            estado.solicitudes.forEach { solicitud -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                Text("${solicitud.tipo.lowercase()} · ${solicitud.id.takeLast(6)}")
                Text(solicitud.estado.lowercase().replace('_', ' '))
                listOf("Descargar JSON" to solicitud.jsonUrl, "Descargar PDF" to solicitud.pdfUrl).forEach { (etiqueta, url) ->
                    if (url != null) TextButton(onClick = { errorDescarga = runCatching { uriHandler.openUri(url) }.isFailure }) { Text(etiqueta) }
                }
                if (solicitud.pdfUrl != null) Text("Enlaces privados válidos durante 72 horas desde la generación.")
            } } }
            if (errorDescarga) Text("No se pudo abrir la descarga. Revisa que haya un navegador disponible.")
            if (rol == RolAdulto.FAMILIAR) {
                OutlinedButton(onClick = { abrir(FormularioIam.VINCULAR_CUENTA) }, enabled = !estado.cargando) { Text("Vincular una cuenta de estudiante") }
                OutlinedButton(onClick = { onEnviar(SolicitudIam.VincularDispositivo) }, enabled = !estado.cargando) { Text("Vincular este celular para leer en casa") }
                TextButton(onClick = { onEnviar(SolicitudIam.DesvincularDispositivo) }, enabled = !estado.cargando) { Text("Quitar vinculación de esta aplicación") }
            }
        }
    }
    confirmar?.let { accion -> AlertDialog(onDismissRequest = { confirmar = null },
        title = { Text("Confirmar solicitud") }, text = { Text(when (accion) {
            is SolicitudIam.Revocar -> "Se bloqueará el acceso de los perfiles asociados a esta autorización."
            is SolicitudIam.Eliminar -> "El perfil dejará de acceder. Sus datos quedarán pendientes de eliminación por el servicio."
            else -> "Se registrará una solicitud de exportación. El archivo requiere procesamiento y no estará disponible de inmediato."
        }) }, confirmButton = { TextButton(onClick = { confirmar = null; onEnviar(accion) }) { Text("Confirmar") } },
        dismissButton = { TextButton(onClick = { confirmar = null }) { Text("Cancelar") } }) }
}
