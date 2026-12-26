package com.emery.music

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

private fun httpGet(url: String): String? = try {
    val conn = URL(url).openConnection() as HttpURLConnection
    conn.connectTimeout = 10000
    conn.readTimeout = 15000
    conn.setRequestProperty("User-Agent", "emery-music/0.3.0 (Android)")
    conn.inputStream.bufferedReader().use { it.readText() }
} catch (_: Exception) {
    null
}

private fun downloadTo(url: String, file: File): Boolean = try {
    val conn = URL(url).openConnection() as HttpURLConnection
    conn.connectTimeout = 10000
    conn.readTimeout = 20000
    conn.setRequestProperty("User-Agent", "emery-music/0.3.0 (Android)")
    conn.inputStream.use { input -> file.outputStream().use { input.copyTo(it) } }
    file.length() > 8000
} catch (_: Exception) {
    file.delete()
    false
}

private fun hash(text: String): String =
    MessageDigest.getInstance("SHA-256").digest(text.toByteArray())
        .joinToString("") { "%02x".format(it) }.take(24)

private fun enc(text: String): String = URLEncoder.encode(text, "UTF-8")

/**
 * Foto oficial do artista: TheAudioDB (fanart e thumb) e Deezer (picture_xl),
 * baixadas uma vez e guardadas em arquivo para funcionar sem internet.
 * Retorna os arquivos em cache, na ordem de preferência para tela cheia.
 */
object ArtistArt {
    fun photos(context: Context, artist: String): List<File> {
        val dir = File(context.filesDir, "artista-v1").apply { mkdirs() }
        val key = hash(normalize(artist))
        val marker = File(dir, "$key.ok")
        val cached = (0..4).map { File(dir, "$key-$it.jpg") }.filter { it.exists() && it.length() > 8000 }
        if (marker.exists() && cached.isNotEmpty()) return cached
        if (marker.exists() && System.currentTimeMillis() - marker.lastModified() < 7L * 24 * 3600 * 1000) {
            return cached
        }

        val urls = mutableListOf<String>()
        // TheAudioDB, chave pública documentada por eles.
        httpGet("https://www.theaudiodb.com/api/v1/json/2/search.php?s=${enc(artist)}")?.let { body ->
            try {
                val artists = JSONObject(body).optJSONArray("artists")
                if (artists != null && artists.length() > 0) {
                    val a = artists.getJSONObject(0)
                    for (field in listOf(
                        "strArtistFanart", "strArtistFanart2", "strArtistFanart3",
                        "strArtistFanart4", "strArtistWideThumb", "strArtistThumb",
                        "strArtistClearart"
                    )) {
                        a.optString(field).takeIf { it.startsWith("http") }?.let { urls += it }
                    }
                }
            } catch (_: Exception) {}
        }
        // Deezer, foto oficial em 1000x1000.
        httpGet("https://api.deezer.com/search/artist?q=${enc(artist)}&limit=5")?.let { body ->
            try {
                val data = JSONObject(body).optJSONArray("data")
                if (data != null) {
                    var best: JSONObject? = null
                    for (i in 0 until data.length()) {
                        val item = data.getJSONObject(i)
                        if (normalize(item.optString("name")) == normalize(artist)) { best = item; break }
                        if (best == null) best = item
                    }
                    best?.optString("picture_xl")?.takeIf { it.startsWith("http") }?.let { urls += it }
                }
            } catch (_: Exception) {}
        }

        val files = mutableListOf<File>()
        for ((index, url) in urls.distinct().take(5).withIndex()) {
            val file = File(dir, "$key-$index.jpg")
            if (downloadTo(url, file)) files += file
        }
        marker.writeText(System.currentTimeMillis().toString())
        return files.ifEmpty { cached }
    }
}

object Biography {
    fun fetch(context: Context, artist: String): String? {
        val dir = File(context.filesDir, "sobre-v1").apply { mkdirs() }
        val file = File(dir, "${hash(normalize(artist))}.txt")
        if (file.exists()) return file.readText().takeIf { it.isNotBlank() }
        for (lang in listOf("pt", "en")) {
            val body = httpGet(
                "https://$lang.wikipedia.org/w/api.php?action=query&prop=extracts&explaintext=1" +
                    "&titles=${enc(artist)}&format=json&redirects=1"
            ) ?: continue
            try {
                val pages = JSONObject(body).getJSONObject("query").getJSONObject("pages")
                val keys = pages.keys()
                while (keys.hasNext()) {
                    val page = pages.getJSONObject(keys.next())
                    val extract = page.optString("extract").trim()
                    if (extract.length > 120) {
                        file.writeText(extract)
                        return extract
                    }
                }
            } catch (_: Exception) {}
        }
        return null
    }
}

data class LyricLine(val timeMs: Long, val text: String)

object Lyrics {
    fun fetch(context: Context, song: Song): List<LyricLine> {
        val dir = File(context.filesDir, "letra-v1").apply { mkdirs() }
        val file = File(dir, "${hash(normalize(song.artist) + "|" + normalize(song.title))}.lrc")
        if (file.exists()) return parse(file.readText())

        val durationSec = (song.durationMs / 1000).toInt()
        val attempts = listOf(
            "https://lrclib.net/api/get?artist_name=${enc(song.artist)}&track_name=${enc(song.title)}" +
                "&album_name=${enc(song.album)}&duration=$durationSec",
            "https://lrclib.net/api/get?artist_name=${enc(song.artist)}&track_name=${enc(song.title)}",
        )
        for (url in attempts) {
            val body = httpGet(url) ?: continue
            try {
                val synced = JSONObject(body).optString("syncedLyrics")
                if (synced.isNotBlank()) {
                    file.writeText(synced)
                    return parse(synced)
                }
            } catch (_: Exception) {}
        }
        // Busca ampla, pontuando por título, artista e duração.
        httpGet("https://lrclib.net/api/search?track_name=${enc(song.title)}&artist_name=${enc(song.artist)}")
            ?.let { body ->
                try {
                    val results = org.json.JSONArray(body)
                    var best: JSONObject? = null
                    var bestScore = -1
                    for (i in 0 until results.length()) {
                        val item = results.getJSONObject(i)
                        if (item.optString("syncedLyrics").isBlank()) continue
                        var score = 0
                        if (normalize(item.optString("trackName")) == normalize(song.title)) score += 50
                        if (normalize(item.optString("artistName")) == normalize(song.artist)) score += 40
                        val diff = kotlin.math.abs(item.optDouble("duration") - durationSec)
                        if (diff <= 2) score += 30 else if (diff <= 6) score += 15
                        if (score > bestScore) { bestScore = score; best = item }
                    }
                    val synced = best?.optString("syncedLyrics").orEmpty()
                    if (synced.isNotBlank() && bestScore >= 50) {
                        file.writeText(synced)
                        return parse(synced)
                    }
                } catch (_: Exception) {}
            }
        return emptyList()
    }

    fun parse(lrc: String): List<LyricLine> {
        val regex = Regex("""\[(\d+):(\d{2})(?:[.:](\d{1,3}))?](.*)""")
        val lines = mutableListOf<LyricLine>()
        for (raw in lrc.lines()) {
            val match = regex.find(raw.trim()) ?: continue
            val minutes = match.groupValues[1].toLong()
            val seconds = match.groupValues[2].toLong()
            val fraction = match.groupValues[3].padEnd(3, '0').take(3).toLongOrNull() ?: 0
            val text = match.groupValues[4].trim()
            lines += LyricLine(minutes * 60000 + seconds * 1000 + fraction, text)
        }
        return lines.sortedBy { it.timeMs }
    }
}
