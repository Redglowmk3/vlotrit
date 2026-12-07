package nl.ritbon.app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

internal const val VLOTRIT_PUSH_TOPIC = "vlotrit_users"

internal fun updateVlotritPushSubscription(context: Context, enabled: Boolean) {
    if (FirebaseApp.getApps(context).isEmpty()) return
    val messaging = FirebaseMessaging.getInstance()
    if (enabled) messaging.subscribeToTopic(VLOTRIT_PUSH_TOPIC)
    else messaging.unsubscribeFromTopic(VLOTRIT_PUSH_TOPIC)
}

class VlotritFirebaseMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean("setting_community_announcements", true)) {
            runCatching { updateVlotritPushSubscription(this, true) }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean("setting_community_announcements", true)) return
        val title = message.data["title"] ?: message.notification?.title ?: "VLOTRIT"
        val body = message.data["message"] ?: message.notification?.body.orEmpty()
        if (body.isBlank()) return
        val id = message.data["id"] ?: "${System.currentTimeMillis()}"
        rememberCommunityAnnouncement(this, CommunityAnnouncement(id, title, body))
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return

        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(
                CHANNEL_ID, "VLOTRIT mededelingen", NotificationManager.IMPORTANCE_DEFAULT
            ))
        }
        val openApp = PendingIntent.getActivity(
            this, 742, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        manager.notify(id.hashCode(), NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build())
        prefs.edit().putString("last_community_announcement", id).apply()
    }

    companion object { private const val CHANNEL_ID = "vlotrit_community_announcements" }
}
