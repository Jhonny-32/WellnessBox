package org.wellnessbox.project.domain.model

data class OnboardingData(
    val userId: String = "",
    val nombre: String = "",
    val rangoEdad: String = "",
    val objetivo: String = "",
    val horaInicio: String = "09:00",
    val horaFin: String = "18:00",
    val diasTrabajo: String = "L,M,X,J,V",
    val almuerzoHabilitado: Boolean = true,
    val frecuenciaMin: Int = 45,
    val duracionMin: Int = 3,
    val intensidad: String = "Moderada",
    val zonas: String = "",
    val notificacionesHabilitadas: Boolean = true,
    val onboardingCompletado: Boolean = false
)
