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

// ── Shared design tokens ──────────────────────────────────────────────────────
internal val ColorBackground   = Color(0xFFF2F4F7)
internal val ColorDarkGreen    = Color(0xFF1A4A3A)
internal val ColorMintAccent   = Color(0xFF3DC87A)
internal val ColorCard         = Color.White
internal val ColorBodyText     = Color(0xFF333333)
internal val ColorMuted        = Color(0xFF888888)
internal val ColorDivider      = Color(0xFFDDDDDD)
internal val ColorBrown        = Color(0xFF6B3B1F)
internal val ColorSalmon       = Color(0xFFFDE8E0)
internal val ColorInputBg      = Color(0xFFF0F3F7)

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
        containerColor = ColorBackground,
        bottomBar = {
            WellnessNavigationBar(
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
                BottomNavTab.HOME        -> HomeTab()
                BottomNavTab.ACTIVITIES  -> ActivitiesTab()
                BottomNavTab.WELL_BEING  -> WellBeingTab()
                BottomNavTab.ALERTS      -> RemindersTab()
                BottomNavTab.PROFILE     -> ProfileTab(onLogoutClick = onLogoutClick)
            }
        }
    }
}

// ── Bottom navigation ─────────────────────────────────────────────────────────

@Composable
private fun WellnessNavigationBar(
    selectedTab: BottomNavTab,
    onTabSelected: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = Color.White,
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
                    indicatorColor = ColorDarkGreen,
                    unselectedIconColor = ColorMuted,
                    selectedTextColor = ColorDarkGreen,
                    unselectedTextColor = ColorMuted
                )
            )
        }
    }
}

// ── Shared TopAppBar ──────────────────────────────────────────────────────────

@Composable
internal fun WellnessTopBar(
    modifier: Modifier = Modifier,
    showBackArrow: Boolean = false,
    onNavClick: () -> Unit = {}
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = "WellnessBox",
                color = ColorDarkGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        navigationIcon = {
            Text(
                text = if (showBackArrow) "←" else "≡",
                fontSize = 22.sp,
                color = ColorBodyText,
                modifier = Modifier
                    .padding(start = 16.dp)
                    .clickable { onNavClick() }
            )
        },
        actions = {
            Box(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF8B6040))
                    .clickable {},
                contentAlignment = Alignment.Center
            ) {
                Text("A", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = ColorBackground
        )
    )
}
