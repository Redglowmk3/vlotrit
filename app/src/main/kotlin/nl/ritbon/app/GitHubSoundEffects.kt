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
        "vehicle_saved", "reminder_saved", "receipt_shared", "export_ready", "medal_unlocked",
        "planner_opened", "route_favorite_selected", "destination_reached", "station_selected",
        "charger_selected", "reminder_soon", "report_ready", "trips_imported", "odometer_updated",
        "workday_saved", "button_click"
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
            setRequestProperty("User-Agent", "VLOTRIT Android/1.61 (sound effects)")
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
        val notes = when (name) {
            "button_click" -> listOf(ToneGenerator.TONE_PROP_ACK to 55)
            "horn" -> listOf(ToneGenerator.TONE_PROP_ACK to 250)
            "trip_stop", "workday_stop", "destination_reached" -> listOf(ToneGenerator.TONE_PROP_BEEP2 to 140, ToneGenerator.TONE_PROP_BEEP to 100)
            "favorite_saved", "route_favorite_selected", "odometer_updated" -> listOf(ToneGenerator.TONE_PROP_BEEP to 75, ToneGenerator.TONE_PROP_BEEP2 to 110)
            "report_ready", "trips_imported", "workday_saved", "medal_unlocked" -> listOf(ToneGenerator.TONE_PROP_BEEP to 85, ToneGenerator.TONE_PROP_BEEP to 85, ToneGenerator.TONE_PROP_BEEP2 to 140)
            "reminder_soon" -> listOf(ToneGenerator.TONE_PROP_BEEP2 to 90, ToneGenerator.TONE_PROP_BEEP to 180)
            "station_selected", "charger_selected", "planner_opened", "route_ready" -> listOf(ToneGenerator.TONE_PROP_BEEP to 100)
            else -> listOf(ToneGenerator.TONE_PROP_BEEP to 160)
        }
        fun playNote(index: Int) {
            if (index >= notes.size) { runCatching { generator.release() }; return }
            val (tone, duration) = notes[index]
            runCatching { generator.startTone(tone, duration) }
            main.postDelayed({ playNote(index + 1) }, duration + 45L)
        }
        playNote(0)
    }
}



