package org.wellnessbox.project.data.sessions

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.DocumentSnapshot
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import org.wellnessbox.project.domain.model.PauseSession

@Serializable
private data class SessionDto(
    val activityId: String = "",
    val activityTitle: String = "",
    val bodyPart: String = "",
    val duracionMin: Int = 0,
    val completada: Boolean = false,
    val fechaISO: String = "",
    val timestamp: Long = 0L
)

class SessionRepository {
    private val firestore = Firebase.firestore

    private fun DocumentSnapshot.toPauseSession(): PauseSession {
        val dto = data<SessionDto>()
        return PauseSession(
            id = id,
            activityId = dto.activityId,
            activityTitle = dto.activityTitle,
            bodyPart = dto.bodyPart,
            duracionMin = dto.duracionMin,
            completada = dto.completada,
            fechaISO = dto.fechaISO,
            timestamp = dto.timestamp
        )
    }

    /**
     * Flujo en tiempo real con todas las sesiones del usuario. Firestore emite de
     * inmediato desde su caché local y vuelve a emitir ante cada cambio (incluido el
     * guardado de una nueva pausa), por lo que las pantallas se actualizan en vivo
     * sin recargar manualmente.
     */
    fun sessionsFlow(userId: String): Flow<List<PauseSession>> =
        firestore
            .collection("users").document(userId)
            .collection("sessions")
            .snapshots
            .map { snapshot -> snapshot.documents.map { it.toPauseSession() } }
            .catch { emit(emptyList()) }

    suspend fun saveSession(userId: String, session: PauseSession) {
        firestore
            .collection("users").document(userId)
            .collection("sessions")
            .add(SessionDto(
                activityId = session.activityId,
                activityTitle = session.activityTitle,
                bodyPart = session.bodyPart,
                duracionMin = session.duracionMin,
                completada = session.completada,
                fechaISO = session.fechaISO,
                timestamp = session.timestamp
            ))
    }

    suspend fun getSessionsForDate(userId: String, fechaISO: String): List<PauseSession> {
        return runCatching {
            firestore
                .collection("users").document(userId)
                .collection("sessions")
                .where { "fechaISO" equalTo fechaISO }
                .get()
                .documents
                .map { doc ->
                    val dto = doc.data<SessionDto>()
                    PauseSession(
                        id = doc.id,
                        activityId = dto.activityId,
                        activityTitle = dto.activityTitle,
                        bodyPart = dto.bodyPart,
                        duracionMin = dto.duracionMin,
                        completada = dto.completada,
                        fechaISO = dto.fechaISO,
                        timestamp = dto.timestamp
                    )
                }
        }.getOrDefault(emptyList())
    }

    /**
     * Devuelve las sesiones cuyo [PauseSession.fechaISO] está entre [startISO] y
     * [endISO] (ambos incluidos). Filtra en memoria con comparación lexicográfica
     * de strings "yyyy-MM-dd", que equivale a la comparación cronológica y evita
     * índices compuestos en Firestore.
     */
    suspend fun getSessionsBetween(userId: String, startISO: String, endISO: String): List<PauseSession> {
        return runCatching {
            firestore
                .collection("users").document(userId)
                .collection("sessions")
                .get()
                .documents
                .map { doc ->
                    val dto = doc.data<SessionDto>()
                    PauseSession(
                        id = doc.id,
                        activityId = dto.activityId,
                        activityTitle = dto.activityTitle,
                        bodyPart = dto.bodyPart,
                        duracionMin = dto.duracionMin,
                        completada = dto.completada,
                        fechaISO = dto.fechaISO,
                        timestamp = dto.timestamp
                    )
                }
                .filter { it.fechaISO.isNotBlank() && it.fechaISO >= startISO && it.fechaISO <= endISO }
        }.getOrDefault(emptyList())
    }

    suspend fun getStreakDays(userId: String): Int {
        return runCatching {
            val fechas = firestore
                .collection("users").document(userId)
                .collection("sessions")
                .where { "completada" equalTo true }
                .get()
                .documents
                .map { it.data<SessionDto>().fechaISO }
                .filter { it.isNotBlank() }
                .distinct()
                .sortedDescending()

            if (fechas.isEmpty()) return@runCatching 0

            var streak = 0
            var expected = fechas.first()
            for (fecha in fechas) {
                if (fecha == expected) {
                    streak++
                    expected = previousDateISO(expected)
                } else {
                    break
                }
            }
            streak
        }.getOrDefault(0)
    }

    // Resta un día a una fecha en formato "yyyy-MM-dd" sin librerías externas
    private fun previousDateISO(dateISO: String): String {
        val parts = dateISO.split("-")
        if (parts.size != 3) return dateISO
        var year = parts[0].toIntOrNull() ?: return dateISO
        var month = parts[1].toIntOrNull() ?: return dateISO
        var day = parts[2].toIntOrNull() ?: return dateISO

        day--
        if (day < 1) {
            month--
            if (month < 1) { month = 12; year-- }
            day = daysInMonth(month, year)
        }
        return "${year.toString().padStart(4,'0')}-${month.toString().padStart(2,'0')}-${day.toString().padStart(2,'0')}"
    }

    private fun daysInMonth(month: Int, year: Int): Int = when (month) {
        1,3,5,7,8,10,12 -> 31
        4,6,9,11 -> 30
        2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
        else -> 30
    }
}
