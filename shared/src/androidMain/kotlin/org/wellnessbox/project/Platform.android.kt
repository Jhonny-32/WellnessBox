package org.wellnessbox.project

import android.os.Build

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

actual fun getCurrentDateISO(): String =
    java.time.LocalDate.now().toString()

actual fun currentTimeMillis(): Long = System.currentTimeMillis()

actual fun getCurrentMinutesOfDay(): Int =
    java.time.LocalTime.now().let { it.hour * 60 + it.minute }

actual fun getCurrentDayOfWeekMonday0(): Int =
    java.time.LocalDate.now().dayOfWeek.value - 1 // DayOfWeek: Monday=1..Sunday=7