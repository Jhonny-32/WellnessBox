package org.wellnessbox.project

import platform.UIKit.UIDevice

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

actual fun getPlatform(): Platform = IOSPlatform()

actual fun currentTimeMillis(): Long =
    (platform.Foundation.NSDate().timeIntervalSince1970 * 1000).toLong()

actual fun getCurrentDateISO(): String {
    val formatter = platform.Foundation.NSDateFormatter()
    formatter.dateFormat = "yyyy-MM-dd"
    formatter.locale = platform.Foundation.NSLocale.localeWithLocaleIdentifier("en_US_POSIX")
    return formatter.stringFromDate(platform.Foundation.NSDate())
}

actual fun getCurrentMinutesOfDay(): Int {
    val cal = platform.Foundation.NSCalendar.currentCalendar
    val comps = cal.components(
        platform.Foundation.NSCalendarUnitHour or platform.Foundation.NSCalendarUnitMinute,
        fromDate = platform.Foundation.NSDate()
    )
    return comps.hour.toInt() * 60 + comps.minute.toInt()
}

actual fun getCurrentDayOfWeekMonday0(): Int {
    val cal = platform.Foundation.NSCalendar.currentCalendar
    val comps = cal.components(platform.Foundation.NSCalendarUnitWeekday, fromDate = platform.Foundation.NSDate())
    // NSCalendar weekday: 1=Domingo..7=Sábado → Lunes=0..Domingo=6
    val w = comps.weekday.toInt()
    return (w + 5) % 7
}