package org.wellnessbox.project.ui.screens.signin

data class SignInUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val googleSupported: Boolean = false,
    val appleSupported: Boolean = false
)
