package org.wellnessbox.project.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Design tokens (Stitch palette) ────────────────────────────────────────────
internal val BgCanvas                     = Color(0xFFF7F9FB)
internal val ColorPrimary                 = Color(0xFF006A62)
internal val ColorMint                    = Color(0xFF2EC4B6)
internal val ColorSecondary               = Color(0xFF436086)
internal val ColorOnSurface               = Color(0xFF0E1D28)
internal val ColorTextMuted               = Color(0xFF5C6B73)
internal val ColorSurface                 = Color(0xFFFFFFFF)
internal val ColorSurfaceContainer        = Color(0xFFE0F0FF)
internal val ColorSurfaceContainerLow     = Color(0xFFEBF5FF)
internal val ColorSurfaceContainerHighest = Color(0xFFD4E4F3)
internal val ColorStreakOrange            = Color(0xFFFF9F1C)
internal val ColorOnSurfaceVariant        = Color(0xFF3C4947)
internal val ColorOutlineVariant          = Color(0xFFBBCAC6)

// Legacy aliases kept for backward compat with other composables
internal val ColorBackground  = BgCanvas
internal val ColorCard        = ColorSurface
internal val ColorBodyText    = ColorOnSurface
internal val ColorMuted       = ColorTextMuted
internal val ColorDivider     = ColorOutlineVariant
internal val ColorDarkGreen   = ColorPrimary
internal val ColorMintAccent  = ColorMint
internal val ColorBrown       = Color(0xFF895100)
internal val ColorSalmon      = Color(0xFFFFDCBC)
internal val ColorInputBg     = Color(0xFFF0F3F7)

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
@Preview
fun MainScreen(
    modifier: Modifier = Modifier,
    onLogoutClick: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(BottomNavTab.HOME) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BgCanvas,
        bottomBar = {
            PausaActivaNavBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                BottomNavTab.HOME     -> HomeTab(onNavigateToTab = { selectedTab = it })
                BottomNavTab.LIBRARY  -> BibliotecaTab()
                BottomNavTab.STATS    -> EstadisticasTab()
                BottomNavTab.SETTINGS -> ProfileTab(onLogoutClick = onLogoutClick)
            }
        }
    }
}

// ── Bottom navigation ─────────────────────────────────────────────────────────

@Composable
private fun PausaActivaNavBar(
    selectedTab: BottomNavTab,
    onTabSelected: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = ColorSurface,
        tonalElevation = 0.dp
    ) {
        BottomNavTab.values().forEach { tab ->
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onTabSelected(tab) },
                icon = { Text(text = tab.icon, fontSize = 18.sp) },
                label = {
                    Text(
                        text = tab.label,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 12.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    indicatorColor = ColorMint.copy(alpha = 0.15f),
                    unselectedIconColor = ColorTextMuted,
                    selectedTextColor = ColorPrimary,
                    unselectedTextColor = ColorTextMuted
                )
            )
        }
    }
}

// ── Home TopAppBar ────────────────────────────────────────────────────────────

@Composable
internal fun WellnessTopBar(
    modifier: Modifier = Modifier,
    showBackArrow: Boolean = false,
    title: String = "Pausa Activa",
    onNavClick: () -> Unit = {}
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = title,
                color = ColorPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp
            )
        },
        navigationIcon = {
            Text(
                text = if (showBackArrow) "←" else "≡",
                fontSize = 22.sp,
                color = ColorPrimary,
                modifier = Modifier
                    .padding(start = 16.dp)
                    .clickable { onNavClick() }
            )
        },
        actions = {
            Box(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ColorSurfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Text("A", color = ColorPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = BgCanvas
        )
    )
}
