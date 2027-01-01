package com.emery.music

/** Escolha entre as letras que as fontes entregaram. A preferida e
 *  a da gravacao certa marcada palavra por palavra, que acompanha o
 *  cantor como no Apple Music. */

internal class LyricCandidate(
    val lines: List<LyricLine>,
    val sourceId: String,
    val credit: String,
    // Confirmada pelas tags como a mesma gravacao.
    val exact: Boolean,
    val score: Int
) {
    val censored = lines.any { "**" in it.text }
    val byWord = lines.any { line -> line.words.any { it.startMs >= 0 } }
}

/** confirmed: pode ser guardada como definitiva. */
internal class LyricChoice(val candidate: LyricCandidate, val confirmed: Boolean)

private fun lineKey(text: String) = matchWords(text).replace(" ", "").take(14)

/** As duas letras marcam as mesmas frases nos mesmos momentos? Entao
 *  sao da mesma gravacao, mesmo com as tags diferentes, caso da
 *  fonte que lista um artista a mais ou a menos. */
internal fun sameRecording(reference: List<LyricLine>, other: List<LyricLine>): Boolean {
    val times = reference.filter { lineKey(it.text).isNotEmpty() }
        .groupBy({ lineKey(it.text) }, { it.timeMs })
    var found = 0
    var close = 0
    var total = 0
    for (line in other) {
        val key = lineKey(line.text)
        if (key.isEmpty()) continue
        total++
        val same = times[key] ?: continue
        found++
        if (same.minOf { kotlin.math.abs(it - line.timeMs) } <= 1500L) close++
    }
    // Precisa de frases em comum suficientes e quase todas juntas.
    return found >= 4 && found * 10 >= total * 3 && close * 10 >= found * 7
}

internal fun pickLyrics(found: List<LyricCandidate>): LyricChoice? {
    val clean = found.filter { !it.censored }
    clean.firstOrNull { it.exact && it.byWord }?.let { return LyricChoice(it, true) }
    val byLine = clean.firstOrNull { it.exact }
    if (byLine != null) {
        val byWord = clean.filter { it.byWord && sameRecording(byLine.lines, it.lines) }
            .maxByOrNull { it.score }
        return LyricChoice(byWord ?: byLine, true)
    }
    val best = found.maxByOrNull {
        it.score - (if (it.censored) 30 else 0) + (if (it.byWord) 25 else 0)
    } ?: return null
    return LyricChoice(best, false)
}
