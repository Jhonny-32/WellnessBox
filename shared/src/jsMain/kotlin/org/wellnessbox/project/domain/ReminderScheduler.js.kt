package org.wellnessbox.project.domain

// Web/JS: se implementaría con la Notifications API del navegador. Pendiente.
actual class ReminderScheduler actual constructor() {
    actual fun schedule(prefs: BreakPrefs) {}
    actual fun cancel() {}
}
