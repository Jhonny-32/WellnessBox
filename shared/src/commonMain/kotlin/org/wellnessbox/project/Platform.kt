package org.wellnessbox.project

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun getCurrentDateISO(): String

expect fun currentTimeMillis(): Long

/** Minutos transcurridos desde medianoche en hora local (0..1439). */
expect fun getCurrentMinutesOfDay(): Int

/** Día de la semana local con 0 = Lunes … 6 = Domingo. */
expect fun getCurrentDayOfWeekMonday0(): Int