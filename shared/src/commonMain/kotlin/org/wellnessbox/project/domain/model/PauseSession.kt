package org.wellnessbox.project.domain.model

data class PauseSession(
    val id: String = "",
    val activityId: String = "",
    val activityTitle: String = "",
    val bodyPart: String = "",
    val duracionMin: Int = 0,
    val completada: Boolean = false,
    val fechaISO: String = "",
    val timestamp: Long = 0L
)
