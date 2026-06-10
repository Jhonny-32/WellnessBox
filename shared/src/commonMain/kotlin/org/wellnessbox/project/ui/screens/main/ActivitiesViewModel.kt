package org.wellnessbox.project.ui.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.wellnessbox.project.data.activities.Activity
import org.wellnessbox.project.data.activities.ActivitiesRepository

data class ActivitiesUiState(
    val allActivities: List<Activity> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String = "All Sessions",
    val activities: List<Activity> = emptyList(),
    val recommended: Activity? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class ActivitiesViewModel : ViewModel() {

    private val repo = ActivitiesRepository()

    private val _uiState = MutableStateFlow(ActivitiesUiState())
    val uiState: StateFlow<ActivitiesUiState> = _uiState.asStateFlow()

    init {
        loadAll()
    }

    fun loadAll() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching {
                val all = repo.getAll()
                val categories = all
                    .map { it.category }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()
                val recommended = all.firstOrNull { it.isRecommended }
                _uiState.value = _uiState.value.copy(
                    allActivities = all,
                    categories = categories,
                    activities = all,
                    recommended = recommended,
                    isLoading = false
                )
            }.onFailure {
                _uiState.value = _uiState.value.copy(isLoading = false, error = it.message)
            }
        }
    }

    fun selectCategory(category: String) {
        val filtered = if (category == "All Sessions") {
            _uiState.value.allActivities
        } else {
            _uiState.value.allActivities.filter { it.category == category }
        }
        _uiState.value = _uiState.value.copy(
            selectedCategory = category,
            activities = filtered
        )
    }
}
