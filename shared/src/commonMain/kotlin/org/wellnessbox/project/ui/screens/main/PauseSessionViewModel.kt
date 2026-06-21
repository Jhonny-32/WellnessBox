package org.wellnessbox.project.ui.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.wellnessbox.project.currentTimeMillis
import org.wellnessbox.project.data.auth.AuthRepository
import org.wellnessbox.project.data.activities.Ejercicio
import org.wellnessbox.project.data.sessions.SessionRepository
import org.wellnessbox.project.domain.model.PauseSession
import org.wellnessbox.project.getCurrentDateISO

data class PauseSessionUiState(
    val ejercicio: Ejercicio? = null,
    val secondsRemaining: Int = 0,
    val totalSeconds: Int = 0,
    val pasoActual: Int = 0,
    val isRunning: Boolean = false,
    val isCompleted: Boolean = false,
    val isSaving: Boolean = false
) {
    val progress: Float
        get() = if (totalSeconds == 0) 0f
                else 1f - (secondsRemaining.toFloat() / totalSeconds.toFloat())

    val timerText: String
        get() {
            val m = secondsRemaining / 60
            val s = secondsRemaining % 60
            return "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
        }
}

class PauseSessionViewModel(private val ejercicio: Ejercicio) : ViewModel() {

    private val authRepo = AuthRepository()
    private val sessionRepo = SessionRepository()

    private val _uiState = MutableStateFlow(PauseSessionUiState(ejercicio = ejercicio))
    val uiState: StateFlow<PauseSessionUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        startTimer()
    }

    private fun parseDurationSeconds(): Int {
        val num = ejercicio.duration.filter { it.isDigit() }.toIntOrNull() ?: 3
        return num * 60
    }

    fun startTimer() {
        val total = parseDurationSeconds()
        _uiState.value = _uiState.value.copy(
            totalSeconds = total,
            secondsRemaining = total,
            isRunning = true
        )
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var remaining = total
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _uiState.value = _uiState.value.copy(secondsRemaining = remaining)
            }
            completeSession()
        }
    }

    fun nextStep() {
        val total = ejercicio.instructions.size
        val next = (_uiState.value.pasoActual + 1).coerceAtMost(total - 1)
        _uiState.value = _uiState.value.copy(pasoActual = next)
    }

    fun completeSession() {
        timerJob?.cancel()
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRunning = false, isSaving = true)
            val userId = authRepo.currentUser?.uid
            if (userId != null) {
                runCatching {
                    sessionRepo.saveSession(
                        userId,
                        PauseSession(
                            activityId = ejercicio.id,
                            activityTitle = ejercicio.title,
                            bodyPart = ejercicio.bodyPart,
                            duracionMin = parseDurationSeconds() / 60,
                            completada = true,
                            fechaISO = getCurrentDateISO(),
                            timestamp = currentTimeMillis()
                        )
                    )
                }
            }
            _uiState.value = _uiState.value.copy(isSaving = false, isCompleted = true)
        }
    }

    fun skip() {
        timerJob?.cancel()
        _uiState.value = _uiState.value.copy(isRunning = false, isCompleted = true)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
