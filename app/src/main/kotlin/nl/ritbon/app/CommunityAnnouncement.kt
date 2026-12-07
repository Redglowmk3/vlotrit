package nl.ritbon.app

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

internal data class CommunityAnnouncement(val id: String, val title: String, val message: String)

/** Reads the simple editable text file first, then supports the existing multilingual JSON file. */
internal fun fetchCommunityAnnouncement(context: Context): CommunityAnnouncement? {
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    fun download(url: String): String? {
        val connection = (URL("$url?refresh=${System.currentTimeMillis()}").openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "VLOTRIT Android/1.56 (community messages)")
            setRequestProperty("Accept", "text/plain, application/json")
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("Pragma", "no-cache")
        }
        return try {
            if (connection.responseCode !in 200..299) null
            else connection.inputStream.bufferedReader().use { it.readText() }
        } finally { connection.disconnect() }
    }
    fun digest(value: String): String = MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }

    val plainText = runCatching { download(ANNOUNCEMENT_TEXT_URL) }.getOrNull()
        ?.lineSequence()?.filterNot { it.trimStart().startsWith("#") }?.joinToString("\n")?.trim().orEmpty()
    if (plainText.isNotBlank()) return CommunityAnnouncement(digest(plainText), "VLOTRIT", plainText)

    val payload = runCatching { download(CommunityAnnouncementWorker.ANNOUNCEMENT_URL) }.getOrNull() ?: return null
    val data = runCatching { JSONObject(payload) }.getOrNull() ?: return null
    if (!data.optBoolean("enabled", false)) return null
    val language = prefs.getString("setting_language", "en") ?: "en"
    val title = data.optString("title_$language").ifBlank { data.optString("title").ifBlank { "VLOTRIT" } }.trim()
    val message = data.optString("message_$language").ifBlank { data.optString("message") }.trim()
    if (message.isBlank()) return null
    val contentId = "${data.optString("id").trim()}:${digest("$title\n$message")}"
    return CommunityAnnouncement(contentId, title, message)
}

internal fun rememberCommunityAnnouncement(context: Context, announcement: CommunityAnnouncement?) {
    val edit = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
    if (announcement == null) {
        edit.putBoolean("community_message_enabled", false)
    } else {
        edit.putBoolean("community_message_enabled", true)
            .putString("community_message_id", announcement.id)
            .putString("community_message_title", announcement.title)
            .putString("community_message_body", announcement.message)
            .putLong("community_message_checked_at", System.currentTimeMillis())
    }
    edit.apply()
}

internal fun cachedCommunityAnnouncement(context: Context): CommunityAnnouncement? {
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    if (!prefs.getBoolean("community_message_enabled", false)) return null
    val body = prefs.getString("community_message_body", "").orEmpty().trim()
    if (body.isBlank()) return null
    return CommunityAnnouncement(
        prefs.getString("community_message_id", "cached").orEmpty(),
        prefs.getString("community_message_title", "VLOTRIT").orEmpty(),
        body
    )
}

internal const val ANNOUNCEMENT_TEXT_URL = "https://raw.githubusercontent.com/Redglowmk3/vlotrit/main/bericht.txt"
