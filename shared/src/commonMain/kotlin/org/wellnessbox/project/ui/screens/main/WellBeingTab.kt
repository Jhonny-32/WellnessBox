package org.wellnessbox.project.ui.screens.main

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.CircularProgressIndicator
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val defaultBarLabels = listOf("L", "M", "X", "J", "V", "S", "D")

@Composable
fun EstadisticasTab(modifier: Modifier = Modifier) {
    val viewModel: WellBeingViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // 0 = Día, 1 = Semana, 2 = Mes
    var tabSeleccionado by remember { mutableStateOf(1) }

    // El ViewModel está suscrito en vivo a las sesiones; aquí solo le indicamos
    // el periodo seleccionado y recalcula al instante.
    LaunchedEffect(tabSeleccionado) {
        val periodo = when (tabSeleccionado) {
            0 -> StatsPeriod.DAY
            2 -> StatsPeriod.MONTH
            else -> StatsPeriod.WEEK
        }
        viewModel.setPeriod(periodo)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgCanvas)
            .verticalScroll(rememberScrollState())
    ) {
        EstadisticasTopBar()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // Error banner
            if (uiState.error != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFEDED))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "⚠ ${uiState.error}",
                        fontSize = 12.sp,
                        color = Color(0xFFBA1A1A)
                    )
                }
            }

            // Loading
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ColorMint)
                }
            }

            SegmentedControl(
                opciones = listOf("Día", "Semana", "Mes"),
                seleccionado = tabSeleccionado,
                onSeleccion = { tabSeleccionado = it }
            )

            // KPI row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricaCard(
                    titulo = uiState.pausasLabel,
                    valor = "${uiState.pausas}",
                    color = ColorPrimary,
                    modifier = Modifier.weight(1f)
                )
                MetricaCard(
                    titulo = "Cumplimiento",
                    valor = "${uiState.cumplimientoPct}%",
                    color = ColorStreakOrange,
                    modifier = Modifier.weight(1f)
                )
                MetricaCard(
                    titulo = "Tiempo",
                    valor = "${uiState.minutosActivos} min",
                    color = ColorPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            BarChart(
                barData = uiState.barData,
                barLabels = uiState.barLabels.ifEmpty { defaultBarLabels },
                caption = uiState.barCaption
            )

            ZonasTrabajadas(zonas = uiState.zonasTrabajadas, cobertura = uiState.coberturaZonas)

            InsightCard(texto = uiState.insight)

            // Export button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(CircleShape)
                    .border(2.dp, ColorSecondary.copy(alpha = 0.3f), CircleShape)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "📥  Exportar reporte",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorSecondary
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun EstadisticasTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCanvas)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("←", fontSize = 22.sp, color = ColorPrimary)
            Text(
                text = "Tu progreso",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorPrimary
            )
        }
        Text("↑", fontSize = 20.sp, color = ColorPrimary)
    }
}

@Composable
private fun SegmentedControl(
    opciones: List<String>,
    seleccionado: Int,
    onSeleccion: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ColorSurfaceContainer)
            .padding(4.dp)
    ) {
        opciones.forEachIndexed { index, opcion ->
            val isSelected = index == seleccionado
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) ColorMint else Color.Transparent)
                    .clickable { onSeleccion(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = opcion,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) Color.White else ColorTextMuted
                )
            }
        }
    }
}

@Composable
internal fun MetricaCard(
    titulo: String,
    valor: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ColorSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = titulo,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ColorTextMuted,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = valor,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun BarChart(barData: List<Float>, barLabels: List<String>, caption: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ColorSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pausas completadas", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = ColorOnSurface)
                Text(caption, fontSize = 12.sp, color = ColorTextMuted)
            }
            Spacer(Modifier.height(16.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val numBars = barData.size
                val totalWidth = size.width
                val barWidth = totalWidth / (numBars * 2f)
                val spacing = barWidth
                val maxBarHeight = size.height * 0.85f
                val baseY = size.height

                barData.forEachIndexed { index, value ->
                    val x = spacing + index * (barWidth + spacing)
                    val barHeight = maxBarHeight * value
                    val alpha = if (index < numBars - 1) 0.4f else 1f

                    drawRoundRect(
                        color = Color(0xFFE0F0FF),
                        topLeft = Offset(x, baseY - maxBarHeight),
                        size = Size(barWidth, maxBarHeight),
                        cornerRadius = CornerRadius(barWidth / 2f)
                    )
                    if (value > 0f) {
                        drawRoundRect(
                            color = Color(0xFF2EC4B6).copy(alpha = alpha),
                            topLeft = Offset(x, baseY - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(barWidth / 2f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                barLabels.forEach { label ->
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ZonasTrabajadas(zonas: List<Pair<String, Float>>, cobertura: String = "") {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ColorSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Zonas trabajadas", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = ColorOnSurface)
                Spacer(Modifier.height(4.dp))
                if (zonas.isEmpty()) {
                    Text(
                        text = "Completa pausas para ver tus zonas.",
                        fontSize = 13.sp,
                        color = ColorTextMuted
                    )
                } else {
                    Text("Áreas con mayor activación.", fontSize = 13.sp, color = ColorTextMuted)
                    Spacer(Modifier.height(12.dp))
                    zonas.forEach { (zona, intensidad) ->
                        ZonaItem(alpha = intensidad, label = "$zona")
                        Spacer(Modifier.height(6.dp))
                    }
                }
                if (cobertura.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("🎯 $cobertura", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ColorPrimary)
                }
            }
            Spacer(Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .size(width = 80.dp, height = 160.dp)
                    .clip(RoundedCornerShape(40.dp))
                    .background(ColorSurfaceContainerLow),
                contentAlignment = Alignment.Center
            ) {
                Text("🧍", fontSize = 48.sp)
            }
        }
    }
}

@Composable
private fun ZonaItem(alpha: Float, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(ColorMint.copy(alpha = alpha))
        )
        Text(text = label, fontSize = 12.sp, color = ColorOnSurface)
    }
}

@Composable
private fun InsightCard(texto: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ColorMint.copy(alpha = 0.08f))
            .border(1.dp, ColorMint.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ColorMint),
            contentAlignment = Alignment.Center
        ) {
            Text("💡", fontSize = 18.sp)
        }
        Column {
            Text("Dato curioso", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ColorPrimary)
            Spacer(Modifier.height(4.dp))
            Text(
                text = texto,
                fontSize = 13.sp,
                color = ColorOnSurfaceVariant,
                lineHeight = 18.sp
            )
        }
    }
}
