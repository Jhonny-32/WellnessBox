package org.wellnessbox.project.domain

import org.wellnessbox.project.data.profile.UserProfile

/**
 * Preferencias de pausas derivadas del onboarding/perfil, ya parseadas a tipos útiles.
 */
data class BreakPrefs(
    val horaInicioMin: Int,        // minutos desde medianoche
    val horaFinMin: Int,
    val diasTrabajo: Set<Int>,     // 0 = Lunes … 6 = Domingo
    val almuerzoHabilitado: Boolean,
    val frecuenciaMin: Int,
    val duracionMin: Int,
    val intensidad: String,
    val objetivo: String,
    val zonas: List<String>,
    val notificaciones: Boolean,
    val sonidos: Boolean,
    val vibracion: Boolean
) {
    companion object {
        private val diaIndex = mapOf("L" to 0, "M" to 1, "X" to 2, "J" to 3, "V" to 4, "S" to 5, "D" to 6)

        fun from(p: UserProfile): BreakPrefs = BreakPrefs(
            horaInicioMin = parseHora(p.horaInicio, default = 9 * 60),
            horaFinMin = parseHora(p.horaFin, default = 18 * 60),
            diasTrabajo = p.diasTrabajo.split(",").mapNotNull { diaIndex[it.trim()] }.toSet()
                .ifEmpty { setOf(0, 1, 2, 3, 4) },
            almuerzoHabilitado = p.almuerzoHabilitado,
            frecuenciaMin = if (p.frecuenciaMin > 0) p.frecuenciaMin else 45,
            duracionMin = if (p.duracionMin > 0) p.duracionMin else 3,
            intensidad = p.intensidad.ifBlank { "Moderada" },
            objetivo = p.wellnessGoal,
            zonas = p.zonas.split(",").map { it.trim() }.filter { it.isNotBlank() },
            notificaciones = p.notificacionesHabilitadas,
            sonidos = p.sonidos,
            vibracion = p.vibracion
        )

        private fun parseHora(hhmm: String, default: Int): Int {
            val parts = hhmm.split(":")
            // Tolerante: admite "HH" (minutos = 0) e ignora valores no numéricos.
            val h = parts.getOrNull(0)?.trim()?.toIntOrNull() ?: return default
            val m = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 0
            return (h * 60 + m).coerceIn(0, 24 * 60)
        }
    }
}

/**
 * Motor de pausas: a partir de las preferencias del usuario calcula la meta diaria,
 * la próxima pausa y las recomendaciones. Funciones puras y testeables.
 */
object BreakPlanner {

    private const val ALMUERZO_MIN = 60

    /** Minutos de jornada laboral efectivos (descontando almuerzo). */
    fun workingMinutes(prefs: BreakPrefs): Int {
        var span = prefs.horaFinMin - prefs.horaInicioMin
        if (span <= 0) return 0
        if (prefs.almuerzoHabilitado) span -= ALMUERZO_MIN
        return span.coerceAtLeast(0)
    }

    /** Meta de pausas para un día laboral, según horario y frecuencia. Mínimo 1. */
    fun dailyGoal(prefs: BreakPrefs): Int {
        val span = workingMinutes(prefs)
        if (span <= 0 || prefs.frecuenciaMin <= 0) return 1
        return (span / prefs.frecuenciaMin).coerceIn(1, 30)
    }

    /** ¿El usuario está dentro de su horario laboral ahora mismo? */
    fun isWorkingNow(prefs: BreakPrefs, dayOfWeekMonday0: Int, minutesOfDay: Int): Boolean {
        if (dayOfWeekMonday0 !in prefs.diasTrabajo) return false
        return minutesOfDay in prefs.horaInicioMin until prefs.horaFinMin
    }

    /**
     * Minuto del día de la próxima pausa (>= ahora), o null si ya terminó la jornada
     * o si hoy no es día laboral.
     */
    fun nextBreakMinuteOfDay(prefs: BreakPrefs, dayOfWeekMonday0: Int, minutesOfDay: Int): Int? {
        if (dayOfWeekMonday0 !in prefs.diasTrabajo) return null
        if (prefs.frecuenciaMin <= 0) return null
        if (minutesOfDay < prefs.horaInicioMin) return prefs.horaInicioMin
        var t = prefs.horaInicioMin
        while (t <= minutesOfDay) t += prefs.frecuenciaMin
        return if (t < prefs.horaFinMin) t else null
    }

    /** Etiqueta amigable de la próxima pausa para mostrar en Inicio. */
    fun nextBreakLabel(prefs: BreakPrefs, dayOfWeekMonday0: Int, minutesOfDay: Int): String {
        if (dayOfWeekMonday0 !in prefs.diasTrabajo) return "Hoy es tu día de descanso 🌿"
        val next = nextBreakMinuteOfDay(prefs, dayOfWeekMonday0, minutesOfDay)
            ?: return "Jornada terminada. ¡Buen trabajo hoy! ✅"
        return "Próxima pausa a las ${formatMinutes(next)}"
    }

    fun formatMinutes(minutesOfDay: Int): String {
        val h = (minutesOfDay / 60) % 24
        val m = minutesOfDay % 60
        return "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
    }

    /** Dificultad objetivo equivalente a la intensidad elegida (en minúsculas). */
    fun intensidadToDifficulty(intensidad: String): String = when (intensidad.lowercase()) {
        "suave" -> "fácil"
        "completa" -> "difícil"
        else -> "media" // Moderada
    }

    /** Texto del "dato curioso" personalizado según el objetivo del usuario. */
    fun insightForObjetivo(objetivo: String): String = when {
        objetivo.contains("productividad", ignoreCase = true) ->
            "Pausas cortas y frecuentes recargan tu enfoque: tu cerebro rinde más tras moverte unos minutos. 🚀"
        objetivo.contains("molestias", ignoreCase = true) ->
            "Estirar las zonas tensas mejora la circulación y reduce la rigidez acumulada por estar sentado. 💪"
        objetivo.contains("ambos", ignoreCase = true) ->
            "Combinar movilidad y micro-descansos cuida tu cuerpo y mantiene tu mente fresca durante la jornada. 🌿"
        else ->
            "Cada pausa activa mejora tu circulación y reduce el estrés acumulado. ¡Sigue así!"
    }
}
