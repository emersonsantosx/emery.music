package com.emery.music

/*
 * Qual gravacao e esta? Feat, "Em Beihold Version", remix, ao vivo
 * e acustico mudam a letra ou o tempo dela, entao a escolha entre
 * os candidatos das fontes olha para isso, e nao so para titulo,
 * artista e duracao. So depende de normalize(), para poder ser
 * testado fora do aparelho.
 */

/** O que as tags, ou um candidato de fonte, dizem da gravacao. */
internal class TrackSignature(
    // Titulo sem artista grudado, feat, versao e "official video".
    val title: String,
    val artist: String,
    val guests: List<String>,
    val versions: Set<String>
)

/** exact: mesmos convidados e mesma versao, sem nada a mais. */
internal class TrackMatch(val score: Int, val exact: Boolean)

private val BRACKETS = Regex("""[(\[{]([^)\]}]*)[)\]}]""")
private val GUEST_PREFIX = Regex("""^\s*(feat\.?|ft\.?|featuring|with|part\.|participacao de)\s+""", RegexOption.IGNORE_CASE)
private val GUEST_TAIL = Regex("""\s+(feat\.?|ft\.?|featuring)\s+.*$""", RegexOption.IGNORE_CASE)
private val NAME_SPLIT = Regex("""\s*(?:[,;/&+]| and | e | x | feat\.? | ft\.? | featuring | with )\s*""", RegexOption.IGNORE_CASE)
private val JUNK = Regex(
    """official|oficial|lyric|audio|video|clipe|visuali[sz]er|legendado|traducao|\bhd\b|\b4k\b|\bmv\b"""
)
private val VERSION_MARKS = listOf(
    "remix" to Regex("""\bremix\b"""),
    "live" to Regex("""\blive\b|\bao vivo\b|\ben vivo\b"""),
    "acoustic" to Regex("""\bacoustic\b|\bacustic[oa]\b"""),
    "piano" to Regex("""\bpiano\b"""),
    "instrumental" to Regex("""\binstrumental\b|\bkaraoke\b"""),
    "spedup" to Regex("""\bsped[ -]?up\b|\bspeed up\b|\bnightcore\b"""),
    "slowed" to Regex("""\bslowed\b"""),
    "demo" to Regex("""\bdemo\b"""),
    // Regravacao: o tempo da letra muda.
    "regravacao" to Regex("""\btaylors version\b""")
)
// "X Version" so vale como convidado quando X e um nome.
private val NOT_A_NAME = setOf(
    "deluxe", "remaster", "remastered", "album", "single", "expanded",
    "explicit", "clean", "radio", "edit", "original", "bonus",
    "anniversary", "standard", "international", "special", "extended",
    "japanese", "korean", "english", "spanish", "portuguese", "chinese",
    "new", "the", "full", "mono", "stereo", "short", "long", "movie",
    "soundtrack", "version", "ep", "digital", "us", "uk"
)

private val MIX_STYLES = setOf("club", "dub", "dance", "house", "radio", "main", "tropical", "vip")

/** So letras e numeros de qualquer alfabeto, com espaco nas pontas. */
internal fun matchWords(text: String): String =
    " " + normalize(text).replace(Regex("""['’]"""), "")
        .replace(Regex("""[^\p{L}\p{N}]+"""), " ").trim() + " "

private fun hasWords(haystack: String, needle: String): Boolean {
    val wanted = matchWords(needle)
    return wanted.isNotBlank() && matchWords(haystack).contains(wanted)
}

private fun squash(text: String) = matchWords(text).replace(" ", "")

private fun splitNames(text: String): List<String> =
    text.split(NAME_SPLIT).map { it.trim() }.filter { it.isNotEmpty() }

/** Trecho entre parenteses ou depois de " - ": convidado ou versao. */
private fun readExtra(extra: String, guests: MutableList<String>, versions: MutableSet<String>) {
    val plain = matchWords(extra)
    VERSION_MARKS.forEach { (name, mark) -> if (mark.containsMatchIn(plain)) versions += name }
    if (VERSION_MARKS.last().second.containsMatchIn(plain)) return
    if (GUEST_PREFIX.containsMatchIn(extra)) {
        guests += splitNames(extra.replace(GUEST_PREFIX, ""))
        return
    }
    val words = matchWords(extra).trim().split(" ")
    // "JENNIE Remix": quem remixa costuma cantar, e a letra muda.
    if (words.size in 2..4 && (words.last() == "remix" || words.last() == "mix")) {
        val name = words.dropLast(1)
        if (name.none { word -> word in NOT_A_NAME || word in MIX_STYLES }) {
            guests += extra.trim().replace(Regex("""\s+(remix|mix)$""", RegexOption.IGNORE_CASE), "")
        }
        return
    }
    if (words.size in 2..5 && (words.last() == "version" || words.last() == "versao")) {
        val name = words.dropLast(1)
        if (name.none { word -> word in NOT_A_NAME || VERSION_MARKS.any { it.second.containsMatchIn(word) } }) {
            guests += extra.trim().replace(Regex("""\s+(version|versao|versão)$""", RegexOption.IGNORE_CASE), "")
        }
    }
}

