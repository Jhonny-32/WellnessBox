package org.wellnessbox.project.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val ColorAvatarBg     = Color(0xFF8B6040)
private val ColorEditBadge    = Color(0xFFF0F0F0)
private val ColorLabelText    = Color(0xFF999999)

private fun getInitials(name: String): String =
    name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { "?" }

@Composable
fun ProfileTab(
    modifier: Modifier = Modifier,
    onLogoutClick: () -> Unit = {}
) {
    val viewModel: ProfileViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val profile = uiState.profile

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColorBackground)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        WellnessTopBar()

        Spacer(Modifier.height(12.dp))

        // Avatar
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(ColorAvatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = getInitials(profile.fullName),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(ColorEditBadge)
                    .clickable {},
                contentAlignment = Alignment.Center
            ) {
                Text("✎", fontSize = 14.sp, color = ColorBodyText)
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = profile.fullName.ifEmpty { "Usuario" },
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = ColorBodyText
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = profile.email.ifEmpty { "" },
            fontSize = 13.sp,
            color = ColorMuted
        )

        Spacer(Modifier.height(24.dp))

        // Ver datos card
        ProfileCard(
            title = "Ver datos",
            modifier = Modifier.padding(horizontal = 20.dp),
            onArrowClick = {}
        ) {
            ProfileDataRow(
                label = "OCCUPATION",
                value = profile.occupation.ifEmpty { "—" }
            )
            Spacer(Modifier.height(10.dp))
            ProfileDataRow(
                label = "WELLNESS GOAL",
                value = profile.wellnessGoal.ifEmpty { "—" }
            )
        }

        Spacer(Modifier.height(12.dp))

        // Editar preferencias card
        ProfileCard(
            title = "Editar preferencias",
            modifier = Modifier.padding(horizontal = 20.dp),
            onArrowClick = {}
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Modo Focus", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ColorBodyText)
                    Spacer(Modifier.height(2.dp))
                    Text("Silent notifications during work", fontSize = 12.sp, color = ColorMuted)
                }
                Switch(
                    checked = profile.focusModeEnabled,
                    onCheckedChange = { viewModel.updateFocusMode(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = ColorDarkGreen,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFCCCCCC)
                    )
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Cerrar sesión button
        Button(
            onClick = { viewModel.signOut(onLogoutClick) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ColorBrown,
                contentColor = Color.White
            )
        ) {
            Text("↪  Cerrar sesión", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(32.dp))
    }
}

// ── Profile Card ──────────────────────────────────────────────────────────────

@Composable
private fun ProfileCard(
    title: String,
    modifier: Modifier = Modifier,
    onArrowClick: () -> Unit = {},
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ColorCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⚙  $title",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ColorBodyText,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = ">",
                    fontSize = 18.sp,
                    color = ColorMuted,
                    modifier = Modifier.clickable(onClick = onArrowClick)
                )
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = ColorDivider)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

// ── Profile data row ──────────────────────────────────────────────────────────

@Composable
private fun ProfileDataRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = ColorLabelText,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(3.dp))
        Text(value, fontSize = 14.sp, color = ColorBodyText)
    }
}
