package nl.ritbon.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.content.pm.PackageManager
import android.Manifest
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

class CommunityAnnouncementWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean("setting_community_announcements", true)) return Result.success()
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return Result.success()
        return try {
            val connection = (URL(ANNOUNCEMENT_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10000; readTimeout = 10000; requestMethod = "GET"
                setRequestProperty("User-Agent", "VLOTRIT Android/1.50 (announcement polling)")
                setRequestProperty("Accept", "application/json")
            }
            val payload = try {
                if (connection.responseCode !in 200..299) return Result.success()
                connection.inputStream.bufferedReader().use { it.readText() }
            } finally { connection.disconnect() }
            val announcement = JSONObject(payload)
            val id = announcement.optString("id").trim()
            if (!announcement.optBoolean("enabled", false) || id.isBlank() || id == prefs.getString("last_community_announcement", "")) return Result.success()
            val language = prefs.getString("setting_language", "en") ?: "en"
            val title = announcement.optString("title_$language").ifBlank { announcement.optString("title").ifBlank { "VLOTRIT" } }
            val body = announcement.optString("message_$language").ifBlank { announcement.optString("message") }.trim()
            if (body.isBlank()) return Result.success()
            val channelId = "vlotrit_community_announcements"
            val manager = applicationContext.getSystemService(NotificationManager::class.java)
            if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel(channelId, "VLOTRIT mededelingen", NotificationManager.IMPORTANCE_DEFAULT))
            val openApp = PendingIntent.getActivity(applicationContext, 741, Intent(applicationContext, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            manager.notify(id.hashCode(), NotificationCompat.Builder(applicationContext, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title).setContentText(body).setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(openApp).setAutoCancel(true).build())
            prefs.edit().putString("last_community_announcement", id).apply()
            Result.success()
        } catch (_: java.net.SocketTimeoutException) { Result.retry() }
        catch (_: java.io.IOException) { Result.retry() }
        catch (_: Exception) { Result.success() }
    }

    companion object { const val ANNOUNCEMENT_URL = "https://raw.githubusercontent.com/Redglowmk3/vlotrit/main/announcement.json" }
}
