package org.wellnessbox.project.ui.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.gitlive.firebase.Firebase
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
import org.wellnessbox.project.data.profile.UserProfile
import org.wellnessbox.project.data.profile.UserProfileRepository
import org.wellnessbox.project.data.sessions.SessionRepository
import org.wellnessbox.project.domain.BreakPlanner
import org.wellnessbox.project.domain.BreakPrefs
import org.wellnessbox.project.domain.matchesZona
import org.wellnessbox.project.domain.model.PauseSession
import org.wellnessbox.project.getCurrentDateISO
import org.wellnessbox.project.util.DateUtils

enum class StatsPeriod { DAY, WEEK, MONTH }

data class WellBeingUiState(
    val periodo: StatsPeriod = StatsPeriod.WEEK,
    val pausas: Int = 0,
    val pausasLabel: String = "Pausas",
    val minutosActivos: Int = 0,
    val cumplimientoPct: Int = 0,
    val barData: List<Float> = List(7) { 0f },
    val barLabels: List<String> = listOf("L", "M", "X", "J", "V", "S", "D"),
    val barCaption: String = "Últimos 7 días",
    val zonasTrabajadas: List<Pair<String, Float>> = emptyList(),
    val coberturaZonas: String = "",
    val insight: String = "Cada pausa activa mejora tu circulación y reduce el estrés acumulado. ¡Sigue así!",
    val isLoading: Boolean = true,
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class WellBeingViewModel : ViewModel() {

    private val sessionRepo = SessionRepository()
    private val profileRepo = UserProfileRepository()

    private val _periodo = MutableStateFlow(StatsPeriod.WEEK)

    private val _uiState = MutableStateFlow(WellBeingUiState())
    val uiState: StateFlow<WellBeingUiState> = _uiState.asStateFlow()

    private val diasSemana = listOf("L", "M", "X", "J", "V", "S", "D")

    init {
        viewModelScope.launch {
            Firebase.auth.authStateChanged
                .flatMapLatest { user ->
                    if (user == null) {
                        flowOf(WellBeingUiState(isLoading = false))
                    } else {
                        combine(
                            sessionRepo.sessionsFlow(user.uid),
                            profileRepo.profileFlow(user.uid),
                            _periodo
                        ) { sessions, profile, periodo ->
                            buildState(sessions, BreakPrefs.from(profile ?: UserProfile()), periodo)
                        }
                    }
                }
                .catch { e -> _uiState.value = _uiState.value.copy(isLoading = false, error = e.message) }
                .collect { _uiState.value = it }
        }
    }

    fun setPeriod(periodo: StatsPeriod) {
        _periodo.value = periodo
    }

    private fun buildState(sessions: List<PauseSession>, prefs: BreakPrefs, periodo: StatsPeriod): WellBeingUiState {
        val hoy = getCurrentDateISO()
        return when (periodo) {
            StatsPeriod.DAY -> buildDay(sessions, prefs, hoy)
            StatsPeriod.WEEK -> buildWeek(sessions, prefs, hoy)
            StatsPeriod.MONTH -> buildMonth(sessions, prefs, hoy)
        }
    }

    private fun buildDay(sessions: List<PauseSession>, prefs: BreakPrefs, hoy: String): WellBeingUiState {
        val objetivoDia = BreakPlanner.dailyGoal(prefs)
        val dates = DateUtils.lastNDatesISO(hoy, 7)
        val completas = sessions.filter { it.completada && it.fechaISO in dates }
        val hoyCompletas = completas.filter { it.fechaISO == hoy }
        return baseState(prefs, periodo = StatsPeriod.DAY).copy(
            pausas = hoyCompletas.size,
            pausasLabel = "Pausas hoy",
            minutosActivos = hoyCompletas.sumOf { it.duracionMin },
            cumplimientoPct = pct(hoyCompletas.size, objetivoDia),
            barData = barrasPorDia(dates, completas, objetivoDia),
            barLabels = dates.map { diasSemana[DateUtils.dayOfWeekMonday0(it)] },
            barCaption = "Últimos 7 días",
            zonasTrabajadas = computeZonas(hoyCompletas),
            coberturaZonas = cobertura(prefs, hoyCompletas)
        )
    }

    private fun buildWeek(sessions: List<PauseSession>, prefs: BreakPrefs, hoy: String): WellBeingUiState {
        val objetivoDia = BreakPlanner.dailyGoal(prefs)
        val dates = DateUtils.lastNDatesISO(hoy, 7)
        val completas = sessions.filter { it.completada && it.fechaISO in dates }
        return baseState(prefs, periodo = StatsPeriod.WEEK).copy(
            pausas = completas.size,
            pausasLabel = "Pausas (7 días)",
            minutosActivos = completas.sumOf { it.duracionMin },
            cumplimientoPct = pct(completas.size, objetivoDia * 7),
            barData = barrasPorDia(dates, completas, objetivoDia),
            barLabels = dates.map { diasSemana[DateUtils.dayOfWeekMonday0(it)] },
            barCaption = "Últimos 7 días",
            zonasTrabajadas = computeZonas(completas),
            coberturaZonas = cobertura(prefs, completas)
        )
    }

    private fun buildMonth(sessions: List<PauseSession>, prefs: BreakPrefs, hoy: String): WellBeingUiState {
        val objetivoDia = BreakPlanner.dailyGoal(prefs)
        val first = DateUtils.firstOfMonthISO(hoy)
        val completas = sessions.filter { it.completada && it.fechaISO in first..hoy }

        val (year, month, _) = DateUtils.parse(hoy) ?: Triple(0, 1, 1)
        val diasMes = DateUtils.daysInMonth(month, year)
        val numSemanas = ((diasMes - 1) / 7) + 1
        val buckets = IntArray(numSemanas)
        completas.forEach { s ->
            val semanaIdx = (DateUtils.dayOfMonth(s.fechaISO) - 1) / 7
            if (semanaIdx in 0 until numSemanas) buckets[semanaIdx]++
        }
        val metaSemana = (objetivoDia * 7).coerceAtLeast(1)
        val barData = buckets.map { (it.toFloat() / metaSemana).coerceIn(0f, 1f) }
        val barLabels = (1..numSemanas).map { "S$it" }

        val diasTranscurridos = DateUtils.dayOfMonth(hoy)
        return baseState(prefs, periodo = StatsPeriod.MONTH).copy(
            pausas = completas.size,
            pausasLabel = "Pausas (mes)",
            minutosActivos = completas.sumOf { it.duracionMin },
            cumplimientoPct = pct(completas.size, objetivoDia * diasTranscurridos.coerceAtLeast(1)),
            barData = barData,
            barLabels = barLabels,
            barCaption = "Este mes",
            zonasTrabajadas = computeZonas(completas),
            coberturaZonas = cobertura(prefs, completas)
        )
    }

    private fun baseState(prefs: BreakPrefs, periodo: StatsPeriod) = WellBeingUiState(
        periodo = periodo,
        insight = BreakPlanner.insightForObjetivo(prefs.objetivo),
        isLoading = false
    )

    private fun barrasPorDia(dates: List<String>, completas: List<PauseSession>, objetivoDia: Int): List<Float> =
        dates.map { d ->
            val count = completas.count { it.fechaISO == d }
            (count.toFloat() / objetivoDia.coerceAtLeast(1)).coerceIn(0f, 1f)
        }

    private fun pct(completadas: Int, objetivo: Int): Int =
        ((completadas.toFloat() / objetivo.coerceAtLeast(1)) * 100).toInt().coerceAtMost(100)

    /** Cuántas de las zonas objetivo del usuario se trabajaron en el periodo. */
    private fun cobertura(prefs: BreakPrefs, completas: List<PauseSession>): String {
        if (prefs.zonas.isEmpty()) return ""
        val trabajadas = completas.map { it.bodyPart }.filter { it.isNotBlank() }.distinct()
        val cubiertas = prefs.zonas.count { z -> trabajadas.any { matchesZona(z, it) } }
        return "$cubiertas de ${prefs.zonas.size} zonas objetivo trabajadas"
    }

    private fun computeZonas(completas: List<PauseSession>): List<Pair<String, Float>> {
        val total = completas.size
        if (total == 0) return emptyList()
        return completas
            .filter { it.bodyPart.isNotBlank() }
            .groupBy { it.bodyPart }
            .map { (zona, lista) ->
                val intensidad = (lista.size.toFloat() / total).coerceIn(0.2f, 1f)
                zona.replaceFirstChar { it.uppercase() } to intensidad
            }
            .sortedByDescending { it.second }
    }
}
