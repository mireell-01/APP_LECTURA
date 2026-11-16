package com.lectoaventura.presentation.features.iam.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pie de las pantallas de acceso: una frase y los cinco mundos, para llenar la pantalla con algo amable. */
@Composable
internal fun PieAcceso(frase: String) {
    Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 18.dp, top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("🧭", "🔍", "🔭", "💡", "👑").forEach { Text(it, fontSize = 24.sp) }
        }
        Text(frase, color = Color(0xFF6E5F96), fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
