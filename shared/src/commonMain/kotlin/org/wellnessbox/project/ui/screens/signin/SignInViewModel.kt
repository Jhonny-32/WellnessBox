package org.wellnessbox.project.ui.screens.signin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.wellnessbox.project.data.auth.AuthRepository
import org.wellnessbox.project.data.auth.SocialAuthClient
import org.wellnessbox.project.data.profile.UserProfile
import org.wellnessbox.project.data.profile.UserProfileRepository

class SignInViewModel : ViewModel() {

    private val authRepo = AuthRepository()
    private val profileRepo = UserProfileRepository()
    private val socialAuth = SocialAuthClient()

    private val _uiState = MutableStateFlow(
        SignInUiState(
            googleSupported = socialAuth.isGoogleSupported(),
            appleSupported = socialAuth.isAppleSupported()
        )
    )
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    fun signIn(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            authRepo.signIn(email, password)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onSuccess()
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = it.message)
                }
        }
    }

    fun signUp(fullName: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            authRepo.signUp(email, password)
                .onSuccess { user ->
                    runCatching {
                        profileRepo.createProfile(
                            userId = user.uid,
                            profile = UserProfile(fullName = fullName, email = email)
                        )
                    }
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onSuccess()
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = it.message)
                }
        }
    }

    fun signInWithGoogle(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            socialAuth.signInWithGoogle()
                .onSuccess {
                    ensureProfileExists()
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onSuccess()
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = it.message ?: "No se pudo iniciar sesión con Google."
                    )
                }
        }
    }

    fun signInWithApple(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            socialAuth.signInWithApple()
                .onSuccess {
                    ensureProfileExists()
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onSuccess()
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = it.message ?: "No se pudo iniciar sesión con Apple."
                    )
                }
        }
    }

    /** Crea el documento de perfil si es la primera vez que entra este usuario social. */
    private suspend fun ensureProfileExists() {
        val user = authRepo.currentUser ?: return
        val existing = runCatching { profileRepo.getProfile(user.uid) }.getOrNull()
        if (existing == null) {
            runCatching {
                profileRepo.createProfile(
                    userId = user.uid,
                    profile = UserProfile(
                        fullName = user.displayName ?: "",
                        email = user.email ?: ""
                    )
                )
            }
        }
    }
}
