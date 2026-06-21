package org.wellnessbox.project.ui.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.wellnessbox.project.data.activities.ActivitiesRepository
import org.wellnessbox.project.data.activities.Ejercicio
import org.wellnessbox.project.data.auth.AuthRepository
import org.wellnessbox.project.data.profile.UserProfileRepository
import org.wellnessbox.project.domain.BreakPlanner
import org.wellnessbox.project.domain.BreakPrefs
import org.wellnessbox.project.domain.matchesZona

data class ActivitiesUiState(
    val ejerciciosByBodyPart: Map<String, List<Ejercicio>> = emptyMap(),
    val bodyParts: List<String> = emptyList(),
    val selectedBodyPart: String = "Todas",
    val filteredEjercicios: Map<String, List<Ejercicio>> = emptyMap(),
    val recomendados: List<Ejercicio> = emptyList(),
    val selectedEjercicio: Ejercicio? = null,
    val sessionEjercicio: Ejercicio? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class ActivitiesViewModel : ViewModel() {

    private val repo = ActivitiesRepository()
    private val authRepo = AuthRepository()
    private val profileRepo = UserProfileRepository()

    private val _uiState = MutableStateFlow(ActivitiesUiState())
    val uiState: StateFlow<ActivitiesUiState> = _uiState.asStateFlow()

    init {
        loadAll()
    }

    fun loadAll() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching {
                val all = repo.getAllEjercicios()
                val prefs = loadPrefs()
                val zonas = prefs?.zonas ?: emptyList()
                _uiState.value = _uiState.value.copy(
                    ejerciciosByBodyPart = all,
                    // Las zonas elegidas por el usuario aparecen primero.
                    bodyParts = orderBodyParts(all.keys.toList(), zonas),
                    filteredEjercicios = all,
                    recomendados = recomendar(all, prefs),
                    isLoading = false
                )
            }.onFailure {
                _uiState.value = _uiState.value.copy(isLoading = false, error = it.message)
            }
        }
    }

    private suspend fun loadPrefs(): BreakPrefs? {
        val uid = authRepo.currentUser?.uid ?: return null
        val profile = runCatching { profileRepo.getProfile(uid) }.getOrNull() ?: return null
        return BreakPrefs.from(profile)
    }

    private fun orderBodyParts(bodyParts: List<String>, zonas: List<String>): List<String> {
        if (zonas.isEmpty()) return bodyParts
        val (preferidos, resto) = bodyParts.partition { bp -> zonas.any { matchesZona(it, bp) } }
        return preferidos + resto
    }

    private fun recomendar(all: Map<String, List<Ejercicio>>, prefs: BreakPrefs?): List<Ejercicio> {
        val todos = all.values.flatten()
        if (todos.isEmpty()) return emptyList()
        val zonas = prefs?.zonas ?: emptyList()
        val porZona = if (zonas.isEmpty()) {
            todos
        } else {
            todos.filter { ej -> zonas.any { matchesZona(it, ej.bodyPart) } }.ifEmpty { todos }
        }
        val dif = prefs?.let { BreakPlanner.intensidadToDifficulty(it.intensidad) }
        return if (dif == null) porZona.take(4)
        else porZona.sortedByDescending { it.difficulty.equals(dif, ignoreCase = true) }.take(4)
    }

    fun selectBodyPart(bodyPart: String) {
        val filtered = if (bodyPart == "Todas") {
            _uiState.value.ejerciciosByBodyPart
        } else {
            _uiState.value.ejerciciosByBodyPart.filterKeys { it == bodyPart }
        }
        _uiState.value = _uiState.value.copy(
            selectedBodyPart = bodyPart,
            filteredEjercicios = filtered
        )
    }

    fun selectEjercicio(ejercicio: Ejercicio) {
        _uiState.value = _uiState.value.copy(selectedEjercicio = ejercicio)
    }

    fun clearSelection() {
        _uiState.value = _uiState.value.copy(selectedEjercicio = null)
    }

    fun startSession(ejercicio: Ejercicio) {
        _uiState.value = _uiState.value.copy(sessionEjercicio = ejercicio)
    }

    fun endSession() {
        _uiState.value = _uiState.value.copy(sessionEjercicio = null, selectedEjercicio = null)
    }
}
