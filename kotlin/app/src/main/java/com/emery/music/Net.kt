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

/** Resposta de rede diferenciada: responded = o servidor respondeu,
 *  mesmo sem resultado. Sem internet responded e falso, e nada de
 *  marcador de 24h bloqueando a foto depois que a rede volta. */
private class HttpResult(val body: String?, val responded: Boolean)

private fun httpGet(url: String): HttpResult = try {
    val conn = URL(url).openConnection() as HttpURLConnection
    conn.connectTimeout = 10000
    conn.readTimeout = 15000
    conn.setRequestProperty("User-Agent", "emery-music/0.3.23 (Android)")
    val code = conn.responseCode
    if (code in 200..299) {
        HttpResult(conn.inputStream.bufferedReader().use { it.readText() }, true)
    } else {
        try { conn.errorStream?.close() } catch (_: Exception) {}
        HttpResult(null, true)
    }
} catch (_: Exception) {
    HttpResult(null, false)
}

private data class DownloadedPhoto(val file: File, val width: Int, val height: Int) {
    // Rotacao do reprodutor: so foto horizontal ou quadrada, nas duas
    // orientacoes, preenchendo a tela com Crop e deslocamento pela
    // parte cortada, como no Groove. Foto em pe fica fora da rotacao.
    val aspect: Float get() = width.toFloat() / height.coerceAtLeast(1)
    val rotationEligible: Boolean get() = aspect >= 0.92f
    // Alta qualidade para tela cheia: fanart 1280x720 para cima, ou
    // quadrada oficial de 1000x1000 para cima, como a do Deezer.
    val highQuality: Boolean get() =
        (width >= 1280 && height >= 720) || (width >= 1000 && height >= 1000)
    val rotationScore: Float get() {
        // Resolucao manda mais que proporcao: foto mole em tela cheia
        // era a reclamacao, e o Crop em pe usa uma faixa estreita da
        // foto horizontal, entao altura e largura reais contam.
        // Perto de 3:2 a foto ainda rende nas duas orientacoes.
        val aspectScore = 1f - kotlin.math.abs(kotlin.math.ln(aspect / 1.5f)).coerceAtMost(1.2f) / 1.2f
        val resolutionScore = ((width / 1920f) * 0.5f + (height / 1080f) * 0.5f).coerceAtMost(1f)
        return aspectScore * 0.42f + resolutionScore * 0.58f
    }
}

/** Baixa ja conferindo qualidade e proporcao na origem. Foto pequena,
 *  estreita demais ou paisagem extrema nem entra no cache: era assim
 *  que imagem de fa e paparazzi acabava em tela cheia. */
private fun downloadPhoto(
    url: String, file: File, minWidth: Int, minHeight: Int, maxAspect: Float
): DownloadedPhoto? { return try {
    val conn = URL(url).openConnection() as HttpURLConnection
    conn.connectTimeout = 10000
    conn.readTimeout = 20000
    conn.setRequestProperty("User-Agent", "emery-music/0.3.23 (Android)")
    val tmp = File(file.parentFile, file.name + ".tmp")
    conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
    if (tmp.length() <= 8000) { tmp.delete(); return null }
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(tmp.absolutePath, bounds)
    val w = bounds.outWidth; val h = bounds.outHeight
    val aspect = if (h > 0) w.toFloat() / h else 0f
    if (w < minWidth || h < minHeight || aspect > maxAspect || aspect < 0.42f) {
        tmp.delete(); return null
    }
    downscale(tmp, file, 2560)
    tmp.delete()
    if (file.length() > 8000) DownloadedPhoto(file, w, h) else null
} catch (_: Exception) {
    file.delete()
    null
} }

/** Guarda a foto na maior qualidade da fonte: ate 2560px os bytes
 *  originais sao copiados sem recompressao, porque o JPEG 86 de
 *  antes amolecia justamente a arte de alta qualidade pedida para a
 *  tela cheia. So acima disso reduz, e com JPEG 92. */
