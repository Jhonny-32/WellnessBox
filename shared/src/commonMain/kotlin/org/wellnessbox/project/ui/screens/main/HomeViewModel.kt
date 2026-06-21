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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.wellnessbox.project.data.activities.ActivitiesRepository
import org.wellnessbox.project.data.activities.Ejercicio
import org.wellnessbox.project.data.profile.UserProfile
import org.wellnessbox.project.data.profile.UserProfileRepository
import org.wellnessbox.project.data.sessions.SessionRepository
import org.wellnessbox.project.domain.BreakPlanner
import org.wellnessbox.project.domain.BreakPrefs
import org.wellnessbox.project.domain.ReminderScheduler
import org.wellnessbox.project.getCurrentDateISO
import org.wellnessbox.project.getCurrentDayOfWeekMonday0
import org.wellnessbox.project.getCurrentMinutesOfDay
import org.wellnessbox.project.domain.matchesZona
import org.wellnessbox.project.domain.model.PauseSession
import org.wellnessbox.project.util.DateUtils

data class HomeUiState(
    val userName: String = "Usuario",
    val streakDias: Int = 0,
    val pausasHoy: Int = 0,
    val pausasObjetivo: Int = 6,
    val minutosActivos: Int = 0,
    val nivelLabel: String = "Nivel 1 · Principiante",
    val nivelProgress: Float = 0f,
    val nextBreakLabel: String = "",
    val recomendados: List<Ejercicio> = emptyList(),
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel : ViewModel() {

    private val profileRepo = UserProfileRepository()
    private val sessionRepo = SessionRepository()
    private val activitiesRepo = ActivitiesRepository()
    private val reminders = ReminderScheduler()
    private var lastReminderKey: String? = null

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Catálogo de ejercicios (cacheado en el repo); se carga una vez.
    private var catalog: Map<String, List<Ejercicio>> = emptyMap()

    // Pool e índice para rotar los ejercicios sugeridos en cada clic del botón.
    private var rotationPool: List<Ejercicio> = emptyList()
    private var rotationIndex = 0

    init {
        viewModelScope.launch {
            catalog = runCatching { activitiesRepo.getAllEjercicios() }.getOrDefault(emptyMap())
            Firebase.auth.authStateChanged
                .flatMapLatest { user ->
                    if (user == null) {
                        flowOf(HomeUiState(isLoading = false))
                    } else {
                        combine(
                            sessionRepo.sessionsFlow(user.uid),
                            profileRepo.profileFlow(user.uid)
                        ) { sessions, profile ->
                            buildHome(user, sessions, profile)
                        }
                    }
                }
                .catch { _uiState.value = _uiState.value.copy(isLoading = false) }
                .collect { _uiState.value = it }
        }
    }

    private fun buildHome(
        user: FirebaseUser,
        sessions: List<PauseSession>,
        profile: UserProfile?
    ): HomeUiState {
        val prefs = BreakPrefs.from(profile ?: UserProfile())
        maybeScheduleReminders(prefs)
        val hoy = getCurrentDateISO()
        val sesionesHoy = sessions.filter { it.completada && it.fechaISO == hoy }
        val completadas = sesionesHoy.size
        val minutos = sesionesHoy.sumOf { it.duracionMin }
        val streak = computeStreak(sessions)
        val objetivo = BreakPlanner.dailyGoal(prefs)
        val (nivelLabel, nivelProgress) = calcularNivel(completadas, streak)

        val nombre = profile?.fullName?.split(" ")?.firstOrNull()?.takeIf { it.isNotBlank() }
            ?: user.displayName?.split(" ")?.firstOrNull()?.takeIf { it.isNotBlank() }
            ?: "Usuario"

        val nextBreak = BreakPlanner.nextBreakLabel(
            prefs,
            getCurrentDayOfWeekMonday0(),
            getCurrentMinutesOfDay()
        )

        // Pool completo para rotar en el botón; las primeras 4 se muestran como tarjetas.
        val pool = recomendarPool(prefs)
        rotationPool = pool

        return HomeUiState(
            userName = nombre,
            streakDias = streak,
            pausasHoy = completadas,
            pausasObjetivo = objetivo,
            minutosActivos = minutos,
            nivelLabel = nivelLabel,
            nivelProgress = nivelProgress,
            nextBreakLabel = nextBreak,
            recomendados = pool.take(4),
            isLoading = false
        )
    }

    /**
     * Devuelve el siguiente ejercicio sugerido y avanza el puntero, para que cada clic
     * del botón "Iniciar pausa ahora" abra uno distinto (rotando por las zonas elegidas).
     */
    fun nextRecomendado(): Ejercicio? {
        val pool = rotationPool
        if (pool.isEmpty()) return null
        val ejercicio = pool[rotationIndex % pool.size]
        rotationIndex = (rotationIndex + 1) % pool.size
        return ejercicio
    }

    /** Programa los recordatorios solo si la configuración cambió respecto a la última vez. */
    private fun maybeScheduleReminders(prefs: BreakPrefs) {
        val key = listOf(
            prefs.notificaciones, prefs.frecuenciaMin, prefs.horaInicioMin,
            prefs.horaFinMin, prefs.diasTrabajo, prefs.almuerzoHabilitado
        ).joinToString("|")
        if (key == lastReminderKey) return
        lastReminderKey = key
        runCatching { reminders.schedule(prefs) }
    }

    /** Lista de ejercicios sugeridos según las zonas elegidas, ordenada por intensidad. */
    private fun recomendarPool(prefs: BreakPrefs): List<Ejercicio> {
        val todos = catalog.values.flatten()
        if (todos.isEmpty()) return emptyList()
        val porZona = if (prefs.zonas.isEmpty()) {
            todos
        } else {
            todos.filter { ej -> prefs.zonas.any { matchesZona(it, ej.bodyPart) } }
                .ifEmpty { todos }
        }
        // Prioriza los que coinciden con la intensidad preferida.
        val dif = BreakPlanner.intensidadToDifficulty(prefs.intensidad)
        return porZona.sortedByDescending { it.difficulty.equals(dif, ignoreCase = true) }
    }

    private fun computeStreak(sessions: List<PauseSession>): Int {
        val fechas = sessions
            .filter { it.completada && it.fechaISO.isNotBlank() }
            .map { it.fechaISO }
            .distinct()
            .sortedDescending()
        if (fechas.isEmpty()) return 0
        var streak = 0
        var expected = fechas.first()
        for (fecha in fechas) {
            if (fecha == expected) {
                streak++
                expected = DateUtils.previousDateISO(expected)
            } else {
                break
            }
        }
        return streak
    }

    private fun calcularNivel(pausasHoy: Int, streak: Int): Pair<String, Float> {
        val puntos = streak * 10 + pausasHoy * 2
        return when {
            puntos < 20  -> "Nivel 1 · Principiante" to (puntos / 20f)
            puntos < 50  -> "Nivel 2 · Constante"   to ((puntos - 20) / 30f)
            puntos < 100 -> "Nivel 3 · Dedicado"     to ((puntos - 50) / 50f)
            else         -> "Nivel 4 · Experto"       to 1f
        }
    }
}
