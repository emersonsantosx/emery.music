package com.emery.music

import java.net.URLDecoder

// Playlists em M3U/M3U8, o formato que os outros aplicativos de
// musica entendem.

internal data class M3uEntry(val path: String, val label: String = "", val seconds: Long = -1)

internal data class M3uFile(val name: String, val entries: List<M3uEntry>)

/** O que o reconhecimento precisa saber de cada musica do aparelho. */
internal data class M3uSong(val id: Long, val title: String, val artist: String, val path: String)

internal fun encodeM3u(name: String, entries: List<M3uEntry>): String = buildString {
    fun line(value: String) = value.replace('\r', ' ').replace('\n', ' ')
    append("#EXTM3U\n")
    append("#PLAYLIST:").append(line(name)).append('\n')
    entries.forEach {
        append("#EXTINF:").append(it.seconds).append(',').append(line(it.label)).append('\n')
        append(line(it.path)).append('\n')
    }
}

/** UTF-8 quando for; arquivos antigos costumam vir em Latin-1. */
internal fun decodeM3uBytes(bytes: ByteArray): String {
    val utf = bytes.toString(Charsets.UTF_8)
    return if ('\uFFFD' in utf) bytes.toString(Charsets.ISO_8859_1) else utf.removePrefix("\uFEFF")
}

/** Nulo quando o arquivo nao parece uma playlist. */
internal fun parseM3u(text: String, fallbackName: String): M3uFile? {
    if ('\u0000' in text) return null
    var name = fallbackName
    var label = ""
    var seconds = -1L
    val entries = mutableListOf<M3uEntry>()
    for (raw in text.lineSequence()) {
        val line = raw.trim()
        when {
            line.isEmpty() -> Unit
            line.startsWith("#PLAYLIST:") -> name = line.removePrefix("#PLAYLIST:").trim().ifEmpty { name }
            line.startsWith("#EXTINF:") -> {
                val info = line.removePrefix("#EXTINF:")
                seconds = info.substringBefore(',').trim().substringBefore(' ').toLongOrNull() ?: -1L
                label = info.substringAfter(',', "").trim()
            }
            line.startsWith("#") -> Unit
            else -> {
                // Paginas e XML escolhidos por engano nao viram playlist.
                if (line.startsWith("<") || line.startsWith("{")) return null
                entries += M3uEntry(cleanPath(line), label, seconds)
                label = ""
                seconds = -1L
            }
        }
    }
    return if (entries.isEmpty()) null else M3uFile(name, entries)
}

private fun cleanPath(line: String): String {
    val path = if (line.startsWith("file://", ignoreCase = true)) {
        val encoded = line.substring(7).replace("+", "%2B")
        try { URLDecoder.decode(encoded, "UTF-8") } catch (_: Exception) { encoded }
    } else line
    return path.replace('\\', '/')
}

private fun plain(value: String): String = normalize(value).trim()

/** Id de cada entrada reconhecida, na ordem do arquivo. Tenta o
 *  caminho, depois o nome do arquivo e por fim artista e titulo. */
internal fun matchM3u(entries: List<M3uEntry>, songs: List<M3uSong>): List<Long?> {
    val byPath = songs.filter { it.path.isNotEmpty() }.associateBy { it.path.lowercase() }
    val byFile = songs.filter { it.path.isNotEmpty() }
        .groupBy { it.path.substringAfterLast('/').lowercase() }
    val byLabel = songs.groupBy { plain("${it.artist} - ${it.title}") }
    val byTitle = songs.groupBy { plain(it.title) }
    // Quantas pastas do fim do caminho sao iguais.
    fun shared(a: String, b: String): Int =
        a.lowercase().split('/').asReversed()
            .zip(b.lowercase().split('/').asReversed())
            .takeWhile { it.first == it.second }.size
    return entries.map { entry ->
        val file = entry.path.substringAfterLast('/')
        val stem = file.substringBeforeLast('.')
        byPath[entry.path.lowercase()]?.id
            ?: byFile[file.lowercase()]?.maxByOrNull { shared(it.path, entry.path) }?.id
            ?: byLabel[plain(entry.label)]?.first()?.id
            ?: byLabel[plain(stem)]?.first()?.id
            // So o titulo vale quando nao ha duvida de qual musica e.
            ?: byTitle[plain(entry.label.ifEmpty { stem })]?.singleOrNull()?.id
    }
}
