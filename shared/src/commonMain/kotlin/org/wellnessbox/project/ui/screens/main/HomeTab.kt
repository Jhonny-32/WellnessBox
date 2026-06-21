package org.wellnessbox.project.ui.screens.main

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import org.wellnessbox.project.data.activities.Ejercicio

@Composable
fun HomeTab(
    modifier: Modifier = Modifier,
    onNavigateToTab: (BottomNavTab) -> Unit = {}
) {
    val viewModel: HomeViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Comparte instancia con la Biblioteca (mismo ViewModelStore de la Activity), para
    // poder abrir un ejercicio recomendado desde Inicio.
    val activitiesVm: ActivitiesViewModel = viewModel()

    val abrirEjercicio: (Ejercicio) -> Unit = { ejercicio ->
        activitiesVm.selectEjercicio(ejercicio)
        onNavigateToTab(BottomNavTab.LIBRARY)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgCanvas)
            .verticalScroll(rememberScrollState())
    ) {
        WellnessTopBar()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            GreetingSection(
                userName = uiState.userName,
                streakDias = uiState.streakDias
            )
            if (uiState.nextBreakLabel.isNotBlank()) {
                NextBreakBanner(texto = uiState.nextBreakLabel)
            }
            ProgressCenterSection(
                pausasHoy = uiState.pausasHoy,
                pausasObjetivo = uiState.pausasObjetivo,
                onIniciarPausa = {
                    // Rota: cada clic abre un ejercicio distinto de tus zonas.
                    viewModel.nextRecomendado()
                        ?.let { abrirEjercicio(it) }
                        ?: onNavigateToTab(BottomNavTab.LIBRARY)
                }
            )
            if (uiState.recomendados.isNotEmpty()) {
                RecomendadosSection(
                    recomendados = uiState.recomendados,
                    onEjercicioClick = abrirEjercicio,
                    onVerMas = { onNavigateToTab(BottomNavTab.LIBRARY) }
                )
            }
            StatusCardsSection(
                nivelLabel = uiState.nivelLabel,
                nivelProgress = uiState.nivelProgress
            )
            QuickAccessSection(
                onEstadisticas = { onNavigateToTab(BottomNavTab.STATS) },
                onBiblioteca = { onNavigateToTab(BottomNavTab.LIBRARY) }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ── Próxima pausa ─────────────────────────────────────────────────────────────

@Composable
private fun NextBreakBanner(texto: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ColorMint.copy(alpha = 0.10f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("⏰", fontSize = 18.sp)
        Text(
            text = texto,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = ColorPrimary
        )
    }
}

// ── Recomendados para ti ──────────────────────────────────────────────────────

@Composable
private fun RecomendadosSection(
    recomendados: List<Ejercicio>,
    onEjercicioClick: (Ejercicio) -> Unit,
    onVerMas: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recomendado para ti",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorOnSurface
            )
            Text(
                text = "Ver más",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorPrimary,
                modifier = Modifier.clickable(onClick = onVerMas)
            )
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            recomendados.forEach { ejercicio ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = ColorSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    onClick = { onEjercicioClick(ejercicio) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AsyncImage(
                            model = ejercicio.image,
                            contentDescription = ejercicio.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ColorSurfaceContainerLow)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ejercicio.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ColorOnSurface
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${ejercicio.bodyPart.replaceFirstChar { it.uppercase() }} · ⏱ ${ejercicio.duration}",
                                fontSize = 12.sp,
                                color = ColorTextMuted
                            )
                        }
                        Text("›", fontSize = 20.sp, color = ColorOutlineVariant)
                    }
                }
            }
        }
    }
}

// ── Greeting + Streak ─────────────────────────────────────────────────────────

@Composable
private fun GreetingSection(userName: String, streakDias: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column {
            Text(
                text = "Hola, $userName 👋",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = ColorOnSurface,
                lineHeight = 36.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "¡Sigue así hoy!",
                fontSize = 16.sp,
                color = ColorTextMuted
            )
        }
        Row(
            modifier = Modifier
                .shadow(2.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(ColorSurface)
                .border(1.dp, ColorSurfaceContainer, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("🔥", fontSize = 18.sp)
            Text(
                text = "Racha: $streakDias ${if (streakDias == 1) "día" else "días"}",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorOnSurface
            )
        }
    }
}

// ── Circular Progress + CTA ───────────────────────────────────────────────────

@Composable
private fun ProgressCenterSection(
    pausasHoy: Int,
    pausasObjetivo: Int,
    onIniciarPausa: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier.size(256.dp),
            contentAlignment = Alignment.Center
        ) {
            RingProgress(
                completadas = pausasHoy,
                meta = pausasObjetivo,
                modifier = Modifier.fillMaxSize()
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$pausasHoy de $pausasObjetivo",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ColorOnSurface
                )
                Text(
                    text = "pausas completadas",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorTextMuted
                )
            }
        }

        PrimaryPillButton(
            texto = "▶  Iniciar pausa ahora",
            onClick = onIniciarPausa
        )
    }
}

// ── Status Cards ──────────────────────────────────────────────────────────────

@Composable
private fun StatusCardsSection(nivelLabel: String, nivelProgress: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // XP Level bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = ColorSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = nivelLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorOnSurface
                    )
                    Text(
                        text = "${(nivelProgress * 100).toInt()}%",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorPrimary
                    )
                }
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { nivelProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = ColorPrimary,
                    trackColor = ColorSurfaceContainerLow
                )
            }
        }
    }
}

// ── Quick Access ──────────────────────────────────────────────────────────────

@Composable
private fun QuickAccessSection(
    onEstadisticas: () -> Unit = {},
    onBiblioteca: () -> Unit = {}
) {
    Column {
        Text(
            text = "Accesos rápidos",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = ColorOnSurface
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickAccessButton(icon = "📊", label = "Estadísticas", modifier = Modifier.weight(1f), onClick = onEstadisticas)
            QuickAccessButton(icon = "📚", label = "Biblioteca", modifier = Modifier.weight(1f), onClick = onBiblioteca)
            QuickAccessButton(icon = "🏆", label = "Logros", modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuickAccessButton(
    icon: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ColorSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(icon, fontSize = 24.sp)
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ColorOnSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ── RingProgress (reusable) ───────────────────────────────────────────────────

@Composable
internal fun RingProgress(
    completadas: Int,
    meta: Int,
    modifier: Modifier = Modifier
) {
    val progress = if (meta > 0) completadas.toFloat() / meta.toFloat() else 0f
    Canvas(modifier = modifier) {
        val strokePx = 42f
        val radius = (size.minDimension / 2f) - (strokePx / 2f)
        val topLeft = Offset(center.x - radius, center.y - radius)
        val arcSize = Size(radius * 2f, radius * 2f)

        drawArc(
            color = Color(0xFFE0F0FF),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )
        if (progress > 0f) {
            drawArc(
                color = Color(0xFF2EC4B6),
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
    }
}

// ── PrimaryPillButton (reusable) ──────────────────────────────────────────────

@Composable
internal fun PrimaryPillButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = ColorMint,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = 32.dp)
    ) {
        Text(
            text = texto,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
