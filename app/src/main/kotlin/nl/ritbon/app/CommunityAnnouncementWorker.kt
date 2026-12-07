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

class CommunityAnnouncementWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return try {
            val announcement = fetchCommunityAnnouncement(applicationContext) ?: run {
                rememberCommunityAnnouncement(applicationContext, null)
                return Result.success()
            }
            rememberCommunityAnnouncement(applicationContext, announcement)
            if (!prefs.getBoolean("setting_community_announcements", true) ||
                announcement.id == prefs.getString("last_community_announcement", "")) return Result.success()
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return Result.success()
            val channelId = "vlotrit_community_announcements"
            val manager = applicationContext.getSystemService(NotificationManager::class.java)
            if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel(channelId, "VLOTRIT mededelingen", NotificationManager.IMPORTANCE_DEFAULT))
            val openApp = PendingIntent.getActivity(applicationContext, 741, Intent(applicationContext, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            manager.notify(announcement.id.hashCode(), NotificationCompat.Builder(applicationContext, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(announcement.title).setContentText(announcement.message).setStyle(NotificationCompat.BigTextStyle().bigText(announcement.message))
                .setContentIntent(openApp).setAutoCancel(true).build())
            prefs.edit().putString("last_community_announcement", announcement.id).apply()
            Result.success()
        } catch (_: java.net.SocketTimeoutException) { Result.retry() }
        catch (_: java.io.IOException) { Result.retry() }
        catch (_: Exception) { Result.retry() }
    }

    companion object { const val ANNOUNCEMENT_URL = "https://raw.githubusercontent.com/Redglowmk3/vlotrit/main/announcement.json" }
}
