package org.wellnessbox.project.data.auth

/**
 * Cliente de inicio de sesión social. La obtención del token/credencial es específica
 * de cada plataforma (Credential Manager en Android, ASAuthorization en iOS, etc.),
 * por eso es `expect/actual`. Cada implementación ejecuta el flujo nativo y autentica
 * contra Firebase, devolviendo [Result] de éxito o error.
 */
expect class SocialAuthClient() {

    /** Si la plataforma actual puede iniciar sesión con Google. */
    fun isGoogleSupported(): Boolean

    /** Si la plataforma actual puede iniciar sesión con Apple. */
    fun isAppleSupported(): Boolean

    /** Lanza el flujo nativo de Google y autentica en Firebase. */
    suspend fun signInWithGoogle(): Result<Unit>

    /** Lanza el flujo nativo de Apple y autentica en Firebase. */
    suspend fun signInWithApple(): Result<Unit>
}
