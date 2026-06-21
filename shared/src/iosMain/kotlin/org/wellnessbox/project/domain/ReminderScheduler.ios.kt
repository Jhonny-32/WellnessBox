package org.wellnessbox.project.domain

// iOS: se implementaría con UNUserNotificationCenter (notificaciones locales). Pendiente.
actual class ReminderScheduler actual constructor() {
    actual fun schedule(prefs: BreakPrefs) { /* TODO iOS */ }
    actual fun cancel() { /* TODO iOS */ }
}
