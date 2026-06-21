package org.wellnessbox.project.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import org.wellnessbox.project.data.activities.Ejercicio

@Composable
fun BibliotecaTab(modifier: Modifier = Modifier) {
    val viewModel: ActivitiesViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // 3er nivel: sesión activa
    val sessionEjercicio = uiState.sessionEjercicio
    if (sessionEjercicio != null) {
        val pauseVm: PauseSessionViewModel = viewModel(
            key = "pause_${sessionEjercicio.id}",
            factory = viewModelFactory {
                initializer { PauseSessionViewModel(sessionEjercicio) }
            }
        )
        PauseSessionScreen(
            viewModel = pauseVm,
            onBack = { viewModel.endSession() },
            modifier = modifier
        )
        return
    }

    // 2do nivel: detalle del ejercicio
    val selectedEjercicio = uiState.selectedEjercicio
    if (selectedEjercicio != null) {
        EjercicioDetalleScreen(
            ejercicio = selectedEjercicio,
            onBack = { viewModel.clearSelection() },
            onIniciarPausa = { viewModel.startSession(selectedEjercicio) },
            modifier = modifier
        )
        return
    }

    val filtros = listOf("Todas") + uiState.bodyParts

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgCanvas)
            .verticalScroll(rememberScrollState())
    ) {
        BibliotecaTopBar()

        // Filter chips: "Todas" + partes del cuerpo desde Firebase
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            filtros.forEach { filtro ->
                val selected = filtro == uiState.selectedBodyPart
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) ColorMint else ColorSurfaceContainerHighest)
                        .clickable { viewModel.selectBodyPart(filtro) }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = filtro.replaceFirstChar { it.uppercase() },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) Color.White else ColorSecondary
                    )
                }
            }
        }

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ColorMint)
                }
            }
            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.error ?: "Error desconocido",
                        fontSize = 12.sp,
                        color = ColorTextMuted,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
            else -> {
                val recomendados = uiState.recomendados

                Spacer(Modifier.height(16.dp))

                // Recomendados section
                if (recomendados.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recomendados para ti",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorOnSurface
                        )
                        Text(
                            text = "Ver más",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ColorPrimary
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        recomendados.forEach { ejercicio ->
                            RecomendadoCard(
                                titulo = ejercicio.title,
                                categoria = ejercicio.bodyPart.replaceFirstChar { it.uppercase() },
                                duracion = ejercicio.duration,
                                dificultad = ejercicio.difficulty,
                                imageUrl = ejercicio.image,
                                badgeText = ejercicio.difficulty,
                                badgeColor = ColorStreakOrange,
                                onClick = { viewModel.selectEjercicio(ejercicio) }
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }

                // Exercise categories
                if (uiState.filteredEjercicios.isNotEmpty()) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Text(
                            text = "Categorías de Ejercicios",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorOnSurface
                        )
                        uiState.filteredEjercicios.forEach { (bodyPart, ejercicios) ->
                            EjercicioCategoria(
                                nombre = bodyPart.replaceFirstChar { it.uppercase() },
                                ejercicios = ejercicios,
                                onEjercicioClick = { viewModel.selectEjercicio(it) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun BibliotecaTopBar() {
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
                text = "Biblioteca de pausas",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorPrimary
            )
        }
        Text("🔍", fontSize = 20.sp)
    }
}

@Composable
private fun RecomendadoCard(
    titulo: String,
    categoria: String,
    duracion: String,
    dificultad: String,
    imageUrl: String,
    badgeText: String,
    badgeColor: Color,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .width(280.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ColorSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            // Imagen del ejercicio con badge superpuesto
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(ColorSurfaceContainerLow)
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = titulo,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.9f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = categoria.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorSecondary,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = titulo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorOnSurface
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("⏱ $duracion", fontSize = 14.sp, color = ColorTextMuted)
                    Text("⚡ $dificultad", fontSize = 14.sp, color = ColorTextMuted)
                }
            }
        }
    }
}

@Composable
private fun EjercicioCategoria(
    nombre: String,
    ejercicios: List<Ejercicio>,
    onEjercicioClick: (Ejercicio) -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(24.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(ColorMint)
            )
            Text(
                text = nombre,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = ColorSecondary
            )
        }
        ejercicios.forEach { ejercicio ->
            EjercicioItem(
                ejercicio = ejercicio,
                onClick = { onEjercicioClick(ejercicio) }
            )
        }
    }
}

@Composable
private fun EjercicioItem(
    ejercicio: Ejercicio,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ColorSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                    .size(48.dp)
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
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("⏱ ${ejercicio.duration}", fontSize = 12.sp, color = ColorTextMuted)
                    Text("⚡ ${ejercicio.difficulty}", fontSize = 12.sp, color = ColorTextMuted)
                }
            }
            Text("›", fontSize = 20.sp, color = ColorOutlineVariant)
        }
    }
}
