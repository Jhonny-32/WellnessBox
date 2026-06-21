package org.wellnessbox.project.data.auth

// Web/JS: el login social usaría el flujo web de Firebase (signInWithPopup). Pendiente.
actual class SocialAuthClient actual constructor() {
    actual fun isGoogleSupported(): Boolean = false
    actual fun isAppleSupported(): Boolean = false
    actual suspend fun signInWithGoogle(): Result<Unit> =
        Result.failure(UnsupportedOperationException("Login social no soportado en Web todavía."))
    actual suspend fun signInWithApple(): Result<Unit> =
        Result.failure(UnsupportedOperationException("Login social no soportado en Web todavía."))
}
