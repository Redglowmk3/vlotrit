package nl.ritbon.app

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/** Downloads the latest sound from this repository on use, and plays the cached copy offline. */
internal object GitHubSoundEffects {
    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private val allowedNames = setOf(
        "trip_start", "trip_stop", "workday_start", "workday_stop", "fuel_saved",
        "charge_saved", "horn", "fanfare", "easter_egg", "route_ready", "favorite_saved",
        "vehicle_saved", "reminder_saved", "receipt_shared", "export_ready", "medal_unlocked"
    )

    fun play(context: Context, name: String, enabled: Boolean = true) {
        if (!enabled || name !in allowedNames) return
        val app = context.applicationContext
        val cacheDir = File(app.filesDir, "github-sounds").apply { mkdirs() }
        val cached = File(cacheDir, "$name.mp3")
        main.post {
            if (!cached.exists() || cached.length() == 0L || !playFile(cached)) playFallback(name)
        }
        worker.execute {
            val latest = download(name)
            if (latest != null) runCatching { cached.writeBytes(latest) }
        }
    }

    private fun download(name: String): ByteArray? {
        val url = URL("https://raw.githubusercontent.com/Redglowmk3/vlotrit/main/sounds/$name.mp3?refresh=${System.currentTimeMillis()}")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 4000
            readTimeout = 5000
            setRequestProperty("User-Agent", "VLOTRIT Android/1.60 (sound effects)")
            setRequestProperty("Cache-Control", "no-cache")
        }
        return try {
            if (connection.responseCode !in 200..299) null
            else connection.inputStream.use { input ->
                val bytes = input.readBytes()
                bytes.takeIf { it.isNotEmpty() && it.size <= 1_500_000 }
            }
        } catch (_: Exception) { null } finally { connection.disconnect() }
    }

    private fun playFile(file: File): Boolean = try {
        val player = MediaPlayer()
        player.setAudioStreamType(AudioManager.STREAM_MUSIC)
        player.setDataSource(file.absolutePath)
        player.setOnCompletionListener { runCatching { it.release() } }
        player.setOnErrorListener { mediaPlayer, _, _ -> runCatching { mediaPlayer.release() }; true }
        player.prepare()
        player.start()
        true
    } catch (_: Exception) { false }

    private fun playFallback(name: String) {
        val generator = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 80) }.getOrNull() ?: return
        val tone = when (name) {
            "horn" -> ToneGenerator.TONE_PROP_ACK
            "trip_stop", "workday_stop" -> ToneGenerator.TONE_PROP_BEEP2
            else -> ToneGenerator.TONE_PROP_BEEP
        }
        runCatching { generator.startTone(tone, 250) }
        main.postDelayed({ runCatching { generator.release() } }, 400L)
    }
}



