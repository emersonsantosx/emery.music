package com.emery.music

/** Ha fonte que entrega a letra com as palavras grudadas,
 *  "Borninsummer". Aqui se percebe e se devolvem os espacos. */

private fun bare(text: String) = text.filter { it.isLetterOrDigit() }.lowercase()

/** Frase comprida em alfabeto latino sem nenhum espaco. Japones e
 *  chines nao usam espaco e ficam de fora. */
private fun isLong(text: String): Boolean {
    val letters = text.filter { it.isLetter() }
    return bare(text).length >= 12 && letters.count { it.code < 0x250 } * 10 >= letters.length * 8
}

internal fun isGlued(lines: List<LyricLine>): Boolean {
    val long = lines.filter { isLong(it.text) }
    val glued = long.count { line -> line.text.trim().none { it.isWhitespace() } }
    return glued >= 3 && glued * 2 > long.size
}

/** Posicoes, contando so letras e numeros, onde comeca palavra. */
private fun wordStarts(text: String): Set<Int> {
    val out = mutableSetOf<Int>()
    var count = 0
    for (word in text.split(Regex("""\s+"""))) {
        out += count
        count += bare(word).length
    }
    return out
}

/** Copia os espacos de uma letra bem escrita da mesma musica. Sem
 *  frase igual nas referencias, cada pedaco marcado vira palavra. */
internal fun respace(
    lines: List<LyricLine>, references: List<List<LyricLine>>
): List<LyricLine> {
    val known = references.flatten()
        .filter { line -> line.text.trim().any { it.isWhitespace() } }
        .associateBy { bare(it.text) }
    return lines.map { line ->
        if (line.text.isBlank() || line.text.trim().any { it.isWhitespace() }) return@map line
        val reference = known[bare(line.text)]?.text
        if (line.words.isEmpty()) {
            return@map if (reference != null) line.copy(text = reference) else line
        }
        val starts = reference?.let { wordStarts(it) }
        var main = 0
        var backing = 0
        val words = line.words.map { word ->
            val at = if (word.backing) backing else main
            if (word.backing) backing += bare(word.text).length
            else main += bare(word.text).length
            val space = at > 0 && (word.backing || starts == null || at in starts)
            word.copy(spaceBefore = space)
        }
        line.copy(words = words, text = joinLyricWords(words.filter { !it.backing }))
    }
}
