package org.wellnessbox.project.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import coil3.compose.AsyncImage
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.wellnessbox.project.data.activities.Ejercicio

// Desplaza el elemento Xdp hacia arriba y reporta esa altura menor al padre,
// logrando el efecto de superposición sobre el hero sin hackear el layout.
private fun Modifier.overlapTop(amount: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val amountPx = amount.roundToPx()
    layout(placeable.width, (placeable.height - amountPx).coerceAtLeast(0)) {
        placeable.placeRelative(0, -amountPx)
    }
}

@Composable
fun EjercicioDetalleScreen(
    ejercicio: Ejercicio,
    onBack: () -> Unit,
    onIniciarPausa: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(BgCanvas)) {

        // ── Contenido scrollable ──────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Espacio para la TopAppBar superpuesta
            Spacer(Modifier.height(56.dp))

            // Hero image
            Box(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = ejercicio.image,
                    contentDescription = ejercicio.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .background(ColorSurfaceContainerLow)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, BgCanvas))
                        )
                )
            }

            // Tarjeta de info superpuesta al hero
            Card(
                modifier = Modifier
                    .overlapTop(32.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ColorSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = ejercicio.title,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorOnSurface,
                        lineHeight = 36.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("🧍", fontSize = 16.sp)
                        Text(
                            text = "Zona: ${ejercicio.bodyPart.replaceFirstChar { it.uppercase() }}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ColorSecondary
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DetalleChip(icono = "⏱", texto = ejercicio.duration)
                        DetalleChip(icono = "⚡", texto = ejercicio.difficulty)
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // Instrucciones paso a paso
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Instrucciones",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorOnSurface
                )
                ejercicio.instructions.forEachIndexed { index, paso ->
                    PasoItem(numero = index + 1, texto = paso)
                }
            }

            // Tarjeta de tip / descripción
            if (ejercicio.description.isNotBlank()) {
                Spacer(Modifier.height(32.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ColorMint.copy(alpha = 0.08f))
                        .border(1.dp, ColorPrimary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("💡", fontSize = 20.sp)
                        Text(
                            text = "\"${ejercicio.description}\"",
                            fontSize = 16.sp,
                            fontStyle = FontStyle.Italic,
                            color = ColorOnSurface,
                            lineHeight = 24.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Espacio para el botón fijo inferior
            Spacer(Modifier.height(96.dp))
        }

        // ── TopAppBar fija (superpuesta) ──────────────────────────────────────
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
                text = "Detalle",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorPrimary
            )
            Text("♡", fontSize = 22.sp, color = ColorPrimary)
        }

        // ── Botón CTA fijo inferior ───────────────────────────────────────────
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
                    .background(ColorPrimary)
                    .clickable { onIniciarPausa() }
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("▶", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Iniciar pausa",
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
private fun DetalleChip(icono: String, texto: String) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(ColorSurfaceContainerLow)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(icono, fontSize = 14.sp)
        Text(
            text = texto,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = ColorOnSurfaceVariant
        )
    }
}

@Composable
private fun PasoItem(numero: Int, texto: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ColorSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(ColorPrimary, ColorMint))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = numero.toString(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Text(
                text = texto,
                fontSize = 16.sp,
                color = ColorOnSurfaceVariant,
                lineHeight = 24.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
