package org.wellnessbox.project.data.activities

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlinx.serialization.Serializable

@Serializable
data class Ejercicio(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val difficulty: String = "",
    val duration: String = "",
    val image: String = "",
    val instructions: List<String> = emptyList(),
    val bodyPart: String = ""
)

class ActivitiesRepository {

    private val firestore = Firebase.firestore

    suspend fun getBodyParts(): List<String> {
        return firestore.collection("pausas_activas")
            .get()
            .documents
            .map { it.id }
            .sorted()
    }

    suspend fun getEjerciciosByBodyPart(bodyPart: String): List<Ejercicio> {
        return firestore.collection("pausas_activas")
            .document(bodyPart)
            .collection("ejercicios")
            .get()
            .documents
            .map { doc ->
                doc.data<Ejercicio>().copy(id = doc.id, bodyPart = bodyPart)
            }
    }

    /**
     * Devuelve el catálogo completo de ejercicios. Es contenido estático, así que se
     * cachea en memoria a nivel de proceso: la primera carga hace las lecturas a
     * Firestore y las siguientes (al volver a la pestaña) se sirven al instante.
     */
    suspend fun getAllEjercicios(forceRefresh: Boolean = false): Map<String, List<Ejercicio>> {
        cache?.let { if (!forceRefresh) return it }
        val bodyParts = getBodyParts()
        val all = bodyParts.associateWith { getEjerciciosByBodyPart(it) }
        cache = all
        return all
    }

    companion object {
        // Caché compartida del catálogo entre instancias del repositorio.
        private var cache: Map<String, List<Ejercicio>>? = null
    }
}
