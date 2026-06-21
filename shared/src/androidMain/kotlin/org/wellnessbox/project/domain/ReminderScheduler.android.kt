package org.wellnessbox.project.domain

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.provider.Settings
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import org.wellnessbox.project.data.local.AppContext
import java.util.concurrent.TimeUnit

private const val REMINDER_WORK_NAME = "wellness_reminders"

/** Un canal por combinación de sonido/vibración (los canales son inmutables en Android). */
internal fun reminderChannelId(sonidos: Boolean, vibracion: Boolean): String =
    "wellness_pausas_s${if (sonidos) 1 else 0}_v${if (vibracion) 1 else 0}"

/** Crea (si no existe) el canal con el sonido/vibración indicados y devuelve su id. */
internal fun ensureReminderChannel(ctx: Context, sonidos: Boolean, vibracion: Boolean): String {
    val id = reminderChannelId(sonidos, vibracion)
    val manager = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (manager.getNotificationChannel(id) == null) {
        val channel = NotificationChannel(
            id,
            "Pausas " + (if (sonidos) "🔊" else "🔇") + (if (vibracion) "📳" else ""),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Avisos para tomar tus pausas activas durante la jornada."
            enableVibration(vibracion)
            if (!sonidos) {
                setSound(null, null)
            } else {
                setSound(Settings.System.DEFAULT_NOTIFICATION_URI, null)
            }
        }
        manager.createNotificationChannel(channel)
    }
    return id
}

actual class ReminderScheduler actual constructor() {

    actual fun schedule(prefs: BreakPrefs) {
        val ctx = AppContext.app

        if (!prefs.notificaciones) {
            cancel()
            return
        }

        // Asegura que el canal correspondiente exista antes de notificar.
        ensureReminderChannel(ctx, prefs.sonidos, prefs.vibracion)

        val data = workDataOf(
            "horaInicio" to prefs.horaInicioMin,
            "horaFin" to prefs.horaFinMin,
            "dias" to prefs.diasTrabajo.joinToString(","),
            "almuerzo" to prefs.almuerzoHabilitado,
            "sonidos" to prefs.sonidos,
            "vibracion" to prefs.vibracion
        )

        // WorkManager exige un periodo mínimo de 15 minutos.
        val periodo = prefs.frecuenciaMin.toLong().coerceAtLeast(15L)
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(periodo, TimeUnit.MINUTES)
            .setInputData(data)
            .build()

        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
            REMINDER_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    actual fun cancel() {
        WorkManager.getInstance(AppContext.app).cancelUniqueWork(REMINDER_WORK_NAME)
    }
}
