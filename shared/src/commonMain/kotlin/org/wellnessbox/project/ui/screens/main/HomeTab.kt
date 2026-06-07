package org.wellnessbox.project.ui.screens.main

import androidx.compose.foundation.background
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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ColorProgressTrack  = Color(0xFFE0E0E0)
private val ColorBannerBg       = Color(0xFF1A4A3A)
private val ColorBannerButton   = Color(0xFF2D6A55)
private val ColorModuleLavBg    = Color(0xFFEAEAF8)
private val ColorModuleLavIcon  = Color(0xFF6B5CE7)
private val ColorModuleMintBg   = Color(0xFFE0F4EC)
private val ColorFab            = Color(0xFF6B5CE7)

@Composable
fun HomeTab(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ColorBackground)
                .verticalScroll(rememberScrollState())
        ) {
            WellnessTopBar()

            Spacer(Modifier.height(4.dp))

            // Greeting
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                Text(
                    text = "Hola, Usuario",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorBodyText
                )
                Text(
                    text = "¿Cómo te sientes hoy para empezar a fluir?",
                    fontSize = 14.sp,
                    color = ColorMuted
                )
            }

            Spacer(Modifier.height(12.dp))

            DailyProgressCard(modifier = Modifier.padding(horizontal = 20.dp))

            Spacer(Modifier.height(16.dp))

            MenteCalmaCard(modifier = Modifier.padding(horizontal = 20.dp))

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Módulos Principales",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = ColorBodyText,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(12.dp))

            ModulesGrid(modifier = Modifier.padding(horizontal = 20.dp))

            Spacer(Modifier.height(80.dp))
        }

        FloatingActionButton(
            onClick = {},
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp),
            containerColor = ColorFab,
            shape = CircleShape
        ) {
            Text("+", fontSize = 24.sp, color = Color.White, fontWeight = FontWeight.Light)
        }
    }
}

// ── Daily Progress Card ───────────────────────────────────────────────────────

@Composable
private fun DailyProgressCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ColorCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "PROGRESO DIARIO",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorMuted,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "85%",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorDarkGreen
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Completado",
                    fontSize = 14.sp,
                    color = ColorMuted,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { 0.85f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = ColorDarkGreen,
                trackColor = ColorProgressTrack
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✓", fontSize = 14.sp, color = ColorDarkGreen)
                    Spacer(Modifier.width(4.dp))
                    Text("12/15 tareas", fontSize = 13.sp, color = ColorMuted)
                }
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⏱", fontSize = 14.sp, color = ColorMuted)
                    Spacer(Modifier.width(4.dp))
                    Text("45m enfoque", fontSize = 13.sp, color = ColorMuted)
                }
            }
        }
    }
}

// ── Mente Calma Banner ────────────────────────────────────────────────────────

@Composable
private fun MenteCalmaCard(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ColorBannerBg)
            .padding(24.dp)
    ) {
        // Watermark icon
        Text(
            text = "⚙",
            fontSize = 80.sp,
            color = Color.White.copy(alpha = 0.08f),
            modifier = Modifier.align(Alignment.CenterEnd)
        )
        Column {
            Text(
                text = "Mente Calma",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Racha de 5 días",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.75f)
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {},
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ColorBannerButton,
                    contentColor = Color.White
                )
            ) {
                Text("Continuar", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// ── Modules Grid ──────────────────────────────────────────────────────────────

@Composable
private fun ModulesGrid(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ModuleCard(
                title = "Actividades",
                icon = "✕",
                bgColor = ColorModuleLavBg,
                iconColor = ColorModuleLavIcon,
                modifier = Modifier.weight(1f)
            )
            ModuleCard(
                title = "Bienestar",
                icon = "🧘",
                bgColor = ColorModuleMintBg,
                iconColor = ColorDarkGreen,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ModuleCard(
                title = "Recordatorios",
                icon = "🔔",
                bgColor = ColorSalmon,
                iconColor = ColorBrown,
                modifier = Modifier.weight(1f)
            )
            ModuleCard(
                title = "Perfil",
                icon = "👤",
                bgColor = Color(0xFFF0F0F0),
                iconColor = ColorBrown,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ModuleCard(
    title: String,
    icon: String,
    bgColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ColorCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 22.sp, color = iconColor)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = iconColor,
                textAlign = TextAlign.Center
            )
        }
    }
}
