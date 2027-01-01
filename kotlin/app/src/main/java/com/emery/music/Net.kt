package com.emery.music

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.util.LruCache
import java.io.ByteArrayOutputStream
import java.io.FileOutputStream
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

/** Teto de resposta de texto: pagina de canal e busca grande
 *  cabem, resposta infinita ou gigante nao entra na memoria. */
private const val MAX_HTTP_BYTES = 8 * 1024 * 1024

/** Teto de foto baixada: fanart oficial fica bem abaixo disso. */
private const val MAX_PHOTO_BYTES = 32L * 1024 * 1024

/** So o teste de fontes liga: guarda o que deu errado na rede. */
private val httpTrail = ThreadLocal<MutableList<String>>()

private fun httpGet(
    url: String, userAgent: String = "emery-music/0.3.59 (Android)"
): HttpResult {
    var conn: HttpURLConnection? = null
    return try {
        conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 10000
        conn.readTimeout = 15000
        conn.setRequestProperty("User-Agent", userAgent)
        val code = conn.responseCode
        if (code in 200..299) {
            if (conn.contentLengthLong > MAX_HTTP_BYTES) {
                // Grande demais nao e ausencia: nao marca nada e a
                // proxima abertura tenta de novo.
                HttpResult(null, false)
            } else {
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(16384)
                var tooBig = false
                conn.inputStream.use { input ->
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        if (out.size() + count > MAX_HTTP_BYTES) {
                            tooBig = true
                            break
                        }
                        out.write(buffer, 0, count)
                    }
                }
                if (tooBig) HttpResult(null, false)
                else HttpResult(out.toString(Charsets.UTF_8.name()), true)
            }
        } else {
            try { conn.errorStream?.close() } catch (_: Exception) {}
            // Erro de servidor nao e resposta: 429/500/403 nao podem
            // marcar ausencia de letra ou foto por dias. So 404 diz
            // de verdade que nao tem.
            if (code != 404) httpTrail.get()?.add("HTTP $code")
            HttpResult(null, code == 404)
        }
    } catch (e: Exception) {
        httpTrail.get()?.add(
            when (e) {
                is java.net.UnknownHostException -> "sem internet ou site fora do ar"
                is java.net.SocketTimeoutException -> "demorou demais"
                else -> e.javaClass.simpleName
            }
        )
        HttpResult(null, false)
    } finally {
        try { conn?.disconnect() } catch (_: Exception) {}
    }
}

/** Travas em faixas para deduplicar busca igual ao mesmo tempo,
 *  letra e biografia: mesma chave espera e aproveita o cache da
 *  primeira, chave diferente quase nunca cai na mesma faixa.
 *  Numero fixo de travas, sem mapa crescendo para sempre. */
private val stripedLocks = Array(64) { Any() }

private fun lockFor(key: String): Any =
    stripedLocks[(key.hashCode() and Int.MAX_VALUE) % stripedLocks.size]

/** Texto como sequencia de palavras, com espaco nas pontas:
 *  conferir presenca assim exige fronteira de palavra, "queen"
 *  nao casa dentro de "queensryche" nem "lover" dentro de
 *  "clover", que era o falso positivo de homonimo por substring. */
private fun wordKey(text: String): String =
    " " + normalize(text).replace(Regex("[^a-z0-9]+"), " ").trim() + " "

private fun containsWords(haystack: String, needle: String): Boolean {
    val wanted = wordKey(needle)
    return wanted.trim().isNotEmpty() && wordKey(haystack).contains(wanted)
}

private data class DownloadedPhoto(
    val file: File, val width: Int, val height: Int,
    val fromDeezer: Boolean = false, val fromApple: Boolean = false,
    val fingerprint: LongArray? = null,
    // Faixa vazia da composicao: fundo liso sobrando na borda da
    // foto, como os 20% de baixo da quadrada dos Paralamas na
    // Deezer, onde os corpos terminam e sobra fundo. Na vertical
    // isso vira limite visivel na tela, entao perde prioridade.
    val emptyBand: Float = 0f
) {
    // Rotacao do reprodutor: foto vertical, quadrada ou horizontal,
    // preenchendo a tela com Crop e deslocamento pela parte
    // cortada, como no Groove. Exigencia do Emerson: na vertical a
    // imagem ocupa a tela toda, nunca cortada e nunca com faixa
    // vazia, entao foto em pe entra e e preferida.
    val aspect: Float get() = width.toFloat() / height.coerceAtLeast(1)
    val rotationEligible: Boolean get() = aspect >= 0.62f
    // Alta qualidade para tela cheia: fanart 1280x720 para cima,
    // quadrada oficial de 1000x1000 para cima, como a do Deezer,
    // ou vertical de 900x1200 para cima.
    val highQuality: Boolean get() =
        (width >= 1280 && height >= 720) || (width >= 1000 && height >= 1000) ||
            (width >= 900 && height >= 1200)
    val rotationScore: Float get() {
        // Perto de quadrada ou levemente em pe a foto preenche a
        // vertical sem faixa vazia e ainda rende deitada. Resolucao
        // conta, faixa vazia derruba: fundo liso sobrando embaixo
        // era o limite visivel na foto dos Paralamas.
        val aspectScore = 1f - kotlin.math.abs(kotlin.math.ln(aspect / 0.9f)).coerceAtMost(1.2f) / 1.2f
        val resolutionScore = ((width / 1920f) * 0.5f + (height / 1440f) * 0.5f).coerceAtMost(1f)
        val sourceBonus = if (fromApple || fromDeezer) 0.08f else 0f
        return aspectScore * 0.42f + resolutionScore * 0.58f + sourceBonus -
            emptyBand * 1.1f
    }
}

/** Mede a faixa vazia das bordas: linhas e colunas lisas, sem
 *  variacao, a partir de cada borda. Embaixo pesa inteiro, porque
 *  e onde o limite aparece atras do titulo; em cima pesa menos,
 *  fundo liso no topo e composicao comum de foto editorial. */
/** Decodifica amostrado, sem ler a foto inteira na memoria: o
 *  menor lado fica perto de 96px, o bastante para medir faixa
 *  vazia e tirar a impressao visual da mesma decodificacao, em
 *  vez de decodificar a mesma foto tres vezes no download. */
private fun sampledBitmap(file: File): Bitmap? = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) null else {
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= 96 &&
            bounds.outHeight / (sample * 2) >= 96) sample *= 2
        BitmapFactory.decodeFile(
            file.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = sample }
        )
    }
} catch (_: Exception) {
    null
}

private fun emptyBandScore(bitmap: Bitmap): Float {
    return try {
        val w = bitmap.width; val h = bitmap.height
        if (w < 16 || h < 16) return 0f
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        fun luminance(pixel: Int): Float =
            ((pixel shr 16) and 0xFF) * 0.299f +
                ((pixel shr 8) and 0xFF) * 0.587f + (pixel and 0xFF) * 0.114f
        fun flat(values: List<Float>): Boolean {
            val mean = values.average()
            val variance = values.sumOf { (it - mean) * (it - mean) } / values.size
            return kotlin.math.sqrt(variance) < 8.0
        }
        fun rowBand(fromBottom: Boolean): Float {
            var count = 0
            for (step in 0 until h) {
                val y = if (fromBottom) h - 1 - step else step
                val row = (0 until w step 2).map { luminance(pixels[y * w + it]) }
                if (flat(row)) count++ else break
            }
            return count.toFloat() / h
        }
        fun columnBand(fromRight: Boolean): Float {
            var count = 0
            for (step in 0 until w) {
                val x = if (fromRight) w - 1 - step else step
                val column = (0 until h step 2).map { luminance(pixels[it * w + x]) }
                if (flat(column)) count++ else break
            }
            return count.toFloat() / w
        }
        rowBand(true) + rowBand(false) * 0.25f +
            (columnBand(false) + columnBand(true)) * 0.5f
    } catch (_: Exception) {
        0f
    }
}

/** Impressao visual da foto: hash de gradiente 16x15 do recorte
 *  central quadrado. A mesma foto oficial chega por fontes diferentes com
 *  tamanho, arquivo e ate recorte diferentes, Deezer quadrada,
 *  editorial da Apple e fanart do TheAudioDB, e a deduplicacao por
 *  tamanho de arquivo nao via que era a mesma imagem: a galeria
 *  transitava para ela mesma, como o Emerson viu na Taylor Swift
 *  e nos Beatles. Com a impressao, foto repetida sai da selecao e
 *  da rotacao, inclusive na virada do ciclo e quando a lista
 *  atualiza no meio da musica. */
// LRU pequeno: antes o mapa crescia sem limite com cada foto ja
// vista na sessao. Impressao e barata de refazer amostrado.
private val fingerprintCache = LruCache<String, LongArray>(256)

private fun fingerprintOf(bitmap: Bitmap): LongArray? {
    val result = try {
        val side = minOf(bitmap.width, bitmap.height)
        if (side <= 0) return null
        val cropped = Bitmap.createBitmap(
            bitmap, (bitmap.width - side) / 2, (bitmap.height - side) / 2, side, side
        )
        val scaled = Bitmap.createScaledBitmap(cropped, 17, 16, true)
        val pixels = IntArray(17 * 16)
        scaled.getPixels(pixels, 0, 17, 0, 0, 17, 16)
        if (scaled !== cropped) scaled.recycle()
        if (cropped !== bitmap) cropped.recycle()
        fun gray(pixel: Int): Double =
            ((pixel shr 16) and 0xFF) * 0.299 + ((pixel shr 8) and 0xFF) * 0.587 +
                (pixel and 0xFF) * 0.114
        val bits = LongArray(4)
        var bit = 0
        for (y in 0 until 16) {
            for (x in 0 until 16) {
                if (gray(pixels[y * 17 + x]) > gray(pixels[y * 17 + x + 1])) {
                    bits[bit / 64] = bits[bit / 64] or (1L shl (bit % 64))
                }
                bit++
            }
        }
        bits
    } catch (_: Exception) {
        null
    }
    return result
}

internal fun photoFingerprint(file: File): LongArray? {
    val cacheKey = file.absolutePath + "|" + file.length() + "|" + file.lastModified()
    fingerprintCache[cacheKey]?.let { return it }
    val bitmap = sampledBitmap(file) ?: return null
    val result = try {
        fingerprintOf(bitmap)
    } finally {
        bitmap.recycle()
    }
    if (result != null) fingerprintCache.put(cacheKey, result)
    return result
}

internal fun samePhotoFingerprint(a: LongArray?, b: LongArray?): Boolean {
    if (a == null || b == null || a.size != b.size) return false
    var distance = 0
    for (i in a.indices) distance += java.lang.Long.bitCount(a[i] xor b[i])
    return distance <= 24
}

/** Orientacao EXIF do JPEG baixado. Foto editorial com orientacao
 *  6 ou 8 sem aplicar aparece deitada, e a largura e altura
 *  trocadas enganam a conferencia de proporcao. */
private fun exifOrientation(file: File): Int = try {
    ExifInterface(file.absolutePath).getAttributeInt(
        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
    )
} catch (_: Exception) {
    ExifInterface.ORIENTATION_NORMAL
}

/** Baixa ja conferindo qualidade e proporcao na origem. Foto pequena,
 *  estreita demais ou paisagem extrema nem entra no cache: era assim
 *  que imagem de fa e paparazzi acabava em tela cheia.
 *
 *  So resposta 2xx e imagem de verdade entra, com teto de bytes.
 *  Temporario unico por download, para buscas ao mesmo tempo nao
 *  disputarem o mesmo arquivo, e o destino so e trocado quando a
 *  foto nova ja esta pronta e conferida: renovacao que falha
 *  nunca apaga nem sobrescreve a foto boa que ja estava em cache. */
