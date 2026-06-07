package org.wellnessbox.project.ui.screens.signin

enum class AuthTab { SIGN_IN, SIGN_UP }

data class SignInUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)
