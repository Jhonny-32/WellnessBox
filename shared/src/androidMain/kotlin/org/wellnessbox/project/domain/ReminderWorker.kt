package org.wellnessbox.project.domain

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.time.LocalDate
import java.time.LocalTime

/**
 * Se ejecuta periódicamente (cada `frecuenciaMin`). Solo notifica si el momento actual
 * cae dentro del horario y días laborales del usuario, y fuera de la hora de almuerzo.
 */
class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val inicio = inputData.getInt("horaInicio", 9 * 60)
        val fin = inputData.getInt("horaFin", 18 * 60)
        val almuerzo = inputData.getBoolean("almuerzo", true)
        val sonidos = inputData.getBoolean("sonidos", true)
        val vibracion = inputData.getBoolean("vibracion", true)
        val dias = inputData.getString("dias")
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.toSet()
            ?: setOf(0, 1, 2, 3, 4)

        val now = LocalTime.now()
        val minutos = now.hour * 60 + now.minute
        val dow = LocalDate.now().dayOfWeek.value - 1 // Lunes=0..Domingo=6

        val enHorario = dow in dias && minutos in inicio until fin
        val enAlmuerzo = almuerzo && minutos in (13 * 60) until (14 * 60)

        if (enHorario && !enAlmuerzo) {
            postNotification(applicationContext, sonidos, vibracion)
        }
        return Result.success()
    }

    private fun postNotification(ctx: Context, sonidos: Boolean, vibracion: Boolean) {
        // En Android 13+ se requiere permiso runtime; si no está concedido, no notificamos.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                ctx, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val channelId = ensureReminderChannel(ctx, sonidos, vibracion)
        val notification = NotificationCompat.Builder(ctx, channelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Hora de una pausa activa 🧘")
            .setContentText("Tómate un momento para moverte y cuidar tu cuerpo.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(ctx).notify(1001, notification)
    }
}
