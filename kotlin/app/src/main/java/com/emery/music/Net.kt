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
    conn.setRequestProperty("User-Agent", "emery-music/0.3.27 (Android)")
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

private data class DownloadedPhoto(
    val file: File, val width: Int, val height: Int, val fromDeezer: Boolean = false
) {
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
    conn.setRequestProperty("User-Agent", "emery-music/0.3.27 (Android)")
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
        "straykids" to listOf("Stray Kids"),
        // LOONA grupo de K-pop esta cadastrada no TheAudioDB so pelo
        // nome coreano, com Loona como nome alternativo: buscando so
        // LOONA vinha a cantora holandesa homonima, a discografia nao
        // confirmava e a galeria ficava com a quadrada da Deezer so,
        // uma imagem indo e voltando no reprodutor.
        "loona" to listOf("이달의 소녀", "LOOΠΔ")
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


/** Identidade local do artista, tirada da biblioteca do Emerson:
 *  albuns, faixas e generos das tags. Nome igual nao prova nada,
 *  LOONA grupo de K-pop nao e a cantora loira de mesmo nome que
 *  apareceu na pagina, igual ao Jonas Blue virando outra pessoa.
 *  Streaming desambigua pelo catalogo: aqui a foto so entra se a
 *  discografia do candidato na fonte bater com estes albuns e
 *  faixas. Sem confirmacao, melhor sem foto oficial do que com a
 *  foto de outra pessoa. */
data class ArtistIdentity(
    val albums: List<String>,
    val tracks: List<String>,
    val genres: List<String>
)

fun artistIdentity(artist: String, songs: List<Song>): ArtistIdentity {
    val mine = songs.filter { normalize(it.artist) == normalize(artist) }
    return ArtistIdentity(
        albums = mine.map { it.album }.distinctBy { normalize(it) }.take(48),
        tracks = mine.map { it.title }.distinctBy { normalize(it) }.take(96),
        genres = mine.map { it.genre }.distinctBy { normalize(it) }.take(8)
    )
}

/** Variacoes comparaveis de um titulo de album ou faixa. Tag local
 *  vem como "Summer Special [Flip That]", "[&]", "[#] - EP" e
 *  "Not Friends (Sung by Heejin...)", enquanto a fonte cadastra
 *  "Flip That", "&" ou o titulo limpo: comparar so o texto inteiro
 *  rejeitaria justamente o artista certo. */
private fun titleVariants(title: String): Set<String> {
    val base = normalize(title)
    val raws = linkedSetOf(base)
    raws += base.replace(Regex("\\([^)]*\\)"), " ").replace(Regex("\\[[^]]*]"), " ")
    Regex("\\(([^)]*)\\)").findAll(base).forEach { raws += it.groupValues[1] }
    Regex("\\[([^]]*)]").findAll(base).forEach { raws += it.groupValues[1] }
    base.split(" - ").forEach { raws += it }
    val suffixes = setOf(
        "ep", "single", "album", "deluxe", "edition", "remaster",
        "remastered", "version", "explicit", "clean"
    )
    val out = mutableSetOf<String>()
    for (raw in raws) {
        val words = raw.replace("&", " and ")
            .split(Regex("[^a-z0-9]+")).filter { it.isNotBlank() }
            .dropLastWhile { it in suffixes }
        if (words.isNotEmpty()) out += words.joinToString("")
        // Album chamado so "&" ou "#": sem os simbolos nao sobra
        // chave nenhuma, entao o simbolo tambem vira chave.
        val symbols = raw.filter { it == '&' || it == '#' || it == '+' }
        if (symbols.isNotEmpty() && raw.replace(Regex("[^a-z0-9]"), "").length <= 2) {
            out += symbols
        }
    }
    return out
}

private val GENERIC_TITLES = setOf(
    "greatesthits", "bestof", "thebest", "love", "live", "acoustic",
    "singles", "collection", "essentials", "debut", "intro", "outro",
    "interlude", "home", "stay", "you", "me", "us", "forever",
    "unplugged", "remixes", "covers", "gold", "hits", "thehits"
)

private fun distinctive(key: String): Boolean =
    key.length >= 5 && key !in GENERIC_TITLES

/** Pontos de identidade do candidato contra a biblioteca local.
 *  Album com titulo distintivo vale 3 e ja confirma sozinho, album
 *  generico ou curto vale 1, faixa distintiva vale 2, generica 1,
 *  genero batendo vale 1. Confirmado com 3 pontos vindos de pelo
 *  menos um album ou duas faixas: genero sozinho, ou um "Greatest
 *  Hits" solto, nao prova que e a mesma pessoa. */
private data class IdentityScore(val points: Int, val albums: Int, val tracks: Int) {
    val confirmed: Boolean get() = points >= 3 && (albums >= 1 || tracks >= 2)
}

private fun identityScore(
    identity: ArtistIdentity,
    candidateAlbums: List<String>,
    candidateTracks: List<String>,
    candidateGenres: List<String>
): IdentityScore {
    val albumKeys = candidateAlbums.flatMap { titleVariants(it) }.toSet()
    val trackKeys = candidateTracks.flatMap { titleVariants(it) }.toSet()
    var points = 0
    var albumMatches = 0
    for (album in identity.albums) {
        val hit = titleVariants(album).intersect(albumKeys)
        if (hit.isEmpty()) continue
        albumMatches++
        points += if (hit.any { distinctive(it) }) 3 else 1
    }
    var trackMatches = 0
    for (track in identity.tracks) {
        val hit = titleVariants(track).intersect(trackKeys)
        if (hit.isEmpty()) continue
        trackMatches++
        points += if (hit.any { distinctive(it) }) 2 else 1
    }
    fun genreKey(g: String) = normalize(g).replace(Regex("[^a-z0-9]"), "")
    val localGenres = identity.genres.map { genreKey(it) }
        .filter { it.isNotBlank() && it != "generodesconhecido" && it != "unknown" }
    val remoteGenres = candidateGenres.map { genreKey(it) }.filter { it.isNotBlank() }
    val genreHit = localGenres.any { local ->
        remoteGenres.any { remote ->
            remote == local || remote.contains(local) || local.contains(remote) ||
                (local == "kpop" && (remote.contains("kpop") || remote.contains("korean")))
        }
    }
    if (genreHit) points += 1
    return IdentityScore(points, albumMatches, trackMatches)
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


    /** Candidato da Deezer ja conferido contra a biblioteca local.
     *  A busca devolve todos os homonimos de nome exato, nao so o
     *  primeiro: cada um tem a discografia conferida em
     *  /artist/{id}/albums e as faixas em /artist/{id}/top, e so o
     *  confirmado entrega foto. Ordenado por fas, o artista certo
     *  costuma ser conferido primeiro, mas fama nao confirma nada. */
    private class DeezerPick(val pictureXl: String?, val pictureBig: String?)

    private fun deezerPick(artist: String, identity: ArtistIdentity): Pair<DeezerPick?, Boolean> {
        var responded = false
        val evaluated = mutableSetOf<Long>()
        for (variant in nameVariants(artist).distinctBy { normalize(it).replace(Regex("[^a-z0-9]"), "") }) {
            val result = httpGet(
                "https://api.deezer.com/search/artist?q=${enc(variant)}&limit=25"
            )
            responded = responded || result.responded
            val body = result.body ?: continue
            val candidates = mutableListOf<JSONObject>()
            try {
                val data = JSONObject(body).optJSONArray("data")
                if (data != null) {
                    for (i in 0 until data.length()) {
                        val item = data.getJSONObject(i)
                        if (sameArtist(item.optString("name"), artist)) candidates += item
                    }
                }
            } catch (_: Exception) {}
            candidates.sortByDescending { it.optLong("nb_fan") }
            for (item in candidates.take((10 - evaluated.size).coerceAtLeast(0))) {
                val id = item.optLong("id")
                if (id <= 0 || !evaluated.add(id)) continue
                val albums = mutableListOf<String>()
                var index = 0
                // Ate tres paginas de albuns: discografia grande nao
                // pode esconder o album local da conferencia.
                while (index < 300) {
                    val page = httpGet(
                        "https://api.deezer.com/artist/$id/albums?limit=100&index=$index"
                    )
                    responded = responded || page.responded
                    val pageBody = page.body ?: break
                    var total = 0
                    try {
                        val root = JSONObject(pageBody)
                        total = root.optInt("total")
                        val data = root.optJSONArray("data")
                        if (data != null) {
                            for (i in 0 until data.length()) {
                                albums += data.getJSONObject(i).optString("title")
                            }
                        }
                    } catch (_: Exception) {}
                    index += 100
                    if (albums.size >= total || total == 0) break
                    if (identityScore(identity, albums, emptyList(), emptyList()).confirmed) break
                }
                val tracks = mutableListOf<String>()
                if (identityScore(identity, albums, emptyList(), emptyList()).confirmed) {
                    return DeezerPick(
                        item.optString("picture_xl").takeIf { it.startsWith("http") },
                        item.optString("picture_big").takeIf { it.startsWith("http") }
                    ) to responded
                }
                val top = httpGet("https://api.deezer.com/artist/$id/top?limit=50")
                responded = responded || top.responded
                top.body?.let { topBody ->
                    try {
                        val data = JSONObject(topBody).optJSONArray("data")
                        if (data != null) {
                            for (i in 0 until data.length()) {
                                tracks += data.getJSONObject(i).optString("title")
                            }
                        }
                    } catch (_: Exception) {}
                }
                val score = identityScore(identity, albums, tracks, emptyList())
                if (score.confirmed) {
                    return DeezerPick(
                        item.optString("picture_xl").takeIf { it.startsWith("http") },
                        item.optString("picture_big").takeIf { it.startsWith("http") }
                    ) to responded
                }
            }
        }
        return null to responded
    }

    /** Candidato do TheAudioDB ja conferido: todos os homonimos de
     *  nome exato tem os albuns conferidos em album.php?i={idArtist},
     *  com genero e estilo do cadastro como apoio. So o confirmado
     *  entrega fanart e thumb, mesmo que a Deezer ja tenha
     *  confirmado outra fonte: foto de fonte nao conferida nao
     *  entra na galeria. */
    private class AudioDbPick(val urls: List<String>, val thumb: String?)

    private fun audioDbPick(
        artist: String, identity: ArtistIdentity
    ): Pair<AudioDbPick?, Boolean> {
        var responded = false
        val evaluated = mutableSetOf<String>()
        for (variant in nameVariants(artist).distinctBy { normalize(it).replace(Regex("[^a-z0-9]"), "") }) {
            val result = httpGet(
                "https://www.theaudiodb.com/api/v1/json/123/search.php?s=${enc(variant)}"
            )
            responded = responded || result.responded
            val body = result.body ?: continue
            val candidates = mutableListOf<JSONObject>()
            try {
                val artists = JSONObject(body).optJSONArray("artists")
                if (artists != null) {
                    for (i in 0 until artists.length()) {
                        val item = artists.getJSONObject(i)
                        if (sameArtist(item.optString("strArtist"), artist) ||
                            sameArtist(item.optString("strArtistAlternate"), artist)) candidates += item
                    }
                }
            } catch (_: Exception) {}
            for (item in candidates.take((10 - evaluated.size).coerceAtLeast(0))) {
                val id = item.optString("idArtist")
                if (id.isBlank() || !evaluated.add(id)) continue
                val albums = mutableListOf<String>()
                val genres = mutableListOf(
                    item.optString("strGenre"), item.optString("strStyle")
                )
                val discography = httpGet(
                    "https://www.theaudiodb.com/api/v1/json/123/album.php?i=${enc(id)}"
                )
                responded = responded || discography.responded
                discography.body?.let { albumBody ->
                    try {
                        val albumArray = JSONObject(albumBody).optJSONArray("album")
                        if (albumArray != null) {
                            for (i in 0 until albumArray.length()) {
                                val album = albumArray.getJSONObject(i)
                                albums += album.optString("strAlbum")
                                genres += album.optString("strGenre")
                            }
                        }
                    } catch (_: Exception) {}
                }
                var score = identityScore(identity, albums, emptyList(), genres)
                if (!score.confirmed && evaluated.size <= 3) {
                    // A lista de albuns do TheAudioDB e incompleta ou
                    // antiga para muito artista: o Luan Santana tem
                    // quatro fanarts cadastradas e mesmo assim a
                    // galeria ficava com uma foto so, porque nenhum
                    // album local batia com a lista. Confirmacao
                    // extra buscando as faixas e os albuns locais na
                    // fonte e exigindo o id do candidato na resposta:
                    // homonimo errado nao recebe os pontos, porque a
                    // faixa volta com o id do artista certo.
                    val tracks = mutableListOf<String>()
                    fun cleanTitle(title: String): String = title
                        .replace(Regex("\\([^)]*\\)"), " ")
                        .replace(Regex("\\[[^]]*]"), " ")
                        .replace(Regex("(?i)\\b(feat|ft)\\..*$"), " ")
                        .replace(Regex("\\s+"), " ").trim()
                    val top = httpGet(
                        "https://www.theaudiodb.com/api/v1/json/123/track-top10.php?s=${enc(variant)}"
                    )
                    responded = responded || top.responded
                    top.body?.let { topBody ->
                        try {
                            val trackArray = JSONObject(topBody).optJSONArray("track")
                            if (trackArray != null) {
                                for (i in 0 until trackArray.length()) {
                                    val track = trackArray.getJSONObject(i)
                                    if (track.optString("idArtist") == id) {
                                        tracks += track.optString("strTrack")
                                    }
                                }
                            }
                        } catch (_: Exception) {}
                    }
                    score = identityScore(identity, albums, tracks, genres)
                    if (!score.confirmed) {
                        for (localTrack in identity.tracks.take(8)) {
                            val query = cleanTitle(localTrack)
                            if (query.isBlank()) continue
                            val found = httpGet(
                                "https://www.theaudiodb.com/api/v1/json/123/searchtrack.php" +
                                    "?s=${enc(variant)}&t=${enc(query)}"
                            )
                            responded = responded || found.responded
                            found.body?.let { foundBody ->
                                try {
                                    val trackArray = JSONObject(foundBody).optJSONArray("track")
                                    if (trackArray != null) {
                                        for (i in 0 until trackArray.length()) {
                                            val track = trackArray.getJSONObject(i)
                                            if (track.optString("idArtist") == id) {
                                                tracks += track.optString("strTrack")
                                            }
                                        }
                                    }
                                } catch (_: Exception) {}
                            }
                            score = identityScore(identity, albums, tracks, genres)
                            if (score.confirmed) break
                        }
                    }
                    if (!score.confirmed) {
                        for (localAlbum in identity.albums.take(6)) {
                            val query = cleanTitle(localAlbum)
                            if (query.isBlank()) continue
                            val found = httpGet(
                                "https://www.theaudiodb.com/api/v1/json/123/searchalbum.php" +
                                    "?s=${enc(variant)}&a=${enc(query)}"
                            )
                            responded = responded || found.responded
                            found.body?.let { foundBody ->
                                try {
                                    val albumArray = JSONObject(foundBody).optJSONArray("album")
                                    if (albumArray != null) {
                                        for (i in 0 until albumArray.length()) {
                                            val album = albumArray.getJSONObject(i)
                                            if (album.optString("idArtist") == id) {
                                                albums += album.optString("strAlbum")
                                            }
                                        }
                                    }
                                } catch (_: Exception) {}
                            }
                            score = identityScore(identity, albums, tracks, genres)
                            if (score.confirmed) break
                        }
                    }
                }
                if (score.confirmed) {
                    // Imagem cadastrada com nome de outra pessoa no
                    // arquivo nao entra: a confusao conhecida e o
                    // Joe Jonas, colaborador do album Blue, aparecendo
                    // como Jonas Blue. Nome de arquivo aleatorio nao
                    // prova nada e segue o filtro de discografia.
                    fun wrongPersonFile(url: String): Boolean {
                        val fileName = url.substringAfterLast('/').lowercase()
                        val artistKey = normalize(artist)
                            .replace(Regex("[^a-z0-9]"), "")
                        return listOf("joe-jonas", "jonas-brothers").any {
                            it.replace("-", "") != artistKey && fileName.contains(it)
                        }
                    }
                    val urls = mutableListOf<String>()
                    for (field in listOf(
                        "strArtistFanart", "strArtistFanart2", "strArtistFanart3",
                        "strArtistFanart4", "strArtistThumb",
                        "strArtistWideThumb", "strArtistBanner"
                    )) {
                        item.optString(field)
                            .takeIf { it.startsWith("http") && !wrongPersonFile(it) }
                            ?.let { urls += it }
                    }
                    val thumb = item.optString("strArtistThumb")
                        .takeIf { it.startsWith("http") && !wrongPersonFile(it) }
                        ?: item.optString("strArtistFanart")
                            .takeIf { it.startsWith("http") && !wrongPersonFile(it) }
                    return AudioDbPick(urls, thumb) to responded
                }
            }
        }
        return null to responded
    }

    /** Fotos ja em cache, sem rede: o reprodutor abre com foto na hora
     *  em vez de mostrar a capa enquanto carrega. Cache artista-v11:
     *  so foto de candidato confirmado pela discografia local, as
     *  erradas ja baixadas nas versoes anteriores ficam para tras. */
    fun cachedPhotos(context: Context, artist: String): List<File> {
        val memKey = normalize(artist)
        memory[memKey]?.let { if (it.isNotEmpty() && it.all { f -> f.exists() }) return it }
        val dir = CacheStore.dir(context, "artista-v11")
        val key = hash(memKey)
        val cached = (0..5).map { File(dir, "$key-$it.jpg") }
            .filter { it.exists() && it.length() > 8000 }
        if (cached.isNotEmpty()) {
            memory[memKey] = cached
            cached.forEach { CacheStore.touch(it) }
        }
        return cached
    }

    fun photos(context: Context, artist: String, identity: ArtistIdentity): List<File> {
        val memKey = normalize(artist)
        memory[memKey]?.let { if (it.isNotEmpty() && it.all { f -> f.exists() }) return it }
        playerGate.acquire()
        try {
            val result = photosLocked(context, artist, identity)
            if (result.isNotEmpty()) memory[memKey] = result
            return result
        } finally {
            playerGate.release()
        }
    }

    /** Uma foto pequena para grade e circulo, sem baixar as 5 fanarts. */
    fun thumb(context: Context, artist: String, identity: ArtistIdentity): File? {
        val memKey = normalize(artist)
        thumbMemory[memKey]?.let { if (it.exists()) return it }
        // Sem atalho para a primeira foto da galeria: era assim que a
        // pagina do Jonas Blue mostrava a fanart larga do TheAudioDB
        // com o Joe Jonas de cabelo azul, mesmo com a quadrada
        // oficial da Deezer confirmada pela discografia. Miniatura e
        // pagina usam a foto propria, Deezer primeiro.
        val dir = CacheStore.dir(context, "artista-thumb-v8")
        val key = hash(memKey)
        val file = File(dir, "$key.jpg")
        // Imagem unica e atualizada da pagina do artista, como no
        // Spotify e no Deezer: renova uma vez por semana em vez de
        // ficar para sempre com a primeira foto baixada. Cache
        // artista-thumb-v8 descarta a miniatura errada ja baixada.
        val fresh = file.exists() && file.length() > 4000 &&
            System.currentTimeMillis() - file.lastModified() < 7L * 24 * 3600 * 1000
        if (fresh) { thumbMemory[memKey] = file; CacheStore.touch(file); return file }
        val marker = File(dir, "$key.ok")
        if (marker.exists() && System.currentTimeMillis() - marker.lastModified() < 24L * 3600 * 1000) return null
        gate.acquire()
        try {
            if (fresh) return file
            // Foto so de candidato confirmado pela discografia
            // local: homonimo de nome exato sem album nem faixa
            // batendo nao entrega foto, fica sem foto oficial.
            val (deezer, deezerResponded) = deezerPick(artist, identity)
            var url = deezer?.pictureXl ?: deezer?.pictureBig
            var responded = deezerResponded
            if (url == null) {
                val (audioDb, audioDbResponded) = audioDbPick(artist, identity)
                responded = responded || audioDbResponded
                url = audioDb?.thumb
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
            // Sem rede na renovacao, a foto anterior, ja confirmada
            // neste cache, continua valendo. Fonte respondeu e
            // nenhum candidato confirmou: nao ressuscita foto velha.
            if (!responded && file.exists() && file.length() > 4000) {
                thumbMemory[memKey] = file; return file
            }
            return null
        } finally {
            gate.release()
        }
    }

    private fun photosLocked(context: Context, artist: String, identity: ArtistIdentity): List<File> {
        val dir = CacheStore.dir(context, "artista-v11")
        val key = hash(normalize(artist))
        val marker = File(dir, "$key.ok")
        val cached = (0..5).map { File(dir, "$key-$it.jpg") }.filter { it.exists() && it.length() > 8000 }
        // Galeria completa vale por uma semana. Galeria com uma ou
        // duas fotos tenta de novo depois de um dia: antes o
        // marcador segurava para sempre a galeria de uma foto so,
        // indo e voltando no reprodutor, mesmo com a fonte tendo
        // mais imagens oficiais do artista.
        val markerAge = if (marker.exists()) {
            System.currentTimeMillis() - marker.lastModified()
        } else Long.MAX_VALUE
        if (cached.size >= 3 && markerAge < 7L * 24 * 3600 * 1000) return cached
        if (cached.isNotEmpty() && markerAge < 24L * 3600 * 1000) return cached
        if (cached.isEmpty() && markerAge < 24L * 3600 * 1000) return cached

        // Galeria so de fontes confirmadas pela discografia local,
        // cada uma por si: TheAudioDB confirmado entrega as
        // fanarts, Deezer confirmado entrega a quadrada oficial.
        // Fonte com homonimo nao confirmado nao entra, mesmo que a
        // outra tenha confirmado.
        val (audioDb, audioDbResponded) = audioDbPick(artist, identity)
        val (deezer, deezerResponded) = deezerPick(artist, identity)
        val responded = audioDbResponded || deezerResponded
        val urls = mutableListOf<String>()
        audioDb?.urls?.let { urls += it }
        deezer?.pictureXl?.let { urls += it }

        // So oficial, sem completar com Wikipedia ou Commons quando ha
        // poucas: melhor uma foto oficial girando devagar, ou a capa
        // desfocada, do que foto de fa em tela cheia. Candidatas sao
        // baixadas, conferidas e ordenadas por proporcao e resolucao.
        val candidates = mutableListOf<DownloadedPhoto>()
        for ((index, url) in urls.distinct().take(12).withIndex()) {
            val file = File(dir, "$key-cand-$index.jpg")
            downloadPhoto(url, file, 700, 500, 2.4f)?.let {
                candidates += it.copy(fromDeezer = url == deezer?.pictureXl)
            }
        }
        val distinct = candidates.distinctBy { it.file.length() to it.width to it.height }
        // Uma galeria so, horizontal e quadrada, para as duas
        // orientacoes: a foto preenche a tela com Crop e o
        // deslocamento percorre a parte cortada. Cache novo
        // artista-v11 descarta as fotos guardadas antes do filtro
        // de identidade, inclusive a pessoa errada ja baixada. Havendo pelo menos tres em alta
        // qualidade, so elas giram: menos foto, mas nitida em tela
        // cheia. Sem nenhuma horizontal ou quadrada oficial, guarda
        // as melhores que houver para o reprodutor nao ficar sem foto.
        val eligible = distinct.filter { it.rotationEligible }
            .sortedByDescending { it.rotationScore }
        val high = eligible.filter { it.highQuality }
        val base = (if (high.size >= 3) high else eligible).take(6).ifEmpty {
            distinct.sortedByDescending { it.rotationScore }.take(3)
        }
        // Faltando foto para girar, completa com foto oficial em pe
        // nao muito estreita, que tambem preenche a tela com Crop:
        // melhor tres imagens oficiais do que uma indo e voltando.
        val completed = if (base.size >= 3) base else {
            base + distinct.filter { it !in base && it.aspect >= 0.62f }
                .sortedByDescending { it.rotationScore }
                .take(3 - base.size)
        }
        // A quadrada oficial da Deezer abre a galeria: e a foto que a
        // pagina do artista mostra enquanto a miniatura carrega, e
        // fanart cadastrada errada na outra fonte nao pode ser a
        // primeira imagem do artista.
        val chosen = completed.sortedByDescending { it.fromDeezer }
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
        // Sem rede, a galeria ja confirmada neste cache continua.
        // Fonte respondeu e nada confirmou: vazio, sem foto errada.
        return files.ifEmpty { if (responded) emptyList() else cached }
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
