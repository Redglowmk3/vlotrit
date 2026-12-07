package nl.ritbon.app

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

internal data class CommunityAnnouncement(val id: String, val title: String, val message: String)

private fun getRemoteText(url: String, userAgent: String): String? {
    val connection = (URL("$url?refresh=${System.currentTimeMillis()}").openConnection() as HttpURLConnection).apply {
        connectTimeout = 8000
        readTimeout = 8000
        requestMethod = "GET"
        setRequestProperty("User-Agent", userAgent)
        setRequestProperty("Accept", "text/plain, application/json")
        setRequestProperty("Cache-Control", "no-cache")
        setRequestProperty("Pragma", "no-cache")
    }
    return try {
        if (connection.responseCode !in 200..299) null
        else connection.inputStream.bufferedReader().use { it.readText() }
    } finally { connection.disconnect() }
}

/** Push notifications come only from announcement.json. */
internal fun fetchCommunityAnnouncement(context: Context): CommunityAnnouncement? {
    val payload = getRemoteText(CommunityAnnouncementWorker.ANNOUNCEMENT_URL, "VLOTRIT Android/1.57 (announcements)") ?: return null
    val data = runCatching { JSONObject(payload) }.getOrNull() ?: return null
    if (!data.optBoolean("enabled", false)) return null
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    val language = prefs.getString("setting_language", "en") ?: "en"
    val title = data.optString("title_$language").ifBlank { data.optString("title").ifBlank { "VLOTRIT" } }.trim()
    val message = data.optString("message_$language").ifBlank { data.optString("message") }.trim()
    if (message.isBlank()) return null
    val digest = MessageDigest.getInstance("SHA-256").digest("$title\n$message".toByteArray()).joinToString("") { "%02x".format(it) }
    val id = "${data.optString("id").trim()}:$digest"
    return CommunityAnnouncement(id, title, message)
}

/** The plain text file is only the message shown at the top of Info; it never creates a notification. */
internal data class InfoMessage(val text: String)

internal fun fetchInfoMessage(): InfoMessage? {
    val text = getRemoteText(INFO_MESSAGE_URL, "VLOTRIT Android/1.57 (info message)")
        ?.lineSequence()?.filterNot { it.trimStart().startsWith("#") }?.joinToString("\n")?.trim().orEmpty()
    return text.takeIf { it.isNotBlank() }?.let(::InfoMessage)
}

internal fun cachedInfoMessage(context: Context): InfoMessage? = context
    .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    .getString("info_message_text", "")
    ?.trim()?.takeIf(String::isNotBlank)?.let(::InfoMessage)

internal fun storeInfoMessage(context: Context, message: InfoMessage?) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        .putString("info_message_text", message?.text.orEmpty()).apply()
}

internal const val INFO_MESSAGE_URL = "https://raw.githubusercontent.com/Redglowmk3/vlotrit/main/bericht.txt"
