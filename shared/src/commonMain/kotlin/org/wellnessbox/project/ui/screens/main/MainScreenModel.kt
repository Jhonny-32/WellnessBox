package org.wellnessbox.project.ui.screens.main

enum class BottomNavTab(val label: String, val icon: String) {
    HOME("Inicio", "🏠"),
    LIBRARY("Biblioteca", "📚"),
    STATS("Estadísticas", "📊"),
    SETTINGS("Ajustes", "⚙")
}

data class MainUiState(
    val selectedTab: BottomNavTab = BottomNavTab.HOME,
    val userName: String = "Usuario",
    val isLoading: Boolean = false
)
