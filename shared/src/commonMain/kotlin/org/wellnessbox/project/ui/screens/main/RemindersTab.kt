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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Reminder(
    val icon: String,
    val title: String,
    val frequency: String,
    val enabled: Boolean
)

private val initialReminders = listOf(
    Reminder("🧘", "Mindful Breathing", "Daily at 09:00 AM", true),
    Reminder("💧", "Hydration Break", "Every 2 hours", true),
    Reminder("✕", "Evening Stretch", "Mon, Wed, Fri at 06:00 PM", false),
    Reminder("📖", "Reflection Log", "Daily at 09:30 PM", true)
)

@Composable
fun RemindersTab(modifier: Modifier = Modifier) {
    val reminders = remember { mutableStateListOf(*initialReminders.toTypedArray()) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ColorBackground)
                .verticalScroll(rememberScrollState())
        ) {
            WellnessTopBar()

            Spacer(Modifier.height(4.dp))

            // Header
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Tus Recordatorios",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorBodyText
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Mantente fiel a tus propósitos diarios.",
                    fontSize = 14.sp,
                    color = ColorMuted
                )
            }

            Spacer(Modifier.height(20.dp))

            // Stats cards row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatsCard(
                    icon = "🔔",
                    topLabel = "Activo ahora",
                    value = "${reminders.count { it.enabled }} Reminders",
                    bgColor = ColorSalmon,
                    valueColor = ColorBrown,
                    modifier = Modifier.weight(1f)
                )
                StatsCard(
                    icon = "✓✓",
                    topLabel = "Finalizado hoy",
                    value = "12 Tareas",
                    bgColor = Color(0xFFF0F0F0),
                    valueColor = ColorBodyText,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))

            // Reminder list
            reminders.forEachIndexed { index, reminder ->
                ReminderItem(
                    reminder = reminder,
                    onToggle = { enabled ->
                        reminders[index] = reminder.copy(enabled = enabled)
                    },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(80.dp))
        }

        FloatingActionButton(
            onClick = {},
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp),
            containerColor = ColorBrown,
            shape = CircleShape
        ) {
            Text("+", fontSize = 24.sp, color = Color.White, fontWeight = FontWeight.Light)
        }
    }
}

// ── Stats card ────────────────────────────────────────────────────────────────

@Composable
private fun StatsCard(
    icon: String,
    topLabel: String,
    value: String,
    bgColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .padding(16.dp)
    ) {
        Column {
            Text(icon, fontSize = 20.sp)
            Spacer(Modifier.height(6.dp))
            Text(topLabel, fontSize = 11.sp, color = valueColor.copy(alpha = 0.7f))
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}

// ── Reminder item ─────────────────────────────────────────────────────────────

@Composable
private fun ReminderItem(
    reminder: Reminder,
    onToggle: (Boolean) -> Unit,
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
                    .clip(CircleShape)
                    .background(if (reminder.enabled) Color(0xFFF0F4F0) else Color(0xFFF0F0F0)),
                contentAlignment = Alignment.Center
            ) {
                Text(reminder.icon, fontSize = 18.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reminder.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorBodyText
                )
                Spacer(Modifier.height(2.dp))
                Text(reminder.frequency, fontSize = 12.sp, color = ColorMuted)
            }
            Switch(
                checked = reminder.enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = ColorDarkGreen,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFFCCCCCC)
                )
            )
        }
    }
}
