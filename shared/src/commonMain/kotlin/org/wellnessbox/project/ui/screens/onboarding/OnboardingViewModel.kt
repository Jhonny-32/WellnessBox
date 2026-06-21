package org.wellnessbox.project.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.wellnessbox.project.data.auth.AuthRepository
import org.wellnessbox.project.data.local.OnboardingLocalDataSource
import org.wellnessbox.project.data.local.wellnessDatabase
import org.wellnessbox.project.data.profile.UserProfile
import org.wellnessbox.project.data.profile.UserProfileRepository
import org.wellnessbox.project.domain.model.OnboardingData

data class OnboardingUiState(
    val currentStep: Int = 1,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    // Step 1
    val nombre: String = "",
    val rangoEdad: String = "",
    val objetivo: String = "",
    // Step 2
    val horaInicio: String = "09:00",
    val horaFin: String = "18:00",
    val diasTrabajo: Set<Int> = setOf(0, 1, 2, 3, 4),
    val almuerzoHabilitado: Boolean = true,
    // Step 3
    val frecuenciaMin: Int = 45,
    val duracionMin: Int = 3,
    val intensidad: String = "Moderada",
    // Step 4
    val zonas: Set<String> = emptySet(),
    // Step 5
    val notificacionesHabilitadas: Boolean = true
)

private val diasLabels = listOf("L", "M", "X", "J", "V", "S", "D")

class OnboardingViewModel : ViewModel() {

    private val authRepo = AuthRepository()
    private val profileRepo = UserProfileRepository()
    private val dataSource = OnboardingLocalDataSource(
        runCatching { wellnessDatabase }.getOrNull()
    )

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    // Step 1
    fun onNombreChange(v: String) = _uiState.update { it.copy(nombre = v) }
    fun onRangoEdadSelect(v: String) = _uiState.update { it.copy(rangoEdad = v) }
    fun onObjetivoSelect(v: String) = _uiState.update { it.copy(objetivo = v) }

    // Step 2 — saneamos la entrada de hora para que solo admita dígitos en formato HH:MM
    fun onHoraInicioChange(v: String) = _uiState.update { it.copy(horaInicio = sanitizeHoraInput(v)) }
    fun onHoraFinChange(v: String) = _uiState.update { it.copy(horaFin = sanitizeHoraInput(v)) }
    fun toggleDia(index: Int) = _uiState.update {
        val dias = if (index in it.diasTrabajo) it.diasTrabajo - index else it.diasTrabajo + index
        it.copy(diasTrabajo = dias)
    }
    fun onAlmuerzoChange(v: Boolean) = _uiState.update { it.copy(almuerzoHabilitado = v) }

    /**
     * Mientras el usuario escribe: conserva solo dígitos, inserta ":" tras la hora y
     * acota horas (0–23) y minutos (0–59). Nunca permite letras ni símbolos.
     */
    private fun sanitizeHoraInput(input: String): String {
        val digits = input.filter { it.isDigit() }.take(4)
        if (digits.isEmpty()) return ""
        if (digits.length <= 2) {
            val h = digits.toInt()
            return if (h > 23) "23" else digits
        }
        val h = digits.substring(0, 2).toInt().coerceAtMost(23)
        val minsRaw = digits.substring(2)
        val mins = if (minsRaw.length == 2 && minsRaw.toInt() > 59) "59" else minsRaw
        return "${h.toString().padStart(2, '0')}:$mins"
    }

    /** Normaliza un valor a "HH:MM" completo al momento de guardar (rellena lo que falte). */
    private fun completeHora(value: String, default: String): String {
        val digits = value.filter { it.isDigit() }
        if (digits.isEmpty()) return default
        val h = (digits.take(2).toIntOrNull() ?: return default).coerceIn(0, 23)
        val m = (digits.drop(2).take(2).ifEmpty { "0" }.toIntOrNull() ?: 0).coerceIn(0, 59)
        return "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
    }

    // Step 3
    fun onFrecuenciaSelect(v: Int) = _uiState.update { it.copy(frecuenciaMin = v) }
    fun onDuracionSelect(v: Int) = _uiState.update { it.copy(duracionMin = v) }
    fun onIntensidadSelect(v: String) = _uiState.update { it.copy(intensidad = v) }

    // Step 4
    fun toggleZona(zona: String) = _uiState.update {
        val zonas = if (zona in it.zonas) it.zonas - zona else it.zonas + zona
        it.copy(zonas = zonas)
    }

    fun nextStep() {
        val step = _uiState.value.currentStep
        if (step < 5) _uiState.update { it.copy(currentStep = step + 1) }
    }

    fun prevStep() {
        val step = _uiState.value.currentStep
        if (step > 1) _uiState.update { it.copy(currentStep = step - 1) }
    }

    fun saveAndFinish(conNotificaciones: Boolean, onSuccess: () -> Unit) {
        val st = _uiState.value
        val user = authRepo.currentUser ?: return
        val userId = user.uid
        // Normaliza las horas a "HH:MM" completo antes de persistir.
        val horaInicio = completeHora(st.horaInicio, "09:00")
        val horaFin = completeHora(st.horaFin, "18:00")
        _uiState.update { it.copy(isLoading = true) }
        runCatching {
            dataSource.save(
                OnboardingData(
                    userId = userId,
                    nombre = st.nombre,
                    rangoEdad = st.rangoEdad,
                    objetivo = st.objetivo,
                    horaInicio = horaInicio,
                    horaFin = horaFin,
                    diasTrabajo = st.diasTrabajo.sorted().map { diasLabels[it] }.joinToString(","),
                    almuerzoHabilitado = st.almuerzoHabilitado,
                    frecuenciaMin = st.frecuenciaMin,
                    duracionMin = st.duracionMin,
                    intensidad = st.intensidad,
                    zonas = st.zonas.joinToString(","),
                    notificacionesHabilitadas = conNotificaciones,
                    onboardingCompletado = true
                )
            )
        }

        // Sincroniza el nombre (y objetivo) del onboarding con el perfil de Firestore,
        // que es la fuente única que lee la pantalla de Ajustes. Conserva los demás
        // campos existentes para no sobrescribirlos.
        viewModelScope.launch {
            runCatching {
                val existing = profileRepo.getProfile(userId)
                profileRepo.createProfile(
                    userId = userId,
                    profile = UserProfile(
                        fullName = st.nombre.ifBlank { existing?.fullName ?: "" },
                        email = existing?.email ?: user.email ?: "",
                        occupation = existing?.occupation ?: "",
                        wellnessGoal = st.objetivo.ifBlank { existing?.wellnessGoal ?: "" },
                        focusModeEnabled = existing?.focusModeEnabled ?: false,
                        onboardingCompleted = true,
                        rangoEdad = st.rangoEdad,
                        horaInicio = horaInicio,
                        horaFin = horaFin,
                        diasTrabajo = st.diasTrabajo.sorted().map { diasLabels[it] }.joinToString(","),
                        almuerzoHabilitado = st.almuerzoHabilitado,
                        frecuenciaMin = st.frecuenciaMin,
                        duracionMin = st.duracionMin,
                        intensidad = st.intensidad,
                        zonas = st.zonas.joinToString(","),
                        notificacionesHabilitadas = conNotificaciones
                    )
                )
            }
        }

        _uiState.update { it.copy(isLoading = false, isSaved = true) }
        onSuccess()
    }
}
