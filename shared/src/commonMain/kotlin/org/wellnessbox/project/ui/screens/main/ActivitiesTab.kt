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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ColorFeaturedOverlay  = Color(0xFF1A3A2A)
private val ColorRecommendedBadge = Color(0xFF3DC87A)
private val ColorStartLink        = Color(0xFF4255D8)
private val ColorDurationPill     = Color(0xFFEEEEEE)

private val activityFilters = listOf("All Sessions", "Focus", "Relaxation", "Physical")

@Composable
fun ActivitiesTab(modifier: Modifier = Modifier) {
    var selectedFilter by remember { mutableStateOf("All Sessions") }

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
                text = "Daily Activities",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = ColorBodyText
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Discover sessions designed for your mental clarity.",
                fontSize = 14.sp,
                color = ColorMuted
            )
        }

        Spacer(Modifier.height(16.dp))

        // Filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            activityFilters.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter, fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ColorDarkGreen,
                        selectedLabelColor = Color.White,
                        containerColor = ColorCard,
                        labelColor = ColorBodyText
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedFilter == filter,
                        borderColor = ColorDivider,
                        selectedBorderColor = Color.Transparent
                    )
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Duration filter
        Row(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text("DURATION:", fontSize = 11.sp, color = ColorMuted, letterSpacing = 1.sp,
                modifier = Modifier.align(Alignment.CenterVertically))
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

        // Featured card
        FeaturedActivityCard(modifier = Modifier.padding(horizontal = 20.dp))

        Spacer(Modifier.height(16.dp))

        // Activity list items
        ActivityListItem(
            icon = "🧘",
            title = "Breath Meditation",
            description = "A calming sequence to reset your nervous system.",
            duration = "5 min",
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(12.dp))

        ActivityListItem(
            icon = "🌬",
            title = "Morning Flow",
            description = "Energize your body and mind with gentle movement.",
            duration = "10 min",
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(32.dp))
    }
}

// ── Featured card ─────────────────────────────────────────────────────────────

@Composable
private fun FeaturedActivityCard(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF4A7A6A), ColorFeaturedOverlay)
                )
            )
            .padding(16.dp)
    ) {
        // Recommended badge
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .clip(RoundedCornerShape(20.dp))
                .background(ColorRecommendedBadge)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text("Recommended", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
        }

        // Content at bottom
        Column(modifier = Modifier.align(Alignment.BottomStart)) {
            Text(
                text = "Deep Focus Flow",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⏱", fontSize = 12.sp, color = Color.White)
                    Spacer(Modifier.width(4.dp))
                    Text("15 min", fontSize = 12.sp, color = Color.White)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⚡", fontSize = 12.sp, color = Color.White)
                    Spacer(Modifier.width(4.dp))
                    Text("Moderate", fontSize = 12.sp, color = Color.White)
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
                Text(icon, fontSize = 20.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = ColorBodyText)
                Spacer(Modifier.height(4.dp))
                Text(description, fontSize = 13.sp, color = ColorMuted, lineHeight = 18.sp)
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
