package com.emery.music

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Semaphore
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
    conn.setRequestProperty("User-Agent", "emery-music/0.3.8 (Android)")
    conn.inputStream.bufferedReader().use { it.readText() }
} catch (_: Exception) {
    null
}

private fun downloadTo(url: String, file: File): Boolean { return try {
    val conn = URL(url).openConnection() as HttpURLConnection
    conn.connectTimeout = 10000
    conn.readTimeout = 20000
    conn.setRequestProperty("User-Agent", "emery-music/0.3.8 (Android)")
    val tmp = File(file.parentFile, file.name + ".tmp")
    conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
    if (tmp.length() <= 8000) { tmp.delete(); return false }
    downscale(tmp, file, 1440)
    tmp.delete()
    file.length() > 8000
} catch (_: Exception) {
    file.delete()
    false
} }

/** Reduz a foto na origem: fanart de 1920px nao precisa ser decodificada
 *  inteira toda vez que a tela abre. */
private fun downscale(source: File, target: File, maxSide: Int) {
    try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(source.absolutePath, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxSide || bounds.outHeight / (sample * 2) >= maxSide) sample *= 2
        val bitmap = BitmapFactory.decodeFile(
            source.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = sample }
        ) ?: run { source.copyTo(target, overwrite = true); return }
        val scale = maxSide.toFloat() / maxOf(bitmap.width, bitmap.height)
        val out = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * scale).toInt().coerceAtLeast(1),
                (bitmap.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else bitmap
        FileOutputStream(target).use { out.compress(Bitmap.CompressFormat.JPEG, 86, it) }
        if (out !== bitmap) out.recycle()
        bitmap.recycle()
    } catch (_: Exception) {
        try { source.copyTo(target, overwrite = true) } catch (_: Exception) {}
    }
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

/** Variacoes de nome para achar o artista nas fontes: G-IDLE tambem e
 *  (G)I-DLE e i-dle. Hifen, parenteses e caixa nao podem esconder a foto. */
private fun nameVariants(artist: String): List<String> {
    val base = artist.trim()
    val out = linkedSetOf(base)
    val squashed = base.lowercase().replace(Regex("[^a-z0-9]"), "")
    val aliases = mapOf(
        "gidle" to listOf("(G)I-DLE", "i-dle", "G-IDLE", "(여자)아이들"),
        "idle" to listOf("(G)I-DLE", "i-dle", "G-IDLE"),
        "blackpink" to listOf("BLACKPINK"),
        "bts" to listOf("BTS", "Bangtan Boys"),
        "txt" to listOf("Tomorrow X Together", "TXT"),
        "nct127" to listOf("NCT 127"),
        "straykids" to listOf("Stray Kids")
    )
    aliases[squashed]?.let { out += it }
    out += base.replace(Regex("\\(([^)]*)\\)"), "$1")
    out += base.replace(Regex("\\([^)]*\\)"), "").trim()
    out += base.replace("-", " ")
    out += base.replace("-", "")
    out += base.replace(Regex("\\s+"), " ")
    return out.filter { it.isNotBlank() }.distinct()
}

private fun sameArtist(a: String, b: String): Boolean {
    fun key(x: String) = normalize(x).replace(Regex("[^a-z0-9]"), "")
    return key(a) == key(b) || nameVariants(b).any { key(it) == key(a) }
}

/** Wikipedia: foto principal da pagina do artista, em cada variacao. */
private fun wikipediaPhotos(artist: String): List<String> {
    val urls = mutableListOf<String>()
    for (variant in nameVariants(artist)) {
        for (lang in listOf("en", "pt", "ko")) {
            val body = httpGet(
                "https://$lang.wikipedia.org/w/api.php?action=query&prop=pageimages" +
                    "&piprop=original|thumbnail&pithumbsize=1200&redirects=1&format=json" +
                    "&titles=${enc(variant)}"
            ) ?: continue
            try {
                val pages = JSONObject(body).getJSONObject("query").getJSONObject("pages")
                val keys = pages.keys()
                while (keys.hasNext()) {
                    val page = pages.getJSONObject(keys.next())
                    page.optJSONObject("original")?.optString("source")
                        ?.takeIf { it.startsWith("http") }?.let { urls += it }
                    page.optJSONObject("thumbnail")?.optString("source")
                        ?.takeIf { it.startsWith("http") }?.let { urls += it }
                }
            } catch (_: Exception) {}
            if (urls.isNotEmpty()) return urls
        }
    }
    return urls
}

