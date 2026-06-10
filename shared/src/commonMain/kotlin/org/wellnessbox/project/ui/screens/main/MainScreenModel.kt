package org.wellnessbox.project.ui.screens.main

enum class BottomNavTab(val label: String, val icon: String) {
    HOME("Inicio", "⌂"),
    ACTIVITIES("Actividades", "✕"),
    WELL_BEING("Bienestar", "🧘"),
    ALERTS("Alertas", "🔔"),
    PROFILE("Perfil", "👤")
}

data class MainUiState(
    val selectedTab: BottomNavTab = BottomNavTab.HOME,
    val userName: String = "Usuario",
    val isLoading: Boolean = false
)
