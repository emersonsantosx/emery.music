package com.emery.music

/** Le o campo "lyricsfile" do LRCLIB, um YAML com o tempo de cada
 *  palavra. So o pedaco do formato que interessa. */

private class Item {
    var text = ""
    var start = -1L
    var end = -1L
    val words = mutableListOf<Item>()
}

private fun scalar(raw: String): String {
    val value = raw.trim()
    if (value.length >= 2 && value.startsWith("'") && value.endsWith("'")) {
        return value.substring(1, value.length - 1).replace("''", "'")
    }
    if (value.length >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
        val body = value.substring(1, value.length - 1)
        return Regex("""\\(u[0-9a-fA-F]{4}|.)""").replace(body) { m ->
            val code = m.groupValues[1]
            when {
                code.length == 5 -> code.substring(1).toInt(16).toChar().toString()
                code == "n" || code == "t" -> " "
                else -> code
            }
        }
    }
    return value
}

internal fun parseLyricsFile(file: String): List<LyricLine> {
    val items = mutableListOf<Item>()
    var inLines = false
    var lineIndent = -1
    var line: Item? = null
    var word: Item? = null
    for (raw in file.lines()) {
        if (raw.isBlank()) continue
        if (!inLines) {
            inLines = raw.trimEnd() == "lines:"
            continue
        }
        val indent = raw.length - raw.trimStart().length
        var body = raw.trim()
        val dash = body.startsWith("- ")
        // Outra chave na raiz encerra a lista.
        if (indent == 0 && !dash) break
        if (dash) {
            body = body.substring(2)
            if (lineIndent < 0) lineIndent = indent
            if (indent == lineIndent) {
                line = Item().also { items += it }
                word = null
            } else {
                word = Item().also { line?.words?.add(it) }
            }
        } else if (indent <= lineIndent + 2) {
            word = null
        }
        val colon = body.indexOf(':')
        if (colon < 0) continue
        val target = word ?: line ?: continue
        val value = body.substring(colon + 1)
        when (body.substring(0, colon)) {
            "text" -> target.text = scalar(value)
            "start_ms" -> target.start = value.trim().toLongOrNull() ?: -1L
            "end_ms" -> target.end = value.trim().toLongOrNull() ?: -1L
        }
    }
    return items.mapNotNull { item ->
        if (item.start < 0) return@mapNotNull null
        val words = timedWords(item.words.map { Triple(it.text, it.start, it.end) })
        val text = if (words.isEmpty()) item.text.trim() else joinLyricWords(words)
        LyricLine(item.start, text, words, endMs = item.end.coerceAtLeast(0))
    }
}

/** Pedacos com texto cru, inicio e fim, -1 quando falta. O espaco na
 *  borda do pedaco diz onde comeca palavra nova. */
internal fun timedWords(
    pieces: List<Triple<String, Long, Long>>, backing: Boolean = false
): List<LyricWord> {
    val words = mutableListOf<LyricWord>()
    var previousRaw = ""
    for ((index, piece) in pieces.withIndex()) {
        val (raw, start, end) = piece
        val text = raw.trim()
        if (text.isEmpty() || start < 0) {
            previousRaw += raw
            continue
        }
        val next = pieces.getOrNull(index + 1)?.second ?: -1L
        words += LyricWord(
            text, start,
            if (end > start) end else if (next > start) next else start + 300,
            backing,
            spaceBefore = words.isNotEmpty() &&
                (raw.first().isWhitespace() || previousRaw.lastOrNull()?.isWhitespace() == true)
        )
        previousRaw = raw
    }
    return words
}