/** Wikimedia Commons: fotos livres do artista, busca por variacao. */
private fun commonsPhotos(artist: String): List<String> {
    val urls = mutableListOf<String>()
    for (variant in nameVariants(artist).take(3)) {
        val body = httpGet(
            "https://commons.wikimedia.org/w/api.php?action=query&generator=search" +
                "&gsrsearch=${enc("$variant filetype:bitmap")}&gsrnamespace=6&gsrlimit=8" +
                "&prop=imageinfo&iiprop=url|size&iiurlwidth=1200&format=json"
        ) ?: continue
        try {
            val pages = JSONObject(body).optJSONObject("query")?.optJSONObject("pages") ?: continue
            val keys = pages.keys()
            while (keys.hasNext()) {
                val page = pages.getJSONObject(keys.next())
                val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
                val w = info.optInt("width"); val h = info.optInt("height")
                if (w < 500 || h < 400) continue
                if (w.toFloat() / h.coerceAtLeast(1) > 1.6f) continue
                info.optString("thumburl").takeIf { it.startsWith("http") }?.let { urls += it }
            }
        } catch (_: Exception) {}
        if (urls.size >= 4) break
    }
    return urls
}

/** MusicBrainz acha o artista e os apelidos; Cover Art Archive entra
 *  como ultimo recurso com capa oficial de lancamento. */
private fun musicBrainzPhotos(artist: String): List<String> {
    val urls = mutableListOf<String>()
    var mbid: String? = null
    for (variant in nameVariants(artist)) {
        val body = httpGet(
            "https://musicbrainz.org/ws/2/artist/?query=${enc("artist:\"$variant\"")}&fmt=json&limit=5"
        ) ?: continue
        try {
            val artists = org.json.JSONArray(JSONObject(body).optJSONArray("artists")?.toString() ?: "[]")
            for (i in 0 until artists.length()) {
                val item = artists.getJSONObject(i)
                if (sameArtist(item.optString("name"), artist) || item.optInt("score") >= 95) {
                    mbid = item.optString("id").takeIf { it.isNotBlank() }
                    break
                }
            }
        } catch (_: Exception) {}
        if (mbid != null) break
    }
    val id = mbid ?: return urls
    val body = httpGet(
        "https://musicbrainz.org/ws/2/release-group/?artist=$id&type=album&fmt=json&limit=3"
    ) ?: return urls
    try {
        val groups = JSONObject(body).optJSONArray("release-groups") ?: return urls
        for (i in 0 until groups.length()) {
            val gid = groups.getJSONObject(i).optString("id")
            if (gid.isNotBlank()) urls += "https://coverartarchive.org/release-group/$gid/front-1200"
        }
    } catch (_: Exception) {}
    return urls
}

object ArtistArt {
    // No maximo 3 buscas de foto ao mesmo tempo: abrir Artistas disparava
    // dezenas de downloads de fanart inteira de uma vez e travava o aparelho.
    private val gate = Semaphore(3)
    // Reprodutor tem fila propria: a foto da tela cheia nao espera os
    // downloads da grade de artistas terminarem.
    private val playerGate = Semaphore(1)
    private val memory = ConcurrentHashMap<String, List<File>>()
    private val thumbMemory = ConcurrentHashMap<String, File>()

    /** Fotos ja em cache, sem rede: o reprodutor abre com foto na hora
     *  em vez de mostrar a capa enquanto carrega. */
    fun cachedPhotos(context: Context, artist: String): List<File> {
        val memKey = normalize(artist)
        memory[memKey]?.let { if (it.isNotEmpty()) return it }
        val dir = File(context.filesDir, "artista-v2")
        val key = hash(memKey)
        val cached = (0..4).map { File(dir, "$key-$it.jpg") }
            .filter { it.exists() && it.length() > 8000 }
        if (cached.isNotEmpty()) memory[memKey] = cached
        return cached
    }

    fun photos(context: Context, artist: String): List<File> {
        val memKey = normalize(artist)
        memory[memKey]?.let { if (it.isNotEmpty()) return it }
        playerGate.acquire()
        try {
            val result = photosLocked(context, artist)
            if (result.isNotEmpty()) memory[memKey] = result
            return result
        } finally {
            playerGate.release()
        }
    }

