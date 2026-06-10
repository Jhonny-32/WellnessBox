package org.wellnessbox.project.data.activities

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlinx.serialization.Serializable

@Serializable
data class Activity(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val durationMin: Int = 0,
    val difficulty: String = "",
    val icon: String = "",
    val isRecommended: Boolean = false,
    val order: Int = 0
)

class ActivitiesRepository {

    private val firestore = Firebase.firestore

    suspend fun getAll(): List<Activity> {
        return firestore.collection("activities")
            .orderBy("order")
            .get()
            .documents
            .map { doc ->
                doc.data<Activity>().copy(id = doc.id)
            }
    }

    suspend fun getByCategory(category: String): List<Activity> {
        return firestore.collection("activities")
            .where { "category" equalTo category }
            .get()
            .documents
            .map { doc -> doc.data<Activity>().copy(id = doc.id) }
            .sortedBy { it.order }
    }

    suspend fun getCategories(): List<String> {
        return firestore.collection("activities")
            .get()
            .documents
            .map { doc -> doc.data<Activity>().category }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    suspend fun getRecommended(): Activity? {
        return firestore.collection("activities")
            .where { "isRecommended" equalTo true }
            .get()
            .documents
            .firstOrNull()
            ?.let { doc -> doc.data<Activity>().copy(id = doc.id) }
    }
}