private fun downscale(source: File, target: File, maxSide: Int) {
    try {
        val head = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(source.absolutePath, head)
        if (maxOf(head.outWidth, head.outHeight) in 1..maxSide) {
            source.copyTo(target, overwrite = true)
            return
        }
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
        FileOutputStream(target).use { out.compress(Bitmap.CompressFormat.JPEG, 92, it) }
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
    // Nome exato conferido, sem aceitar parecido: Jonas Blue nunca
    // vira Jonas Brothers, nem por primeiro resultado, nem por
    // pedaco do nome. So o nome inteiro normalizado ou alias
    // conhecido do artista pedido, como (G)I-DLE para G-IDLE.
    fun key(x: String) = normalize(x).replace(Regex("[^a-z0-9]"), "")
    if (key(a).isEmpty() || key(b).isEmpty()) return false
    return key(a) == key(b) || nameVariants(b).any { key(it) == key(a) }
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
        memory[memKey]?.let { if (it.isNotEmpty() && it.all { f -> f.exists() }) return it }
        val dir = CacheStore.dir(context, "artista-v8")
        val key = hash(memKey)
        val cached = (0..5).map { File(dir, "$key-$it.jpg") }
            .filter { it.exists() && it.length() > 8000 }
        if (cached.isNotEmpty()) {
            memory[memKey] = cached
            cached.forEach { CacheStore.touch(it) }
        }
        return cached
    }

    fun photos(context: Context, artist: String): List<File> {
        val memKey = normalize(artist)
        memory[memKey]?.let { if (it.isNotEmpty() && it.all { f -> f.exists() }) return it }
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
        memory[memKey]?.firstOrNull { it.exists() }?.let { return it }
        val dir = CacheStore.dir(context, "artista-thumb-v6")
        val key = hash(memKey)
        val file = File(dir, "$key.jpg")
        // Imagem unica e atualizada da pagina do artista, como no
        // Spotify e no Deezer: renova uma vez por semana em vez de
        // ficar para sempre com a primeira foto baixada.
        val fresh = file.exists() && file.length() > 4000 &&
            System.currentTimeMillis() - file.lastModified() < 7L * 24 * 3600 * 1000
        if (fresh) { thumbMemory[memKey] = file; CacheStore.touch(file); return file }
        val marker = File(dir, "$key.ok")
        if (marker.exists() && System.currentTimeMillis() - marker.lastModified() < 24L * 3600 * 1000) return null
        gate.acquire()
        try {
            if (fresh) return file
            var url: String? = null
            var responded = false
            val deezerResult = httpGet("https://api.deezer.com/search/artist?q=${enc(nameVariants(artist).first())}&limit=8")
            responded = responded || deezerResult.responded
            deezerResult.body?.let { body ->
                try {
                    val data = JSONObject(body).optJSONArray("data")
                    if (data != null) {
                        var best: JSONObject? = null
                        for (i in 0 until data.length()) {
                            val item = data.getJSONObject(i)
                            if (sameArtist(item.optString("name"), artist)) { best = item; break }
                        }
                        url = best?.optString("picture_xl")?.takeIf { it.startsWith("http") }
                            ?: best?.optString("picture_big")?.takeIf { it.startsWith("http") }
                    }
                } catch (_: Exception) {}
            }
            if (url == null) {
                for (variant in nameVariants(artist)) {
                    val result = httpGet("https://www.theaudiodb.com/api/v1/json/123/search.php?s=${enc(variant)}")
                    responded = responded || result.responded
                    result.body?.let { body ->
                        try {
                            val artists = JSONObject(body).optJSONArray("artists")
                            if (artists != null) {
                                for (i in 0 until artists.length()) {
                                    val item = artists.getJSONObject(i)
                                    if (!sameArtist(item.optString("strArtist"), artist)) continue
                                    url = item.optString("strArtistThumb").takeIf { it.startsWith("http") }
                                        ?: item.optString("strArtistFanart").takeIf { it.startsWith("http") }
                                    break
                                }
                            }
                        } catch (_: Exception) {}
                    }
                    if (url != null) break
                }
            }
            // So fonte oficial: Deezer e TheAudioDB. Wikipedia e Commons
            // sairam, era de la que vinha foto de fa e paparazzi.
            val ok = url?.let { downloadPhoto(it, file, 500, 500, 1.6f) } != null
            // Marcador so quando a consulta respondeu, ou a foto veio:
            // sem internet nao bloqueia a busca por 24h.
            if (ok || (responded && url == null)) {
                try { marker.writeText(System.currentTimeMillis().toString()) } catch (_: Exception) {}
            }
            if (ok) { thumbMemory[memKey] = file; CacheStore.prune(context); return file }
            // Sem rede na renovacao, a foto anterior continua valendo.
            if (file.exists() && file.length() > 4000) { thumbMemory[memKey] = file; return file }
            return null
        } finally {
            gate.release()
        }
    }

    private fun photosLocked(context: Context, artist: String): List<File> {
        val dir = CacheStore.dir(context, "artista-v8")
        val key = hash(normalize(artist))
        val marker = File(dir, "$key.ok")
        val cached = (0..5).map { File(dir, "$key-$it.jpg") }.filter { it.exists() && it.length() > 8000 }
        if (marker.exists() && cached.isNotEmpty()) return cached
        if (marker.exists() && System.currentTimeMillis() - marker.lastModified() < 24L * 3600 * 1000) {
            return cached
        }

        val urls = mutableListOf<String>()
        var responded = false
        // TheAudioDB, chave gratuita atual documentada por eles (123).
        // A antiga chave 2 responde 404 hoje: era por isso que so
        // vinha a foto unica do Deezer e a galeria nao girava.
        for (variant in nameVariants(artist)) {
        val result = httpGet("https://www.theaudiodb.com/api/v1/json/123/search.php?s=${enc(variant)}")
        responded = responded || result.responded
        result.body?.let { body ->
            try {
                val artists = JSONObject(body).optJSONArray("artists")
                if (artists != null) {
                    for (i in 0 until artists.length()) {
                        val a = artists.getJSONObject(i)
                        if (!sameArtist(a.optString("strArtist"), artist)) continue
                        // Fanart, thumb, wide thumb e banner oficiais:
                        // a selecao abaixo fica so com horizontal e
                        // quadrada de qualidade. Clearart e recorte com
                        // transparencia, nao entra.
                        for (field in listOf(
                            "strArtistFanart", "strArtistFanart2", "strArtistFanart3",
                            "strArtistFanart4", "strArtistThumb",
                            "strArtistWideThumb", "strArtistBanner"
                        )) {
                            a.optString(field).takeIf { it.startsWith("http") }?.let { urls += it }
                        }
                        break
                    }
                }
            } catch (_: Exception) {}
        }
        if (urls.isNotEmpty()) break
        }
        // Deezer, foto oficial em 1000x1000, tambem pelas variacoes
        // de nome: uma imagem so, mas oficial e quadrada.
        for (variant in nameVariants(artist)) {
        val before = urls.size
        val result = httpGet("https://api.deezer.com/search/artist?q=${enc(variant)}&limit=5")
        responded = responded || result.responded
        result.body?.let { body ->
            try {
                val data = JSONObject(body).optJSONArray("data")
                if (data != null) {
                    var best: JSONObject? = null
                    for (i in 0 until data.length()) {
                        val item = data.getJSONObject(i)
                        if (sameArtist(item.optString("name"), artist)) { best = item; break }
                    }
                    best?.optString("picture_xl")?.takeIf { it.startsWith("http") }?.let { urls += it }
                }
            } catch (_: Exception) {}
        }
        if (urls.size > before) break
        }

        // So oficial, sem completar com Wikipedia ou Commons quando ha
        // poucas: melhor uma foto oficial girando devagar, ou a capa
        // desfocada, do que foto de fa em tela cheia. Candidatas sao
        // baixadas, conferidas e ordenadas por proporcao e resolucao.
        val candidates = mutableListOf<DownloadedPhoto>()
        for ((index, url) in urls.distinct().take(12).withIndex()) {
            val file = File(dir, "$key-cand-$index.jpg")
            downloadPhoto(url, file, 700, 500, 2.4f)?.let { candidates += it }
        }
        val distinct = candidates.distinctBy { it.file.length() to it.width to it.height }
        // Uma galeria so, horizontal e quadrada, para as duas
        // orientacoes: a foto preenche a tela com Crop e o
        // deslocamento percorre a parte cortada. Cache novo
        // artista-v8 descarta as fotos recomprimidas e de baixa
        // resolucao guardadas antes. Havendo pelo menos tres em alta
        // qualidade, so elas giram: menos foto, mas nitida em tela
        // cheia. Sem nenhuma horizontal ou quadrada oficial, guarda
        // as melhores que houver para o reprodutor nao ficar sem foto.
        val eligible = distinct.filter { it.rotationEligible }
            .sortedByDescending { it.rotationScore }
        val high = eligible.filter { it.highQuality }
        val chosen = (if (high.size >= 3) high else eligible).take(6).ifEmpty {
            distinct.sortedByDescending { it.rotationScore }.take(3)
        }
        val files = mutableListOf<File>()
        for ((index, candidate) in chosen.withIndex()) {
            val file = File(dir, "$key-$index.jpg")
            try {
                candidate.file.copyTo(file, overwrite = true)
                if (file.length() > 8000) files += file
            } catch (_: Exception) {}
        }
        candidates.forEach { try { it.file.delete() } catch (_: Exception) {} }
        // Marcador so se alguma consulta respondeu: sem internet a
        // proxima abertura tenta de novo, sem bloqueio de 24h.
        if (responded && (files.isNotEmpty() || urls.isEmpty())) {
            try { marker.writeText(System.currentTimeMillis().toString()) } catch (_: Exception) {}
        }
        if (files.isNotEmpty()) CacheStore.prune(context)
        return files.ifEmpty { cached }
    }
}

