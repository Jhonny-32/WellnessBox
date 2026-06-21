package org.wellnessbox.project.data.auth

// Desktop/JVM: el login social no aplica en este target.
actual class SocialAuthClient actual constructor() {
    actual fun isGoogleSupported(): Boolean = false
    actual fun isAppleSupported(): Boolean = false
    actual suspend fun signInWithGoogle(): Result<Unit> =
        Result.failure(UnsupportedOperationException("Login social no soportado en JVM."))
    actual suspend fun signInWithApple(): Result<Unit> =
        Result.failure(UnsupportedOperationException("Login social no soportado en JVM."))
}
