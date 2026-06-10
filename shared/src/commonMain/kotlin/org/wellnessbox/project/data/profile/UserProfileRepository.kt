package org.wellnessbox.project.data.profile

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val fullName: String = "",
    val email: String = "",
    val occupation: String = "",
    val wellnessGoal: String = "",
    val focusModeEnabled: Boolean = false
)

class UserProfileRepository {

    private val firestore = Firebase.firestore

    suspend fun createProfile(userId: String, profile: UserProfile) {
        firestore.collection("users")
            .document(userId)
            .set(profile)
    }

    suspend fun getProfile(userId: String): UserProfile? {
        val snapshot = firestore.collection("users")
            .document(userId)
            .get()
        return if (snapshot.exists) snapshot.data<UserProfile>() else null
    }

    suspend fun updateFocusMode(userId: String, enabled: Boolean) {
        firestore.collection("users")
            .document(userId)
            .update("focusModeEnabled" to enabled)
    }
}