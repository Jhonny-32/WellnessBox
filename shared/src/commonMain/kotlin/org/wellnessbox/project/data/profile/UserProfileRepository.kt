package org.wellnessbox.project.data.profile

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val fullName: String = "",
    val email: String = "",
    val occupation: String = "",
    val wellnessGoal: String = "",        // = objetivo del onboarding
    val focusModeEnabled: Boolean = false,
    val onboardingCompleted: Boolean = false,
    // Preferencias capturadas en el onboarding (fuente única, sincronizada).
    val rangoEdad: String = "",
    val horaInicio: String = "09:00",
    val horaFin: String = "18:00",
    val diasTrabajo: String = "L,M,X,J,V",     // CSV de iniciales
    val almuerzoHabilitado: Boolean = true,
    val frecuenciaMin: Int = 45,
    val duracionMin: Int = 3,
    val intensidad: String = "Moderada",
    val zonas: String = "",                    // CSV de zonas elegidas
    val notificacionesHabilitadas: Boolean = true,
    val sonidos: Boolean = true,
    val vibracion: Boolean = true
)

class UserProfileRepository {

    private val firestore = Firebase.firestore

    suspend fun createProfile(userId: String, profile: UserProfile) {
        firestore.collection("users")
            .document(userId)
            .set(profile)
    }

    /** Flujo en tiempo real del perfil del usuario (emite desde caché local y en vivo). */
    fun profileFlow(userId: String): Flow<UserProfile?> =
        firestore.collection("users").document(userId)
            .snapshots
            .map { snapshot -> if (snapshot.exists) snapshot.data<UserProfile>() else null }
            .catch { emit(null) }

    suspend fun getProfile(userId: String): UserProfile? {
        val snapshot = firestore.collection("users")
            .document(userId)
            .get()
        return if (snapshot.exists) snapshot.data<UserProfile>() else null
    }

    /** Indica si el usuario ya completó el onboarding, según su perfil en Firestore. */
    suspend fun isOnboardingCompleted(userId: String): Boolean =
        runCatching { getProfile(userId)?.onboardingCompleted == true }.getOrDefault(false)

    suspend fun updateFocusMode(userId: String, enabled: Boolean) {
        firestore.collection("users")
            .document(userId)
            .update("focusModeEnabled" to enabled)
    }

    /** Actualiza solo los campos indicados del perfil (merge), sin tocar el resto. */
    suspend fun updateFields(userId: String, vararg fields: Pair<String, Any?>) {
        firestore.collection("users")
            .document(userId)
            .update(*fields)
    }
}