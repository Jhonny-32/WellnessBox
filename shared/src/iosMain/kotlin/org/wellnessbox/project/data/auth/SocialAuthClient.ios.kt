package org.wellnessbox.project.data.auth

// iOS: Apple Sign-In se implementa de forma nativa con ASAuthorization y Google con
// el SDK de GoogleSignIn (CocoaPods). Pendiente de configurar en el target iOS.
actual class SocialAuthClient actual constructor() {
    actual fun isGoogleSupported(): Boolean = false
    actual fun isAppleSupported(): Boolean = false
    actual suspend fun signInWithGoogle(): Result<Unit> =
        Result.failure(NotImplementedError("Google Sign-In no implementado en iOS todavía."))
    actual suspend fun signInWithApple(): Result<Unit> =
        Result.failure(NotImplementedError("Apple Sign-In no implementado en iOS todavía."))
}