    /** Uma foto pequena para grade e circulo, sem baixar as 5 fanarts. */
    fun thumb(context: Context, artist: String): File? {
        val memKey = normalize(artist)
        thumbMemory[memKey]?.let { if (it.exists()) return it }
        memory[memKey]?.firstOrNull()?.let { return it }
        val dir = File(context.filesDir, "artista-thumb-v2").apply { mkdirs() }
        val key = hash(memKey)
        val file = File(dir, "$key.jpg")
        if (file.exists() && file.length() > 4000) { thumbMemory[memKey] = file; return file }
        val marker = File(dir, "$key.ok")
        if (marker.exists() && System.currentTimeMillis() - marker.lastModified() < 24L * 3600 * 1000) return null
        gate.acquire()
        try {
            if (file.exists() && file.length() > 4000) return file
            var url: String? = null
            httpGet("https://api.deezer.com/search/artist?q=${enc(nameVariants(artist).first())}&limit=8")?.let { body ->
                try {
                    val data = JSONObject(body).optJSONArray("data")
                    if (data != null) {
                        var best: JSONObject? = null
                        for (i in 0 until data.length()) {
                            val item = data.getJSONObject(i)
                            if (sameArtist(item.optString("name"), artist)) { best = item; break }
                            if (best == null) best = item
                        }
                        url = best?.optString("picture_big")?.takeIf { it.startsWith("http") }
                            ?: best?.optString("picture_xl")?.takeIf { it.startsWith("http") }
                    }
                } catch (_: Exception) {}
            }
            if (url == null) {
                for (variant in nameVariants(artist)) {
                    httpGet("https://www.theaudiodb.com/api/v1/json/2/search.php?s=${enc(variant)}")?.let { body ->
                        try {
                            val artists = JSONObject(body).optJSONArray("artists")
                            if (artists != null && artists.length() > 0) {
                                url = artists.getJSONObject(0).optString("strArtistThumb")
                                    .takeIf { it.startsWith("http") }
                            }
                        } catch (_: Exception) {}
                    }
                    if (url != null) break
                }
            }
            if (url == null) url = wikipediaPhotos(artist).firstOrNull()
            if (url == null) url = commonsPhotos(artist).firstOrNull()
            if (url == null) url = musicBrainzPhotos(artist).firstOrNull()
            val ok = url?.let { downloadTo(it, file) } == true
            try { marker.writeText(System.currentTimeMillis().toString()) } catch (_: Exception) {}
            if (ok) { thumbMemory[memKey] = file; return file }
            return null
        } finally {
            gate.release()
        }
    }

    private fun photosLocked(context: Context, artist: String): List<File> {
        val dir = File(context.filesDir, "artista-v2").apply { mkdirs() }
        val key = hash(normalize(artist))
        val marker = File(dir, "$key.ok")
        val cached = (0..4).map { File(dir, "$key-$it.jpg") }.filter { it.exists() && it.length() > 8000 }
        if (marker.exists() && cached.isNotEmpty()) return cached
        if (marker.exists() && System.currentTimeMillis() - marker.lastModified() < 24L * 3600 * 1000) {
            return cached
        }

        val urls = mutableListOf<String>()
        // TheAudioDB, chave pública documentada por eles.
        for (variant in nameVariants(artist)) {
        httpGet("https://www.theaudiodb.com/api/v1/json/2/search.php?s=${enc(variant)}")?.let { body ->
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
        if (urls.isNotEmpty()) break
        }
        // Deezer, foto oficial em 1000x1000.
        httpGet("https://api.deezer.com/search/artist?q=${enc(artist)}&limit=5")?.let { body ->
            try {
                val data = JSONObject(body).optJSONArray("data")
                if (data != null) {
                    var best: JSONObject? = null
                    for (i in 0 until data.length()) {
                        val item = data.getJSONObject(i)
                        if (sameArtist(item.optString("name"), artist)) { best = item; break }
                        if (best == null) best = item
                    }
                    best?.optString("picture_xl")?.takeIf { it.startsWith("http") }?.let { urls += it }
                }
            } catch (_: Exception) {}
        }

        if (urls.size < 3) urls += wikipediaPhotos(artist)
        if (urls.size < 3) urls += commonsPhotos(artist)
        if (urls.isEmpty()) urls += musicBrainzPhotos(artist)

        val files = mutableListOf<File>()
        for ((index, url) in urls.distinct().take(5).withIndex()) {
            val file = File(dir, "$key-$index.jpg")
            if (downloadTo(url, file)) files += file
        }
        try { marker.writeText(System.currentTimeMillis().toString()) } catch (_: Exception) {}
        return files.ifEmpty { cached }
    }
}

object Biography {
    fun fetch(context: Context, artist: String): String? {
        val dir = File(context.filesDir, "sobre-v2").apply { mkdirs() }
        val file = File(dir, "${hash(normalize(artist))}.txt")
        // Cache antigo guardava o artigo inteiro da Wikipedia, dezenas
        // de milhares de caracteres medidos de uma vez na pagina do
        // artista. Agora so o comeco, sem titulos de secao.
        if (file.exists()) {
            return try {
                file.readText().take(5000).takeIf { it.isNotBlank() }
            } catch (_: Exception) { null }
        }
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
                        .lines().filterNot { it.trim().startsWith("==") }
                        .joinToString("\n").trim().take(5000)
                    if (extract.length > 120) {
                        try { file.writeText(extract) } catch (_: Exception) {}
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
