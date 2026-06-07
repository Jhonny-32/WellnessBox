package org.wellnessbox.project.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ColorSession1 = Color(0xFF2ECC7A)
private val ColorSession2 = Color(0xFF8B6B40)
private val ColorSession3 = Color(0xFF7B5CE7)

private data class MoodOption(val emoji: String, val label: String)
private data class SessionItem(
    val icon: String,
    val title: String,
    val subtitle: String,
    val percentage: Int,
    val percentageColor: Color
)

private val moodOptions = listOf(
    MoodOption("😊", "Calmado"),
    MoodOption("⚡", "Enérgico"),
    MoodOption("🧘", "En foco"),
    MoodOption("☕", "Cansado")
)

private val sessionHistory = listOf(
    SessionItem("·", "Respiración Guiada", "Ayer • 10 min", 85, ColorSession1),
    SessionItem("🌿", "Mindfulness Lunch", "Lun • 15 min", 92, ColorSession2),
    SessionItem("✦", "Escaneo Corporal", "Dom • 20 min", 78, ColorSession3)
)

@Composable
@Preview
fun WellBeingTab(modifier: Modifier = Modifier) {
    var selectedMood by remember { mutableStateOf(2) } // "En foco" pre-selected

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColorBackground)
            .verticalScroll(rememberScrollState())
    ) {
        WellnessTopBar()

        Spacer(Modifier.height(4.dp))

        // Registro de estado section
        Text(
            text = "Registro de estado",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = ColorBodyText,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(12.dp))

        MoodRegistryCard(
            selectedMood = selectedMood,
            onMoodSelected = { selectedMood = it },
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(24.dp))
        // Historial de sesiones section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Historial de sesiones",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = ColorBodyText,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Ver todo",
                fontSize = 13.sp,
                color = ColorMintAccent,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable {}
            )
        }

        Spacer(Modifier.height(12.dp))

        sessionHistory.forEach { session ->
            SessionHistoryItem(
                session = session,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(24.dp))

        // Gráficas de progreso
        Text(
            text = "Gráficas de progreso",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = ColorBodyText,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(12.dp))

        ProgressChartPlaceholder(modifier = Modifier.padding(horizontal = 20.dp))

        Spacer(Modifier.height(32.dp))
    }
}

// ── Mood Registry Card ────────────────────────────────────────────────────────

@Composable
private fun MoodRegistryCard(
    selectedMood: Int,
    onMoodSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ColorCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "¿Cómo te sientes antes de tu descanso?",
                fontSize = 15.sp,
                color = ColorBodyText,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                moodOptions.forEachIndexed { index, mood ->
                    MoodButton(
                        emoji = mood.emoji,
                        label = mood.label,
                        selected = selectedMood == index,
                        onClick = { onMoodSelected(index) }
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ColorDarkGreen,
                    contentColor = Color.White
                )
            ) {
                Text("Iniciar Sesión de Bienestar", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun MoodButton(
    emoji: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (selected) Color(0xFFE8F4EF) else Color(0xFFF0F0F0))
                .then(
                    if (selected) Modifier.border(2.dp, ColorDarkGreen, CircleShape)
                    else Modifier
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 24.sp)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = if (selected) ColorDarkGreen else ColorMuted,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

// ── Session History Item ──────────────────────────────────────────────────────

@Composable
private fun SessionHistoryItem(
    session: SessionItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ColorCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ColorBackground),
                contentAlignment = Alignment.Center
            ) {
                Text(session.icon, fontSize = 18.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(session.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ColorBodyText)
                Spacer(Modifier.height(2.dp))
                Text(session.subtitle, fontSize = 12.sp, color = ColorMuted)
            }
            Text(
                text = "${session.percentage}%",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = session.percentageColor
            )
        }
    }
}

// ── Progress Chart Placeholder ────────────────────────────────────────────────

@Composable
private fun ProgressChartPlaceholder(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().height(140.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ColorCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("📈  Gráficas de progreso semanal", fontSize = 14.sp, color = ColorMuted)
        }
    }
}
