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
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin
import java.text.Normalizer
import org.json.JSONArray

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
        // Buffering no meio da mistura: congela o que sai em vez
        // de deixar o fade andar sobre silencio, e encerra se
        // demorar demais (item 16 da auditoria).
        var incomingBufferingSinceMs: Long = 0
        var outgoingBufferingSinceMs: Long = 0
        var frozen: Boolean = false
        // "No fim desta musica" ligado durante a mistura (item
        // 36): a referencia e a musica mais alta no momento de
        // ligar, decidida uma vez e guardada aqui. Sem guardar,
        // a referencia trocaria sozinha quando o fade passasse
        // da metade, que era o problema. Se a referencia e a
        // que esta saindo, a pausa acontece quando ela termina,
        // mesmo com a proxima ja entrando; se e a que esta
        // entrando, vale o fim dela, como fora do crossfade.
        var endOfSongDecided: Boolean = false
        var endOfSongOnOutgoing: Boolean = false
    }

    private var fade: FadeState? = null
    private var armedSignature: Int? = null
    private var armedTargetIndex: Int = -1
    private var armErrorSignature: Pair<Int, Int>? = null
    private var armedAtMs: Long = 0
    // Versao da fila por eventos (O8): muda so quando a linha do
    // tempo do ativo muda de verdade, em vez de recalcular um
    // hash de 2.000 musicas a cada 40ms do fade.
    private var queueVersion: Int = 0
    // Versao da fila que o reserva ja segura (O9): se e a mesma
    // do ativo, armar e so posicionar na proxima, sem copiar a
    // fila inteira de novo.
    private var standbyQueueVersion: Int? = null

    // Timer de sono mora no servico: na tela ele dependia de
    // recomposicao, que para com a tela apagada ou o app em segundo
    // plano, e a musica seguia tocando a noite inteira.
    //
    // Semantica unica, a mesma que a tela explica (itens 36 e
    // 70): o timer de minutos conta tempo de reproducao, nao
    // relogio. So anda enquanto alguma musica esta audivel;
    // pausar, ligacao, foco perdido e carregamento congelam a
    // contagem, e ela nunca expira em silencio com a musica
    // parada. A chave "timer-termina-em" guarda agora o tempo
    // que falta em milissegundos de reproducao (o nome ficou
    // porque a tela le e grava a mesma chave), atualizado pelo
    // servico enquanto toca e ao congelar: o rotulo das
    // configuracoes le esse restante e nao fica velho. Valor
    // grande demais para ser restante e o prazo absoluto da
    // versao antiga, convertido na primeira leitura.
    private var timerArmed: Boolean = false
    // Restante no instante da ancora; congelado, e o restante.
    private var timerRemainingMs: Long = 0
    // uptimeMillis de quando a contagem (re)comecou; nulo e
    // contagem congelada. uptime para no sono profundo, igual
    // ao Handler, entao silencio de aparelho dormindo nao conta.
    private var timerAnchorUptimeMs: Long? = null
    // Gravacao do proprio servico nao pode realimentar o
    // listener e reancorar a contagem no valor gravado, que ja
    // nasce alguns milissegundos velho. O listener do
    // SharedPreferences e chamado na mesma thread do apply.
    private var writingTimerPrefs: Boolean = false

    private val timerRunnable = Runnable {
        if (!timerArmed || timerAnchorUptimeMs == null) return@Runnable
        val remaining = timerRemainingNowMs()
        if (remaining <= 0) {
            expireSleepTimer()
        } else {
            // Grava o restante de tempos em tempos: o rotulo da
            // tela anda junto e, se o processo morrer tocando,
            // o timer retoma do ultimo restante gravado em vez
            // de expirar ou voltar ao comeco.
            persistTimerRemaining(remaining)
            scheduleTimerTick()
        }
    }

    private val monitorRunnable = Runnable { tickCrossfade() }

    private val prefsListener =
        SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            when (key) {
                // Cada chave cuida da sua parte: desligar o fim
                // da musica nao reancora o timer de minutos, e
                // escolher minutos nao troca a referencia do fim
                // da musica no meio de um fade.
                "timer-minutos", "timer-termina-em" -> {
                    if (!writingTimerPrefs) {
                        syncTimedTimerFromPrefs()
                        scheduleMonitor(0)
                    }
                }
                "timer-fim-musica" -> {
                    if (!writingTimerPrefs) {
                        applyEndOfSongSetting()
                        scheduleMonitor(0)
                    }
                }
                "crossfade-segundos" -> scheduleMonitor(0)
            }
        }

    private fun timerRemainingNowMs(): Long {
        if (!timerArmed) return 0
        val anchor = timerAnchorUptimeMs ?: return timerRemainingMs
        val elapsed = SystemClock.uptimeMillis() - anchor
        return (timerRemainingMs - elapsed).coerceAtLeast(0)
    }

    // Musica audivel agora: fora do fade e o ativo tocando;
    // durante o fade, qualquer um dos dois tocando e musica no
    // ar, e a contagem anda uma vez so, sem dobrar nem trocar
    // de dono quando a sessao troca no comeco da mistura.
    private fun audiblePlaying(): Boolean {
        val f = fade
        return if (f != null) {
            f.incoming.isPlaying || f.outgoing.isPlaying
        } else {
            activePlayer?.isPlaying == true
        }
    }

    private fun scheduleTimerTick() {
        handler.removeCallbacks(timerRunnable)
        if (!timerArmed || timerAnchorUptimeMs == null) return
        // Acorda no vencimento ou antes, para gravar o restante.
        val delay = minOf(timerRemainingNowMs(), 10_000L).coerceAtLeast(0)
        handler.postDelayed(timerRunnable, delay)
    }

    private fun persistTimerRemaining(remainingMs: Long) {
        val p = prefs ?: return
        if (p.getLong("timer-termina-em", 0) == remainingMs) return
        writingTimerPrefs = true
        try {
            p.edit().putLong("timer-termina-em", remainingMs).apply()
        } finally {
            writingTimerPrefs = false
        }
    }

    private fun clearTimedTimerPrefs() {
        val p = prefs ?: return
        writingTimerPrefs = true
        try {
            p.edit()
                .putInt("timer-minutos", 0)
                .putLong("timer-termina-em", 0)
                .apply()
        } finally {
            writingTimerPrefs = false
        }
    }

    private fun cancelTimedTimer() {
        timerArmed = false
        timerRemainingMs = 0
        timerAnchorUptimeMs = null
        handler.removeCallbacks(timerRunnable)
    }

    // Contagem congela quando o som para, qualquer que seja o
    // motivo, e o restante gravado e o que a tela mostra.
    private fun freezeTimerCounting() {
        if (!timerArmed || timerAnchorUptimeMs == null) return
        if (audiblePlaying()) return
        val remaining = timerRemainingNowMs()
        timerRemainingMs = remaining
        timerAnchorUptimeMs = null
        handler.removeCallbacks(timerRunnable)
        if (remaining <= 0) expireSleepTimer() else persistTimerRemaining(remaining)
    }

    private fun resumeTimerCounting() {
        if (!timerArmed || timerAnchorUptimeMs != null) return
        if (!audiblePlaying()) return
        timerAnchorUptimeMs = SystemClock.uptimeMillis()
        scheduleTimerTick()
    }

    private fun expireSleepTimer() {
        cancelTimedTimer()
        clearTimedTimerPrefs()
        val f = fade
        if (f != null) {
            // Vencer no meio do crossfade pausa a mistura como
            // ela esta, sem descartar a musica que estava
            // saindo: dar play retoma o fade de onde parou.
            f.outgoing.pause()
            f.incoming.pause()
            resetFadeClocks(f)
        } else {
            activePlayer?.pause()
        }
    }

    private fun syncTimedTimerFromPrefs() {
        val p = prefs ?: return
        val minutes = p.getInt("timer-minutos", 0)
        if (minutes <= 0) {
            cancelTimedTimer()
            return
        }
        var stored = p.getLong("timer-termina-em", 0)
        // Prazo absoluto da versao antiga: vira restante de
        // reproducao a partir de agora. Prazo ja vencido era
        // timer expirado, entao desliga de vez em vez de o
        // rotulo ficar mostrando um minuto que nao existe.
        if (stored > 86_400_000L) {
            val remaining = stored - System.currentTimeMillis()
            if (remaining <= 0) {
                cancelTimedTimer()
                clearTimedTimerPrefs()
                return
            }
            stored = remaining
            persistTimerRemaining(stored)
        }
        if (stored <= 0) {
            cancelTimedTimer()
            clearTimedTimerPrefs()
            return
        }
        val maxRemaining = minutes * 60_000L
        if (stored > maxRemaining) {
            stored = maxRemaining
            persistTimerRemaining(stored)
        }
        // Mesmo timer reaplicado (outra chave mexeu, ou a tela
        // regravou os mesmos valores): a ancora fica, para a
        // contagem nao ganhar os segundos desde a ultima
        // gravacao. Escolha nova chega com restante bem
        // diferente do atual e recomeca daqui.
        if (timerArmed && abs(stored - timerRemainingNowMs()) <= 1500) {
            if (audiblePlaying()) resumeTimerCounting() else freezeTimerCounting()
            return
        }
        timerArmed = true
        timerRemainingMs = stored
        timerAnchorUptimeMs = null
        handler.removeCallbacks(timerRunnable)
        // Ligar o timer pausado nao conta nada ate dar play.
        resumeTimerCounting()
    }

    // Progresso da mistura pelo que falta da musica que sai:
    // metade do fade e onde os volumes se cruzam, entao antes
    // disso a mais alta e a que sai, depois e a que entra.
    private fun fadeProgress(f: FadeState): Float {
        val remaining = f.outgoingDurationMs - f.outgoing.currentPosition
        return (1f - remaining.toFloat() / f.fadeMs.toFloat()).coerceIn(0f, 1f)
    }

    private fun applyEndOfSongSetting() {
        val armed = prefs?.getBoolean("timer-fim-musica", false) == true
        val f = fade
        if (f == null) {
            // No fim desta musica: pausa no fim do item, inclusive
            // com repetir uma faixa e na ultima da fila, onde a
            // troca de musica observada pela tela nunca acontecia.
            activePlayer?.setPauseAtEndOfMediaItems(armed)
            return
        }
        if (!armed) {
            f.endOfSongDecided = false
            f.endOfSongOnOutgoing = false
            f.incoming.setPauseAtEndOfMediaItems(false)
            return
        }
        // Ligado durante o fade: a referencia e decidida agora,
        // pela musica mais alta neste momento, e nao muda mais
        // quando a mistura passar da metade (item 36). Desligar
        // e ligar de novo decide de novo, no momento novo.
        if (f.endOfSongDecided) return
        f.endOfSongDecided = true
        f.endOfSongOnOutgoing = fadeProgress(f) < 0.5f
        f.incoming.setPauseAtEndOfMediaItems(!f.endOfSongOnOutgoing)
    }

    private fun clearEndOfSongTimer() {
        fade?.let {
            it.endOfSongDecided = false
            it.endOfSongOnOutgoing = false
        }
        prefs?.edit()?.putBoolean("timer-fim-musica", false)?.apply()
        activePlayer?.setPauseAtEndOfMediaItems(false)
    }

    // Pausar durante o fade congela a mistura inteira em vez de
    // encerrar e jogar fora o resto da musica que estava
    // saindo, que no comeco do fade ainda e a mais alta. Os
    // relogios do fade zeram aqui e na retomada para o tempo
    // pausado nao parecer um seek nem estourar o prazo do
    // carregamento quando voltar.
    private fun resetFadeClocks(f: FadeState) {
        f.lastIncomingPositionMs = f.incoming.currentPosition
        f.lastTickAtMs = SystemClock.elapsedRealtime()
        f.incomingBufferingSinceMs = 0
        f.outgoingBufferingSinceMs = 0
    }

    private fun freezeFade(f: FadeState) {
        f.outgoing.pause()
        resetFadeClocks(f)
        freezeTimerCounting()
    }

    private fun resumeFade(f: FadeState) {
        // Play durante ligacao com a mistura congelada: quem
        // segura o foco e a que sai, e a que entra tocaria na
        // chamada ate o monitor perceber. Encerra a mistura e
        // a nova assume o foco, suprimida ate a ligacao acabar,
        // com a retomada automatica preservada.
        if (f.outgoing.playbackSuppressionReason ==
            Player.PLAYBACK_SUPPRESSION_REASON_TRANSIENT_AUDIO_FOCUS_LOSS
        ) {
            commitFade()
            return
        }
        resetFadeClocks(f)
        f.outgoing.playbackParameters = f.incoming.playbackParameters
        // Se a que entra estava carregando e a que sai ja estava
        // congelada por isso, ela continua parada ate a nova
        // voltar; o updateFade solta as duas juntas.
        if (!f.frozen && f.outgoing.playbackState != Player.STATE_ENDED) {
            f.outgoing.play()
        }
        resumeTimerCounting()
        scheduleMonitor(0)
    }

    // Chave reserva titulo/artista/album, mesma normalizacao da
    // tela: se o id mudar (arquivo movido, MediaStore refeito),
    // a musica ainda e reconhecida pelo que ela e (item 14).
    private fun reserveKey(mediaItem: MediaItem?): String {
        fun norm(text: String?): String = Normalizer.normalize(
            (text ?: "").lowercase().trim(), Normalizer.Form.NFD
        ).replace(Regex("\\p{Mn}+"), "")
        val meta = mediaItem?.mediaMetadata
        return listOf(
            norm(meta?.title?.toString()),
            norm(meta?.artist?.toString()),
            norm(meta?.albumTitle?.toString())
        ).joinToString("\u0001")
    }

    private fun recordRecent(mediaItem: MediaItem?) {
        // Recentes gravados no servico: musica tocada com a tela
        // apagada tambem entra, sem depender da tela.
        val id = mediaItem?.mediaId?.toLongOrNull() ?: return
        val p = prefs ?: return
        val current = p.getString("recentes-v1", "")?.split(",")
            ?.mapNotNull { it.toLongOrNull() } ?: emptyList()
        if (current.firstOrNull() == id) return
        val currentKeys = try {
            val arr = JSONArray(p.getString("recentes-chaves-v2", "[]") ?: "[]")
            (0 until arr.length()).map { arr.optString(it) }
        } catch (_: Exception) { emptyList() }
        val pairs = current.mapIndexed { index, songId ->
            songId to currentKeys.getOrElse(index) { "" }
        }.filter { it.first != id }
        val updated = (listOf(id to reserveKey(mediaItem)) + pairs).take(50)
        p.edit()
            .putString("recentes-v1", updated.joinToString(",") { it.first.toString() })
            .putString(
                "recentes-chaves-v2",
                JSONArray(updated.map { it.second }).toString()
            )
            .apply()
    }

    // Retomar salvo pelo servico nas transicoes e pausas (item
    // 40): repetir e posicao nao dependem mais do polling da
    // tela, que para com o aplicativo em segundo plano.
    private fun saveResume(player: Player) {
        val p = prefs ?: return
        val id = player.currentMediaItem?.mediaId?.toLongOrNull() ?: return
        p.edit()
            .putLong("retomar-musica", id)
            .putLong("retomar-posicao", player.currentPosition.coerceAtLeast(0))
            .putInt("retomar-repetir", player.repeatMode)
            .apply()
    }

    // Assinatura da fila fisica: versao por eventos mais o modo
    // de repetir. Se a fila muda depois de armar o reserva,
    // embaralhar, inserir, remover, reordenar ou trocar de
    // lista, a versao anda no onTimelineChanged e a copia dele
    // e refeita, sem varrer a fila a cada volta do monitor.
    private fun queueSignature(player: Player, includeRepeat: Boolean): Int =
        queueVersion * 31 + if (includeRepeat) player.repeatMode else 0

    private fun crossfadeSeconds(): Int =
        (prefs?.getInt("crossfade-segundos", 0) ?: 0).coerceIn(0, 10)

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
        // O reserva nunca pede foco de audio: quem segura o foco
        // durante o fade e o reprodutor que esta saindo, senao o
        // pedido do novo pausaria o antigo no comeco da mistura.
        standby.setAudioAttributes(audioAttributes, false)
        standby.volume = 0f
        if (standbyQueueVersion == queueVersion &&
            standby.mediaItemCount == active.mediaItemCount &&
            standby.mediaItemCount > 0
        ) {
            // Ele ja segura esta mesma fila, herdada do fade
            // anterior: armar e so posicionar na proxima musica,
            // sem copiar as 2.000 de novo (O9).
            standby.seekTo(targetIndex, 0)
        } else {
            val items = (0 until active.mediaItemCount).map { active.getMediaItemAt(it) }
            standby.setMediaItems(items, targetIndex, 0)
            standbyQueueVersion = queueVersion
        }
        standby.repeatMode = active.repeatMode
        standby.shuffleModeEnabled = false
        standby.playbackParameters = active.playbackParameters
        standby.setPauseAtEndOfMediaItems(false)
        if (standby.playbackState == Player.STATE_IDLE) standby.prepare()
        standby.pause()
        armedAtMs = SystemClock.elapsedRealtime()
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
        // Fim desta musica ligado nao comeca fade (o monitor
        // segura a troca), entao aqui ele esta desligado; o
        // false explicito garante que ligar durante a mistura
        // decide a referencia na hora, sem heranca do reserva.
        // O timer de minutos nem percebe a troca de sessao: a
        // ancora continua e o tempo audivel conta uma vez so.
        incoming.setPauseAtEndOfMediaItems(false)
        // O antigo para no fim dele em vez de avancar sozinho para
        // a mesma musica nova e tocar duplicado em silencio.
        outgoing.setPauseAtEndOfMediaItems(true)
        fade = FadeState(
            outgoing = outgoing,
            incoming = incoming,
            outgoingIndex = outgoing.currentMediaItemIndex,
            targetIndex = targetIndex,
            queueHash = queueSignature(outgoing, includeRepeat = false),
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

    // Terminar o fade: fim natural, pulo, seek, fila editada ou
    // interrupcao. Pausa nao termina mais, congela a mistura
    // (freezeFade). O novo fica como ativo com volume cheio e
    // foco de audio, o antigo para, limpa e vira reserva. Um
    // caminho so, para nenhum estado ficar preso no meio da
    // mistura. endOfSongFires so no fim natural com a
    // referencia na musica que sai: a pausa prometida acontece
    // e o timer desliga. Nos outros caminhos a mistura foi
    // interrompida e o timer, se ligado, passa para a musica
    // que ficou tocando, como a tela explica.
    private fun commitFade(endOfSongFires: Boolean = false) {
        val f = fade ?: return
        val fires = endOfSongFires && f.endOfSongOnOutgoing &&
            prefs?.getBoolean("timer-fim-musica", false) == true
        fade = null
        disarm()
        f.incoming.volume = 1f
        f.incoming.setAudioAttributes(audioAttributes, true)
        if (fires) {
            // Desliga antes de pausar para o listener de pausa
            // nao tratar esta pausa como fim de item (item 35).
            clearEndOfSongTimer()
            f.incoming.pause()
        } else if (f.incoming.playWhenReady &&
            f.incoming.playbackState != Player.STATE_ENDED
        ) {
            f.incoming.play()
        }
        f.outgoing.pause()
        if (queueSignature(f.incoming, includeRepeat = false) == f.queueHash) {
            // Fila intacta durante o fade: o antigo guarda a copia
            // dele e vira reserva pronto para a proxima troca, sem
            // recopia. So para de tocar; nao limpa a fila.
            standbyQueueVersion = queueVersion
        } else {
            f.outgoing.stop()
            f.outgoing.clearMediaItems()
            standbyQueueVersion = null
        }
        f.outgoing.volume = 1f
        f.outgoing.setPauseAtEndOfMediaItems(false)
        f.outgoing.setAudioAttributes(audioAttributes, false)
        activePlayer = f.incoming
        standbyPlayer = f.outgoing
        // So o fim da musica se reaplica no novo ativo. O timer
        // de minutos segue com a mesma ancora atraves do fade:
        // reaplicar aqui reancoraria no restante gravado e cada
        // troca ganharia segundos de graca.
        if (!fires) applyEndOfSongSetting()
        // Se a mistura terminou em silencio (carregamento, foco
        // perdido), a contagem congela; se o novo ja esta
        // audivel, ela continua ou retoma daqui.
        if (audiblePlaying()) resumeTimerCounting() else freezeTimerCounting()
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
            // Pausa, timer vencido ou fone arrancado no meio da
            // mistura: os dois param onde estao e o fade fica
            // congelado, sem jogar fora o resto da musica que
            // estava saindo. So encerra se, pausado, o usuario
            // pulou, buscou ou editou a fila: ai a musica nova
            // escolhida assume sozinha. Sem isso, fica congelado
            // e o monitor nao fica acordando a toa; o play religa.
            !f.incoming.playWhenReady -> {
                if (f.incoming.currentMediaItemIndex != f.targetIndex ||
                    queueSignature(f.incoming, includeRepeat = false) != f.queueHash ||
                    f.outgoing.currentMediaItemIndex != f.outgoingIndex ||
                    abs(positionDelta) > 1500
                ) {
                    commitFade()
                } else {
                    freezeFade(f)
                }
            }
            // Pulo manual, tocar outra musica ou fila editada no
            // meio do fade: a musica nova ja e a ativa, so falta
            // tirar o antigo de baixo e devolver o volume cheio.
            f.incoming.currentMediaItemIndex != f.targetIndex -> commitFade()
            queueSignature(f.incoming, includeRepeat = false) != f.queueHash -> commitFade()
            seeked -> commitFade()
            f.outgoing.currentMediaItemIndex != f.outgoingIndex -> commitFade()
            // Buffering da musica nova no meio da mistura: congela
            // a antiga pausada onde esta, para o fade nao andar
            // sobre silencio nem a nova entrar atrasada. Se passar
            // de 2,5s, encerra a mistura e a nova assume sozinha,
            // como uma troca normal com buffering (item 16).
            f.incoming.playbackState == Player.STATE_BUFFERING -> {
                val nowMs = SystemClock.elapsedRealtime()
                if (f.incomingBufferingSinceMs == 0L) {
                    f.incomingBufferingSinceMs = nowMs
                }
                if (nowMs - f.incomingBufferingSinceMs > 2500) {
                    commitFade()
                } else if (nowMs - f.incomingBufferingSinceMs > 300 &&
                    f.outgoing.isPlaying
                ) {
                    f.outgoing.pause()
                    f.frozen = true
                    // Silencio dos dois lados: o timer de sono
                    // congela junto, nao conta carregamento.
                    freezeTimerCounting()
                }
            }
            // Buffering longo da antiga: ela nao volta a tempo de
            // misturar; a nova, ja tocando, assume de vez.
            f.outgoing.playbackState == Player.STATE_BUFFERING &&
                !f.frozen -> {
                val nowMs = SystemClock.elapsedRealtime()
                if (f.outgoingBufferingSinceMs == 0L) {
                    f.outgoingBufferingSinceMs = nowMs
                }
                if (nowMs - f.outgoingBufferingSinceMs > 1500) commitFade()
                else applyFadeVolumes(fadeProgress(f))
            }
            else -> {
                if (f.frozen) {
                    // A nova voltou do buffering: a antiga retoma de
                    // onde congelou e a mistura continua dali.
                    f.frozen = false
                    f.incomingBufferingSinceMs = 0
                    if (f.outgoing.playbackState != Player.STATE_ENDED) {
                        f.outgoing.play()
                    }
                    resumeTimerCounting()
                }
                f.outgoingBufferingSinceMs = 0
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
                val progress = fadeProgress(f)
                applyFadeVolumes(progress)
                if (progress >= 1f ||
                    f.outgoing.playbackState == Player.STATE_ENDED
                ) {
                    // Fim natural da que sai: se o fim desta
                    // musica foi ligado com ela mais alta, e aqui
                    // que a pausa prometida acontece.
                    commitFade(endOfSongFires = true)
                }
            }
        }
    }

    private fun tickCrossfade() {
        val currentFade = fade
        if (currentFade != null) {
            // Desligar o crossfade no meio da mistura nao
            // interrompe a que ja comecou: ela termina suave e a
            // proxima troca ja e corte seco (item 68). Fade
            // congelado por pausa nao reagenda: eventos de pulo,
            // busca, fila e play chamam o monitor quando precisa.
            updateFade(currentFade)
            if (fade?.incoming?.playWhenReady == true) scheduleMonitor(40)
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
        val signature = queueSignature(active, includeRepeat = true)
        if (armedSignature != signature || armedTargetIndex != targetIndex) {
            if (armErrorSignature == (signature to targetIndex)) {
                // A proxima musica nao abriu no reserva: sem fade
                // nessa troca, a troca natural e o tratamento de
                // erro de sempre cuidam dela.
                return
            }
            armStandby(active, targetIndex, signature)
        }
        if (remaining <= fadeMs) {
            val reserve = standbyPlayer
            // So comeca com o reserva pronto e com duracao
            // conhecida (itens 16 e 69): comecar com ele em
            // buffering era silencio ou mistura atrasada, e sem
            // saber a duracao da proxima um seek para o finzinho
            // podia atravessar duas trocas se ela fosse curta.
            if (reserve == null || reserve.playbackState != Player.STATE_READY ||
                reserve.duration <= 0
            ) {
                val armedForMs = SystemClock.elapsedRealtime() - armedAtMs
                if (armedForMs > 5000 && reserve != null) {
                    // Buffering longo demais: encerra o preparo e
                    // deixa a troca natural cuidar desta musica,
                    // sem tentar armar de novo nela.
                    armErrorSignature = signature to targetIndex
                    reserve.stop()
                    standbyQueueVersion = null
                    disarm()
                    return
                }
                if (remaining >= 350) scheduleMonitor(40)
                return
            }
            // O fade nunca passa de 4/5 da proxima musica: se o
            // seek caiu no finzinho e ainda falta mais do que
            // isso, espera a hora certa em vez de comecar cedo e
            // atravessar o fim dela tambem (item 69).
            val cappedFadeMs = minOf(
                fadeMs, (reserve.duration * 4 / 5).coerceAtLeast(400L)
            )
            if (remaining > cappedFadeMs) {
                scheduleMonitor((remaining - cappedFadeMs).coerceIn(40, 500))
                return
            }
            if (remaining < 350) {
                disarm()
                return
            }
            // Seek para o finzinho encurta o fade para o que resta,
            // em vez de nao misturar ou comecar atrasado.
            startFade(active, targetIndex, minOf(cappedFadeMs, remaining), duration)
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
                saveResume(player)
                scheduleMonitor(0)
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int
            ) {
                if (player !== activePlayer) return
                if (reason == Player.DISCONTINUITY_REASON_SEEK ||
                    reason == Player.DISCONTINUITY_REASON_SEEK_ADJUSTMENT
                ) {
                    saveResume(player)
                }
                // Busca manual durante o fade, tocando ou com a
                // mistura congelada: a posicao buscada e da musica
                // nova que a tela mostra, entao ela assume sozinha
                // e a antiga sai de baixo na hora, sem esperar o
                // monitor perceber o pulo de posicao. O seek
                // interno que posiciona o reserva na musica nova
                // chega aqui tambem, ja com o fade ativo: ele sai
                // de outra musica e pousa no comeco da nova, entao
                // nao conta como busca do usuario. Busca pequena
                // no comecinho da nova nao encerra, so desloca a
                // mistura um pouco; busca grande o monitor pega.
                val f = fade
                val seekFromIncoming =
                    oldPosition.mediaItemIndex == f?.targetIndex &&
                        oldPosition.positionMs > 250
                val seekAway = newPosition.mediaItemIndex != f?.targetIndex
                if (reason == Player.DISCONTINUITY_REASON_SEEK &&
                    f != null && f.incoming === player &&
                    (seekFromIncoming || seekAway)
                ) {
                    commitFade()
                }
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                // Aleatorio e da fila fisica, nao do Media3: comando
                // externo ligando o do reprodutor dessincronizaria
                // tela, fila e proxima musica (item 67).
                if (shuffleModeEnabled) player.shuffleModeEnabled = false
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (player !== activePlayer) return
                if (isPlaying) {
                    handler.removeCallbacks(clearErrorsRunnable)
                    handler.postDelayed(clearErrorsRunnable, 3000)
                    // Toque numa faixa: a transicao pode chegar antes
                    // do play, entao comecar a tocar tambem registra.
                    recordRecent(player.currentMediaItem)
                    // Som de volta, play, fim da ligacao ou do
                    // carregamento: a contagem do timer retoma.
                    resumeTimerCounting()
                    scheduleMonitor(0)
                    return
                }
                // Som parou, pausa, ligacao, foco ou carregamento:
                // a contagem congela no restante atual. Durante o
                // fade, se a outra musica ainda esta audivel, o
                // freezeTimerCounting segura a contagem andando.
                freezeTimerCounting()
                // A pausa no fim do item desarma o timer, para o
                // proximo play nao pausar de novo no mesmo ponto.
                // So o fim de verdade desarma (item 35): pausar nos
                // ultimos 1,5s e pausa do usuario, e o timer continua
                // valendo quando ele der play de novo.
                val p = prefs ?: return
                if (!p.getBoolean("timer-fim-musica", false)) return
                val duration = player.duration
                val atEnd = player.playbackState == Player.STATE_ENDED ||
                    (duration > 0 && player.currentPosition >= duration - 25)
                if (atEnd) clearEndOfSongTimer()
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (player !== activePlayer) return
                val f = fade
                if (playWhenReady) {
                    // Play com a mistura congelada retoma as duas
                    // musicas de onde pararam, nao so a nova.
                    if (f != null && f.incoming === player) resumeFade(f)
                    scheduleMonitor(0)
                } else {
                    // Pausa salva posicao e musica na hora, sem
                    // esperar o polling da tela (item 40).
                    saveResume(player)
                    // Pausa durante o fade congela a mistura em
                    // vez de encerrar e descartar o resto da
                    // musica que estava saindo (item 36).
                    if (f != null && f.incoming === player) freezeFade(f)
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (player !== activePlayer) return
                if (playbackState == Player.STATE_ENDED) saveResume(player)
                if (playbackState == Player.STATE_READY) scheduleMonitor(0)
            }

            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                if (player !== activePlayer) return
                // Fila editada de verdade anda a versao (O8); o
                // resto, duracao conhecida e preparo, nao invalida
                // o reserva armado.
                if (reason == Player.TIMELINE_CHANGE_REASON_PLAYLIST_CHANGED) {
                    queueVersion++
                }
                scheduleMonitor(0)
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                if (player !== activePlayer) return
                // Repetir mudado por fora, notificacao ou relogio,
                // fica salvo e a tela le do controlador (itens 40
                // e 67).
                prefs?.edit()?.putInt("retomar-repetir", repeatMode)?.apply()
                scheduleMonitor(0)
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
                        standbyQueueVersion = null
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
                // Vizinho explicito (item 39): com repetir uma, o
                // proximo do Media3 e a mesma musica quebrada, e o
                // erro giraria nela para sempre.
                val index = player.currentMediaItemIndex
                val nextIndex = when {
                    index < player.mediaItemCount - 1 -> index + 1
                    player.repeatMode == Player.REPEAT_MODE_ALL &&
                        player.mediaItemCount > 1 -> 0
                    else -> -1
                }
                if (consecutiveErrors > 5 || nextIndex < 0) {
                    player.pause()
                    return
                }
                val wasPlaying = player.playWhenReady
                player.seekTo(nextIndex, 0)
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
        // Timer gravado volta congelado: so conta quando der
        // play, nunca expira com o servico recem-criado e a
        // musica parada.
        syncTimedTimerFromPrefs()
        applyEndOfSongSetting()
        val openApp = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        Eq.attach(this, first.audioSessionId)
        mediaSession = MediaSession.Builder(this, first)
            .setSessionActivity(openApp)
            .setCallback(object : MediaSession.Callback {
                @OptIn(UnstableApi::class)
                override fun onConnect(
                    session: MediaSession,
                    controller: MediaSession.ControllerInfo
                ): MediaSession.ConnectionResult {
                    // Sem comando de aleatorio para fora (item 67):
                    // o aleatorio daqui e a ordem fisica da fila, e
                    // o do Media3 ligado por notificacao, relogio ou
                    // carro dessincronizava tela e fila. Repetir
                    // continua, sincronizado pelos listeners.
                    val playerCommands =
                        MediaSession.ConnectionResult.DEFAULT_PLAYER_COMMANDS
                            .buildUpon()
                            .remove(Player.COMMAND_SET_SHUFFLE_MODE)
                            .build()
                    return MediaSession.ConnectionResult
                        .AcceptedResultBuilder(session)
                        .setAvailablePlayerCommands(playerCommands)
                        .build()
                }

                // Play do fone ou do carro com o aplicativo fechado:
                // volta a fila guardada, na musica e no ponto.
                @OptIn(UnstableApi::class)
                override fun onPlaybackResumption(
                    mediaSession: MediaSession,
                    controller: MediaSession.ControllerInfo
                ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
                    val future = SettableFuture.create<MediaSession.MediaItemsWithStartPosition>()
                    val app = applicationContext
                    val saved = app.getSharedPreferences("emery", Context.MODE_PRIVATE)
                    mediaSession.player.repeatMode =
                        saved.getInt("retomar-repetir", Player.REPEAT_MODE_OFF)
                    queueSaver.execute {
                        try {
                            val items = loadQueueItems(app)
                            check(items.isNotEmpty()) { "sem fila guardada" }
                            val id = saved.getLong("retomar-musica", Long.MIN_VALUE).toString()
                            val index = items.indexOfFirst { it.mediaId == id }
                            future.set(
                                MediaSession.MediaItemsWithStartPosition(
                                    items, index.coerceAtLeast(0),
                                    if (index < 0) 0L else saved.getLong("retomar-posicao", 0L)
                                )
                            )
                        } catch (e: Exception) {
                            future.setException(e)
                        }
                    }
                    return future
                }
            })
            .build()
        scheduleMonitor(0)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        // Regra unica ao deslizar o aplicativo (item 71): tocando
        // ou querendo tocar, o servico e a notificacao ficam;
        // pausado, acabado ou sem fila, os dois somem juntos, sem
        // notificacao orfa de musica pausada.
        val exo = activePlayer
        if (exo == null) {
            stopSelf()
            return
        }
        if (fade != null && !exo.playWhenReady) commitFade()
        if (!exo.playWhenReady || exo.mediaItemCount == 0 ||
            exo.playbackState == Player.STATE_ENDED
        ) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        // Restante exato gravado antes de soltar os
        // reprodutores: se o servico voltar, o timer continua
        // do tempo de reproducao que faltava, congelado.
        if (timerArmed) persistTimerRemaining(timerRemainingNowMs())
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
 * o timbre nao pular na troca. As 5 bandas da interface viram
 * uma curva interpolada nas frequencias do aparelho.
 */
object Eq {
    private val equalizers = mutableMapOf<Int, Equalizer>()
    private val centers = listOf(60_000, 230_000, 910_000, 3_600_000, 14_000_000)
    // Bandas atuais em memoria, as que o usuario acabou de mexer
    // mesmo antes de salvar: armar o reserva do crossfade lia as
    // preferencias velhas e desfazia o ajuste nas duas sessoes
    // (item 18).
    private var currentBands: List<Int>? = null

    fun attach(context: Context, audioSessionId: Int) {
        if (equalizers.containsKey(audioSessionId)) {
            // Sessao que ja tem equalizador nao recebe nada de
            // novo: reaplicar o salvo por cima desfazia a escolha
            // recente do usuario.
            return
        }
        val eq = try {
            Equalizer(0, audioSessionId).also { it.enabled = true }
        } catch (_: Exception) {
            return
        }
        equalizers[audioSessionId] = eq
        currentBands?.let { bands ->
            applyTo(eq, bands)
            return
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
        // So o equalizador novo recebe as bandas; os que ja
        // estavam tocando nao sao tocados (item 18).
        val clamped = bands.map { it.coerceIn(-12, 12) }
        currentBands = clamped
        applyTo(eq, clamped)
    }

    fun apply(bandsDb: List<Int>) {
        // A interface promete -12 a +12 dB: fora disso nao entra,
        // para o numero da tela nao mentir (item 72).
        val clamped = (0 until 5).map { bandsDb.getOrElse(it) { 0 }.coerceIn(-12, 12) }
        currentBands = clamped
        for (eq in equalizers.values) applyTo(eq, clamped)
    }

    private fun applyTo(eq: Equalizer, bandsDb: List<Int>) {
        try {
            val range = eq.bandLevelRange
            for (band in 0 until eq.numberOfBands) {
                // Cada banda do aparelho recebe a curva da
                // interface interpolada na frequencia dela, em
                // escala logaritmica (item 72). Antes cada banda
                // da tela ia para a mais perto do aparelho: duas
                // podiam cair na mesma e a ultima apagava a outra,
                // e banda do aparelho sem par ficava com o valor
                // velho, mentindo o desenho dos controles.
                val freq = eq.getCenterFreq(band.toShort()).toDouble()
                val db = when {
                    freq <= centers.first() -> bandsDb.first().toDouble()
                    freq >= centers.last() -> bandsDb.last().toDouble()
                    else -> {
                        val upper = centers.indexOfFirst { freq <= it }
                        val lowerFreq = centers[upper - 1].toDouble()
                        val upperFreq = centers[upper].toDouble()
                        val t = (ln(freq) - ln(lowerFreq)) /
                            (ln(upperFreq) - ln(lowerFreq))
                        bandsDb[upper - 1] + (bandsDb[upper] - bandsDb[upper - 1]) * t
                    }
                }
                val level = (db * 100).toInt()
                    .coerceIn(range[0].toInt(), range[1].toInt()).toShort()
                eq.setBandLevel(band.toShort(), level)
            }
            eq.enabled = true
        } catch (_: Exception) {}
    }

    fun release() {
        for (eq in equalizers.values) {
            try { eq.release() } catch (_: Exception) {}
        }
        equalizers.clear()
    }
}
