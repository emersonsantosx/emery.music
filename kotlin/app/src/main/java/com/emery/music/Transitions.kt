package com.emery.music

/* Regras e chaves das transicoes entre musicas, sem nada de Android. */

internal object TransitionKeys {
    const val PLAY_FADE = "fade-tocar-ms"
    const val SEEK_FADE = "fade-busca-ms"
    const val MANUAL = "troca-manual"
    const val MANUAL_SHORT = "troca-manual-ms"
    const val KEEP_ALBUMS = "crossfade-album"

    const val PLAY_FADE_DEFAULT = 400
    const val SEEK_FADE_DEFAULT = 100
    const val MANUAL_SHORT_DEFAULT = 400

    const val MANUAL_OFF = "nenhum"
    const val MANUAL_QUICK = "curto"
    const val MANUAL_FULL = "crossfade"
}

/** Duracao do crossfade manual completo: a do automatico, ou 5 s
 *  quando o automatico esta desligado. */
internal fun manualFadeMs(mode: String, shortMs: Int, crossfadeSeconds: Int): Long = when (mode) {
    TransitionKeys.MANUAL_QUICK -> shortMs.coerceIn(100, 1000).toLong()
    TransitionKeys.MANUAL_FULL ->
        (if (crossfadeSeconds > 0) crossfadeSeconds.coerceAtMost(10) else 5) * 1000L
    else -> 0L
}

/**
 * A proxima faixa continua o album: mesmo album e o numero
 * seguinte. Essas tocam emendadas, sem crossfade. Sem numero de
 * faixa dos dois lados, vale o album.
 */
internal fun continuesAlbum(
    album: String?, art: String?, track: Int?,
    nextAlbum: String?, nextArt: String?, nextTrack: Int?
): Boolean {
    if (album.isNullOrBlank() || album != nextAlbum || art != nextArt) return false
    if (album == "Álbum desconhecido") return false
    if (track == null || nextTrack == null || track <= 0 || nextTrack <= 0) return true
    return nextTrack == track + 1
}
