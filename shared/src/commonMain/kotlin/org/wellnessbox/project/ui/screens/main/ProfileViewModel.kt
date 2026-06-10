package org.wellnessbox.project.ui.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.wellnessbox.project.data.auth.AuthRepository
import org.wellnessbox.project.data.profile.UserProfile
import org.wellnessbox.project.data.profile.UserProfileRepository

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val isLoading: Boolean = false
)

class ProfileViewModel : ViewModel() {

    private val authRepo = AuthRepository()
    private val profileRepo = UserProfileRepository()

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            val user = authRepo.currentUser ?: return@launch
            _uiState.value = _uiState.value.copy(isLoading = true)
            runCatching {
                val firestoreProfile = profileRepo.getProfile(user.uid)
                val profile = firestoreProfile ?: UserProfile(
                    fullName = user.displayName ?: "",
                    email = user.email ?: ""
                )
                _uiState.value = _uiState.value.copy(profile = profile, isLoading = false)
            }.onFailure {
                val fallback = UserProfile(
                    fullName = user.displayName ?: "",
                    email = user.email ?: ""
                )
                _uiState.value = _uiState.value.copy(profile = fallback, isLoading = false)
            }
        }
    }

    fun updateFocusMode(enabled: Boolean) {
        val userId = authRepo.currentUser?.uid ?: return
        _uiState.value = _uiState.value.copy(
            profile = _uiState.value.profile.copy(focusModeEnabled = enabled)
        )
        viewModelScope.launch {
            runCatching { profileRepo.updateFocusMode(userId, enabled) }
        }
    }

    fun signOut(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepo.signOut()
            onComplete()
        }
    }
}
