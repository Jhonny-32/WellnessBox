package org.wellnessbox.project.ui.screens.main

enum class BottomNavTab(val label: String, val icon: String) {
    HOME("Home", "⌂"),
    ACTIVITIES("Activities", "✕"),
    WELL_BEING("Well-\nbeing", "🧘"),
    ALERTS("Alerts", "🔔"),
    PROFILE("Profile", "👤")
}

data class MainUiState(
    val selectedTab: BottomNavTab = BottomNavTab.HOME,
    val userName: String = "Usuario",
    val isLoading: Boolean = false
)
