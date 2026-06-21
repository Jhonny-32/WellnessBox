package org.wellnessbox.project.domain

/**
 * Programa recordatorios locales de pausas según las preferencias del usuario.
 * Implementación específica por plataforma (WorkManager en Android, etc.).
 */
expect class ReminderScheduler() {
    /** Programa (o reprograma) los recordatorios. Si `prefs.notificaciones` es false, cancela. */
    fun schedule(prefs: BreakPrefs)

    /** Cancela todos los recordatorios programados. */
    fun cancel()
}
