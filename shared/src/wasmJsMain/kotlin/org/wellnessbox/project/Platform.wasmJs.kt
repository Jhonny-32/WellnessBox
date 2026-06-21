package org.wellnessbox.project

class WasmPlatform: Platform {
    override val name: String = "Web with Kotlin/Wasm"
}

actual fun getPlatform(): Platform = WasmPlatform()

actual fun getCurrentDateISO(): String = "1970-01-01"

actual fun currentTimeMillis(): Long = 0L

actual fun getCurrentMinutesOfDay(): Int = 0

actual fun getCurrentDayOfWeekMonday0(): Int = 0