private fun downloadPhoto(
    url: String, file: File, minWidth: Int, minHeight: Int, maxAspect: Float
): DownloadedPhoto? {
    val parent = file.parentFile ?: return null
    var tmp: File? = null
    var staged: File? = null
    var conn: HttpURLConnection? = null
    return try {
        parent.mkdirs()
        conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 10000
        conn.readTimeout = 20000
        conn.setRequestProperty("User-Agent", "emery-music/0.3.59 (Android)")
        val code = conn.responseCode
        if (code !in 200..299) return null
        val contentType = conn.contentType?.lowercase().orEmpty()
        if (contentType.startsWith("text/") ||
            contentType.contains("html") || contentType.contains("json")
        ) return null
        if (conn.contentLengthLong > MAX_PHOTO_BYTES) return null
        tmp = File.createTempFile(file.name + ".", ".tmp", parent)
        var total = 0L
        conn.inputStream.use { input ->
            tmp.outputStream().use { output ->
                val buffer = ByteArray(16384)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    if (total > MAX_PHOTO_BYTES) return null
                    output.write(buffer, 0, count)
                }
            }
        }
        if (tmp.length() <= 8000) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(tmp.absolutePath, bounds)
        if (bounds.outMimeType?.startsWith("image/") != true) return null
        val orientation = exifOrientation(tmp)
        val swapped = orientation in 5..8
        val w = if (swapped) bounds.outHeight else bounds.outWidth
        val h = if (swapped) bounds.outWidth else bounds.outHeight
        val aspect = if (h > 0) w.toFloat() / h else 0f
        if (w < minWidth || h < minHeight || aspect > maxAspect || aspect < 0.42f) {
            return null
        }
        staged = File.createTempFile(file.name + ".", ".tmp", parent)
        downscale(tmp, staged, 2560, orientation)
        if (staged.length() <= 8000) return null
        // Faixa vazia e impressao da mesma decodificacao amostrada
        // do arquivo pronto, ja na orientacao certa.
        val sampled = sampledBitmap(staged)
        val emptyBand = sampled?.let { emptyBandScore(it) } ?: 0f
        val fingerprint = sampled?.let { fingerprintOf(it) }
        sampled?.recycle()
        if (!staged.renameTo(file)) {
            staged.copyTo(file, overwrite = true)
            staged.delete()
        }
        if (fingerprint != null && file.length() > 8000) {
            fingerprintCache.put(
                file.absolutePath + "|" + file.length() + "|" + file.lastModified(),
                fingerprint
            )
        }
        if (file.length() > 8000) DownloadedPhoto(
            file, w, h, emptyBand = emptyBand, fingerprint = fingerprint
        ) else null
    } catch (_: Exception) {
        null
    } finally {
        try { tmp?.delete() } catch (_: Exception) {}
        try { staged?.delete() } catch (_: Exception) {}
        try { conn?.disconnect() } catch (_: Exception) {}
    }
}

/** Guarda a foto na maior qualidade da fonte: ate 2560px os bytes
 *  originais sao copiados sem recompressao, porque o JPEG 86 de
 *  antes amolecia justamente a arte de alta qualidade pedida para a
 *  tela cheia. So acima disso reduz, e com JPEG 92. */
private fun downscale(
    source: File, target: File, maxSide: Int,
    orientation: Int = ExifInterface.ORIENTATION_NORMAL
) {
    try {
        val head = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(source.absolutePath, head)
        // Bytes originais so quando ja esta na orientacao certa:
        // com EXIF virado, copiar cru deixava a foto deitada e a
        // recompressao sem aplicar a orientacao tambem.
        if (orientation == ExifInterface.ORIENTATION_NORMAL ||
            orientation == ExifInterface.ORIENTATION_UNDEFINED
        ) {
            if (maxOf(head.outWidth, head.outHeight) in 1..maxSide) {
                source.copyTo(target, overwrite = true)
                return
            }
        }
        var sample = 1
        while (head.outWidth / (sample * 2) >= maxSide ||
            head.outHeight / (sample * 2) >= maxSide) sample *= 2
        val decoded = BitmapFactory.decodeFile(
            source.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = sample }
        ) ?: run { source.copyTo(target, overwrite = true); return }
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f); matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(90f); matrix.postScale(1f, -1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        }
        val bitmap = if (matrix.isIdentity) decoded else Bitmap.createBitmap(
            decoded, 0, 0, decoded.width, decoded.height, matrix, true
        )
        if (bitmap !== decoded) decoded.recycle()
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
    // Chaves prontas da leitura: antes normalize() com Normalizer
    // e regex rodava duas vezes por musica da biblioteca inteira
    // para cada artista, na thread principal, quando a secao de
    // artistas do Inicio entrava na tela. Era a travada ao rolar.
    val key = normalize(artist)
    val mine = songs.filter { it.artistKey == key }
    return ArtistIdentity(
        albums = mine.distinctBy { it.albumTitleKey }.map { it.album }.take(48),
        tracks = mine.distinctBy { it.titleKey }.map { it.title }.take(96),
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
    "greatesthits", "bestof", "thebest", "thebestof", "love", "live",
    "acoustic", "singles", "collection", "thecollection", "essentials",
    "debut", "intro", "outro", "interlude", "home", "stay", "you",
    "me", "us", "forever", "unplugged", "remixes", "covers", "gold",
    "hits", "thehits", "anthology", "compilation", "discography",
    "completecollection", "ultimatecollection", "verybestof",
    "theverybestof", "greatest", "best", "classics", "originals"
)

/** Titulo generico nao prova identidade nem pontua: "Greatest
 *  Hits", "The Best Of..." e "Live at..." existem para qualquer
 *  homonimo. Prefixo generico tambem sai, nao so o titulo inteiro. */
private fun distinctive(key: String): Boolean =
    key.length >= 5 && key !in GENERIC_TITLES &&
        !key.startsWith("greatesthits") && !key.startsWith("thebestof") &&
        !key.startsWith("bestof") && !key.startsWith("verybestof") &&
        !key.startsWith("theverybest") && !key.startsWith("liveat") &&
        !key.startsWith("livein") && !key.startsWith("thecomplete")

/** Pontos de identidade do candidato contra a biblioteca local.
 *  Album distintivo vale 3, faixa distintiva vale 2 e genero
 *  batendo vale 1. Titulo generico ou curto nao pontua nem conta
 *  como prova. Confirmado com 4 pontos vindos de pelo menos um
 *  album distintivo ou duas faixas distintivas: um album sozinho,
 *  genero sozinho ou titulos como "Stay" e "Home" nao provam que
 *  e a mesma pessoa. */
