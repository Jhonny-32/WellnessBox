package org.wellnessbox.project.ui.screens.main

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import org.wellnessbox.project.data.activities.Activity

private val ColorFeaturedOverlay  = Color(0xFF1A3A2A)
private val ColorRecommendedBadge = Color(0xFF3DC87A)
private val ColorStartLink        = Color(0xFF4255D8)
private val ColorDurationPill     = Color(0xFFEEEEEE)

@Composable
fun ActivitiesTab(modifier: Modifier = Modifier) {
    val viewModel: ActivitiesViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val listActivities = uiState.activities.filter { it.id != uiState.recommended?.id }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColorBackground)
            .verticalScroll(rememberScrollState())
    ) {
        WellnessTopBar(showBackArrow = true)

        Spacer(Modifier.height(4.dp))

        // Header
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = "Actividades Diarias",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = ColorBodyText
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Descubre sesiones diseñadas para mejorar tu claridad mental.",
                fontSize = 14.sp,
                color = ColorMuted
            )
        }

        Spacer(Modifier.height(16.dp))

        // Filter chips — "All Sessions" + dynamic categories from Firebase
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val allChips = listOf("All Sessions") + uiState.categories
            allChips.forEach { chip ->
                FilterChip(
                    selected = uiState.selectedCategory == chip,
                    onClick = { viewModel.selectCategory(chip) },
                    label = { Text(chip, fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ColorDarkGreen,
                        selectedLabelColor = Color.White,
                        containerColor = ColorCard,
                        labelColor = ColorBodyText
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = uiState.selectedCategory == chip,
                        borderColor = ColorDivider,
                        selectedBorderColor = Color.Transparent
                    )
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Duration filter
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Duración:",
                fontSize = 11.sp,
                color = ColorMuted,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(ColorDurationPill)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text("Any length ↓", fontSize = 13.sp, color = ColorBodyText)
            }
        }

        Spacer(Modifier.height(16.dp))

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ColorDarkGreen)
            }
        } else if (uiState.error != null) {
            Text(
                text = "Error: ${uiState.error}",
                color = Color(0xFFCC0000),
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        } else {
            // Featured recommended card
            FeaturedActivityCard(
                activity = uiState.recommended,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(Modifier.height(16.dp))

            // Activity list
            listActivities.forEach { activity ->
                ActivityListItem(
                    icon = activity.icon,
                    title = activity.title,
                    description = activity.description,
                    duration = "${activity.durationMin} min",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

// ── Featured card ─────────────────────────────────────────────────────────────

@Composable
private fun FeaturedActivityCard(activity: Activity?, modifier: Modifier = Modifier) {
    val isImageUrl = activity?.icon?.startsWith("http") == true

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        if (isImageUrl) {
            AsyncImage(
                model = activity?.icon,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isImageUrl) {
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xDD1A3A2A))
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF4A7A6A), ColorFeaturedOverlay)
                        )
                    }
                )
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(20.dp))
                    .background(ColorRecommendedBadge)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Recommended",
                    fontSize = 11.sp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(
                    text = activity?.title ?: "—",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⏱", fontSize = 12.sp, color = Color.White)
                        Spacer(Modifier.width(4.dp))
                        Text("${activity?.durationMin ?: "—"} min", fontSize = 12.sp, color = Color.White)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⚡", fontSize = 12.sp, color = Color.White)
                        Spacer(Modifier.width(4.dp))
                        Text(activity?.difficulty ?: "—", fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

// ── Activity list item ────────────────────────────────────────────────────────

@Composable
private fun ActivityListItem(
    icon: String,
    title: String,
    description: String,
    duration: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ColorCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ColorBackground),
                contentAlignment = Alignment.Center
            ) {
                if (icon.startsWith("http")) {
                    AsyncImage(
                        model = icon,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(icon, fontSize = 20.sp)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorBodyText
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = ColorMuted,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⏱", fontSize = 12.sp, color = ColorMuted)
                    Spacer(Modifier.width(4.dp))
                    Text(duration, fontSize = 12.sp, color = ColorMuted)
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "START >",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ColorStartLink
                    )
                }
            }
        }
    }
}
