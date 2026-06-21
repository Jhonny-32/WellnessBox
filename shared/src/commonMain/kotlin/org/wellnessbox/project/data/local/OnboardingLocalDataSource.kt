package org.wellnessbox.project.data.local

import org.wellnessbox.project.domain.model.OnboardingData

class OnboardingLocalDataSource(private val db: WellnessDatabase?) {

    fun save(data: OnboardingData) {
        db?.userOnboardingQueries?.insertOrReplace(
            user_id = data.userId,
            nombre = data.nombre,
            rango_edad = data.rangoEdad,
            objetivo = data.objetivo,
            hora_inicio = data.horaInicio,
            hora_fin = data.horaFin,
            dias_trabajo = data.diasTrabajo,
            almuerzo_habilitado = if (data.almuerzoHabilitado) 1L else 0L,
            frecuencia_min = data.frecuenciaMin.toLong(),
            duracion_min = data.duracionMin.toLong(),
            intensidad = data.intensidad,
            zonas = data.zonas,
            notificaciones_habilitadas = if (data.notificacionesHabilitadas) 1L else 0L,
            onboarding_completado = if (data.onboardingCompletado) 1L else 0L
        )
    }

    fun isCompleted(userId: String): Boolean {
        return db?.userOnboardingQueries
            ?.getByUserId(userId)
            ?.executeAsOneOrNull()
            ?.onboarding_completado == 1L
    }

    fun getOnboarding(userId: String) =
        db?.userOnboardingQueries?.getByUserId(userId)?.executeAsOneOrNull()

    /** Marca el onboarding como completado localmente (inserta la fila si no existe). */
    fun markCompleted(userId: String) {
        val queries = db?.userOnboardingQueries ?: return
        queries.transaction {
            queries.insertEmptyIfAbsent(userId)
            queries.updateCompletado(userId)
        }
    }
}
