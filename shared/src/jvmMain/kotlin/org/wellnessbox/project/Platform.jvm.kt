package org.wellnessbox.project

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()

actual fun getCurrentDateISO(): String =
    java.time.LocalDate.now().toString()

actual fun currentTimeMillis(): Long = System.currentTimeMillis()

actual fun getCurrentMinutesOfDay(): Int =
    java.time.LocalTime.now().let { it.hour * 60 + it.minute }

actual fun getCurrentDayOfWeekMonday0(): Int =
    java.time.LocalDate.now().dayOfWeek.value - 1