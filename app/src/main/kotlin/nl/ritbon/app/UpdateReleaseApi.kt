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
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

internal data class AppRelease(val versionName: String, val apkUrl: String, val notes: String)

internal fun fetchLatestRelease(repository: String, sinceVersion: String? = null): AppRelease {
    require(Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$").matches(repository))
    val connection = (URL("https://api.github.com/repos/$repository/releases/latest").openConnection() as HttpURLConnection).apply {
        connectTimeout = 12000
        readTimeout = 12000
        setRequestProperty("Accept", "application/vnd.github+json")
        setRequestProperty("User-Agent", "VLOTRIT Android updater")
    }
    return try {
        if (connection.responseCode !in 200..299) error("Geen openbare VLOTRIT-release gevonden.")
        val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        val version = json.optString("tag_name").trim().removePrefix("v").removePrefix("V")
        val assets = json.optJSONArray("assets") ?: error("De nieuwste release bevat geen APK.")
        val apk = (0 until assets.length()).mapNotNull { assets.optJSONObject(it) }
            .firstOrNull { it.optString("name") == "Vlotrit.apk" } ?: error("De GitHub-release bevat geen Vlotrit.apk.")
        AppRelease(version, apk.getString("browser_download_url"), json.optString("body").trim())
    } finally { connection.disconnect() }
}

internal fun compareVersionNames(left: String, right: String): Int {
    val a = Regex("\\d+").findAll(left).map { it.value.toInt() }.toList()
    val b = Regex("\\d+").findAll(right).map { it.value.toInt() }.toList()
    for (index in 0 until maxOf(a.size, b.size)) {
        val diff = a.getOrElse(index) { 0 }.compareTo(b.getOrElse(index) { 0 })
        if (diff != 0) return diff
    }
    return 0
}

private const val UPDATE_NOTIFICATION_ID = 22
private const val UPDATE_NOTIFICATION_CHANNEL = "vlotrit_update_available"

internal fun postUpdateAvailableNotification(context: Context, prefs: android.content.SharedPreferences, release: AppRelease) {
    if (!prefs.getBoolean("setting_update_notifications", false)) return
    if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
    if (prefs.getString("update_notification_version", "") == release.versionName) return
    val manager = context.getSystemService(NotificationManager::class.java)
    if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel(UPDATE_NOTIFICATION_CHANNEL, "App-updates", NotificationManager.IMPORTANCE_DEFAULT))
    val openApp = PendingIntent.getActivity(context, UPDATE_NOTIFICATION_ID, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val body = "VLOTRIT ${release.versionName} is beschikbaar. Open Info om de update te bekijken."
    manager.notify(UPDATE_NOTIFICATION_ID, NotificationCompat.Builder(context, UPDATE_NOTIFICATION_CHANNEL)
        .setSmallIcon(android.R.drawable.stat_sys_download_done)
        .setContentTitle("Nieuwe VLOTRIT-update")
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setContentIntent(openApp)
        .setAutoCancel(true)
        .build())
    prefs.edit().putString("update_notification_version", release.versionName).apply()
}
