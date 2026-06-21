package org.wellnessbox.project

import web.navigator.navigator

class JsPlatform: Platform {
    private val userAgent = navigator.userAgent
    private val browserList = listOf("Chrome", "Firefox", "Safari", "Edge")

    override val name: String = userAgent.findAnyOf(browserList, ignoreCase = true)
            ?.let { (startIndex) -> userAgent.substring(startIndex).substringBefore(" ") }
            ?: "Unknown"
}

actual fun getPlatform(): Platform = JsPlatform()

actual fun getCurrentDateISO(): String =
    js("new Date().toISOString().split('T')[0]").unsafeCast<String>()

actual fun currentTimeMillis(): Long =
    js("Date.now()").unsafeCast<Double>().toLong()

actual fun getCurrentMinutesOfDay(): Int =
    js("(new Date().getHours()*60 + new Date().getMinutes())").unsafeCast<Int>()

actual fun getCurrentDayOfWeekMonday0(): Int =
    js("((new Date().getDay()+6)%7)").unsafeCast<Int>()