package nl.ritbon.app

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.json.JSONObject

internal fun scheduleMaintenanceAlerts(context: Context, reminder: JSONObject) {
    val date = runCatching { LocalDate.parse(reminder.optString("date")) }.getOrNull() ?: return
    val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    listOf(30 to "over een maand", 7 to "over een week", 1 to "morgen").forEach { (days, whenText) ->
        val at = date.minusDays(days.toLong()).atTime(LocalTime.of(9, 0)).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (at <= System.currentTimeMillis()) return@forEach
        val id = (reminder.optString("id") + ":" + days).hashCode()
        val intent = Intent(context, MaintenanceReminderReceiver::class.java)
            .putExtra("title", "${reminder.optString("kind", "Herinnering")} $whenText")
            .putExtra("text", "${reminder.optString("vehicleName", "Je voertuig")} · ${reminder.optString("licensePlate")}".trim())
        val pending = PendingIntent.getBroadcast(context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
    }
}

class MaintenanceReminderReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        GitHubSoundEffects.play(context, "reminder_soon", prefs.getBoolean("setting_sound_effects", true))
        val id = "vlotrit_maintenance_reminders"
        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel(id, "Voertuigherinneringen", NotificationManager.IMPORTANCE_DEFAULT))
        val notification = NotificationCompat.Builder(context, id)
            .setSmallIcon(R.drawable.vlotrit_logo)
            .setContentTitle(intent.getStringExtra("title") ?: "Voertuigherinnering")
            .setContentText(intent.getStringExtra("text") ?: "Controleer je herinnering in VLOTRIT.")
            .setAutoCancel(true)
            .build()
        manager.notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
    }
}

internal fun scheduleLongTripReminder(context: Context, prefs: android.content.SharedPreferences, startedAt: Long) {
    cancelLongTripReminder(context, prefs)
    val intent = Intent(context, LongTripReminderReceiver::class.java).putExtra("started_at", startedAt)
    val pending = PendingIntent.getBroadcast(context, LONG_TRIP_REMINDER_REQUEST, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, startedAt + 4L * 60L * 60L * 1000L, pending)
}

internal fun cancelLongTripReminder(context: Context, prefs: android.content.SharedPreferences) {
    val intent = Intent(context, LongTripReminderReceiver::class.java)
    val pending = PendingIntent.getBroadcast(context, LONG_TRIP_REMINDER_REQUEST, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
}

private const val LONG_TRIP_REMINDER_REQUEST = 4471

class LongTripReminderReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_RUNNING, false) || prefs.getLong(KEY_STARTED_AT, 0L) != intent.getLongExtra("started_at", -1L)) return
        GitHubSoundEffects.play(context, "reminder_soon", prefs.getBoolean("setting_sound_effects", true))
        val channelId = "vlotrit_trip_duration"
        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel(channelId, "Ritduur herinnering", NotificationManager.IMPORTANCE_DEFAULT))
        manager.notify(4471, NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("VLOTRIT")
            .setContentText("Ben je gaan kamperen op de parkeerplaats, of ben je vergeten de rit te stoppen?")
            .setAutoCancel(true).build())
    }
}

