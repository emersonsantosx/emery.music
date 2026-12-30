package com.emery.music

import android.app.PendingIntent
import android.content.Context
import android.content.SharedPreferences
import android.media.audiofx.Equalizer
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.Toast
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null

    // Crossfade de verdade pede dois reprodutores: um ExoPlayer so
    // rende uma faixa por vez, entao o fim de uma musica nunca
    // misturaria com o comeco da proxima. Sao dois pares iguais,
    // os dois capazes de segurar a fila inteira. O ativo e o que a
    // sessao expoe, com notificacao, foco de audio e controles. O
    // reserva fica parado ate perto do fim da faixa, quando recebe
    // a mesma fila ja posicionado na proxima musica e comeca a
    // tocar em silencio. No comeco do fade a sessao troca para
    // ele: tela, letra, foto, notificacao e controles ja sao da
    // musica nova enquanto a antiga some por baixo. No fim do
    // fade o antigo para, limpa e vira o reserva da proxima troca.
    // Como os dois seguram a fila, terminar a troca e trocar de
    // papel, sem seek, sem rebuffer e sem os dois tocando a mesma
    // musica em pontos diferentes.
    private var activePlayer: ExoPlayer? = null
    private var standbyPlayer: ExoPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var prefs: SharedPreferences? = null
    private var consecutiveErrors = 0
    // O contador de erros so zera depois de reproducao sustentada:
    // zerar na troca de faixa fazia a propria troca causada pelo
    // erro apagar a contagem e a fila girar para sempre.
    private val clearErrorsRunnable = Runnable { consecutiveErrors = 0 }

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA)
        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
        .build()

    private class FadeState(
        val outgoing: ExoPlayer,
        val incoming: ExoPlayer,
        val outgoingIndex: Int,
        val targetIndex: Int,
        val queueHash: Int,
        val fadeMs: Long,
        val outgoingDurationMs: Long
    ) {
        var lastIncomingPositionMs: Long = 0
        var lastTickAtMs: Long = SystemClock.elapsedRealtime()
    }

    private var fade: FadeState? = null
    private var armedSignature: Int? = null
    private var armedTargetIndex: Int = -1
    private var armErrorSignature: Pair<Int, Int>? = null

    // Timer de sono mora no servico: na tela ele dependia de
    // recomposicao, que para com a tela apagada ou o app em segundo
    // plano, e a musica seguia tocando a noite inteira.
    private val timerRunnable = Runnable {
        activePlayer?.pause()
        prefs?.edit()
            ?.putInt("timer-minutos", 0)
            ?.putLong("timer-termina-em", 0)
            ?.apply()
    }

    private val monitorRunnable = Runnable { tickCrossfade() }

    private val prefsListener =
        SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            when (key) {
                "timer-minutos", "timer-termina-em", "timer-fim-musica" -> {
                    applySleepTimer()
                    scheduleMonitor(0)
                }
                "crossfade-segundos" -> scheduleMonitor(0)
            }
        }

    private fun applySleepTimer() {
        val p = prefs ?: return
        val exo = activePlayer ?: return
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
        // musica observada pela tela nunca acontecia. Durante um
        // fade o ativo ja e a musica nova, entao o timer passa a
        // valer para o fim dela, e o antigo ja esta marcado para
        // parar no fim dele pelo proprio fade.
        exo.setPauseAtEndOfMediaItems(p.getBoolean("timer-fim-musica", false))
    }

    private fun clearEndOfSongTimer() {
        prefs?.edit()?.putBoolean("timer-fim-musica", false)?.apply()
        activePlayer?.setPauseAtEndOfMediaItems(false)
    }

    private fun recordRecent(mediaItem: MediaItem?) {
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

    // Assinatura da fila fisica: se a fila muda depois de armar o
    // reserva, embaralhar, inserir, remover, reordenar ou trocar
    // de lista, a copia dele fica velha e precisa ser refeita.
    private fun queueHash(player: Player, includeRepeat: Boolean): Int {
        var hash = player.mediaItemCount * 31
        if (includeRepeat) hash += player.repeatMode
        for (i in 0 until player.mediaItemCount) {
            hash = hash * 31 + player.getMediaItemAt(i).mediaId.hashCode()
        }
        return hash
    }

    private fun crossfadeSeconds(): Int =
        (prefs?.getInt("crossfade-segundos", 5) ?: 5).coerceIn(0, 10)

    private fun scheduleMonitor(delayMs: Long) {
        handler.removeCallbacks(monitorRunnable)
        handler.postDelayed(monitorRunnable, delayMs)
    }

    private fun disarm() {
        armedSignature = null
        armedTargetIndex = -1
    }

    private fun armStandby(active: ExoPlayer, targetIndex: Int, signature: Int) {
        val standby = standbyPlayer ?: return
        val items = (0 until active.mediaItemCount).map { active.getMediaItemAt(it) }
        // O reserva nunca pede foco de audio: quem segura o foco
        // durante o fade e o reprodutor que esta saindo, senao o
        // pedido do novo pausaria o antigo no comeco da mistura.
        standby.setAudioAttributes(audioAttributes, false)
        standby.volume = 0f
        standby.setMediaItems(items, targetIndex, 0)
        standby.repeatMode = active.repeatMode
        standby.shuffleModeEnabled = false
        standby.playbackParameters = active.playbackParameters
        standby.setPauseAtEndOfMediaItems(false)
        standby.prepare()
        standby.pause()
        // Equalizador nas duas sessoes de audio: sem isso a musica
        // nova entraria sem equalizacao e o timbre pularia no fim
        // do fade, quando ela virasse a unica.
        Eq.attach(this, standby.audioSessionId)
        armedSignature = signature
        armedTargetIndex = targetIndex
        if (armErrorSignature?.second != targetIndex) armErrorSignature = null
    }

    private fun applyFadeVolumes(progress: Float) {
        val f = fade ?: return
        // Curva de potencia igual: o volume que sai e o que entra
        // se cruzam sem mergulho no meio, como nos players de
        // referencia. Rampa reta dos dois lados soa como um buraco.
        val angle = progress.coerceIn(0f, 1f) * (PI / 2).toFloat()
        f.outgoing.volume = cos(angle)
        f.incoming.volume = sin(angle)
    }

    private fun startFade(active: ExoPlayer, targetIndex: Int, fadeMs: Long, durationMs: Long) {
        val incoming = standbyPlayer ?: return
        val outgoing = active
        incoming.volume = 0f
        if (incoming.currentMediaItemIndex != targetIndex || incoming.currentPosition > 250) {
            incoming.seekTo(targetIndex, 0)
        }
        incoming.repeatMode = outgoing.repeatMode
        incoming.playbackParameters = outgoing.playbackParameters
        // O antigo para no fim dele em vez de avancar sozinho para
        // a mesma musica nova e tocar duplicado em silencio.
        outgoing.setPauseAtEndOfMediaItems(true)
        fade = FadeState(
            outgoing = outgoing,
            incoming = incoming,
            outgoingIndex = outgoing.currentMediaItemIndex,
            targetIndex = targetIndex,
            queueHash = queueHash(outgoing, includeRepeat = false),
            fadeMs = fadeMs,
            outgoingDurationMs = durationMs
        )
        disarm()
        mediaSession?.setPlayer(incoming)
        activePlayer = incoming
        standbyPlayer = outgoing
        incoming.play()
        recordRecent(incoming.currentMediaItem)
        applyFadeVolumes(0f)
    }

    // Terminar o fade, por qualquer caminho: fim natural, pausa,
    // pulo, seek, fila editada ou interrupcao. O novo fica como
    // ativo com volume cheio e foco de audio, o antigo para, limpa
    // e vira reserva. Um caminho so, para nenhum estado ficar
    // preso no meio da mistura.
    private fun commitFade() {
        val f = fade ?: return
        fade = null
        disarm()
        f.incoming.volume = 1f
        f.incoming.setAudioAttributes(audioAttributes, true)
        if (f.incoming.playWhenReady &&
            f.incoming.playbackState != Player.STATE_ENDED
        ) {
            f.incoming.play()
        }
        f.outgoing.pause()
        f.outgoing.stop()
        f.outgoing.clearMediaItems()
        f.outgoing.volume = 1f
        f.outgoing.setPauseAtEndOfMediaItems(false)
        f.outgoing.setAudioAttributes(audioAttributes, false)
        activePlayer = f.incoming
        standbyPlayer = f.outgoing
        applySleepTimer()
        scheduleMonitor(200)
    }

    private fun updateFade(f: FadeState) {
        val now = SystemClock.elapsedRealtime()
        val incomingPosition = f.incoming.currentPosition
        val positionDelta = incomingPosition - f.lastIncomingPositionMs
        val timeDelta = now - f.lastTickAtMs
        f.lastIncomingPositionMs = incomingPosition
        f.lastTickAtMs = now
        // Seek na musica nova durante o fade: a posicao pula muito
        // mais do que o tempo que passou. Termina o fade e o seek
        // ja vale na musica nova, sem o antigo tocando por baixo.
        val seeked = f.incoming.isPlaying && timeDelta > 0 &&
            abs(positionDelta - timeDelta) > 1500
        when {
            // Pausa, timer ou fone arrancado: os dois param, a
            // musica nova fica pausada onde estava.
            !f.incoming.playWhenReady -> commitFade()
            // Pulo manual, tocar outra musica ou fila editada no
            // meio do fade: a musica nova ja e a ativa, so falta
            // tirar o antigo de baixo e devolver o volume cheio.
            f.incoming.currentMediaItemIndex != f.targetIndex -> commitFade()
            queueHash(f.incoming, includeRepeat = false) != f.queueHash -> commitFade()
            seeked -> commitFade()
            f.outgoing.currentMediaItemIndex != f.outgoingIndex -> commitFade()
            else -> {
                val remaining = f.outgoingDurationMs - f.outgoing.currentPosition
                // Interrupcao no antigo, foco perdido ou fone: ele
                // parou antes do fim e o novo seguiria sozinho.
                // Pausa os dois juntos, como uma pausa normal.
                if (!f.outgoing.isPlaying && remaining > 300 &&
                    f.outgoing.playbackState == Player.STATE_READY
                ) {
                    // Ligacao: quem segurava o foco era o antigo.
                    // Nao pausar o novo, ele assume o foco no commit
                    // e a retomada automatica nao se perde. Fone
                    // arrancado e pausa de verdade: os dois param.
                    val focusLoss = f.outgoing.playbackSuppressionReason ==
                        Player.PLAYBACK_SUPPRESSION_REASON_TRANSIENT_AUDIO_FOCUS_LOSS
                    if (!focusLoss) f.incoming.pause()
                    commitFade()
                    return
                }
                val progress =
                    (1f - remaining.toFloat() / f.fadeMs.toFloat()).coerceIn(0f, 1f)
                applyFadeVolumes(progress)
                if (progress >= 1f ||
                    f.outgoing.playbackState == Player.STATE_ENDED
                ) {
                    commitFade()
                }
            }
        }
    }

    private fun tickCrossfade() {
        val currentFade = fade
        if (currentFade != null) {
            updateFade(currentFade)
            if (fade != null) scheduleMonitor(40)
            return
        }
        val active = activePlayer ?: return
        val seconds = crossfadeSeconds()
        if (seconds <= 0) {
            // Desligado nas configuracoes, como o zero do Samsung
            // Music. A mudanca de preferencia religa o monitor.
            disarm()
            if (active.volume != 1f) active.volume = 1f
            return
        }
        if (!active.playWhenReady) {
            // Pausado nao tem fade para preparar. O play religa o
            // monitor pelo listener, sem acordar o servico a toa.
            return
        }
        if (active.playbackState != Player.STATE_READY) {
            scheduleMonitor(400)
            return
        }
        if (active.volume != 1f) active.volume = 1f
        // Timer no fim desta musica manda pausar, nao misturar com
        // a proxima. Sem crossfade nessa troca.
        if (prefs?.getBoolean("timer-fim-musica", false) == true) {
            disarm()
            return
        }
        val duration = active.duration
        if (duration <= 0) {
            scheduleMonitor(500)
            return
        }
        // Proxima de verdade, ja contando repetir uma, repetir a
        // fila e fim da fila sem repetir. Aleatorio e da fila
        // fisica, entao a proxima posicao e a proxima musica.
        val targetIndex = active.nextMediaItemIndex
        if (targetIndex == C.INDEX_UNSET || active.mediaItemCount == 0) {
            disarm()
            return
        }
        val remaining = duration - active.currentPosition
        // Musica curta nao vira so fade: no maximo metade dela. E
        // se a proxima e curta, o fade nao passa dela, para nao
        // atravessar duas trocas de uma vez.
        var fadeMs = minOf(seconds * 1000L, duration / 2)
        val standby = standbyPlayer
        if (standby != null && armedTargetIndex == targetIndex && standby.duration > 0) {
            fadeMs = minOf(fadeMs, (standby.duration * 4 / 5).coerceAtLeast(400L))
        }
        if (fadeMs < 400) {
            scheduleMonitor(500)
            return
        }
        if (remaining > fadeMs + 4000) {
            scheduleMonitor((remaining - fadeMs - 4000).coerceIn(100, 1000))
            return
        }
        // Armar alguns segundos antes: o reserva carrega a fila e
        // prepara a proxima musica com calma, para o fade comecar
        // na hora certa e nao quando o arquivo resolver abrir.
        val signature = queueHash(active, includeRepeat = true)
        if (armedSignature != signature || armedTargetIndex != targetIndex) {
            if (armErrorSignature == (signature to targetIndex)) {
                // A proxima musica nao abriu no reserva: sem fade
                // nessa troca, a troca natural e o tratamento de
                // erro de sempre cuidam dela.
                return
            }
            armStandby(active, targetIndex, signature)
        }
        if (remaining <= fadeMs && remaining >= 350) {
            // Seek para o finzinho encurta o fade para o que resta,
            // em vez de nao misturar ou comecar atrasado.
            startFade(active, targetIndex, minOf(fadeMs, remaining), duration)
            scheduleMonitor(40)
            return
        }
        scheduleMonitor((remaining - fadeMs).coerceIn(40, 500))
    }

    private fun buildPlayer(handleAudioFocus: Boolean): ExoPlayer =
        ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, handleAudioFocus)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()

    private fun playerListener(player: ExoPlayer): Player.Listener =
        object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                if (player !== activePlayer) return
                handler.removeCallbacks(clearErrorsRunnable)
                armErrorSignature = null
                if (player.playWhenReady) recordRecent(mediaItem)
                scheduleMonitor(0)
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (player !== activePlayer) return
                if (isPlaying) {
                    handler.removeCallbacks(clearErrorsRunnable)
                    handler.postDelayed(clearErrorsRunnable, 3000)
                    // Toque numa faixa: a transicao pode chegar antes
                    // do play, entao comecar a tocar tambem registra.
                    recordRecent(player.currentMediaItem)
                    scheduleMonitor(0)
                    return
                }
                // A pausa no fim do item desarma o timer, para o
                // proximo play nao pausar de novo no mesmo ponto.
                val p = prefs ?: return
                if (!p.getBoolean("timer-fim-musica", false)) return
                val duration = player.duration
                val atEnd = player.playbackState == Player.STATE_ENDED ||
                    (duration > 0 && player.currentPosition >= duration - 1500)
                if (atEnd) clearEndOfSongTimer()
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (player !== activePlayer) return
                if (playWhenReady) {
                    scheduleMonitor(0)
                } else if (fade?.incoming === player) {
                    commitFade()
                }
            }

            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                if (player === activePlayer) scheduleMonitor(0)
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                if (player === activePlayer) scheduleMonitor(0)
            }

            override fun onPlayerError(error: PlaybackException) {
                val f = fade
                if (f != null && player === f.outgoing) {
                    // O antigo quebrou no meio da mistura: a musica
                    // nova ja esta tocando, so termina o fade.
                    commitFade()
                    return
                }
                if (player !== activePlayer) {
                    // Reserva armado com a proxima musica quebrada:
                    // marca para nao tentar armar de novo a cada
                    // volta do monitor e deixa a troca natural
                    // tratar o erro como sempre tratou.
                    if (player === standbyPlayer) {
                        armErrorSignature = armedSignature?.let { it to armedTargetIndex }
                        disarm()
                    }
                    return
                }
                // Erro nao e mais silencioso: avisa e pula a faixa.
                // Erros seguidos param de pular para nao girar a fila
                // inteira quando nada toca.
                consecutiveErrors++
                Toast.makeText(
                    this@PlaybackService,
                    "Não foi possível tocar esta música",
                    Toast.LENGTH_SHORT
                ).show()
                if (consecutiveErrors > 5 || !player.hasNextMediaItem()) {
                    player.pause()
                    return
                }
                val wasPlaying = player.playWhenReady
                player.seekToNextMediaItem()
                player.prepare()
                if (wasPlaying) player.play()
            }
        }

    override fun onCreate() {
        super.onCreate()
        prefs = getSharedPreferences("emery", Context.MODE_PRIVATE)
        val first = buildPlayer(handleAudioFocus = true)
        val second = buildPlayer(handleAudioFocus = false)
        activePlayer = first
        standbyPlayer = second
        first.addListener(playerListener(first))
        second.addListener(playerListener(second))
        prefs?.registerOnSharedPreferenceChangeListener(prefsListener)
        applySleepTimer()
        val openApp = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        Eq.attach(this, first.audioSessionId)
        mediaSession = MediaSession.Builder(this, first)
            .setSessionActivity(openApp)
            .build()
        scheduleMonitor(0)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val exo = activePlayer
        if (exo == null || !exo.playWhenReady || exo.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(timerRunnable)
        handler.removeCallbacks(monitorRunnable)
        prefs?.unregisterOnSharedPreferenceChangeListener(prefsListener)
        fade = null
        mediaSession?.release()
        mediaSession = null
        activePlayer?.release()
        standbyPlayer?.release()
        activePlayer = null
        standbyPlayer = null
        Eq.release()
        super.onDestroy()
    }
}

/**
 * Equalizador de verdade, ligado as sessoes de audio dos dois
 * reprodutores do crossfade, com as mesmas bandas nos dois para
 * o timbre nao pular na troca. As 5 bandas da interface sao
 * mapeadas para as bandas do aparelho pela frequencia central
 * mais perto.
 */
object Eq {
    private val equalizers = mutableMapOf<Int, Equalizer>()
    private val centers = listOf(60_000, 230_000, 910_000, 3_600_000, 14_000_000)

    fun attach(context: Context, audioSessionId: Int) {
        if (!equalizers.containsKey(audioSessionId)) {
            try {
                val eq = Equalizer(0, audioSessionId)
                eq.enabled = true
                equalizers[audioSessionId] = eq
            } catch (_: Exception) {
                return
            }
        }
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
    }

    fun apply(bandsDb: List<Int>) {
        for (eq in equalizers.values) {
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
    }

    fun release() {
        for (eq in equalizers.values) {
            try { eq.release() } catch (_: Exception) {}
        }
        equalizers.clear()
    }
}
