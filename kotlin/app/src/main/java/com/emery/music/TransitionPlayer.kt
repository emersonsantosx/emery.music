package com.emery.music

import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer

/** O que o servico faz quando um comando chega pela sessao. */
internal interface TransportControl {
    fun play(player: ExoPlayer)
    fun pause(player: ExoPlayer)
    fun pausing(player: ExoPlayer): Boolean
    fun pendingSeek(player: ExoPlayer): Long?
    /** Falso quando nao ha transicao: segue o comando normal. */
    fun seek(player: ExoPlayer, index: Int, positionMs: Long): Boolean
    fun load(player: ExoPlayer, items: List<MediaItem>, index: Int, positionMs: Long): Boolean
    /** Antes de qualquer outro comando: conclui o que esta esperando. */
    fun flush()
}

/**
 * O reprodutor que a sessao enxerga. Tela, notificacao, fone e
 * carro passam por aqui, entao os fades valem para todos. O que o
 * sistema faz sozinho, como tirar o fone, continua imediato.
 */
@UnstableApi
internal class TransitionPlayer(
    private val exo: ExoPlayer,
    private val control: TransportControl
) : ForwardingPlayer(exo) {
    private val watchers = java.util.concurrent.CopyOnWriteArrayList<Player.Listener>()

    override fun addListener(listener: Player.Listener) {
        watchers.add(listener)
        super.addListener(listener)
    }

    override fun removeListener(listener: Player.Listener) {
        watchers.remove(listener)
        super.removeListener(listener)
    }

    /**
     * Avisa a sessao da intencao antes de o reprodutor mudar de
     * fato. Cada passo do fade mexe no volume e a sessao reenvia o
     * estado que tem guardado: sem este aviso ele ainda dizia
     * tocando, e o botao e a capa voltavam por um instante.
     */
    fun announce(playWhenReady: Boolean) {
        watchers.forEach {
            it.onPlayWhenReadyChanged(playWhenReady, Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST)
        }
    }

    override fun play() = control.play(exo)
    override fun pause() = control.pause(exo)
    override fun setPlayWhenReady(playWhenReady: Boolean) {
        if (playWhenReady) control.play(exo) else control.pause(exo)
    }

    override fun getPlayWhenReady(): Boolean =
        !control.pausing(exo) && super.getPlayWhenReady()

    override fun getCurrentPosition(): Long =
        control.pendingSeek(exo) ?: super.getCurrentPosition()

    override fun getContentPosition(): Long =
        control.pendingSeek(exo) ?: super.getContentPosition()

    private fun go(index: Int, positionMs: Long, plain: () -> Unit) {
        if (!control.seek(exo, index, positionMs)) plain()
    }

    override fun seekTo(positionMs: Long) =
        go(exo.currentMediaItemIndex, positionMs) { super.seekTo(positionMs) }

    override fun seekTo(mediaItemIndex: Int, positionMs: Long) =
        go(mediaItemIndex, positionMs) { super.seekTo(mediaItemIndex, positionMs) }

    override fun seekToNextMediaItem() {
        val next = exo.nextMediaItemIndex
        if (next < 0) super.seekToNextMediaItem()
        else go(next, 0) { super.seekToNextMediaItem() }
    }

    override fun seekToNext() {
        val next = exo.nextMediaItemIndex
        if (next < 0) super.seekToNext() else go(next, 0) { super.seekToNext() }
    }

    override fun seekToPreviousMediaItem() {
        val previous = exo.previousMediaItemIndex
        if (previous < 0) super.seekToPreviousMediaItem()
        else go(previous, 0) { super.seekToPreviousMediaItem() }
    }

    override fun seekToPrevious() {
        val previous = exo.previousMediaItemIndex
        // A mesma regra do Media3: passados alguns segundos, volta
        // ao comeco da musica.
        if (previous >= 0 && exo.currentPosition <= exo.maxSeekToPreviousPosition) {
            go(previous, 0) { super.seekToPrevious() }
        } else {
            go(exo.currentMediaItemIndex, 0) { super.seekToPrevious() }
        }
    }

    override fun seekBack() {
        control.flush(); super.seekBack()
    }

    override fun seekForward() {
        control.flush(); super.seekForward()
    }

    override fun seekToDefaultPosition() {
        control.flush(); super.seekToDefaultPosition()
    }

    override fun seekToDefaultPosition(mediaItemIndex: Int) {
        control.flush(); super.seekToDefaultPosition(mediaItemIndex)
    }

    override fun setMediaItems(mediaItems: MutableList<MediaItem>, startIndex: Int, startPositionMs: Long) {
        if (!control.load(exo, mediaItems, startIndex, startPositionMs)) {
            super.setMediaItems(mediaItems, startIndex, startPositionMs)
        }
    }

    override fun setMediaItems(mediaItems: MutableList<MediaItem>, resetPosition: Boolean) {
        control.flush(); super.setMediaItems(mediaItems, resetPosition)
    }

    override fun setMediaItems(mediaItems: MutableList<MediaItem>) {
        control.flush(); super.setMediaItems(mediaItems)
    }

    override fun addMediaItems(index: Int, mediaItems: MutableList<MediaItem>) {
        control.flush(); super.addMediaItems(index, mediaItems)
    }

    override fun addMediaItems(mediaItems: MutableList<MediaItem>) {
        control.flush(); super.addMediaItems(mediaItems)
    }

    override fun addMediaItem(index: Int, mediaItem: MediaItem) {
        control.flush(); super.addMediaItem(index, mediaItem)
    }

    override fun addMediaItem(mediaItem: MediaItem) {
        control.flush(); super.addMediaItem(mediaItem)
    }

    override fun removeMediaItem(index: Int) {
        control.flush(); super.removeMediaItem(index)
    }

    override fun removeMediaItems(fromIndex: Int, toIndex: Int) {
        control.flush(); super.removeMediaItems(fromIndex, toIndex)
    }

    override fun moveMediaItem(currentIndex: Int, newIndex: Int) {
        control.flush(); super.moveMediaItem(currentIndex, newIndex)
    }

    override fun replaceMediaItems(fromIndex: Int, toIndex: Int, mediaItems: MutableList<MediaItem>) {
        control.flush(); super.replaceMediaItems(fromIndex, toIndex, mediaItems)
    }

    override fun stop() {
        control.flush(); super.stop()
    }

    override fun clearMediaItems() {
        control.flush(); super.clearMediaItems()
    }
}
