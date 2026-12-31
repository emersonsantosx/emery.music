package com.emery.music

/** Onde entram os pontinhos do instrumental. */

// Fim marcado pela fonte: intervalo de 5s ja e instrumental.
private const val GAP_KNOWN_MS = 5000L
// Fim so estimado: exige folga maior, para nao cortar o canto.
private const val GAP_ESTIMATED_MS = 7000L

/** Fim do canto da linha quando a fonte marca, ou null quando ela
 *  so diz onde a linha comeca, caso do LRC por linha. */
private fun markedEnd(line: LyricLine): Long? {
    if (line.endMs > line.timeMs) return line.endMs
    val last = line.words.maxByOrNull { it.startMs } ?: return null
    if (last.startMs < 0) return null
    // Sem fim de linha, a ultima palavra do LRC ganha so 400ms de
    // enfeite, e nota segurada dura muito mais que isso.
    return maxOf(line.words.maxOf { it.endMs }, last.startMs + 2000)
}

/** Quanto uma frase pode levar cantada, pelo tamanho dela. Folgado
 *  de proposito: em louvor lento uma frase passa de 10s. */
private fun estimatedEnd(line: LyricLine): Long =
    line.timeMs + (line.text.length * 220L).coerceIn(6000L, 12000L)

/** Versoes anteriores gravaram no cache pontinhos 400ms depois do
 *  comeco de qualquer frase longa. Essa assinatura exata os separa
 *  das linhas vazias que vieram da propria fonte. */
private fun isOldSyntheticGap(line: LyricLine, previous: LyricLine): Boolean {
    if (line.text.isNotBlank() || line.words.isNotEmpty() || line.endMs != 0L) return false
    if (previous.text.isBlank()) return false
    val end = if (previous.endMs > previous.timeMs) previous.endMs
    else previous.words.maxOfOrNull { it.endMs } ?: previous.timeMs
    return line.timeMs == end + 400
}

/** Linhas prontas para a tela, com os pontinhos so onde ha mesmo
 *  um trecho sem canto. */
internal fun withInterludes(raw: List<LyricLine>): List<LyricLine> {
    val source = mutableListOf<LyricLine>()
    for (line in raw) {
        val previous = source.lastOrNull()
        if (previous != null && isOldSyntheticGap(line, previous)) continue
        source += line
    }
    // Linha vazia curta da fonte e so o fim da frase, nao um
    // instrumental: vira o fim da anterior e some.
    var index = 1
    while (index < source.size - 1) {
        val line = source[index]
        val previous = source[index - 1]
        if (line.text.isBlank() && line.words.isEmpty() && previous.text.isNotBlank() &&
            source[index + 1].timeMs - line.timeMs < GAP_KNOWN_MS
        ) {
            if (markedEnd(previous) == null) {
                source[index - 1] = previous.copy(endMs = line.timeMs)
            }
            source.removeAt(index)
        } else {
            index++
        }
    }
    val out = mutableListOf<LyricLine>()
    for ((i, line) in source.withIndex()) {
        val previous = source.getOrNull(i - 1)
        if (line.text.isNotBlank()) {
            if (previous == null) {
                if (line.timeMs >= 4000) out += LyricLine(0L, "", endMs = line.timeMs)
            } else if (previous.text.isNotBlank()) {
                val marked = markedEnd(previous)
                val end = marked ?: estimatedEnd(previous)
                val needed = if (marked != null) GAP_KNOWN_MS else GAP_ESTIMATED_MS
                if (line.timeMs - end >= needed) {
                    out += LyricLine(end + 400, "", endMs = line.timeMs)
                }
            }
        }
        out += line
    }
    return out
}
