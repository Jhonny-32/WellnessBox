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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PauseSessionScreen(
    viewModel: PauseSessionViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isCompleted) {
        SessionCompletedScreen(onBack = onBack)
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BgCanvas)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(56.dp))

            // Título
            uiState.ejercicio?.let { ej ->
                Text(
                    text = ej.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorOnSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = ej.bodyPart.replaceFirstChar { it.uppercase() },
                    fontSize = 14.sp,
                    color = ColorSecondary
                )
            }

            Spacer(Modifier.height(32.dp))

            // Timer circular
            Box(
                modifier = Modifier.size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { uiState.progress },
                    modifier = Modifier.fillMaxSize(),
                    color = ColorMint,
                    trackColor = ColorSurfaceContainerLow,
                    strokeWidth = 14.dp,
                    strokeCap = StrokeCap.Round
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = uiState.timerText,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ColorOnSurface
                    )
                    Text(
                        text = "restante",
                        fontSize = 14.sp,
                        color = ColorTextMuted
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // Paso actual
            val instrucciones = uiState.ejercicio?.instructions ?: emptyList()
            if (instrucciones.isNotEmpty()) {
                val pasoIdx = uiState.pasoActual.coerceIn(0, instrucciones.lastIndex)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ColorSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(ColorPrimary, ColorMint))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${pasoIdx + 1}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "Paso ${pasoIdx + 1} de ${instrucciones.size}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ColorSecondary,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = instrucciones[pasoIdx],
                            fontSize = 17.sp,
                            color = ColorOnSurface,
                            lineHeight = 26.sp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Navegación entre pasos
                if (instrucciones.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Indicadores de paso
                        instrucciones.forEachIndexed { idx, _ ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (idx == pasoIdx) ColorMint else ColorSurfaceContainerLow
                                    )
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (pasoIdx < instrucciones.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ColorSurfaceContainerLow)
                                .clickable { viewModel.nextStep() }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Siguiente paso →",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ColorPrimary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(96.dp))
        }

        // TopAppBar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(BgCanvas.copy(alpha = 0.95f))
                .padding(horizontal = 20.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "←",
                fontSize = 22.sp,
                color = ColorPrimary,
                modifier = Modifier.clickable { onBack() }
            )
            Text(
                text = "Sesión activa",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorPrimary
            )
            Text(
                text = "Saltar",
                fontSize = 14.sp,
                color = ColorSecondary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { viewModel.skip() }
            )
        }

        // Botón completar fijo inferior
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, BgCanvas.copy(alpha = 0.9f), BgCanvas)
                    )
                )
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(ColorMint)
                    .clickable { viewModel.completeSession() }
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "✓  Completar pausa",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionCompletedScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCanvas),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 40.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(ColorPrimary, ColorMint))),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", fontSize = 48.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "¡Pausa completada!",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ColorOnSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Excelente trabajo. Tu sesión ha sido guardada.",
                fontSize = 16.sp,
                color = ColorTextMuted,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(ColorMint)
                    .clickable { onBack() }
                    .padding(vertical = 16.dp)
                    .border(0.dp, Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Volver a la biblioteca",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
