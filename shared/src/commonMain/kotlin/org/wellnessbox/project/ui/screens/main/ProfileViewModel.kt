package org.wellnessbox.project.ui.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.FirebaseUser
import dev.gitlive.firebase.auth.auth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.wellnessbox.project.data.auth.AuthRepository
import org.wellnessbox.project.data.local.OnboardingLocalDataSource
import org.wellnessbox.project.data.local.wellnessDatabase
import org.wellnessbox.project.data.profile.UserProfile
import org.wellnessbox.project.data.profile.UserProfileRepository
import org.wellnessbox.project.domain.BreakPrefs
import org.wellnessbox.project.domain.ReminderScheduler

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val horaInicio: String = "09:00",
    val horaFin: String = "18:00",
    val diasTrabajo: Set<Int> = setOf(0, 1, 2, 3, 4),
    val almuerzoHabilitado: Boolean = true,
    val frecuenciaMin: Int = 45,
    val duracionMin: Int = 3,
    val intensidad: String = "Moderada",
    val zonas: String = "",
    val sonidos: Boolean = true,
    val vibracion: Boolean = true,
    val isLoading: Boolean = true
)

private val DIA_LABELS = listOf("L", "M", "X", "J", "V", "S", "D")

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModel : ViewModel() {

    private val authRepo = AuthRepository()
    private val profileRepo = UserProfileRepository()
    private val reminders = ReminderScheduler()
    private val onboardingDs = OnboardingLocalDataSource(
        runCatching { wellnessDatabase }.getOrNull()
    )

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            Firebase.auth.authStateChanged
                .flatMapLatest { user ->
                    if (user == null) {
                        flowOf(ProfileUiState(isLoading = false))
                    } else {
                        profileRepo.profileFlow(user.uid).map { firestoreProfile ->
                            buildProfileState(user, firestoreProfile)
                        }
                    }
                }
                .catch { _uiState.value = _uiState.value.copy(isLoading = false) }
                .collect { _uiState.value = it }
        }
    }

    private fun buildProfileState(user: FirebaseUser, firestoreProfile: UserProfile?): ProfileUiState {
        val onboarding = onboardingDs.getOnboarding(user.uid)
        val nombre = firestoreProfile?.fullName?.takeIf { it.isNotBlank() }
            ?: onboarding?.nombre?.takeIf { it.isNotBlank() }
            ?: user.displayName?.takeIf { it.isNotBlank() }
            ?: ""
        val profile = (firestoreProfile ?: UserProfile(email = user.email ?: ""))
            .copy(fullName = nombre)

        // El perfil de Firestore es la fuente única; el onboarding local es respaldo.
        return ProfileUiState(
            profile = profile,
            horaInicio = firestoreProfile?.horaInicio ?: onboarding?.hora_inicio ?: "09:00",
            horaFin = firestoreProfile?.horaFin ?: onboarding?.hora_fin ?: "18:00",
            diasTrabajo = parseDiasTrabajo(
                firestoreProfile?.diasTrabajo ?: onboarding?.dias_trabajo ?: "L,M,X,J,V"
            ),
            almuerzoHabilitado = firestoreProfile?.almuerzoHabilitado
                ?: (onboarding?.almuerzo_habilitado == 1L),
            frecuenciaMin = firestoreProfile?.frecuenciaMin ?: onboarding?.frecuencia_min?.toInt() ?: 45,
            duracionMin = firestoreProfile?.duracionMin ?: onboarding?.duracion_min?.toInt() ?: 3,
            intensidad = firestoreProfile?.intensidad ?: onboarding?.intensidad ?: "Moderada",
            zonas = firestoreProfile?.zonas ?: onboarding?.zonas ?: "",
            sonidos = firestoreProfile?.sonidos ?: true,
            vibracion = firestoreProfile?.vibracion ?: true,
            isLoading = false
        )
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

    /** Guarda los días de trabajo y reprograma los recordatorios. */
    fun updateDiasTrabajo(dias: Set<Int>) {
        val userId = authRepo.currentUser?.uid ?: return
        _uiState.value = _uiState.value.copy(diasTrabajo = dias) // optimista
        val csv = diasToCsv(dias)
        viewModelScope.launch {
            runCatching { profileRepo.updateFields(userId, "diasTrabajo" to csv) }
            reprogramarRecordatorios()
        }
    }

    /** Guarda la preferencia de almuerzo y reprograma los recordatorios. */
    fun updateAlmuerzo(habilitado: Boolean) {
        val userId = authRepo.currentUser?.uid ?: return
        _uiState.value = _uiState.value.copy(almuerzoHabilitado = habilitado) // optimista
        viewModelScope.launch {
            runCatching { profileRepo.updateFields(userId, "almuerzoHabilitado" to habilitado) }
            reprogramarRecordatorios()
        }
    }

    /** Guarda la frecuencia de pausas y reprograma. */
    fun updateFrecuencia(min: Int) {
        val userId = authRepo.currentUser?.uid ?: return
        _uiState.value = _uiState.value.copy(frecuenciaMin = min)
        viewModelScope.launch {
            runCatching { profileRepo.updateFields(userId, "frecuenciaMin" to min) }
            reprogramarRecordatorios()
        }
    }

    /** Guarda el horario laboral (normalizado a HH:MM) y reprograma. */
    fun updateHorario(inicio: String, fin: String) {
        val userId = authRepo.currentUser?.uid ?: return
        val i = completeHora(inicio, "09:00")
        val f = completeHora(fin, "18:00")
        _uiState.value = _uiState.value.copy(horaInicio = i, horaFin = f)
        viewModelScope.launch {
            runCatching { profileRepo.updateFields(userId, "horaInicio" to i, "horaFin" to f) }
            reprogramarRecordatorios()
        }
    }

    /** Guarda la duración por defecto de las pausas. */
    fun updateDuracion(min: Int) {
        val userId = authRepo.currentUser?.uid ?: return
        _uiState.value = _uiState.value.copy(duracionMin = min)
        viewModelScope.launch { runCatching { profileRepo.updateFields(userId, "duracionMin" to min) } }
    }

    /** Guarda la intensidad preferida. */
    fun updateIntensidad(value: String) {
        val userId = authRepo.currentUser?.uid ?: return
        _uiState.value = _uiState.value.copy(intensidad = value)
        viewModelScope.launch { runCatching { profileRepo.updateFields(userId, "intensidad" to value) } }
    }

    /** Guarda la preferencia de sonido y reprograma (afecta el canal de notificación). */
    fun updateSonidos(habilitado: Boolean) {
        val userId = authRepo.currentUser?.uid ?: return
        _uiState.value = _uiState.value.copy(sonidos = habilitado)
        viewModelScope.launch {
            runCatching { profileRepo.updateFields(userId, "sonidos" to habilitado) }
            reprogramarRecordatorios()
        }
    }

    /** Guarda la preferencia de vibración y reprograma (afecta el canal de notificación). */
    fun updateVibracion(habilitado: Boolean) {
        val userId = authRepo.currentUser?.uid ?: return
        _uiState.value = _uiState.value.copy(vibracion = habilitado)
        viewModelScope.launch {
            runCatching { profileRepo.updateFields(userId, "vibracion" to habilitado) }
            reprogramarRecordatorios()
        }
    }

    /** Reprograma los recordatorios usando la configuración actualmente visible. */
    private fun reprogramarRecordatorios() {
        val st = _uiState.value
        val prefs = BreakPrefs.from(
            st.profile.copy(
                horaInicio = st.horaInicio,
                horaFin = st.horaFin,
                diasTrabajo = diasToCsv(st.diasTrabajo),
                almuerzoHabilitado = st.almuerzoHabilitado,
                frecuenciaMin = st.frecuenciaMin,
                duracionMin = st.duracionMin,
                intensidad = st.intensidad,
                zonas = st.zonas,
                sonidos = st.sonidos,
                vibracion = st.vibracion
            )
        )
        runCatching { reminders.schedule(prefs) }
    }

    /** Normaliza una hora a "HH:MM" válido (descarta caracteres no numéricos). */
    private fun completeHora(value: String, default: String): String {
        val digits = value.filter { it.isDigit() }
        if (digits.isEmpty()) return default
        val h = (digits.take(2).toIntOrNull() ?: return default).coerceIn(0, 23)
        val m = (digits.drop(2).take(2).ifEmpty { "0" }.toIntOrNull() ?: 0).coerceIn(0, 59)
        return "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
    }

    fun signOut(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepo.signOut()
            onComplete()
        }
    }

    private fun parseDiasTrabajo(diasStr: String): Set<Int> {
        val map = mapOf("L" to 0, "M" to 1, "X" to 2, "J" to 3, "V" to 4, "S" to 5, "D" to 6)
        return diasStr.split(",").mapNotNull { map[it.trim()] }.toSet()
    }

    private fun diasToCsv(dias: Set<Int>): String =
        dias.sorted().filter { it in 0..6 }.joinToString(",") { DIA_LABELS[it] }
}
