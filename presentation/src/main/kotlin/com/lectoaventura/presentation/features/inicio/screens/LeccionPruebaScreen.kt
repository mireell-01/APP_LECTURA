package com.lectoaventura.presentation.features.inicio.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.lectoaventura.presentation.R
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val InkLesson = Color(0xFF210951)
private val PurpleLesson = Color(0xFF6428F5)
private val PaperLesson = Color(0xFFF0EEFF)

@Composable
internal fun LeccionPruebaScreen(historia: HistoriaPrueba, onCerrar: () -> Unit) {
    val totalPasos = historia.partes.size + historia.preguntas.size
    var paso by remember(historia.id) { mutableIntStateOf(0) }
    var opcionElegida by remember(historia.id) { mutableIntStateOf(-1) }
    var respuestaMostrada by remember(historia.id) { mutableStateOf(false) }
    var respuestaCorrecta by remember(historia.id) { mutableStateOf(false) }
    var aciertos by remember(historia.id) { mutableIntStateOf(0) }
    val terminada = paso >= totalPasos
    val desplazamiento = rememberScrollState()
    LaunchedEffect(historia.id, paso) { desplazamiento.scrollTo(0) }

    BackHandler { onCerrar() }
    Scaffold(containerColor = PaperLesson, contentWindowInsets = WindowInsets(0, 0, 0, 0)) { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).verticalScroll(desplazamiento)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Column(
                Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFF7080FF), Color(0xFF4C22EF), Color(0xFF8353FF))),
                    RoundedCornerShape(27.dp),
                ).padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onCerrar) { Text("‹  Tu camino", color = Color.White) }
                    Spacer(Modifier.weight(1f))
                    Text("AVENTURA", color = Color(0xFFFFD447), fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
                Text(historia.mundo.uppercase(), color = Color(0xFFE5DCFF), fontSize = 12.sp, fontWeight = FontWeight.Black)
                Text(historia.titulo, color = Color.White, fontSize = 27.sp, lineHeight = 31.sp, fontWeight = FontWeight.Black)
                LinearProgressIndicator(
                    progress = { if (terminada) 1f else paso.toFloat() / totalPasos },
                    modifier = Modifier.fillMaxWidth().height(9.dp),
                    color = Color(0xFFFFD447),
                    trackColor = Color.White.copy(alpha = .35f),
                )
            }

            if (terminada) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(2.dp, Color(0xFFDAD1EB)),
                ) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("🌟", fontSize = 48.sp)
                        Text("¡Historia terminada!", color = InkLesson, fontSize = 25.sp, fontWeight = FontWeight.Black)
                        Text("Respondiste bien $aciertos de ${historia.preguntas.size} preguntas.", color = InkLesson, fontSize = 17.sp)
                        Text("¡Buen trabajo! Elige otra aventura cuando quieras seguir leyendo.", color = Color(0xFF8065B0), fontSize = 14.sp)
                        Button(
                            onClick = onCerrar,
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PurpleLesson),
                        ) { Text("Volver al camino", fontWeight = FontWeight.Bold) }
                    }
                }
            } else if (paso < historia.partes.size) {
                if (historia.id == "colibri") {
                    val escenas = listOf(
                        R.drawable.cuento_colibri_escena_1 to "Alma descubre una pluma dorada junto al viejo roble al amanecer.",
                        R.drawable.cuento_colibri_escena_2 to "Alma y su abuelo separan las ramas con cuidado para liberar al colibrí.",
                        R.drawable.cuento_colibri_escena_3 to "El colibrí vuela libre junto a las flores rojas mientras Alma sostiene la pluma.",
                    )
                    escenas.getOrNull(paso)?.let { (imagen, descripcion) ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                        ) {
                            Image(
                                painter = painterResource(imagen),
                                contentDescription = descripcion,
                                modifier = Modifier.fillMaxWidth().aspectRatio(3f / 2f),
                                contentScale = ContentScale.Fit,
                            )
                        }
                    }
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(2.dp, Color(0xFFE2D6FF)),
                ) {
                    Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        Text("📖  LEE CON ATENCIÓN", color = PurpleLesson, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        Text(historia.partes[paso], color = InkLesson, fontSize = 21.sp, lineHeight = 31.sp)
                    }
                }
                Text("Parte ${paso + 1} de ${historia.partes.size}", color = Color(0xFF8065B0), fontWeight = FontWeight.Bold)
                Button(
                    onClick = { paso++ },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PurpleLesson),
                ) { Text(if (paso + 1 == historia.partes.size) "Responder preguntas" else "Seguir leyendo", fontWeight = FontWeight.Black) }
            } else {
                val indicePregunta = paso - historia.partes.size
                val pregunta = historia.preguntas[indicePregunta]
                Text("PREGUNTA ${indicePregunta + 1} DE ${historia.preguntas.size}", color = PurpleLesson, fontSize = 12.sp, fontWeight = FontWeight.Black)
                Text(pregunta.pregunta, color = InkLesson, fontSize = 22.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold)
                pregunta.opciones.forEachIndexed { indice, opcion ->
                    val elegida = opcionElegida == indice
                    val marcadaCorrecta = respuestaMostrada && indice == pregunta.respuesta
                    OutlinedCard(
                        onClick = { if (!respuestaMostrada) opcionElegida = indice },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !respuestaMostrada,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(
                            if (elegida || marcadaCorrecta) 2.dp else 1.dp,
                            when {
                                marcadaCorrecta -> Color(0xFF39A963)
                                elegida && respuestaMostrada -> Color(0xFFD15C67)
                                elegida -> PurpleLesson
                                else -> Color(0xFFE2D6FF)
                            },
                        ),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = when {
                                marcadaCorrecta -> Color(0xFFE8F8EE)
                                elegida && respuestaMostrada -> Color(0xFFFFEFF0)
                                elegida -> Color(0xFFF0EAFE)
                                else -> Color.White
                            },
                        ),
                    ) {
                        Text(opcion, Modifier.fillMaxWidth().padding(17.dp), color = InkLesson, fontSize = 17.sp)
                    }
                }
                if (respuestaMostrada) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = if (respuestaCorrecta) Color(0xFFE8F8EE) else Color(0xFFFFF5DE),
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(if (respuestaCorrecta) "¡Muy bien!" else "Pista para recordar", fontWeight = FontWeight.Black, color = InkLesson)
                            Text(pregunta.explicacion, color = InkLesson, fontSize = 14.sp, lineHeight = 20.sp)
                        }
                    }
                }
                Button(
                    onClick = {
                        if (respuestaMostrada) {
                            paso++
                            opcionElegida = -1
                            respuestaMostrada = false
                        } else if (opcionElegida >= 0) {
                            respuestaCorrecta = opcionElegida == pregunta.respuesta
                            if (respuestaCorrecta) aciertos++
                            respuestaMostrada = true
                        }
                    },
                    enabled = respuestaMostrada || opcionElegida >= 0,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PurpleLesson),
                ) { Text(if (respuestaMostrada) "Continuar" else "Comprobar", fontWeight = FontWeight.Black) }
            }
        }
    }
}