// Fim de titulo depois de " - " que e versao, e nao parte do nome.
private val VERSION_TAIL = Regex(
    """(version|versao|remix|mix|edit|remaster(ed)?( \d{4})?)$|^(live|ao vivo|en vivo|acoustic|acustico|instrumental|karaoke|sped up|slowed|demo)$|^(live at|live from|ao vivo (em|no|na)|feat|ft) |remaster"""
)

private fun isArtistPart(part: String, main: String): Boolean {
    val bare = BRACKETS.replace(part, " ")
    val words = matchWords(bare).trim()
    return hasWords(bare, main) && !words.endsWith(" version")
}

internal fun trackSignature(title: String, artist: String, album: String): TrackSignature {
    val guests = mutableListOf<String>()
    val versions = mutableSetOf<String>()
    val artistNames = splitNames(artist)
    val main = artistNames.firstOrNull() ?: artist
    guests += artistNames.drop(1)

    var name = title
    // Arquivo baixado costuma trazer "Artista & Outro - Musica".
    val parts = name.split(Regex("""\s+[-–—]\s+""")).toMutableList()
    if (parts.size > 1) {
        val at = when {
            isArtistPart(parts.first(), main) -> 0
            isArtistPart(parts.last(), main) -> parts.lastIndex
            else -> -1
        }
        if (at >= 0) guests += splitNames(BRACKETS.replace(parts.removeAt(at), " "))
        while (parts.size > 1) {
            val tail = parts.last()
            val words = matchWords(tail).trim()
            if (!VERSION_TAIL.containsMatchIn(words) && !JUNK.containsMatchIn(words)) break
            readExtra(tail, guests, versions)
            parts.removeAt(parts.lastIndex)
        }
        name = parts.joinToString(" - ")
    }
    BRACKETS.findAll(name).forEach {
        val inside = it.groupValues[1]
        if (!JUNK.containsMatchIn(normalize(inside))) readExtra(inside, guests, versions)
    }
    name = BRACKETS.replace(name, " ")
    GUEST_TAIL.find(name)?.let {
        guests += splitNames(it.value.trim().replace(GUEST_PREFIX, ""))
    }
    name = GUEST_TAIL.replace(name, "").replace(Regex("""\s+"""), " ").trim()
    if (name.isEmpty()) name = title

    BRACKETS.findAll(album).forEach { readExtra(it.groupValues[1], guests, versions) }
    album.split(Regex("""\s+[-–—]\s+""")).drop(1).forEach { readExtra(it, guests, versions) }

    val unique = guests.filter {
        squash(it).isNotEmpty() && !hasWords(main, it) && !hasWords(it, main)
    }.distinctBy { squash(it) }
    return TrackSignature(name, main, unique, versions)
}

/** Nulo quando o candidato e de outra musica ou de outro artista. */
internal fun matchTrack(
    wanted: TrackSignature, wantedSec: Double,
    title: String, artist: String, album: String, seconds: Double
): TrackMatch? {
    if (title.isBlank() || artist.isBlank()) return null
    val found = trackSignature(title, artist, album)
    if (squash(found.title) != squash(wanted.title)) return null
    // Algumas bases guardam o dueto so no nome do convidado.
    val mainOk = hasWords(artist, wanted.artist) || squash(artist) == squash(wanted.artist)
    val guestOnly = wanted.guests.any { hasWords(artist, it) }
    if (!mainOk && !guestOnly) return null
    val gap = if (seconds > 0 && wantedSec > 0) kotlin.math.abs(seconds - wantedSec) else 0.0
    if (gap > 8.0) return null

    val everything = "$title $artist $album"
    val present = wanted.guests.count { hasWords(everything, it) }
    val missing = wanted.guests.size - present
    // Convidado que a fonte anuncia e as tags nao tem. Artista com
    // nome composto ("Earth, Wind & Fire") nao conta.
    val extra = found.guests.count { guest ->
        wanted.guests.none { hasWords(it, guest) || hasWords(guest, it) } &&
            !hasWords(wanted.artist, guest)
    }
    val versionGap = (wanted.versions - found.versions).size +
        (found.versions - wanted.versions).size
    var score = 1000 + present * 60 - missing * 60 - extra * 40 - versionGap * 80
    if (mainOk) score += 20
    if (normalize(found.title) == normalize(wanted.title)) score += 10
    score -= (gap * 3).toInt()
    return TrackMatch(score.coerceAtLeast(0), missing == 0 && extra == 0 && versionGap == 0)
}
