package org.wellnessbox.project.data.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.GoogleAuthProvider
import dev.gitlive.firebase.auth.auth
import org.wellnessbox.project.data.local.AppContext

actual class SocialAuthClient actual constructor() {

    actual fun isGoogleSupported(): Boolean = true

    // Apple solo se admite de forma nativa en iOS; en Android requeriría un flujo
    // web OAuth aparte, que no está habilitado.
    actual fun isAppleSupported(): Boolean = false

    actual suspend fun signInWithGoogle(): Result<Unit> = runCatching {
        val context: Context = AppContext.activity?.get() ?: AppContext.app

        val webClientId = resolveWebClientId(context)
            ?: error(
                "Google Sign-In no está configurado. Habilita el proveedor Google en " +
                    "Firebase Console y reemplaza google-services.json (debe incluir " +
                    "default_web_client_id)."
            )

        val googleIdOption = GetGoogleIdOption.Builder()
            .setServerClientId(webClientId)
            // false = permite elegir cualquier cuenta de Google del dispositivo
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val response = CredentialManager.create(context).getCredential(context, request)
        val googleCredential = GoogleIdTokenCredential.createFrom(response.credential.data)
        val idToken = googleCredential.idToken

        // Autentica en Firebase con la credencial de Google.
        Firebase.auth.signInWithCredential(GoogleAuthProvider.credential(idToken, null))
        Unit
    }

    actual suspend fun signInWithApple(): Result<Unit> =
        Result.failure(UnsupportedOperationException("Inicio con Apple no disponible en Android."))

    /**
     * El plugin google-services genera el recurso `default_web_client_id` en la app
     * cuando hay un cliente OAuth web en google-services.json. Lo leemos por nombre
     * para no acoplar este módulo (librería) a la R de la app.
     */
    private fun resolveWebClientId(context: Context): String? {
        val resId = context.resources.getIdentifier(
            "default_web_client_id", "string", context.packageName
        )
        return if (resId != 0) context.getString(resId) else null
    }
}
