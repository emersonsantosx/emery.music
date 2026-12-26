package com.emery.music

import android.app.PendingIntent
import android.content.Context
import android.media.audiofx.Equalizer
import android.content.Intent
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()
        val openApp = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        Eq.attach(this, player.audioSessionId)
        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(openApp)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        Eq.release()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }
}

/**
 * Equalizador de verdade, ligado a sessao de audio do ExoPlayer.
 * As 5 bandas da interface sao mapeadas para as bandas do aparelho
 * pela frequencia central mais perto.
 */
object Eq {
    private var equalizer: Equalizer? = null
    private val centers = listOf(60_000, 230_000, 910_000, 3_600_000, 14_000_000)

    fun attach(context: Context, audioSessionId: Int) {
        release()
        try {
            val eq = Equalizer(0, audioSessionId)
            eq.enabled = true
            equalizer = eq
            val prefs = context.getSharedPreferences("emery", Context.MODE_PRIVATE)
            val bands = prefs.getString("eqBandas", null)?.split(",")
                ?.mapNotNull { it.toIntOrNull() }?.takeIf { it.size == 5 }
                ?: listOf(4, 2, 0, 1, 3)
            apply(bands)
        } catch (_: Exception) {
            equalizer = null
        }
    }

    fun apply(bandsDb: List<Int>) {
        val eq = equalizer ?: return
        try {
            val range = eq.bandLevelRange
            for ((index, center) in centers.withIndex()) {
                var best: Short = 0
                var bestDiff = Int.MAX_VALUE
                for (band in 0 until eq.numberOfBands) {
                    val diff = kotlin.math.abs(eq.getCenterFreq(band.toShort()) - center)
                    if (diff < bestDiff) { bestDiff = diff; best = band.toShort() }
                }
                val level = (bandsDb.getOrElse(index) { 0 } * 100)
                    .coerceIn(range[0].toInt(), range[1].toInt()).toShort()
                eq.setBandLevel(best, level)
            }
            eq.enabled = true
        } catch (_: Exception) {}
    }

    fun release() {
        try { equalizer?.release() } catch (_: Exception) {}
        equalizer = null
    }
}