object Biography {
    fun fetch(context: Context, artist: String): String? {
        val dir = CacheStore.dir(context, "sobre-v2")
        val file = File(dir, "${hash(normalize(artist))}.txt")
        // Cache antigo guardava o artigo inteiro da Wikipedia, dezenas
        // de milhares de caracteres medidos de uma vez na pagina do
        // artista. Agora so o comeco, sem titulos de secao.
        if (file.exists()) {
            CacheStore.touch(file)
            return try {
                file.readText().take(5000).takeIf { it.isNotBlank() }
            } catch (_: Exception) { null }
        }
        for (lang in listOf("pt", "en")) {
            val body = httpGet(
                "https://$lang.wikipedia.org/w/api.php?action=query&prop=extracts&explaintext=1" +
                    "&titles=${enc(artist)}&format=json&redirects=1"
            ).body ?: continue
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
                        CacheStore.prune(context)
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
        val dir = CacheStore.dir(context, "letra-v1")
        val file = File(dir, "${hash(normalize(song.artist) + "|" + normalize(song.title))}.lrc")
        if (file.exists()) { CacheStore.touch(file); return parse(file.readText()) }

        val durationSec = (song.durationMs / 1000).toInt()
        val attempts = listOf(
            "https://lrclib.net/api/get?artist_name=${enc(song.artist)}&track_name=${enc(song.title)}" +
                "&album_name=${enc(song.album)}&duration=$durationSec",
            "https://lrclib.net/api/get?artist_name=${enc(song.artist)}&track_name=${enc(song.title)}",
        )
        for (url in attempts) {
            val body = httpGet(url).body ?: continue
            try {
                val synced = JSONObject(body).optString("syncedLyrics")
                if (synced.isNotBlank()) {
                    file.writeText(synced)
                    CacheStore.prune(context)
                    return parse(synced)
                }
            } catch (_: Exception) {}
        }
        // Busca ampla, pontuando por título, artista e duração.
        httpGet("https://lrclib.net/api/search?track_name=${enc(song.title)}&artist_name=${enc(song.artist)}")
            .body?.let { body ->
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
                        CacheStore.prune(context)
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
