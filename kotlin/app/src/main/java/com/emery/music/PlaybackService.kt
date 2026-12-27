package com.emery.music

import android.app.PendingIntent
import android.content.Context
import android.content.SharedPreferences
import android.media.audiofx.Equalizer
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null
    private var player: ExoPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var prefs: SharedPreferences? = null
    private var consecutiveErrors = 0

    // Timer de sono mora no servico: na tela ele dependia de
    // recomposicao, que para com a tela apagada ou o app em segundo
    // plano, e a musica seguia tocando a noite inteira.
    private val timerRunnable = Runnable {
        player?.pause()
        prefs?.edit()
            ?.putInt("timer-minutos", 0)
            ?.putLong("timer-termina-em", 0)
            ?.apply()
    }

    private val prefsListener =
        SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            when (key) {
                "timer-minutos", "timer-termina-em", "timer-fim-musica" ->
                    applySleepTimer()
            }
        }

    private fun applySleepTimer() {
        val p = prefs ?: return
        val exo = player ?: return
        handler.removeCallbacks(timerRunnable)
        val endsAt = p.getLong("timer-termina-em", 0)
        if (p.getInt("timer-minutos", 0) > 0 && endsAt > 0) {
            val wait = endsAt - System.currentTimeMillis()
            if (wait <= 0) {
                exo.pause()
                p.edit().putInt("timer-minutos", 0).putLong("timer-termina-em", 0).apply()
            } else {
                handler.postDelayed(timerRunnable, wait)
            }
        }
        // No fim desta musica: pausa no fim do item, inclusive com
        // repetir uma faixa e na ultima da fila, onde a troca de
        // musica observada pela tela nunca acontecia.
        exo.setPauseAtEndOfMediaItems(p.getBoolean("timer-fim-musica", false))
    }

    private fun clearEndOfSongTimer() {
        prefs?.edit()?.putBoolean("timer-fim-musica", false)?.apply()
        player?.setPauseAtEndOfMediaItems(false)
    }

    override fun onCreate() {
        super.onCreate()
        prefs = getSharedPreferences("emery", Context.MODE_PRIVATE)
        val exo = ExoPlayer.Builder(this)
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
        player = exo
        fun recordRecent(mediaItem: MediaItem?) {
            // Recentes gravados no servico: musica tocada com a tela
            // apagada tambem entra, sem depender da tela.
            val id = mediaItem?.mediaId?.toLongOrNull() ?: return
            val p = prefs ?: return
            val current = p.getString("recentes-v1", "")?.split(",")
                ?.mapNotNull { it.toLongOrNull() } ?: emptyList()
            if (current.firstOrNull() == id) return
            val updated = (listOf(id) + current.filter { it != id }).take(50)
            p.edit().putString("recentes-v1", updated.joinToString(",")).apply()
        }
        exo.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                consecutiveErrors = 0
                if (exo.playWhenReady) recordRecent(mediaItem)
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    consecutiveErrors = 0
                    // Toque numa faixa: a transicao pode chegar antes
                    // do play, entao comecar a tocar tambem registra.
                    recordRecent(exo.currentMediaItem)
                    return
                }
                // A pausa no fim do item desarma o timer, para o
                // proximo play nao pausar de novo no mesmo ponto.
                val p = prefs ?: return
                if (!p.getBoolean("timer-fim-musica", false)) return
                val duration = exo.duration
                val atEnd = exo.playbackState == Player.STATE_ENDED ||
                    (duration > 0 && exo.currentPosition >= duration - 1500)
                if (atEnd) clearEndOfSongTimer()
            }

            override fun onPlayerError(error: PlaybackException) {
                // Erro nao e mais silencioso: avisa e pula a faixa.
                // Erros seguidos param de pular para nao girar a fila
                // inteira quando nada toca.
                consecutiveErrors++
                Toast.makeText(
                    this@PlaybackService,
                    "Não foi possível tocar esta música",
                    Toast.LENGTH_SHORT
                ).show()
                if (consecutiveErrors > 5 || !exo.hasNextMediaItem()) {
                    exo.pause()
                    return
                }
                val wasPlaying = exo.playWhenReady
                exo.seekToNextMediaItem()
                exo.prepare()
                if (wasPlaying) exo.play()
            }
        })
        prefs?.registerOnSharedPreferenceChangeListener(prefsListener)
        applySleepTimer()
        val openApp = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        Eq.attach(this, exo.audioSessionId)
        mediaSession = MediaSession.Builder(this, exo)
            .setSessionActivity(openApp)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val exo = mediaSession?.player
        if (exo == null || !exo.playWhenReady || exo.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(timerRunnable)
        prefs?.unregisterOnSharedPreferenceChangeListener(prefsListener)
        Eq.release()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        player = null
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
            val saved = prefs.getString("eqBandas", null)?.split(",")
                ?.mapNotNull { it.toIntOrNull() }?.takeIf { it.size == 5 }
            // Quem nunca mexeu comeca no Plano. O padrao antigo,
            // gravado so por abrir as configuracoes, tambem vira
            // Plano uma vez; depois disso a escolha e do usuario.
            val oldDefault = listOf(4, 2, 0, 1, 3)
            val bands = when {
                saved == null -> listOf(0, 0, 0, 0, 0)
                saved == oldDefault &&
                    !prefs.getBoolean("eq-padrao-plano-v1", false) &&
                    prefs.getString("eqPreset", "Personalizado") == "Personalizado" ->
                    listOf(0, 0, 0, 0, 0)
                else -> saved
            }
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
