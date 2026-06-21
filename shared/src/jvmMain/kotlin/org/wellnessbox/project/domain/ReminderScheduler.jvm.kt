package org.wellnessbox.project.domain

// JVM/Desktop: sin recordatorios.
actual class ReminderScheduler actual constructor() {
    actual fun schedule(prefs: BreakPrefs) {}
    actual fun cancel() {}
}