private data class IdentityScore(val points: Int, val albums: Int, val tracks: Int) {
    val confirmed: Boolean get() = points >= 4 && (albums >= 1 || tracks >= 2)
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
        if (hit.none { distinctive(it) }) continue
        albumMatches++
        points += 3
    }
    var trackMatches = 0
    for (track in identity.tracks) {
        val hit = titleVariants(track).intersect(trackKeys)
        if (hit.none { distinctive(it) }) continue
        trackMatches++
        points += 2
    }
    fun genreKey(g: String) = normalize(g).replace(Regex("[^a-z0-9]"), "")
    val localGenres = identity.genres.map { genreKey(it) }
        .filter { it.isNotBlank() && it != "generodesconhecido" && it != "unknown" }
    val remoteGenres = candidateGenres.map { genreKey(it) }.filter { it.isNotBlank() }
    val genreHit = localGenres.any { local ->
        remoteGenres.any { remote ->
            remote == local ||
                (local == "kpop" && (remote == "kpop" || remote.contains("korean")))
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
    // Artista da busca mais recente do reprodutor: pular varias
    // faixas fazia a foto atual esperar todas as buscas anteriores
    // na fila de um por vez. Quem ficou para tras desiste da fila e
    // aborta entre as fontes, sem gravar marcador nem galeria.
    @Volatile private var latestPlayerArtist: String = ""
    // LRU pequeno: grade de artistas com centenas de nomes nao
    // guarda caminho de foto de todos para sempre na memoria.
    private val memory = LruCache<String, List<File>>(48)
    private val thumbMemory = LruCache<String, File>(128)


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
        for (variant in nameVariants(artist).distinctBy { normalize(it) }) {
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
        artist: String, identity: ArtistIdentity,
        crossConfirmed: Boolean = false
    ): Pair<AudioDbPick?, Boolean> {
        var responded = false
        val evaluated = mutableSetOf<String>()
        // Mesma consulta de faixas para cada homonimo da mesma
        // variante nao repete na rede: a resposta e a mesma, so o
        // id conferido muda.
        val topByVariant = mutableMapOf<String, HttpResult>()
        for (variant in nameVariants(artist).distinctBy { normalize(it) }) {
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
                // Falha de consulta nao e discografia vazia: sem
                // resposta legivel, a confirmacao cruzada nao pode
                // tratar o candidato como "sem album que contradiga".
                var discographyKnown = false
                discography.body?.let { albumBody ->
                    try {
                        val root = JSONObject(albumBody)
                        discographyKnown = root.has("album")
                        val albumArray = root.optJSONArray("album")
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
                    val top = topByVariant.getOrPut(variant) {
                        httpGet(
                            "https://www.theaudiodb.com/api/v1/json/123/track-top10.php?s=${enc(variant)}"
                        )
                    }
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
                // Confirmacao cruzada: ha artista com fanarts no
                // TheAudioDB mas sem discografia nenhuma cadastrada
                // la, como o G-IDLE, com quatro fanarts e album.php
                // e track-top10 vazios, entao a conferencia local
                // nunca confirmava e a galeria ficava com uma foto
                // so indo e voltando. Quando Deezer e Apple ja
                // confirmaram o mesmo artista pela discografia da
                // biblioteca, candidato de nome exato ou alias
                // conhecido com genero batendo com o da biblioteca
                // e sem discografia cadastrada que contradiga
                // entra: a LOONA holandesa tem album cadastrado
                // que nao bate com a biblioteca, entao continua
                // fora, e homonimo sem genero batendo tambem.
                val genreHit = identityScore(
                    identity, emptyList(), emptyList(), genres
                ).points >= 1
                if (score.confirmed ||
                    (crossConfirmed && genreHit && discographyKnown && albums.isEmpty())) {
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

    /** Foto editorial da Apple Music, fonte nova sem chave: o
     *  iTunes Search acha o artista pelo nome exato, o lookup dos
     *  albuns confirma a identidade contra a biblioteca local, e a
     *  pagina do artista entrega a foto editorial oficial no
     *  og:image. So caminho de foto editorial entra, AMCArtistImages
     *  ou Features: og:image de capa de album, caminho Music, fica
     *  fora. fanart.tv e Spotify pedem chave propria, Genius pede
     *  token, Last.fm virou placeholder e Wikipedia e Commons ja
     *  sairam por foto de fa, entao a Apple e a fonte nova viavel. */
    private fun applePick(
        artist: String, identity: ArtistIdentity
    ): Pair<String?, Boolean> {
        var responded = false
        val evaluated = mutableSetOf<Long>()
        for (variant in nameVariants(artist).distinctBy { normalize(it) }) {
            val search = httpGet(
                "https://itunes.apple.com/search?term=${enc(variant)}" +
                    "&entity=musicArtist&limit=10"
            )
            responded = responded || search.responded
            val body = search.body ?: continue
            val candidates = mutableListOf<JSONObject>()
            try {
                val results = JSONObject(body).optJSONArray("results")
                if (results != null) {
                    for (i in 0 until results.length()) {
                        val item = results.getJSONObject(i)
                        if (sameArtist(item.optString("artistName"), artist)) {
                            candidates += item
                        }
                    }
                }
            } catch (_: Exception) {}
            for (item in candidates.take((5 - evaluated.size).coerceAtLeast(0))) {
                val id = item.optLong("artistId")
                if (id <= 0 || !evaluated.add(id)) continue
                val lookup = httpGet(
                    "https://itunes.apple.com/lookup?id=$id&entity=album&limit=200"
                )
                responded = responded || lookup.responded
                val albums = mutableListOf<String>()
                lookup.body?.let { lookupBody ->
                    try {
                        val results = JSONObject(lookupBody).optJSONArray("results")
                        if (results != null) {
                            for (i in 0 until results.length()) {
                                val entry = results.getJSONObject(i)
                                if (entry.optString("wrapperType") == "collection") {
                                    albums += entry.optString("collectionName")
                                }
                            }
                        }
                    } catch (_: Exception) {}
                }
                if (!identityScore(identity, albums, emptyList(), emptyList()).confirmed) {
                    continue
                }
                val pageUrl = item.optString("artistLinkUrl")
                    .takeIf { it.startsWith("https://music.apple.com/") } ?: continue
                val page = httpGet(pageUrl)
                responded = responded || page.responded
                val html = page.body ?: continue
                val match = Regex(
                    "property=\"og:image\" content=\"([^\"]+)\""
                ).find(html) ?: continue
                val ogImage = match.groupValues[1]
                if (!ogImage.contains("AMCArtistImages") &&
                    !ogImage.contains("/Features")) continue
                // O og:image vem recortado largo, 1200x630. O mesmo
                // caminho em 2000x2000 entrega a foto editorial
                // inteira, que preenche a vertical sem faixa vazia.
                val full = ogImage.substringBeforeLast('/') + "/2000x2000bb.jpg"
                return full to responded
            }
        }
        return null to responded
    }

    /** Canal Topic do YouTube, fonte em cascata sem chave: canal
     *  gerado pelo catalogo da gravadora, com avatar oficial
     *  quadrado e banner oficial largo. So entra quando as fontes
     *  anteriores juntas nao deram fotos distintas suficientes
     *  para girar, do mesmo jeito que as letras chamam a proxima
     *  fonte quando a anterior nao tem a letra. Identidade
     *  conferida como nas outras: titulo do canal e o nome exato
     *  ou alias conhecido seguido de " - Topic", e albuns e
     *  faixas da biblioteca precisam aparecer na pagina do canal,
     *  porque homonimo tambem ganha canal Topic proprio e a
     *  pagina dele nao tem a discografia local. Testado ao vivo
     *  em 2026-12-27: i-dle, Taylor Swift, Os Paralamas do
     *  Sucesso e Red Velvet confirmaram, os canais Topic
     *  homonimos nao. Spotify, fanart.tv e Genius pedem chave ou
     *  token proprio, Tidal e Qobuz responderam 403, Bandcamp
     *  estourou o tempo e nao tem esses artistas, Last.fm virou
     *  placeholder e Wikipedia e Commons ja sairam por foto de
     *  fa, entao o Topic e a fonte nova viavel sem chave. */
    private fun youtubeTopicPick(
        artist: String, identity: ArtistIdentity
    ): Pair<List<String>, Boolean> {
        val desktopUa = "Mozilla/5.0 (X11; Linux x86_64) " +
            "AppleWebKit/537.36 Chrome/120 Safari/537.36"
        var responded = false
        val evaluated = mutableSetOf<String>()
        for (variant in nameVariants(artist).distinctBy { normalize(it) }.take(4)) {
            val search = httpGet(
                "https://www.youtube.com/results?search_query=" +
                    enc("$variant - Topic") + "&sp=EgIQAg%253D%253D",
                desktopUa
            )
            responded = responded || search.responded
            val html = search.body ?: continue
            val channels = Regex(
                "\"channelRenderer\":\\{\"channelId\":\"([^\"]+)\"" +
                    ".{0,600}?\"title\":\\{\"simpleText\":\"([^\"]+)\""
            ).findAll(html).map { it.groupValues[1] to it.groupValues[2] }
                .filter { (_, title) ->
                    title.endsWith(" - Topic") &&
                        sameArtist(title.removeSuffix(" - Topic"), artist)
                }
                .distinctBy { it.first }
                .take((3 - evaluated.size).coerceAtLeast(0))
            for ((channelId, _) in channels) {
                if (!evaluated.add(channelId)) continue
                val page = httpGet(
                    "https://www.youtube.com/channel/$channelId", desktopUa
                )
                responded = responded || page.responded
                val body = page.body ?: continue
                // Albuns e faixas locais presentes na pagina do
                // canal: titulo distintivo de verdade, com fronteira
                // de palavra. Substring na pagina inteira casava
                // pedaco de outra palavra e titulo generico, e
                // provava homonimo que nao era.
                val pageWords = wordKey(body.replace("\\u0026", "&"))
                fun present(titles: List<String>): List<String> =
                    titles.filter { title ->
                        titleVariants(title).any { distinctive(it) } &&
                            listOf(
                                title,
                                title.replace(Regex("\\([^)]*\\)"), " ")
                                    .replace(Regex("\\[[^]]*]"), " ")
                            ).any { variant ->
                                val wanted = wordKey(variant)
                                wanted.trim().length >= 5 &&
                                    pageWords.contains(wanted)
                            }
                    }
                val score = identityScore(
                    identity, present(identity.albums),
                    present(identity.tracks), emptyList()
                )
                // Um album so de palavra comum, como "Lover",
                // aparece ate na pagina do canal homonimo: exige
                // dois albuns, duas faixas ou um de cada.
                val confirmed = score.confirmed &&
                    (score.albums >= 2 || score.tracks >= 2 ||
                        (score.albums >= 1 && score.tracks >= 1))
                if (!confirmed) continue
                val urls = mutableListOf<String>()
                // Banner oficial inteiro: a pagina entrega o
                // recorte largo de 2560x424, o mesmo caminho sem
                // recorte entrega 2560x1440, que preenche a tela.
                Regex(
                    "https://yt3\\.googleusercontent\\.com/" +
                        "[A-Za-z0-9_-]+(?==w\\d+-fcrop64)"
                ).find(body)?.let { urls += it.value + "=w2560-no-nd-rj" }
                Regex("property=\"og:image\" content=\"([^\"]+)\"")
                    .find(body)?.let { match ->
                        val avatar = match.groupValues[1]
                        if (avatar.contains("yt3.googleusercontent.com")) {
                            urls += avatar.substringBefore('=') +
                                "=s900-c-k-c0x00ffffff-no-rj"
                        }
                    }
                if (urls.isNotEmpty()) return urls.distinct() to responded
            }
        }
        return emptyList<String>() to responded
    }

    /** Fotos ja em cache, sem rede: o reprodutor abre com foto na hora
     *  em vez de mostrar a capa enquanto carrega. Cache artista-v14:
     *  so foto de candidato confirmado pela discografia local, as
     *  erradas ja baixadas nas versoes anteriores ficam para tras.
     *  A v14 descarta a galeria de uma foto so guardada quando as
     *  fanarts do TheAudioDB eram rejeitadas sem discografia na
     *  fonte, como a do G-IDLE. */
    fun cachedPhotos(context: Context, artist: String): List<File> {
        val memKey = normalize(artist)
        memory[memKey]?.let { if (it.isNotEmpty() && it.all { f -> f.exists() }) return it }
        val dir = CacheStore.dir(context, "artista-v14")
        val key = hash(memKey)
        val cached = (0..5).map { File(dir, "$key-$it.jpg") }
            .filter { it.exists() && it.length() > 8000 }
        if (cached.isNotEmpty()) {
            memory.put(memKey, cached)
            cached.forEach { CacheStore.touch(it) }
        }
        return cached
    }

    fun photos(context: Context, artist: String, identity: ArtistIdentity): List<File> {
        val memKey = normalize(artist)
        memory[memKey]?.let { if (it.isNotEmpty() && it.all { f -> f.exists() }) return it }
        latestPlayerArtist = memKey
        // Espera em fatias curtas: se outra faixa pediu foto depois,
        // esta busca esta velha e sai da fila sem baixar nada.
        while (!playerGate.tryAcquire(120, java.util.concurrent.TimeUnit.MILLISECONDS)) {
            if (latestPlayerArtist != memKey) return cachedPhotos(context, artist)
        }
        try {
            if (latestPlayerArtist != memKey) return cachedPhotos(context, artist)
            val result = photosLocked(context, artist, identity) {
                latestPlayerArtist == memKey
            }
            if (result.isNotEmpty()) memory.put(memKey, result)
            else memory.remove(memKey)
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
        fun goodFile(): Boolean = file.exists() && file.length() > 4000
        fun freshFile(): Boolean = goodFile() &&
            System.currentTimeMillis() - file.lastModified() < 7L * 24 * 3600 * 1000
        if (freshFile()) { thumbMemory.put(memKey, file); CacheStore.touch(file); return file }
        val marker = File(dir, "$key.ok")
        fun markerFresh(): Boolean = marker.exists() &&
            System.currentTimeMillis() - marker.lastModified() < 24L * 3600 * 1000
        // Marcador de ausencia nao descarta miniatura boa ja
        // confirmada neste cache: ela continua valendo ate a
        // proxima renovacao, em vez de sumir por 24h.
        if (markerFresh()) {
            return if (goodFile()) {
                thumbMemory.put(memKey, file); file
            } else null
        }
        gate.acquire()
        try {
            // Outra busca do mesmo artista pode ter baixado
            // enquanto esta esperava na fila: confere de novo em
            // vez de baixar a mesma miniatura outra vez.
            if (freshFile()) { thumbMemory.put(memKey, file); return file }
            if (markerFresh()) {
                return if (goodFile()) {
                    thumbMemory.put(memKey, file); file
                } else null
            }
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
            // sem internet nao bloqueia a busca por 24h. Download
            // que falhou nao marca: a proxima abertura tenta de novo.
            if (ok || (responded && url == null)) {
                CacheStore.writeTextAtomically(
                    marker, System.currentTimeMillis().toString()
                )
            }
            if (ok) { thumbMemory.put(memKey, file); CacheStore.prune(context); return file }
            // Renovacao falhou, sem rede ou download quebrado: a
            // foto anterior, ja confirmada neste cache, continua
            // valendo e nao foi apagada pelo download. Fonte
            // respondeu e nenhum candidato confirmou: nao
            // ressuscita foto velha.
            if ((url != null || !responded) && goodFile()) {
                thumbMemory.put(memKey, file); return file
            }
            thumbMemory.remove(memKey)
            return null
        } finally {
            gate.release()
        }
    }

    private fun photosLocked(context: Context, artist: String, identity: ArtistIdentity, stillWanted: () -> Boolean = { true }): List<File> {
        val dir = CacheStore.dir(context, "artista-v14")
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
        // Candidata e temporario de busca interrompida nao ficam
        // ocupando o teto nem disputando com a busca nova.
        try {
            dir.listFiles()?.forEach { entry ->
                val stale = entry.name.startsWith("$key-cand-") ||
                    (entry.name.endsWith(".tmp") &&
                        System.currentTimeMillis() - entry.lastModified() > 600_000L)
                if (stale) entry.delete()
            }
        } catch (_: Exception) {}

        // Galeria em cascata de fontes, como as letras: junta
        // todas as fontes confirmadas pela discografia local ate
        // ter fotos de verdade diferentes para girar, para
        // qualquer artista da biblioteca. Deezer e Apple vem
        // primeiro porque a confirmacao dos dois libera as
        // fanarts do TheAudioDB quando ele nao tem discografia
        // cadastrada do artista, caso do G-IDLE. Homonimo nao
        // confirmado nao entra, mesmo que outra fonte confirme.
        val (deezer, deezerResponded) = deezerPick(artist, identity)
        if (!stillWanted()) return cached
        val (apple, appleResponded) = applePick(artist, identity)
        if (!stillWanted()) return cached
        val (audioDb, audioDbResponded) = audioDbPick(
            artist, identity,
            crossConfirmed = deezer != null && apple != null
        )
        var responded = audioDbResponded || deezerResponded || appleResponded
        val urls = mutableListOf<String>()
        audioDb?.urls?.let { urls += it }
        deezer?.pictureXl?.let { urls += it }
        apple?.let { urls += it }

        // So oficial, sem completar com Wikipedia ou Commons quando ha
        // poucas: melhor uma foto oficial girando devagar, ou a capa
        // desfocada, do que foto de fa em tela cheia. Candidatas sao
        // baixadas, conferidas e ordenadas por proporcao e resolucao.
        val candidates = mutableListOf<DownloadedPhoto>()
        var candidateIndex = 0
        // Mesma URL vinda de duas fontes baixa uma vez so, tambem
        // entre a primeira leva e a cascata do YouTube.
        val seenUrls = mutableSetOf<String>()
        fun downloadCandidates(newUrls: List<String>) {
            for (url in newUrls.distinct().filter { seenUrls.add(it) }.take(12)) {
                if (!stillWanted()) return
                val file = File(dir, "$key-cand-${candidateIndex++}.jpg")
                downloadPhoto(url, file, 700, 500, 2.4f)?.let {
                    candidates += it.copy(
                        fromDeezer = url == deezer?.pictureXl,
                        fromApple = url == apple
                    )
                }
            }
        }
        // Mesma foto por fontes diferentes sai aqui, ficando a de
        // melhor pontuacao: sem isso a galeria transitava para a
        // mesma imagem, Taylor Swift e Beatles no relato dele.
        fun distinctPhotos(): List<DownloadedPhoto> =
            candidates.sortedByDescending { it.rotationScore }
                .fold(mutableListOf<DownloadedPhoto>()) { acc, candidate ->
                    val repeated = acc.any { kept ->
                        (kept.file.length() == candidate.file.length() &&
                            kept.width == candidate.width &&
                            kept.height == candidate.height) ||
                            samePhotoFingerprint(
                                kept.fingerprint, candidate.fingerprint
                            )
                    }
                    if (!repeated) acc += candidate
                    acc
                }
        downloadCandidates(urls)
        if (!stillWanted()) {
            candidates.forEach { try { it.file.delete() } catch (_: Exception) {} }
            return cached
        }
        var distinct = distinctPhotos()
        // Cascata: faltando foto distinta para girar, chama a
        // proxima fonte, o canal Topic do YouTube, em vez de
        // deixar uma foto so indo e voltando. Com tres ou mais
        // distintas das fontes oficiais, nao gasta a consulta.
        if (distinct.count { it.rotationEligible } < 3) {
            val (youtube, youtubeResponded) = youtubeTopicPick(artist, identity)
            responded = responded || youtubeResponded
            if (youtube.isNotEmpty()) {
                urls += youtube
                downloadCandidates(youtube)
                distinct = distinctPhotos()
            }
        }
        // Uma galeria so, horizontal e quadrada, para as duas
        // orientacoes: a foto preenche a tela com Crop e o
        // deslocamento percorre a parte cortada. Cache novo
        // artista-v14 descarta a galeria guardada com a mesma foto
        // repetida de fontes diferentes e a de uma foto so de
        // antes da cascata de fontes. Havendo pelo menos tres em alta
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
        // A melhor foto para a vertical abre a galeria: foto que
        // preenche a tela sem faixa vazia primeiro, com bonus para
        // as oficiais da Apple e da Deezer. A quadrada dos
        // Paralamas na Deezer, com fundo vazio embaixo, perde para
        // a editorial da Apple, que preenche a tela toda.
        val chosen = completed.sortedByDescending { it.rotationScore }
        // Pulou de faixa no meio: nao grava galeria velha por cima
        // do cache, a busca da faixa nova manda.
        if (!stillWanted()) {
            candidates.forEach { try { it.file.delete() } catch (_: Exception) {} }
            return cached
        }
        val files = mutableListOf<File>()
        val writtenIndices = mutableSetOf<Int>()
        for ((index, candidate) in chosen.withIndex()) {
            val file = File(dir, "$key-$index.jpg")
            try {
                candidate.file.copyTo(file, overwrite = true)
                if (file.length() > 8000) {
                    files += file
                    writtenIndices += index
                }
            } catch (_: Exception) {}
        }
        candidates.forEach { try { it.file.delete() } catch (_: Exception) {} }
        if (files.isNotEmpty()) {
            // Indice excedente da galeria anterior sai: sem isso a
            // foto velha dos indices alem da galeria nova
            // ressuscitava na proxima leitura do cache, misturada
            // com a galeria renovada.
            for (index in 0..5) {
                if (index !in writtenIndices) {
                    try { File(dir, "$key-$index.jpg").delete() } catch (_: Exception) {}
                }
            }
            if (responded) {
                CacheStore.writeTextAtomically(
                    marker, System.currentTimeMillis().toString()
                )
            }
            CacheStore.prune(context)
            return files
        }
        // Nenhuma foto nova. Fonte respondeu e nenhum candidato
        // confirmou: apaga a galeria guardada para ela nao
        // ressuscitar na proxima leitura, e marca a ausencia.
        // Download falhou ou sem rede: a galeria ja confirmada
        // neste cache continua valendo, sem marcador bloqueando
        // a proxima tentativa.
        if (urls.isEmpty() && responded) {
            for (index in 0..5) {
                try { File(dir, "$key-$index.jpg").delete() } catch (_: Exception) {}
            }
            CacheStore.writeTextAtomically(
                marker, System.currentTimeMillis().toString()
            )
            return emptyList()
        }
        return cached
    }
}

object Biography {
    // Termos que provam que o artigo e sobre musico ou banda, nas
    // duas linguas buscadas. Nome comum traz artigo errado da
    // Wikipedia, caso do Muse, da Queen ou do Genesis: sem sinal
    // musical na descricao, nas categorias ou no comeco do texto,
    // o artigo e rejeitado e a pagina fica sem biografia, nunca
    // com a biografia de outra coisa.
    private val musicTerms = listOf(
        "cantor", "cantora", "banda", "grupo musical", "musico",
        "musica", "rapper", "compositor", "compositora", "duo",
        "trio", "boy band", "girl group", "grupo feminino",
        "grupo masculino", "vocalista", "guitarrista", "baterista",
        "baixista", "produtor musical", "singer", "songwriter",
        "musician", "band", "musical group", "record producer",
        "vocalist", "guitarist", "drummer", "bassist", "dj",
        "bandas", "cantores", "cantoras", "musicos", "grupos musicais",
        "singers", "musicians", "bands", "songwriters"
    )

    private fun musicSignals(text: String): Int {
        // Pontuacao vira espaco: categoria vem como
        // "Categoria:Bandas de rock" e descricao termina em ponto.
        val normalized = " " + normalize(text)
            .replace(Regex("[^a-z0-9]+"), " ") + " "
        return musicTerms.count { term -> normalized.contains(" $term ") }
    }

    /** Albuns e faixas da biblioteca citados no artigo: prova forte
     *  de que e o artista certo, nao um homonimo. Titulo curto ou
     *  comum demais nao conta sozinho. */
    private fun identityHits(extract: String, identity: ArtistIdentity?): Int {
        if (identity == null) return 0
        val pageWords = wordKey(extract)
        val names = (identity.albums + identity.tracks)
            .filter { title ->
                // Album generico citado no artigo nao prova nada:
                // todo homonimo tem um "Greatest Hits".
                titleVariants(title).any { distinctive(it) }
            }
            .distinctBy { normalize(it) }
        return names.count { title ->
            val wanted = wordKey(title)
            wanted.trim().length >= 5 && pageWords.contains(wanted)
        }
    }

    fun fetch(context: Context, artist: String, identity: ArtistIdentity? = null): String? {
        // Mesma biografia pedida duas vezes ao mesmo tempo busca
        // uma vez so: a segunda espera e aproveita o cache.
        return synchronized(lockFor("sobre|" + normalize(artist))) {
            fetchLocked(context, artist, identity)
        }
    }

    private fun fetchLocked(
        context: Context, artist: String, identity: ArtistIdentity?
    ): String? {
        // sobre-v3: o cache antigo podia guardar artigo errado de
        // nome comum, buscado so pelo nome. Descarta e busca de novo
        // com a conferencia musical.
        val dir = CacheStore.dir(context, "sobre-v3")
        val key = hash(normalize(artist))
        val file = File(dir, "$key.txt")
        if (file.exists()) {
            val cached = try {
                file.readText().take(5000).takeIf { it.isNotBlank() }
            } catch (_: Exception) { null }
            if (cached != null) {
                CacheStore.touch(file)
                return cached
            }
            // Arquivo vazio ou quebrado nao bloqueia para sempre.
            try { file.delete() } catch (_: Exception) {}
        }
        // Cache negativo com validade: artista sem artigo provado
        // nao refaz as duas consultas da Wikipedia a cada abertura
        // da pagina. Vale uma semana e so nasce quando as duas
        // linguas responderam sem entregar, nunca por falta de rede.
        val noneFile = File(dir, "$key.none")
        if (noneFile.exists() &&
            System.currentTimeMillis() - noneFile.lastModified() < 7L * 24 * 3600 * 1000
        ) return null
        // Titulos qualificados entram na mesma consulta: quando o
        // nome puro e outra coisa, a Wikipedia guarda o artista em
        // "Nome (banda)", "Nome (cantor)" e afins.
        val qualifiers = mapOf(
            "pt" to listOf(
                "", " (banda)", " (grupo musical)", " (cantor)",
                " (cantora)", " (musico)", " (rapper)", " (dupla musical)"
            ),
            "en" to listOf(
                "", " (band)", " (singer)", " (musician)",
                " (rapper)", " (musical group)", " (duo)"
            )
        )
        var allResponded = true
        for (lang in listOf("pt", "en")) {
            val titles = qualifiers.getValue(lang).joinToString("|") { artist + it }
            val result = httpGet(
                "https://$lang.wikipedia.org/w/api.php?action=query" +
                    "&prop=extracts|description|categories&explaintext=1&exlimit=max" +
                    "&cllimit=max&titles=${enc(titles)}&format=json&redirects=1"
            )
            if (!result.responded) allResponded = false
            val body = result.body ?: continue
            try {
                val pages = JSONObject(body).getJSONObject("query").getJSONObject("pages")
                var best: Pair<Int, String>? = null
                val keys = pages.keys()
                while (keys.hasNext()) {
                    val page = pages.getJSONObject(keys.next())
                    if (page.has("missing")) continue
                    val title = page.optString("title")
                    val description = page.optString("description")
                    val categories = page.optJSONArray("categories")?.let { array ->
                        (0 until array.length()).joinToString(" ") {
                            array.optJSONObject(it)?.optString("title") ?: ""
                        }
                    } ?: ""
                    val extract = page.optString("extract").trim()
                        .lines().filterNot { it.trim().startsWith("==") }
                        .joinToString("\n").trim().take(5000)
                    if (extract.length <= 120) continue
                    val head = normalize(description + " " + extract.take(700))
                    if (head.contains("desambiguacao") || head.contains("disambiguation") ||
                        head.contains("pode referir") || head.contains("may refer to")
                    ) continue
                    val signals = musicSignals(description) * 2 +
                        musicSignals(categories) + musicSignals(extract.take(700))
                    val hits = identityHits(extract, identity)
                    val qualified = normalize(title) != normalize(artist)
                    // Sem sinal musical nenhum, fora. Com discografia
                    // da biblioteca citada, um sinal basta. Sem ela,
                    // exige sinal na descricao ou nas categorias e
                    // no texto, para nome comum nao passar.
                    val proven = when {
                        signals == 0 -> false
                        hits >= 1 -> true
                        qualified -> signals >= 2
                        else -> musicSignals(description + " " + categories) >= 1 && signals >= 3
                    }
                    if (!proven) continue
                    val score = hits * 10 + signals + if (qualified) 2 else 0
                    if (best == null || score > best.first) best = score to extract
                }
                val chosen = best?.second
                if (chosen != null) {
                    CacheStore.writeTextAtomically(file, chosen)
                    try { noneFile.delete() } catch (_: Exception) {}
                    CacheStore.prune(context)
                    return chosen
                }
            } catch (_: Exception) {
                // Resposta ilegivel nao e ausencia provada.
                allResponded = false
            }
        }
        if (allResponded) {
            CacheStore.writeTextAtomically(
                noneFile, System.currentTimeMillis().toString()
            )
        }
        return null
    }
}

/** Palavra ou silaba com tempo proprio, quando a fonte marca
 *  palavra por palavra. Vocal de fundo vem marcado e aparece
 *  menor, como no Apple Music. Sem tempo de palavra, a linha
 *  acende inteira.
 *
 *  spaceBefore diz se ha espaco antes deste pedaco no texto.
 *  Silaba que continua a palavra, o "ney" de "money", nao tem
 *  espaco antes; palavra nova tem. Sem guardar isso, a montagem
 *  punha espaco antes de toda silaba e a palavra quebrava no
 *  meio, ou colava na anterior quando a fonte era lida ao
 *  contrario, como o Emerson viu em Welcome to the Jungle. */
data class LyricWord(
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val backing: Boolean = false,
    val spaceBefore: Boolean = true
)

/** Texto da linha juntando os pedacos com os espacos que a fonte
 *  marcou, nem um a mais nem um a menos. */
internal fun joinLyricWords(words: List<LyricWord>): String {
    val out = StringBuilder()
    for ((index, word) in words.withIndex()) {
        if (index > 0 && word.spaceBefore) out.append(' ')
        out.append(word.text)
    }
    return out.toString()
}

data class LyricLine(
    val timeMs: Long,
    val text: String,
    val words: List<LyricWord> = emptyList(),
    val backing: Boolean = false,
    val endMs: Long = 0L
)

/** Resultado da cascata: as linhas e quem entregou. O credito so
 *  aparece quando a fonte exige, caso da Unison. */
data class LyricsResult(
    val lines: List<LyricLine>,
    val sourceId: String = "",
    val credit: String = "",
    // Quantas procuras completas ja houve pela versao por palavra.
    val searches: Int = 0,
    // Vazio por falta de rede nao e letra inexistente: a tela
    // mostra sem internet, e ausencia nenhuma e marcada.
    val offline: Boolean = false,
    val noSources: Boolean = false
)

/** Fonte de letras da cascata, na ordem sugerida da previa aprovada. */
data class LyricSource(val id: String, val name: String, val description: String)

data class LyricSourceState(val source: LyricSource, val enabled: Boolean = true)

/**
 * Letras em cascata, como na previa aprovada e no jeito que o
 * Metrolist faz: tenta as fontes na ordem do usuario, pulando as
 * desligadas, e para na primeira que entrega. Antes era so o
 * LRCLIB, que falha em muito K-pop e nao marca palavra por palavra.
 *
 * Paxsenix pesquisa na Apple Music pelo catalogo do iTunes e traz
 * palavra por palavra com vocal de fundo. BetterLyrics e lrc.red
 * entregam o TTML da Apple. Unison e a base colaborativa do
 * BetterLyrics. LRCLIB e a comunitaria por linha. KuGou e forte no
 * asiatico.
 *
 * Titulo e artista ja vem limpos das tags e a duracao confere o
 * candidato: resultado de artista errado e rejeitado, nunca entra
 * letra de outra musica. A letra fica em cache com a fonte que
 * entregou, e ausencia so e marcada depois que todas as fontes
 * ligadas responderam sem entregar, nunca por falta de internet.
 */
object Lyrics {
    val SOURCES = listOf(
        LyricSource(
            "paxsenix", "Paxsenix",
            "Pesquisa na Apple Music. Palavra por palavra, com vocais de fundo e transliteração quando houver."
        ),
        LyricSource(
            "betterlyrics", "BetterLyrics",
            "TTML palavra por palavra, com vocais de apoio quando disponíveis."
        ),
        LyricSource(
            "lrcred", "lrc.red",
            "Sincronizada por palavra ou por linha, conforme o que estiver no banco."
        ),
        LyricSource(
            "unison", "Unison",
            "Base colaborativa. Pode vir por palavra, por linha ou simples, sem sincronia."
        ),
        LyricSource(
            "lrclib", "LRCLIB",
            "Base comunitária, por palavra em muitas músicas e por linha nas demais."
        ),
        LyricSource(
            "kugou", "KuGou",
            "Palavra por palavra ou por linha, forte em música chinesa e asiática."
        ),
        LyricSource(
            "lyricsplus", "LyricsPlus",
            "Espelho comunitário, palavra por palavra."
        )
    )

    fun defaultConfig(): List<LyricSourceState> = SOURCES.map { LyricSourceState(it) }

    /** Ordem e interruptores guardados como "id:1,id:0". Fonte nova
     *  em versao futura entra no fim, ligada, sem apagar a ordem. */
    fun loadConfig(raw: String?): List<LyricSourceState> {
        if (raw.isNullOrBlank()) return defaultConfig()
        val byId = SOURCES.associateBy { it.id }
        val out = mutableListOf<LyricSourceState>()
        for (part in raw.split(",")) {
            val bits = part.split(":")
            val source = byId[bits.getOrNull(0)?.trim()] ?: continue
            if (out.any { it.source.id == source.id }) continue
            out += LyricSourceState(source, bits.getOrNull(1)?.trim() != "0")
        }
        for (source in SOURCES) {
            if (out.none { it.source.id == source.id }) out += LyricSourceState(source)
        }
        return out
    }

    fun saveConfig(config: List<LyricSourceState>): String =
        config.joinToString(",") { "${it.source.id}:${if (it.enabled) 1 else 0}" }

    private class ProviderResult(
        val lines: List<LyricLine>? = null,
        val responded: Boolean = false,
        val credit: String = "",
        // Confirmada como a mesma gravacao: convidados e versao.
        val exact: Boolean = false,
        // Entre as nao confirmadas, a de maior nota fica de reserva.
        val score: Int = 0
    )

    private fun signature(song: Song) = trackSignature(song.title, song.artist, song.album)

    private fun match(
        song: Song, title: String, artist: String, album: String, seconds: Double
    ): TrackMatch? = matchTrack(
        signature(song), song.durationMs / 1000.0, title, artist, album, seconds
    )

    // Faixa da busca de letra mais recente: pular varias faixas
    // fazia cada busca velha percorrer a cascata inteira na rede
    // mesmo ja tendo outra musica tocando. Quem ficou para tras
    // desiste entre uma fonte e outra, sem marcar ausencia.
    @Volatile private var latestLyricKey: String = ""

    fun fetch(context: Context, song: Song): LyricsResult {
        // Chave com album e duracao: versao ao vivo, acustica e de
        // estudio da mesma musica, mesmo artista e titulo, nao
        // colidem mais na mesma letra em cache.
        val key = lyricKey(song)
        latestLyricKey = key
        // Mesma letra pedida duas vezes ao mesmo tempo busca uma
        // vez so: a segunda espera e aproveita o cache da primeira,
        // sem disputar o mesmo arquivo temporario.
        return synchronized(lockFor("letra|" + key)) {
            fetchLocked(context, song, key)
        }
    }

    private fun fetchLocked(context: Context, song: Song, key: String): LyricsResult {
        // letra-v5: busca de novo as letras de remix e censuradas.
        // letra-v4: o cache antigo guarda letra da gravacao errada,
        // sem olhar feat nem versao.
        // letra-v3: o cache antigo guarda as palavras ja montadas
        // com espaco errado, "themo ney,ho ney", e precisa ser
        // descartado para a letra ser buscada e montada de novo.
        val dir = CacheStore.dir(context, "letra-v5")
        val file = File(dir, "$key.json")
        val prefs = context.getSharedPreferences("emery", Context.MODE_PRIVATE)
        val config = loadConfig(prefs.getString("fontes-letra-v1", null))
            .filter { it.enabled }
        if (config.isEmpty()) return LyricsResult(emptyList(), noSources = true)
        // Letra so por linha guardada antes de o app procurar a
        // versao palavra por palavra: procura de novo, e ela fica de
        // reserva para quando estiver sem internet.
        var stale: LyricsResult? = null
        if (file.exists()) {
            val cached = readCache(file)
            // Letra guardada por fonte que o usuario desligou nao
            // volta do cache ignorando a configuracao: busca de
            // novo so nas fontes ligadas.
            if (cached != null && config.any { it.source.id == cached.sourceId } &&
                plausibleTiming(cached.lines, song.durationMs)
            ) {
                val byWord = cached.lines.any { line -> line.words.any { it.startMs >= 0 } }
                // Palavras grudadas guardadas: procura de novo.
                val glued = isGlued(cached.lines)
                if (!glued && (byWord || cached.searches >= 2)) {
                    CacheStore.touch(file)
                    return cached
                }
                stale = if (glued) {
                    cached.copy(lines = respace(cached.lines, emptyList()))
                } else cached
            }
        }
        val configSig = saveConfig(config)
        val noneFile = File(dir, "$key.none")
        if (stale == null && noneFile.exists()) {
            val parts = try { noneFile.readText().trim().split("|", limit = 2) } catch (_: Exception) { emptyList() }
            val markedAt = parts.firstOrNull()?.toLongOrNull() ?: 0L
            // Ausencia vale tres dias e so para a mesma configuracao:
            // ligar fonte nova fura a ausencia na hora.
            if (parts.getOrNull(1) == configSig &&
                System.currentTimeMillis() - markedAt < 3L * 24 * 3600 * 1000) {
                return LyricsResult(emptyList())
            }
        }
        var allResponded = true
        var anyResponded = false
        var silent = 0
        // Gravacao certa e palavra por palavra encerra. Com a certa
        // so por linha, segue atras da versao por palavra.
        val found = mutableListOf<LyricCandidate>()
        val startedAt = System.currentTimeMillis()
        for (state in config) {
            // Ainda e a faixa atual? Pulou, desiste da cascata.
            if (latestLyricKey != key) return LyricsResult(emptyList())
            val result = runSource(state.source.id, song)
            if (result.responded) anyResponded = true else {
                allResponded = false
                silent++
            }
            // Sem rede e ja com letra guardada: nao faz esperar.
            if (stale != null && !anyResponded && silent >= 2) break
            val lines = result.lines
            // Tempos quebrados nem entram na escolha.
            if (!lines.isNullOrEmpty() && plausibleTiming(lines, song.durationMs)) {
                found += LyricCandidate(
                    lines, state.source.id, result.credit, result.exact, result.score
                )
            }
            val choice = pickLyrics(found)
            if (choice != null && choice.confirmed) {
                // Ja por palavra, ou a procura passou do razoavel.
                // Grudada espera outra fonte para copiar os espacos.
                val readable = !choice.candidate.glued || found.any { !it.glued }
                if ((choice.candidate.byWord && readable) ||
                    System.currentTimeMillis() - startedAt > 12000
                ) break
            }
        }
        if (latestLyricKey != key) return LyricsResult(emptyList())
        val searches = if (allResponded) 2
        else (stale?.searches ?: 0) + if (anyResponded) 1 else 0
        val choice = pickLyrics(found)
        val old = stale
        if (old != null && (choice == null || (!choice.confirmed && !choice.candidate.byWord))) {
            val kept = old.copy(searches = searches)
            return if (anyResponded) keep(context, kept, file, noneFile) else kept
        }
        if (choice != null) {
            val picked = choice.candidate
            val lines = if (picked.glued) {
                respace(picked.lines, found.filter { !it.glued }.map { it.lines })
            } else picked.lines
            val done = LyricsResult(
                lines, choice.candidate.sourceId,
                choice.candidate.credit, searches = searches
            )
            // Reserva sem confirmacao so fica guardada se todas
            // responderam: sem rede em alguma, a certa pode aparecer.
            return if (choice.confirmed || allResponded) {
                keep(context, done, file, noneFile)
            } else done
        }
        // Ausencia so depois de todas falharem respondendo. Sem
        // internet em alguma fonte, a proxima abertura tenta de novo.
        if (allResponded) {
            CacheStore.writeTextAtomically(
                noneFile,
                System.currentTimeMillis().toString() + "|" + configSig
            )
        }
        return LyricsResult(emptyList(), offline = !allResponded)
    }

    private fun runSource(id: String, song: Song): ProviderResult = try {
        when (id) {
            "paxsenix" -> fromPaxsenix(song)
            "betterlyrics" -> fromBetterLyrics(song)
            "lrcred" -> fromLrcRed(song)
            "unison" -> fromUnison(song)
            "lrclib" -> fromLrcLib(song)
            "kugou" -> fromKuGou(song)
            "lyricsplus" -> fromLyricsPlus(song)
            else -> ProviderResult(responded = true)
        }
    } catch (_: Exception) {
        ProviderResult()
    }

    /** Resumo do que uma fonte devolve para a musica, sem gravar. */
    fun probe(id: String, song: Song): String {
        val trail = mutableListOf<String>()
        httpTrail.set(trail)
        val result = try { runSource(id, song) } finally { httpTrail.remove() }
        val lines = result.lines
        if (lines.isNullOrEmpty()) {
            return if (trail.isEmpty()) "Não entregou letra"
            else "Erro: " + trail.distinct().take(2).joinToString(", ")
        }
        val byWord = lines.any { line -> line.words.any { it.startMs >= 0 } }
        return listOfNotNull(
            if (byWord) "Por palavra" else "Por linha",
            "${lines.count { it.text.isNotBlank() }} linhas",
            if (result.exact) "gravação confirmada" else "gravação não confirmada",
            if (isGlued(lines)) "palavras grudadas" else null,
            if (!plausibleTiming(lines, song.durationMs)) "tempos quebrados" else null,
            if (lines.any { "**" in it.text }) "censurada" else null
        ).joinToString(" · ")
    }

    private fun lyricFile(context: Context, key: String) =
        File(CacheStore.dir(context, "letra-v5"), "$key.json")

    private fun lyricKey(song: Song) = hash(
        normalize(song.artist) + "|" + normalize(song.title) + "|" +
            normalize(song.album) + "|" + (song.durationMs / 1000)
    )

    /** De qual fonte veio a letra guardada desta musica. */
    fun cachedSource(context: Context, song: Song): String {
        val file = lyricFile(context, lyricKey(song))
        return if (file.exists()) readCache(file)?.sourceId.orEmpty() else ""
    }

    private fun keep(
        context: Context, done: LyricsResult, file: File, noneFile: File
    ): LyricsResult {
        // Escrita atomica com temporario unico: pular de faixa no
        // meio nao deixa letra pela metade.
        if (CacheStore.writeTextAtomically(file, writeCache(done))) {
            try { noneFile.delete() } catch (_: Exception) {}
        }
        CacheStore.prune(context)
        return done
    }

    // ---------- conferencia de candidato ----------

    /** Titulo de busca sem artista grudado, feat e versao, que
     *  fazem a fonte nao achar a faixa. */
    private fun searchTitle(song: Song): String = signature(song).title

    /** Artista com os convidados, para a busca achar o dueto. */
    private fun searchArtists(song: Song): String =
        signature(song).let { (listOf(it.artist) + it.guests).joinToString(" ") }

    // Conferencia solta do KuGou, onde o artista as vezes vem em
    // chines e o album confirma no lugar dele.

    private fun titleMatches(candidate: String, song: Song): Boolean {
        if (candidate.isBlank()) return false
        val wanted = titleVariants(song.title) + titleVariants(searchTitle(song))
        return titleVariants(candidate).any { it in wanted }
    }

    /** Artista certo, aceitando colaborador na lista da fonte:
     *  "Jonas Blue, Liam Payne" confirma Jonas Blue, mas Jonas
     *  Brothers nunca confirma Jonas Blue. */
    private fun artistMatches(candidate: String, song: Song): Boolean {
        if (candidate.isBlank()) return false
        val main = signature(song).artist
        if (sameArtist(candidate, main)) return true
        val parts = candidate.split(Regex("""\s*(,|&|;|/| and | feat\.? | ft\.? | x )\s*""", RegexOption.IGNORE_CASE))
        if (parts.any { sameArtist(it.trim(), main) }) return true
        // Nome inteiro como sequencia de palavras na lista da
        // fonte, com fronteira: substring solta casava homonimo
        // dentro de outro nome, "queen" em "queensryche".
        return containsWords(candidate, main)
    }

    private fun durationMatches(candidateSec: Double, song: Song): Boolean {
        if (candidateSec <= 0) return true
        val wanted = song.durationMs / 1000.0
        if (wanted <= 0) return true
        return kotlin.math.abs(candidateSec - wanted) <= 8.0
    }

    // ---------- Paxsenix, Apple Music pelo iTunes ----------

    private fun fromPaxsenix(song: Song): ProviderResult {
        var bestId = 0L
        var best: TrackMatch? = null
        var responded = false
        // Com convidado, primeiro a busca com o nome dele.
        for (who in listOf(searchArtists(song), signature(song).artist).distinct()) {
            val term = enc("$who ${searchTitle(song)}")
            val search = httpGet(
                "https://itunes.apple.com/search?term=$term&media=music&entity=song&limit=25"
            )
            if (search.responded) responded = true
            val body = search.body ?: continue
            try {
                val results = JSONObject(body).optJSONArray("results") ?: continue
                for (i in 0 until results.length()) {
                    val item = results.optJSONObject(i) ?: continue
                    val found = match(
                        song, item.optString("trackName"), item.optString("artistName"),
                        item.optString("collectionName"),
                        item.optLong("trackTimeMillis") / 1000.0
                    ) ?: continue
                    if (found.score > (best?.score ?: -1)) {
                        best = found
                        bestId = item.optLong("trackId")
                    }
                }
            } catch (_: Exception) {}
            if (best?.exact == true) break
        }
        val chosen = best
        if (bestId <= 0L || chosen == null) return ProviderResult(responded = responded)
        val lyrics = httpGet("https://lyrics.paxsenix.org/apple-music/lyrics?id=$bestId")
        val lyricsBody = lyrics.body ?: return ProviderResult(responded = lyrics.responded)
        return ProviderResult(
            parsePaxsenix(lyricsBody), responded = true,
            exact = chosen.exact, score = chosen.score
        )
    }

    /** JSON estruturado da Paxsenix: content[] com text[] palavra a
     *  palavra e backgroundText[] com o vocal de fundo da linha. */
    private fun parsePaxsenix(body: String): List<LyricLine>? {
        return try {
            val content = JSONObject(body).optJSONArray("content") ?: return null
            val lines = mutableListOf<LyricLine>()
            for (i in 0 until content.length()) {
                val item = content.optJSONObject(i) ?: continue
                val words = mutableListOf<LyricWord>()
                fun addWords(array: org.json.JSONArray?, backing: Boolean) {
                    if (array == null) return
                    // "part" marca a silaba que continua na proxima,
                    // nao a que continua a anterior: em "money" o
                    // "mo" vem part=true e o "ney," part=false.
                    // Lido ao contrario, o "mo" colava no "the" e o
                    // "ney," ganhava espaco, "themo ney,ho ney",
                    // como no print do Emerson. Quem nao tem espaco
                    // antes e a silaba seguinte a uma com part=true.
                    var previousPart = false
                    var previousRaw = ""
                    var first = true
                    for (j in 0 until array.length()) {
                        val w = array.optJSONObject(j) ?: continue
                        val raw = w.optString("text")
                        val text = raw.trim()
                        if (text.isBlank()) {
                            previousPart = w.optBoolean("part")
                            continue
                        }
                        val start = w.optLong("timestamp")
                        val end = w.optLong("endtime").takeIf { it > start }
                            ?: (start + w.optLong("duration"))
                        words += LyricWord(
                            text, start, end, backing,
                            spaceBefore = !first && (!previousPart ||
                                raw.firstOrNull()?.isWhitespace() == true ||
                                previousRaw.lastOrNull()?.isWhitespace() == true)
                        )
                        previousRaw = raw
                        first = false
                        previousPart = w.optBoolean("part")
                    }
                }
                addWords(item.optJSONArray("text"), backing = false)
                addWords(item.optJSONArray("backgroundText"), backing = true)
                val text = joinLyricWords(words.filter { !it.backing })
                if (text.isBlank() && words.isEmpty()) continue
                lines += LyricLine(
                    timeMs = item.optLong("timestamp"),
                    text = text,
                    words = words,
                    endMs = item.optLong("endtime")
                )
            }
            finishLines(lines)
        } catch (_: Exception) { null }
    }

    // ---------- BetterLyrics e lrc.red, TTML da Apple ----------

    private fun fromBetterLyrics(song: Song): ProviderResult {
        val durationSec = (song.durationMs / 1000).toInt()
        val wanted = signature(song)
        // A resposta nao diz qual gravacao veio: so vale como certa
        // para musica sem convidado nem versao.
        val plain = wanted.guests.isEmpty() && wanted.versions.isEmpty()
        // Com convidado no nome o servico as vezes nao acha a faixa
        // que acha so com o artista principal.
        val names = (listOf(wanted.artist) + wanted.guests).joinToString(", ")
        var responded = false
        for (who in listOf(names, wanted.artist).distinct()) {
            val query = "s=${enc(wanted.title)}&a=${enc(who)}" +
                "&al=${enc(song.album)}&d=$durationSec"
            for (host in listOf("lyrics-api.boidu.dev", "api.betterlyrics.org")) {
                val result = httpGet("https://$host/getLyrics?$query")
                if (result.responded) responded = true
                val body = result.body ?: continue
                val ttml = try {
                    JSONObject(body).optString("ttml")
                } catch (_: Exception) { "" }
                val lines = parseTtml(ttml.ifBlank { body })
                if (!lines.isNullOrEmpty()) {
                    // Sem conferencia possivel, mas pedida com o
                    // album: vale mais que uma sabidamente errada.
                    return ProviderResult(lines, responded = true, exact = plain, score = 970)
                }
                // Respondeu sem letra: outro host repetiria a mesma
                // consulta.
                break
            }
        }
        return ProviderResult(responded = responded)
    }

    private fun fromLrcRed(song: Song): ProviderResult {
        val query = enc("${searchTitle(song)} ${searchArtists(song)}")
        val search = httpGet("https://lrc.red/search.json?q=$query")
        val body = search.body ?: return ProviderResult(responded = search.responded)
        var bestIsrc = ""
        var best: TrackMatch? = null
        try {
            val hits = JSONObject(body).optJSONArray("hits") ?: return ProviderResult(responded = true)
            for (i in 0 until hits.length()) {
                val hit = hits.optJSONObject(i) ?: continue
                val found = match(
                    song, hit.optString("title"), hit.optString("artist"),
                    hit.optString("album"), hit.optDouble("duration")
                ) ?: continue
                if (found.score > (best?.score ?: -1)) {
                    best = found
                    bestIsrc = hit.optString("isrc")
                }
            }
        } catch (_: Exception) {}
        val chosen = best
        // ISRC e o caminho do documento: so o formato fechado entra,
        // nada de texto livre virando caminho.
        if (chosen == null || !Regex("""[A-Za-z]{2}[A-Za-z0-9]{3}\d{7}""").matches(bestIsrc)) {
            return ProviderResult(responded = true)
        }
        val document = httpGet("https://lrc.red/s/${bestIsrc.uppercase()}.ttml")
        val ttml = document.body ?: return ProviderResult(responded = document.responded)
        return ProviderResult(
            parseTtml(ttml), responded = true, exact = chosen.exact, score = chosen.score
        )
    }

    /** TTML da Apple: p por linha, span com begin e end por palavra
     *  ou silaba, vocal de fundo dentro de span x-bg. Silaba sem
     *  espaco antes cola na palavra anterior. */
    private fun parseTtml(ttml: String): List<LyricLine>? {
        if (!ttml.contains("<p")) return null
        val paragraph = Regex("""<p\b([^>]*)>(.*?)</p>""", RegexOption.DOT_MATCHES_ALL)
        // So span com begin e palavra: o span x-bg que envolve o
        // vocal de fundo nao tem tempo e nao pode engolir a
        // primeira palavra dele.
        val span = Regex(
            """<span\b([^>]*\bbegin="[^"]*"[^>]*)>(.*?)</span>""",
            RegexOption.DOT_MATCHES_ALL
        )
        val lines = mutableListOf<LyricLine>()
        for (match in paragraph.findAll(ttml)) {
            val attrs = match.groupValues[1]
            val inner = match.groupValues[2]
            val lineStart = clock(attrValue(attrs, "begin"))
            val lineEnd = clock(attrValue(attrs, "end"))
            // Trechos de vocal de fundo dentro da linha.
            val backingRanges = mutableListOf<IntRange>()
            val bgOpen = Regex("""<span\b[^>]*role="x-bg"[^>]*>""")
            for (bg in bgOpen.findAll(inner)) {
                var depth = 1
                var pos = bg.range.last + 1
                val tag = Regex("""</?span\b[^>]*>""")
                while (depth > 0) {
                    val next = tag.find(inner, pos) ?: break
                    if (next.value.startsWith("</")) depth-- else depth++
                    pos = next.range.last + 1
                }
                backingRanges += bg.range.first..pos
            }
            val words = mutableListOf<LyricWord>()
            var previousSpanEnd = -1
            var previousRawText = ""
            for (s in span.findAll(inner)) {
                val start = clock(attrValue(s.groupValues[1], "begin"))
                val end = clock(attrValue(s.groupValues[1], "end"))
                val rawText = unescapeXml(s.groupValues[2].replace(Regex("<[^>]+>"), ""))
                if (rawText.isBlank() || start < 0) continue
                val backing = backingRanges.any { s.range.first in it }
                // Entre uma silaba e outra, o TTML da Apple poe um
                // espaco quando comeca palavra nova e nada quando a
                // palavra continua: "mo</span><span>ney," colado,
                // "the</span> <span>mo" com espaco. A regra antiga
                // exigia texto entre os spans para colar, e o nada
                // da continuacao nunca colava: "mo ney" partido.
                val between = if (previousSpanEnd >= 0) {
                    unescapeXml(
                        inner.substring(previousSpanEnd, s.range.first)
                            .replace(Regex("<[^>]+>"), "")
                    )
                } else ""
                // Pontuacao solta entre spans, "</span>, <span>",
                // pertence a palavra anterior e nao pode sumir.
                val loose = between.trim()
                var text = rawText.trim()
                val previous = words.lastOrNull()
                if (loose.isNotEmpty() && loose.none { it.isLetterOrDigit() }) {
                    if (previous != null && previous.backing == backing) {
                        words[words.lastIndex] =
                            previous.copy(text = previous.text + loose)
                    } else {
                        text = loose + text
                    }
                }
                words += LyricWord(
                    text, start,
                    if (end > start) end else start + 300, backing,
                    spaceBefore = previousSpanEnd >= 0 &&
                        (between.any { it.isWhitespace() } ||
                            rawText.firstOrNull()?.isWhitespace() == true ||
                            previousRawText.lastOrNull()?.isWhitespace() == true)
                )
                previousRawText = rawText
                previousSpanEnd = s.range.last + 1
            }
            val plain = unescapeXml(inner.replace(Regex("<[^>]+>"), " "))
                .replace(Regex("""\s+"""), " ").trim()
            val text = joinLyricWords(words.filter { !it.backing })
                .ifBlank { plain }
            if (text.isBlank() && words.isEmpty()) continue
            lines += LyricLine(
                timeMs = if (lineStart >= 0) lineStart else words.firstOrNull()?.startMs ?: 0L,
                text = text,
                words = words,
                endMs = if (lineEnd > 0) lineEnd else 0L
            )
        }
        return finishLines(lines)
    }

    private fun attrValue(attrs: String, name: String): String? =
        Regex("""(?:^|\s)(?:[A-Za-z]+:)?$name="([^"]*)"""").find(attrs)?.groupValues?.get(1)

    /** Tempo do TTML: "0.720", "3:26.640", "1:02:03.5" ou "720ms". */
    private fun clock(value: String?): Long {
        val raw = value?.trim() ?: return -1L
        if (raw.isEmpty()) return -1L
        if (raw.endsWith("ms")) return raw.dropLast(2).toDoubleOrNull()?.toLong() ?: -1L
        if (raw.endsWith("s")) return ((raw.dropLast(1).toDoubleOrNull() ?: return -1L) * 1000).toLong()
        val parts = raw.split(":")
        var seconds = 0.0
        for (part in parts) {
            seconds = seconds * 60 + (part.toDoubleOrNull() ?: return -1L)
        }
        return (seconds * 1000).toLong()
    }

    private fun unescapeXml(text: String): String = text
        .replace("&lt;", "<").replace("&gt;", ">")
        .replace("&quot;", "\"").replace("&apos;", "'")
        .replace(Regex("""&#(\d+);""")) { m ->
            m.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: ""
        }
        .replace("&amp;", "&")

    // ---------- Unison ----------

    private fun fromUnison(song: Song): ProviderResult {
        val query = enc("${searchTitle(song)} ${searchArtists(song)}")
        val search = httpGet("https://unison.betterlyrics.org/lyrics/search?q=$query&limit=10")
        val body = search.body ?: return ProviderResult(responded = search.responded)
        var bestVideo = ""
        var best: TrackMatch? = null
        var bestRank = -1
        try {
            val data = JSONObject(body).optJSONArray("data") ?: return ProviderResult(responded = true)
            for (i in 0 until data.length()) {
                val item = data.optJSONObject(i) ?: continue
                // Letra sem tempo nao serve, e escolhida no lugar de
                // uma sincronizada deixava a fonte sem entregar nada.
                val sync = item.optString("syncType")
                if (sync == "plain" || item.optBoolean("hidden")) continue
                // A busca da Unison e aproximada e devolve outra
                // musica do mesmo artista: titulo, artista e
                // duracao conferem aqui, nunca na confianca.
                val found = match(
                    song, item.optString("song"), item.optString("artist"),
                    item.optString("album"), item.optDouble("duration")
                ) ?: continue
                // No empate, a marcada palavra por palavra.
                val rank = found.score * 2 + if (sync == "richsync") 1 else 0
                if (rank > bestRank) {
                    bestRank = rank
                    best = found
                    bestVideo = item.optString("videoId")
                }
            }
        } catch (_: Exception) {}
        val chosen = best
        if (chosen == null || bestVideo.isBlank()) return ProviderResult(responded = true)
        val result = httpGet("https://unison.betterlyrics.org/lyrics?v=${enc(bestVideo)}")
        val resultBody = result.body ?: return ProviderResult(responded = result.responded)
        return try {
            val data = JSONObject(resultBody).optJSONObject("data")
                ?: return ProviderResult(responded = true)
            if (match(
                    song, data.optString("song"), data.optString("artist"),
                    data.optString("album"), 0.0
                ) == null
            ) {
                return ProviderResult(responded = true)
            }
            val raw = data.optString("lyrics")
            val lines = when {
                raw.contains("<tt") -> parseTtml(raw)
                raw.contains("[") -> parseLrc(raw)
                else -> null
            }
            // A Unison pede credito de quem enviou a letra.
            val submitter = data.optJSONObject("submitter")?.optString("displayName").orEmpty()
            val credit = if (submitter.isNotBlank()) {
                "Letra da Unison, enviada por $submitter"
            } else "Letra da Unison"
            ProviderResult(
                lines, responded = true, credit = credit,
                exact = chosen.exact, score = chosen.score
            )
        } catch (_: Exception) {
            ProviderResult(responded = true)
        }
    }

    // ---------- LRCLIB ----------

    private fun fromLrcLib(song: Song): ProviderResult {
        val durationSec = (song.durationMs / 1000).toInt()
        val title = searchTitle(song)
        // Nome da tag inteiro: "AC/DC" e "Simon & Garfunkel" sao um
        // artista so.
        val main = song.artist
        var responded = false
        var bestItem: JSONObject? = null
        var best: TrackMatch? = null
        var bestRank = -1
        fun text(item: JSONObject, name: String) =
            if (item.isNull(name)) "" else item.optString(name)
        fun hasWord(item: JSONObject) =
            item.optBoolean("hasWordSync") || "words:" in text(item, "lyricsfile")
        fun consider(item: JSONObject) {
            if (text(item, "syncedLyrics").isBlank() && text(item, "lyricsfile").isBlank()) return
            val found = match(
                song, item.optString("trackName"), item.optString("artistName"),
                item.optString("albumName"), item.optDouble("duration", 0.0)
            ) ?: return
            // No empate, a marcada palavra por palavra.
            val rank = found.score * 2 + if (hasWord(item)) 1 else 0
            if (rank > bestRank) {
                bestRank = rank
                best = found
                bestItem = item
            }
        }
        val direct = httpGet(
            "https://lrclib.net/api/get?artist_name=${enc(main)}&track_name=${enc(title)}" +
                "&album_name=${enc(song.album)}&duration=$durationSec"
        )
        if (direct.responded) responded = true
        direct.body?.let { try { consider(JSONObject(it)) } catch (_: Exception) {} }
        // Buscas amplas: a livre, com o convidado, acha o dueto
        // que esta cadastrado com outro nome.
        val searches = listOf(
            "q=${enc("$title ${searchArtists(song)}")}",
            "track_name=${enc(title)}&artist_name=${enc(main)}"
        )
        for (query in searches) {
            if (best?.exact == true && bestItem?.let { hasWord(it) } == true) break
            val search = httpGet("https://lrclib.net/api/search?$query")
            if (search.responded) responded = true
            val body = search.body ?: continue
            try {
                val results = org.json.JSONArray(body)
                for (i in 0 until results.length()) {
                    results.optJSONObject(i)?.let { consider(it) }
                }
            } catch (_: Exception) {}
        }
        val chosen = best ?: return ProviderResult(responded = responded)
        var item = bestItem ?: return ProviderResult(responded = responded)
        // A busca pode vir sem o arquivo por palavra: pede o registro.
        if (hasWord(item) && text(item, "lyricsfile").isBlank()) {
            httpGet("https://lrclib.net/api/get/${item.optLong("id")}").body?.let {
                try { item = JSONObject(it) } catch (_: Exception) {}
            }
        }
        val detailed = parseLyricsFile(text(item, "lyricsfile"))
        val synced = text(item, "syncedLyrics")
        val byWord = detailed.any { it.words.isNotEmpty() }
        val lines = if (byWord || synced.isBlank()) finishLines(detailed) else parseLrc(synced)
        return ProviderResult(
            lines, responded = true, exact = chosen.exact, score = chosen.score
        )
    }

    // ---------- LyricsPlus ----------

    private fun fromLyricsPlus(song: Song): ProviderResult {
        val wanted = signature(song)
        val response = httpGet(
            "https://lyricsplus.binimum.org/v2/lyrics/get" +
                "?title=${enc(wanted.title)}&artist=${enc(wanted.artist)}"
        )
        val body = response.body ?: return ProviderResult(responded = response.responded)
        val root = JSONObject(body)
        val array = root.optJSONArray("lyrics") ?: return ProviderResult(responded = true)
        // A resposta diz qual gravacao escolheu: confere.
        val chosen = root.optJSONObject("processingTime")
            ?.optJSONObject("selectedSongMetadata")
        val found = chosen?.let {
            match(
                song, it.optString("title"), it.optString("artist"),
                it.optString("album"), it.optDouble("duration", 0.0)
            ) ?: return ProviderResult(responded = true)
        }
        val lines = mutableListOf<LyricLine>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val start = item.optLong("time", -1L)
            if (start < 0) continue
            val main = mutableListOf<Triple<String, Long, Long>>()
            val back = mutableListOf<Triple<String, Long, Long>>()
            val syllables = item.optJSONArray("syllabus")
            if (syllables != null) {
                for (j in 0 until syllables.length()) {
                    val part = syllables.optJSONObject(j) ?: continue
                    val at = part.optLong("time", -1L)
                    val piece = Triple(
                        part.optString("text"), at, at + part.optLong("duration")
                    )
                    if (part.optBoolean("isBackground")) back += piece else main += piece
                }
            }
            val words = timedWords(main) + timedWords(back, backing = true)
            val text = if (words.isEmpty()) item.optString("text").trim()
            else joinLyricWords(words.filter { !it.backing })
            if (text.isBlank() && words.isEmpty()) continue
            lines += LyricLine(start, text, words, endMs = start + item.optLong("duration"))
        }
        return ProviderResult(
            finishLines(lines), responded = true,
            exact = found?.exact == true, score = found?.score ?: 960
        )
    }

    // ---------- KuGou ----------

    private fun fromKuGou(song: Song): ProviderResult {
        // Fluxo provado ao vivo: achar o hash da musica, candidatos
        // de letra pelo hash e baixar o KRC, que marca palavra por
        // palavra. So a palavra-chave, como o Metrolist faz, volta
        // vazia justamente no K-pop.
        var responded = false
        val hashes = mutableListOf<String>()
        val hashMatches = mutableMapOf<String, TrackMatch?>()
        for (keyword in listOf(
            "${searchTitle(song)} ${searchArtists(song)}",
            "${searchTitle(song)} ${signature(song).artist}",
            searchTitle(song)
        ).distinct()) {
            val search = httpGet(
                "https://mobileservice.kugou.com/api/v3/search/song" +
                    "?version=9108&plat=0&pagesize=10&showtype=0&keyword=${enc(keyword)}"
            )
            if (search.responded) responded = true
            val body = search.body ?: continue
            try {
                val infos = JSONObject(body).optJSONObject("data")
                    ?.optJSONArray("info") ?: continue
                var bestHash = ""
                var bestScore = -1
                var bestProven = false
                for (i in 0 until infos.length()) {
                    val item = infos.optJSONObject(i) ?: continue
                    val found = match(
                        song, item.optString("songname"), item.optString("singername"),
                        item.optString("album_name"), item.optDouble("duration", 0.0)
                    )
                    if (found == null && !titleMatches(item.optString("songname"), song)) continue
                    if (!durationMatches(item.optDouble("duration"), song)) continue
                    // Duracao desconhecida nao vale os pontos de
                    // duracao batendo: titulo sozinho e fraco.
                    var score = if (item.optDouble("duration") > 0) 50 else 30
                    val artistOk = artistMatches(item.optString("singername"), song)
                    if (artistOk) score += 40
                    // Artista pode vir no nome chines, como o LOONA:
                    // titulo, album distintivo e duracao juntos
                    // confirmam. Album generico, "Greatest Hits",
                    // nao pontua nem prova: qualquer homonimo tem um.
                    val album = item.optString("album_name")
                    val albumOk = album.isNotBlank() &&
                        titleVariants(album).intersect(titleVariants(song.album))
                            .any { distinctive(it) }
                    if (albumOk) score += 30
                    val wanted = song.durationMs / 1000.0
                    if (wanted > 0 && item.optDouble("duration") > 0) {
                        score -= kotlin.math.abs(item.optDouble("duration") - wanted).toInt()
                    }
                    // Convidado e versao certos pesam mais que o resto.
                    if (found?.exact == true) score += 100
                    if (score > bestScore) {
                        hashMatches[item.optString("hash")] = found
                        bestScore = score
                        bestHash = item.optString("hash")
                        bestProven = artistOk || albumOk
                    }
                }
                // Titulo e duracao sozinhos nao aceitam: precisa
                // artista batendo ou album distintivo batendo.
                if (bestScore >= 70 && bestProven &&
                    bestHash.isNotBlank() && bestHash !in hashes
                ) {
                    hashes += bestHash
                }
            } catch (_: Exception) {}
            if (hashes.isNotEmpty()) break
        }
        for (hash in hashes) {
            val candidates = httpGet(
                "https://lyrics.kugou.com/search?ver=1&man=yes&client=pc" +
                    "&hash=${enc(hash)}&keyword=${enc(searchTitle(song))}" +
                    "&duration=${song.durationMs}"
            )
            if (candidates.responded) responded = true
            val body = candidates.body ?: continue
            var bestId = ""
            var bestKey = ""
            var bestDiff = Long.MAX_VALUE
            try {
                val list = JSONObject(body).optJSONArray("candidates") ?: continue
                for (i in 0 until list.length()) {
                    val item = list.optJSONObject(i) ?: continue
                    val diff = kotlin.math.abs(item.optLong("duration") - song.durationMs)
                    if (diff > 8000) continue
                    if (diff < bestDiff) {
                        bestDiff = diff
                        bestId = item.optString("id")
                        bestKey = item.optString("accesskey")
                    }
                }
            } catch (_: Exception) {}
            if (bestId.isBlank() || bestKey.isBlank()) continue
            downloadKuGou(bestId, bestKey, song)?.let {
                val found = hashMatches[hash]
                return ProviderResult(
                    it, responded = true,
                    exact = found?.exact == true, score = found?.score ?: 1
                )
            }
        }
        // Reserva: busca so pela palavra-chave, que funciona em
        // parte do catalogo ocidental.
        val keyword = enc("${song.artist} - ${searchTitle(song)}")
        val search = httpGet(
            "https://lyrics.kugou.com/search?ver=1&man=yes&client=pc" +
                "&keyword=$keyword&hash=&timelength=${song.durationMs}"
        )
        if (search.responded) responded = true
        val body = search.body ?: return ProviderResult(responded = responded)
        var bestId = ""
        var bestKey = ""
        var best: TrackMatch? = null
        try {
            val candidates = JSONObject(body).optJSONArray("candidates")
                ?: return ProviderResult(responded = true)
            for (i in 0 until candidates.length()) {
                val item = candidates.optJSONObject(i) ?: continue
                val found = match(
                    song, item.optString("song"), item.optString("singer"),
                    "", item.optLong("duration") / 1000.0
                ) ?: continue
                if (found.score > (best?.score ?: -1)) {
                    best = found
                    bestId = item.optString("id")
                    bestKey = item.optString("accesskey")
                }
            }
        } catch (_: Exception) {}
        val chosen = best
        if (chosen == null || bestId.isBlank() || bestKey.isBlank()) {
            return ProviderResult(responded = true)
        }
        val lines = downloadKuGou(bestId, bestKey, song)
        return ProviderResult(
            lines, responded = true, exact = chosen.exact, score = chosen.score
        )
    }

    private fun downloadKuGou(id: String, accessKey: String, song: Song): List<LyricLine>? {
        for (format in listOf("krc", "lrc")) {
            val download = httpGet(
                "https://lyrics.kugou.com/download?ver=1&client=pc" +
                    "&id=${enc(id)}&accesskey=${enc(accessKey)}&fmt=$format&charset=utf8"
            )
            val body = download.body ?: continue
            val content = try {
                JSONObject(body).optString("content")
            } catch (_: Exception) { "" }
            if (content.isBlank()) continue
            val bytes = try {
                android.util.Base64.decode(content, android.util.Base64.DEFAULT)
            } catch (_: Exception) { continue }
            val text = if (format == "krc") decodeKrc(bytes) else String(bytes, Charsets.UTF_8)
            if (text.isNullOrBlank()) continue
            val lines = if (format == "krc") parseKrc(text) else parseLrc(text)
            // Creditos que o KuGou poe no comeco nao sao letra.
            val creditPrefixes = listOf(
                "written by", "producer", "composed by", "lyrics by",
                "作词", "作曲", "编曲", "制作", "监制"
            )
            val cleaned = lines?.filter { line ->
                val normalized = normalize(line.text)
                creditPrefixes.none { normalized.startsWith(it) } &&
                    !Regex("""^(词|曲|编曲|制作|监制|作词|作曲)\s*[：:]""")
                        .containsMatchIn(line.text.trim()) &&
                    normalized != normalize("${song.title} - ${song.artist}") &&
                    !normalized.startsWith(normalize(song.title) + " -")
            }
            if (!cleaned.isNullOrEmpty()) return cleaned
        }
        return null
    }

    /** KRC: pula o magic de 4 bytes, XOR ciclico com a chave fixa
     *  do formato e infla o zlib. */
    private fun decodeKrc(bytes: ByteArray): String? {
        if (bytes.size <= 4) return null
        val key = intArrayOf(
            64, 71, 97, 119, 94, 50, 116, 71,
            81, 54, 49, 45, 206, 210, 110, 105
        )
        val xored = ByteArray(bytes.size - 4)
        for (i in xored.indices) {
            xored[i] = (bytes[i + 4].toInt() xor key[i % key.size]).toByte()
        }
        return try {
            val inflater = java.util.zip.Inflater()
            inflater.setInput(xored)
            val out = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (!inflater.finished()) {
                val count = inflater.inflate(buffer)
                if (count <= 0) break
                out.write(buffer, 0, count)
            }
            inflater.end()
            out.toString("UTF-8")
        } catch (_: Exception) { null }
    }

    /** Linha do KRC: [inicioMs,duracaoMs] e cada palavra com
     *  <relativoMs,duracaoMs,0>texto. Sem vocal de fundo proprio:
     *  ele so aparece como texto entre parenteses na linha. */
    private fun parseKrc(krc: String): List<LyricLine>? {
        val lineTag = Regex("""^\[(\d+),(\d+)](.*)$""")
        val wordTag = Regex("""<(\d+),(\d+),\d+>""")
        val lines = mutableListOf<LyricLine>()
        for (raw in krc.lines()) {
            val match = lineTag.find(raw.trim()) ?: continue
            val lineStart = match.groupValues[1].toLong()
            val lineDuration = match.groupValues[2].toLong()
            val rest = match.groupValues[3]
            val wordMatches = wordTag.findAll(rest).toList()
            val words = mutableListOf<LyricWord>()
            var previousRaw = ""
            for ((index, wm) in wordMatches.withIndex()) {
                val textEnd = wordMatches.getOrNull(index + 1)?.range?.first ?: rest.length
                val rawText = rest.substring(wm.range.last + 1, textEnd)
                val text = rawText.trim()
                if (text.isEmpty()) continue
                val start = lineStart + wm.groupValues[1].toLong()
                // O espaco que separa palavra da silaba seguinte
                // mora na borda do pedaco cru: aparar sem guardar
                // partia a palavra no meio na montagem.
                words += LyricWord(
                    text, start, start + wm.groupValues[2].toLong(),
                    spaceBefore = words.isNotEmpty() &&
                        (rawText.firstOrNull()?.isWhitespace() == true ||
                            previousRaw.lastOrNull()?.isWhitespace() == true)
                )
                previousRaw = rawText
            }
            val text = rest.replace(wordTag, "").trim()
            if (text.isEmpty() && words.isEmpty()) continue
            lines += LyricLine(
                timeMs = lineStart,
                text = text,
                words = words,
                endMs = lineStart + lineDuration
            )
        }
        return finishLines(lines)
    }

    // ---------- LRC, com palavra quando a fonte marca ----------

    /** LRC por linha e LRC estendido com <mm:ss.xx> antes de cada
     *  palavra. Linha vazia vira trecho instrumental, os pontinhos. */
    fun parseLrc(lrc: String): List<LyricLine>? {
        val stamp = Regex("""\[(\d+):(\d{2})(?:[.:](\d{1,3}))?]""")
        val wordStamp = Regex("""<(\d+):(\d{2})(?:[.:](\d{1,3}))?>""")
        fun stampMs(m: MatchResult): Long =
            m.groupValues[1].toLong() * 60000 + m.groupValues[2].toLong() * 1000 +
                m.groupValues[3].padEnd(3, '0').take(3).toLongOrNull().let { it ?: 0L }
        val lines = mutableListOf<LyricLine>()
        for (raw in lrc.lines()) {
            val stamps = stamp.findAll(raw).toList()
            if (stamps.isEmpty()) continue
            val rest = raw.substring(stamps.last().range.last + 1)
            val wordMatches = wordStamp.findAll(rest).toList()
            val words = mutableListOf<LyricWord>()
            if (wordMatches.isNotEmpty()) {
                var previousRaw = ""
                for ((index, wm) in wordMatches.withIndex()) {
                    val start = stampMs(wm)
                    val textEnd = wordMatches.getOrNull(index + 1)?.range?.first ?: rest.length
                    val rawText = rest.substring(wm.range.last + 1, textEnd)
                    val text = rawText.trim()
                    if (text.isEmpty()) continue
                    val end = wordMatches.getOrNull(index + 1)?.let { stampMs(it) }
                        ?: (start + 400)
                    // Mesmo cuidado do KRC: o espaco da borda do
                    // pedaco cru diz se comeca palavra nova ou se a
                    // silaba continua a anterior.
                    words += LyricWord(
                        text, start, end,
                        spaceBefore = words.isNotEmpty() &&
                            (rawText.firstOrNull()?.isWhitespace() == true ||
                                previousRaw.lastOrNull()?.isWhitespace() == true)
                    )
                    previousRaw = rawText
                }
            }
            val text = rest.replace(wordStamp, "").trim()
            for (s in stamps) {
                lines += LyricLine(stampMs(s), text, words)
            }
        }
        return finishLines(lines)
    }

    /** Ordena e tira linha repetida no mesmo tempo. Os pontinhos do
     *  instrumental sao decididos na tela, em withInterludes. */
    private fun finishLines(lines: List<LyricLine>): List<LyricLine>? {
        val sorted = lines
            .filter { it.text.isNotBlank() || it.words.isNotEmpty() || it.timeMs > 0 }
            .sortedBy { it.timeMs }
            .distinctBy { it.timeMs to it.text }
        return sorted.takeIf { list -> list.any { it.text.isNotBlank() } }
    }

    // ---------- cache com a fonte que entregou ----------

    private fun writeCache(result: LyricsResult): String {
        val root = JSONObject()
        root.put("fonte", result.sourceId)
        root.put("credito", result.credit)
        root.put("busca2", result.searches)
        val array = org.json.JSONArray()
        for (line in result.lines) {
            val item = JSONObject()
            item.put("t", line.timeMs)
            item.put("texto", line.text)
            item.put("fim", line.endMs)
            item.put("fundo", line.backing)
            val words = org.json.JSONArray()
            for (word in line.words) {
                words.put(
                    JSONObject()
                        .put("p", word.text)
                        .put("i", word.startMs)
                        .put("f", word.endMs)
                        .put("b", word.backing)
                        .put("e", word.spaceBefore)
                )
            }
            item.put("palavras", words)
            array.put(item)
        }
        root.put("linhas", array)
        return root.toString()
    }

    private fun readCache(file: File): LyricsResult? {
        return try {
            val root = JSONObject(file.readText())
            val array = root.optJSONArray("linhas") ?: return null
            val lines = mutableListOf<LyricLine>()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val words = mutableListOf<LyricWord>()
                val wordArray = item.optJSONArray("palavras")
                if (wordArray != null) {
                    for (j in 0 until wordArray.length()) {
                        val w = wordArray.optJSONObject(j) ?: continue
                        words += LyricWord(
                            w.optString("p"), w.optLong("i"),
                            w.optLong("f"), w.optBoolean("b"),
                            w.optBoolean("e", true)
                        )
                    }
                }
                lines += LyricLine(
                    item.optLong("t"), item.optString("texto"), words,
                    item.optBoolean("fundo"), item.optLong("fim")
                )
            }
            if (lines.isEmpty()) null else LyricsResult(
                lines, root.optString("fonte"), root.optString("credito"),
                searches = root.optInt("busca2")
            )
        } catch (_: Exception) { null }
    }

    /** Compatibilidade com o parser antigo por linha. */
    fun parse(lrc: String): List<LyricLine> = parseLrc(lrc) ?: emptyList()
}
