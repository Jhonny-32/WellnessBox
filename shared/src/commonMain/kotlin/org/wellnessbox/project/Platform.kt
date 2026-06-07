package org.wellnessbox.project

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform