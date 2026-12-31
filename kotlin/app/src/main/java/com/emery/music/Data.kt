package com.emery.music

import android.content.ContentUris
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.runtime.Immutable
import androidx.documentfile.provider.DocumentFile
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.text.Normalizer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val genre: String,
    val year: Int,
    // Chave de ordem do disco: disco * 1000 + faixa, como o
    // MediaStore entrega. Album de varios discos ordena disco a
    // disco em todas as telas que ordenam por track, sem cada tela
    // precisar saber do disco. Disco e faixa separados ficam em
    // disc e trackNumber, para exibir e conferir sem desfazer a
    // conta. Antes o % 1000 jogava o disco fora e a faixa 1 do
    // disco 2 caia no meio do disco 1.
    val track: Int,
    val durationMs: Long,
    val uri: Uri,
    // Capa embutida extraida no modo pasta, guardada em arquivo.
    // No modo aparelho a capa vem do MediaStore pelo albumId.
    val artworkUri: Uri? = null,
    // Quando entrou na biblioteca, em segundos: DATE_ADDED do
    // MediaStore, ou a data do arquivo no modo pasta. Sustenta
    // as secoes de adicionadas recentemente e a ordenacao.
    val addedAt: Long = 0,
    // Artista do album: coletanea e participacao nao despedaçam o disco.
    val albumArtist: String = "",
    // Disco e faixa separados: disc 0 quando a tag nao diz, faixa
    // so o numero dentro do disco. Mostrar "disco 2" na tela do
    // album exige mexer nas telas, fora daqui; a ordem ja sai
    // certa pelo track combinado.
    val disc: Int = 0,
    val trackNumber: Int = 0,
) {
    // Chaves prontas, calculadas uma vez na leitura (thread de IO).
    // Antes normalize() com regex rodava em cada linha, busca e agrupamento.
    val albumKey: String = if (albumId > 0) "id:$albumId"
        else normalize(album) + "|" + normalize(albumArtist.ifBlank { artist })
    val searchKey: String = normalize("$title $artist $album")
    val artistKey: String = normalize(artist)
    val titleKey: String = normalize(title)
    val albumTitleKey: String = normalize(album)
    val albumArtUri: Uri?
        get() = artworkUri ?: if (albumId > 0) ContentUris.withAppendedId(
            Uri.parse("content://media/external/audio/albumart"), albumId
        ) else null
}

/** Bytes do Windows-1252 por caractere, para reconhecer texto
 *  UTF-8 que foi lido como Windows-1252 ou Latin-1 (mojibake):
 *  o apostrofo tipografico de "I'LL" vira tres caracteres. */
private val CP1252_BYTES: Map<Char, Int> = buildMap {
    for (b in 0x00..0x7F) put(b.toChar(), b)
    for (b in 0xA0..0xFF) put(b.toChar(), b)
    // Faixa 0x80-0x9F: no Windows-1252 sao pontuacao e simbolos,
    // no Latin-1 sao controles com o mesmo numero. Os dois jeitos
    // de quebrar a tag aparecem, entao os dois entram.
    val especiais = "€\u0081‚ƒ„…†‡ˆ‰Š‹Œ\u008DŽ\u008F\u0090‘’“”•–—˜™š›œ\u009DžŸ"
    especiais.forEachIndexed { i, c -> put(c, 0x80 + i) }
}

private val CP1252_CHARS: Map<Int, Char> =
    CP1252_BYTES.entries.associate { (c, b) -> b to c }

/** Repara mojibake de UTF-8 lido como Windows-1252/Latin-1.
 *  So troca sequencia que forma UTF-8 valido de verdade: byte
 *  inicial de 2, 3 ou 4 bytes seguido das continuacoes certas,
 *  decodificando para um caractere visivel. Titulo legitimo com
 *  acento, apostrofo, aspas tipograficas, coreano, japones ou
 *  simbolo nao forma essa sequencia e passa intacto. Roda ate
 *  tres vezes para o caso quebrado duas vezes. */
fun repairMojibake(text: String): String {
    var current = text
    repeat(3) {
        val repaired = repairMojibakeOnce(current)
        if (repaired == current) return current
        current = repaired
    }
    return current
}

private fun repairMojibakeOnce(text: String): String {
    if (text.none { (CP1252_BYTES[it] ?: 0) >= 0xC2 }) return text
    val out = StringBuilder(text.length)
    var i = 0
    while (i < text.length) {
        val lead = CP1252_BYTES[text[i]] ?: -1
        val size = when (lead) {
            in 0xC2..0xDF -> 2
            in 0xE0..0xEF -> 3
            in 0xF0..0xF4 -> 4
            else -> 0
        }
        var decoded: String? = null
        if (size > 0 && i + size <= text.length) {
            val bytes = ByteArray(size)
            var valid = true
            for (j in 0 until size) {
                val b = CP1252_BYTES[text[i + j]] ?: -1
                if (b < 0 || (j > 0 && b !in 0x80..0xBF)) {
                    valid = false
                    break
                }
                bytes[j] = b.toByte()
            }
            if (valid) {
                decoded = try {
                    val value = Charsets.UTF_8.newDecoder()
                        .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                        .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
                        .decode(java.nio.ByteBuffer.wrap(bytes)).toString()
                    val code = value.codePointAt(0)
                    // Controle, substituicao e uso privado nao sao
                    // titulo: sequencia assim nao e mojibake nosso.
                    if (value.codePointCount(0, value.length) == 1 &&
                        code >= 0x20 && code != 0x7F && code != 0xFFFD &&
                        code !in 0xE000..0xF8FF &&
                        value.toByteArray(Charsets.UTF_8).contentEquals(bytes)
                    ) value else null
                } catch (_: Exception) {
                    null
                }
            }
        }
        if (decoded != null) {
            out.append(decoded)
            i += size
        } else {
            out.append(text[i])
            i++
        }
    }
    return out.toString()
}

/** O texto como ele aparecia antes do reparo, para reconhecer
 *  chave reserva guardada com o titulo quebrado. */
internal fun asMojibake(text: String): String =
    text.toByteArray(Charsets.UTF_8)
        .map { CP1252_CHARS[it.toInt() and 0xFF] ?: '?' }
        .joinToString("")

fun cleanTitle(rawTitle: String, artist: String): String {
    val title = repairMojibake(rawTitle).trim()
    val separators = listOf(" - ", " – ", " — ")
    for (sep in separators) {
        val idx = title.indexOf(sep)
        if (idx > 0) {
            val prefix = title.substring(0, idx).trim()
            if (normalize(prefix) == normalize(artist)) {
                return title.substring(idx + sep.length).trim().ifEmpty { title }
            }
        }
    }
    return title
}

private val DIACRITICS = Regex("\\p{Mn}+")

fun normalize(text: String): String =
    Normalizer.normalize(repairMojibake(text).lowercase().trim(), Normalizer.Form.NFD)
        .replace(DIACRITICS, "")

/** normalize() como era antes do reparo, so para montar a chave
 *  reserva antiga e casar registro guardado com titulo quebrado. */
internal fun normalizeLegacy(text: String): String =
    Normalizer.normalize(text.lowercase().trim(), Normalizer.Form.NFD)
        .replace(DIACRITICS, "")

/** Id estavel do modo pasta, derivado da URI do documento, sempre
 *  negativo para nunca colidir com id do MediaStore. Antes o id era
 *  a posicao na listagem: adicionar uma musica mudava todos os ids e
 *  embaralhava favoritas, playlists e recentes. */
fun stableFolderId(uri: Uri): Long {
    var hash = -3750763034362895579L // FNV-1a 64
    for (byte in uri.toString().toByteArray(Charsets.UTF_8)) {
        hash = hash xor (byte.toLong() and 0xFF)
        hash *= 1099511628211L
    }
    return -(hash and Long.MAX_VALUE) - 1
}

private fun shortHash(text: String): String =
    MessageDigest.getInstance("SHA-256").digest(text.toByteArray())
        .joinToString("") { "%02x".format(it) }.take(24)

private val QUEUE_PREF_KEYS = listOf(
    "retomar-fila", "retomar-fila-chaves",
    "retomar-fila-origem", "retomar-fila-origem-chaves"
)

/** Chaves da fila que ainda precisam migrar: as que estao no
 *  arquivo principal e ainda nao estao no arquivo da fila.
 *  Chave que ja esta no arquivo novo nunca e sobrescrita. */
internal fun queueMigrationKeys(mainKeys: Set<String>, queueKeys: Set<String>): List<String> =
    QUEUE_PREF_KEYS.filter { it in mainKeys && it !in queueKeys }

/** A fila mora em arquivo proprio: o Android regrava o arquivo de
 *  preferencias inteiro a cada mudanca, e a posicao da musica e
 *  salva o tempo todo. Na primeira leitura traz o que estava no
 *  arquivo principal, so o que ainda nao esta no arquivo novo:
 *  apagar as chaves antigas e assincrono, e se o aplicativo for
 *  morto antes de a limpeza chegar ao disco, a abertura seguinte
 *  nao pode copiar a fila antiga por cima da nova. */
@Synchronized
internal fun queuePrefs(context: Context): SharedPreferences {
    val queue = context.getSharedPreferences("emery-fila", Context.MODE_PRIVATE)
    val main = context.getSharedPreferences("emery", Context.MODE_PRIVATE)
    val old = QUEUE_PREF_KEYS.filter { main.contains(it) }
    val missing = queueMigrationKeys(
        old.toSet(),
        QUEUE_PREF_KEYS.filter { queue.contains(it) }.toSet()
    )
    if (missing.isNotEmpty()) {
        val editor = queue.edit()
        for (key in missing) editor.putString(key, main.getString(key, null))
        // So apaga do principal depois que a copia estiver no disco.
        if (!editor.commit()) return queue
    }
    if (old.isNotEmpty()) {
        val cleanup = main.edit()
        for (key in old) cleanup.remove(key)
        cleanup.apply()
    }
    return queue
}

/** Uma thread so: as gravacoes da fila saem na ordem pedida. */
internal val queueSaver: ExecutorService = Executors.newSingleThreadExecutor()

/** Migracao unica dos ids antigos do modo pasta, que eram a posicao
 *  na listagem, para os ids estaveis. A ordem antiga e a mesma ordem
 *  de caminhada da pasta, reconstruida na primeira leitura apos a
 *  atualizacao. Favoritas, playlists, recentes e a fila de retomar
 *  sao remapeados; ids do MediaStore, positivos, nao sao tocados. */
private fun migrateFolderIds(context: Context, oldToNew: Map<Long, Long>) {
    if (oldToNew.isEmpty()) return
    val prefs = context.getSharedPreferences("emery", Context.MODE_PRIVATE)
    if (prefs.getBoolean("pasta-ids-v2", false)) return
    fun mapId(id: Long): Long = oldToNew[id] ?: id
    val editor = prefs.edit()
    prefs.getStringSet("favoritos", null)?.let { favorites ->
        editor.putStringSet(
            "favoritos",
            favorites.mapNotNull { it.toLongOrNull() }.map { mapId(it).toString() }.toSet()
        )
    }
    try {
        val playlists = JSONArray(prefs.getString("playlists-v1", "[]") ?: "[]")
        for (i in 0 until playlists.length()) {
            val playlist = playlists.getJSONObject(i)
            val ids = playlist.optJSONArray("musicas") ?: JSONArray()
            val mapped = JSONArray()
            for (j in 0 until ids.length()) mapped.put(mapId(ids.getLong(j)))
            playlist.put("musicas", mapped)
        }
        editor.putString("playlists-v1", playlists.toString())
    } catch (_: Exception) {}
    prefs.getString("recentes-v1", null)?.let { recents ->
        editor.putString(
            "recentes-v1",
            recents.split(",").mapNotNull { it.toLongOrNull() }
                .map { mapId(it) }.joinToString(",")
        )
    }
    val queueStore = queuePrefs(context)
    queueStore.getString("retomar-fila", null)?.let { queue ->
        queueStore.edit().putString(
            "retomar-fila",
            queue.split(",").mapNotNull { it.toLongOrNull() }
                .map { mapId(it) }.joinToString(",")
        ).apply()
    }
    if (prefs.contains("retomar-musica")) {
        editor.putLong("retomar-musica", mapId(prefs.getLong("retomar-musica", Long.MIN_VALUE)))
    }
    editor.putBoolean("pasta-ids-v2", true).apply()
}

object Library {

    fun loadFromMediaStore(context: Context): List<Song> {
        val songs = mutableListOf<Song>()
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }
        val projection = mutableListOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.YEAR,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
        )
        if (Build.VERSION.SDK_INT >= 30) {
            projection += MediaStore.Audio.Media.GENRE
            projection += "album_artist"
        }
        // Sem corte de 10 segundos: interludio e introducao curta
        // sao musica da biblioteca e sumiam da lista, enquanto no
        // modo pasta apareciam. IS_MUSIC ja separa toque e aviso.
        // Duracao zero ou negativa e registro quebrado, fica fora.
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} > 0"
        try {
            context.contentResolver.query(
                collection, projection.toTypedArray(), selection, null,
                "${MediaStore.Audio.Media.ARTIST} ASC, ${MediaStore.Audio.Media.ALBUM} ASC, ${MediaStore.Audio.Media.TRACK} ASC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val yearCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)
                val trackCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val genreCol = cursor.getColumnIndex(MediaStore.Audio.Media.GENRE)
                val albumArtistCol = cursor.getColumnIndex("album_artist")
                val addedCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    // TRACK do MediaStore vem disco * 1000 + faixa.
                    val rawTrack = cursor.getInt(trackCol).coerceAtLeast(0)
                    val artist = cursor.getString(artistCol)?.let { repairMojibake(it) }?.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "Artista desconhecido"
                    val rawTitle = cursor.getString(titleCol)?.takeIf { it.isNotBlank() } ?: "Sem título"
                    songs += Song(
                        id = id,
                        title = cleanTitle(rawTitle, artist),
                        artist = artist,
                        album = cursor.getString(albumCol)?.let { repairMojibake(it) }?.takeIf { it.isNotBlank() } ?: "Álbum desconhecido",
                        albumId = cursor.getLong(albumIdCol),
                        genre = (if (genreCol >= 0) cursor.getString(genreCol) else null)
                            ?.let { repairMojibake(it) }?.takeIf { it.isNotBlank() } ?: "Gênero desconhecido",
                        year = cursor.getInt(yearCol),
                        track = rawTrack,
                        durationMs = cursor.getLong(durationCol),
                        uri = ContentUris.withAppendedId(collection, id),
                        addedAt = if (addedCol >= 0) cursor.getLong(addedCol) else 0,
                        albumArtist = (if (albumArtistCol >= 0) cursor.getString(albumArtistCol) else null)
                            ?.let { repairMojibake(it) }?.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "",
                        disc = rawTrack / 1000,
                        trackNumber = rawTrack % 1000,
                    )
                }
            }
        } catch (_: Exception) {
            // Permissão negada ou provedor indisponível: a tela oferece tentar de novo e pasta.
        }
        return songs
    }

    fun loadFromFolder(context: Context, treeUri: Uri): List<Song> {
        val root = DocumentFile.fromTreeUri(context, treeUri) ?: return emptyList()
        val files = mutableListOf<DocumentFile>()
        fun walk(dir: DocumentFile, depth: Int) {
            if (depth > 8) return
            for (child in dir.listFiles()) {
                if (child.isDirectory) walk(child, depth + 1)
                else {
                    val name = child.name?.lowercase() ?: continue
                    // .aac entra: arquivo AAC solto toca no aparelho
                    // e aparecia no modo aparelho, mas sumia no modo
                    // pasta por nao estar na lista.
                    if (name.endsWith(".mp3") || name.endsWith(".flac") || name.endsWith(".m4a") ||
                        name.endsWith(".aac") || name.endsWith(".ogg") ||
                        name.endsWith(".opus") || name.endsWith(".wav")
                    ) files += child
                }
            }
        }
        walk(root, 0)
        val songs = mutableListOf<Song>()
        val oldToNew = mutableMapOf<Long, Long>()
        // Capa embutida uma vez por album, em cache de arquivo: antes
        // albumId = 0 deixava a biblioteca da pasta inteira sem capa.
        val coverDir = CacheStore.dir(context, "capas-pasta")
        val covers = mutableMapOf<String, Uri?>()
        val coversConfirmedNone = mutableSetOf<String>()
        // Cache das tags: reler todas com MediaMetadataRetriever a
        // cada abertura era o custo do modo pasta. Vale enquanto o
        // arquivo nao muda de tamanho nem de data; mudou, relê so ele.
        val tagsFile = File(CacheStore.dir(context, "pasta-tags"), "tags-v1.json")
        val tagsCache = try {
            if (tagsFile.exists()) JSONObject(tagsFile.readText()) else JSONObject()
        } catch (_: Exception) { JSONObject() }
        var tagsDirty = false
        // Grava a capa embutida sem deixar arquivo pela metade e
        // sem guardar JPEG gigante inteiro no cache: acima de
        // 4 MB decodifica amostrado ate 1200px e recomprime, que
        // e mais do que a tela mostra. PNG fica como veio, para
        // nao perder transparencia virando JPEG.
        fun writeCover(coverFile: File, bytes: ByteArray): Boolean {
            if (bytes.size > 4 * 1024 * 1024) {
                try {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                    if (bounds.outMimeType == "image/jpeg" &&
                        maxOf(bounds.outWidth, bounds.outHeight) > 1200
                    ) {
                        var sample = 1
                        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1200) sample *= 2
                        val bitmap = BitmapFactory.decodeByteArray(
                            bytes, 0, bytes.size,
                            BitmapFactory.Options().apply { inSampleSize = sample }
                        )
                        if (bitmap != null) {
                            val scale = 1200f / maxOf(bitmap.width, bitmap.height)
                            val out = if (scale < 1f) Bitmap.createScaledBitmap(
                                bitmap,
                                (bitmap.width * scale).toInt().coerceAtLeast(1),
                                (bitmap.height * scale).toInt().coerceAtLeast(1),
                                true
                            ) else bitmap
                            val buffer = ByteArrayOutputStream()
                            out.compress(Bitmap.CompressFormat.JPEG, 92, buffer)
                            if (out !== bitmap) out.recycle()
                            bitmap.recycle()
                            return CacheStore.writeAtomically(coverFile, buffer.toByteArray())
                        }
                    }
                } catch (_: Exception) {}
            }
            return CacheStore.writeAtomically(coverFile, bytes)
        }
        // Extrai a capa do arquivo para o cache, uma vez por album
        // nesta leitura. O segundo valor diz se confirmou que nao
        // ha capa embutida: erro de leitura nao vira "sem capa"
        // para sempre, tenta de novo na proxima abertura.
        fun extractCover(
            retriever: MediaMetadataRetriever, coverKey: String
        ): Pair<Uri?, Boolean> {
            if (covers.containsKey(coverKey)) {
                return covers[coverKey] to (coverKey in coversConfirmedNone)
            }
            val coverFile = File(coverDir, shortHash(coverKey) + ".jpg")
            var confirmedNone = false
            val uri = try {
                if (!coverFile.exists() || coverFile.length() == 0L) {
                    val bytes = retriever.embeddedPicture
                    if (bytes == null || bytes.isEmpty()) {
                        confirmedNone = true
                    } else {
                        writeCover(coverFile, bytes)
                    }
                }
                if (coverFile.exists() && coverFile.length() > 0) {
                    CacheStore.touch(coverFile)
                    Uri.fromFile(coverFile)
                } else null
            } catch (_: Exception) { null }
            covers[coverKey] = uri
            if (confirmedNone) coversConfirmedNone += coverKey
            return uri to confirmedNone
        }
        for ((index, file) in files.withIndex()) {
            val stableId = stableFolderId(file.uri)
            oldToNew[-(index + 1).toLong()] = stableId
            val cacheKey = shortHash(file.uri.toString())
            // Entrada antiga sem disco e relida uma vez: sem isso
            // album de varios discos da pasta continuava sem disco
            // ate o arquivo mudar.
            val hit = tagsCache.optJSONObject(cacheKey)?.takeIf {
                it.optLong("tam") == file.length() &&
                    it.optLong("data") == file.lastModified() &&
                    it.has("disco")
            }
            if (hit != null) {
                // Cache gravado antes do reparo guarda o titulo
                // quebrado: repara na leitura e regrava reparado.
                val artist = repairMojibake(hit.optString("artista", "Artista desconhecido"))
                val album = repairMojibake(hit.optString("album", "Álbum desconhecido"))
                val albumArtist = repairMojibake(hit.optString("artistaAlbum"))
                val cachedTitle = repairMojibake(hit.optString("titulo", "Sem título"))
                val cachedGenre = repairMojibake(hit.optString("genero", "Gênero desconhecido"))
                if (artist != hit.optString("artista") || album != hit.optString("album") ||
                    albumArtist != hit.optString("artistaAlbum") ||
                    cachedTitle != hit.optString("titulo") ||
                    cachedGenre != hit.optString("genero")
                ) {
                    hit.put("artista", artist)
                    hit.put("album", album)
                    hit.put("artistaAlbum", albumArtist)
                    hit.put("titulo", cachedTitle)
                    hit.put("genero", cachedGenre)
                    tagsDirty = true
                }
                val coverKey = normalize(album) +
                    "|" + normalize(albumArtist.ifBlank { artist })
                val coverName = hit.optString("capa")
                val coverFile = if (coverName.isNotBlank()) File(coverDir, coverName) else null
                // Capa que a poda do cache apagou e reextraida do
                // arquivo: antes o cache de tags apontava para um
                // arquivo que nao existia mais e o album ficava sem
                // capa para sempre. Album confirmado sem capa
                // embutida nao tenta de novo a cada abertura.
                val artworkUri = when {
                    covers.containsKey(coverKey) -> covers[coverKey]
                    coverFile != null && coverFile.exists() && coverFile.length() > 0 -> {
                        CacheStore.touch(coverFile)
                        Uri.fromFile(coverFile).also { covers[coverKey] = it }
                    }
                    hit.optBoolean("semCapa") -> null.also { covers[coverKey] = null }
                    else -> {
                        val retriever = MediaMetadataRetriever()
                        try {
                            retriever.setDataSource(context, file.uri)
                            val (uri, confirmedNone) = extractCover(retriever, coverKey)
                            hit.put("capa", uri?.path?.substringAfterLast('/') ?: "")
                            hit.put("semCapa", confirmedNone)
                            tagsDirty = true
                            uri
                        } catch (_: Exception) {
                            null
                        } finally {
                            try { retriever.release() } catch (_: Exception) {}
                        }
                    }
                }
                val disc = hit.optInt("disco").coerceAtLeast(0)
                val trackNumber = hit.optInt("faixaNumero", hit.optInt("faixa") % 1000)
                    .coerceAtLeast(0)
                songs += Song(
                    id = stableId,
                    title = cachedTitle,
                    artist = artist,
                    album = album,
                    albumId = 0,
                    genre = cachedGenre,
                    year = hit.optInt("ano"),
                    track = disc * 1000 + trackNumber,
                    durationMs = hit.optLong("duracao"),
                    uri = file.uri,
                    artworkUri = artworkUri,
                    addedAt = file.lastModified() / 1000,
                    albumArtist = albumArtist,
                    disc = disc,
                    trackNumber = trackNumber,
                )
                continue
            }
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, file.uri)
                val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    ?.let { repairMojibake(it) }?.takeIf { it.isNotBlank() } ?: "Artista desconhecido"
                val rawTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                    ?.takeIf { it.isNotBlank() }
                    ?: file.name?.substringBeforeLast('.') ?: "Sem título"
                val albumArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)
                    ?.let { repairMojibake(it) }?.takeIf { it.isNotBlank() } ?: ""
                val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                    ?.let { repairMojibake(it) }?.takeIf { it.isNotBlank() } ?: "Álbum desconhecido"
                val coverKey = normalize(album) + "|" + normalize(albumArtist.ifBlank { artist })
                val (artworkUri, coverConfirmedNone) = extractCover(retriever, coverKey)
                // Disco e faixa vem separados nas tags da pasta:
                // "2/3" e disco 2 de 3, faixa "1/12" e faixa 1.
                val disc = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DISC_NUMBER)
                    ?.substringBefore('/')?.filter { it.isDigit() }?.toIntOrNull()
                    ?.coerceAtLeast(0) ?: 0
                val trackNumber = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER)
                    ?.substringBefore('/')?.filter { it.isDigit() }?.toIntOrNull()
                    ?.coerceAtLeast(0) ?: 0
                val song = Song(
                    id = stableId,
                    title = cleanTitle(rawTitle, artist),
                    artist = artist,
                    album = album,
                    albumId = 0,
                    genre = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)
                        ?.let { repairMojibake(it) }?.takeIf { it.isNotBlank() } ?: "Gênero desconhecido",
                    year = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_YEAR)
                        ?.filter { it.isDigit() }?.take(4)?.toIntOrNull() ?: 0,
                    track = disc * 1000 + trackNumber,
                    durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull() ?: 0,
                    uri = file.uri,
                    artworkUri = artworkUri,
                    addedAt = file.lastModified() / 1000,
                    albumArtist = albumArtist,
                    disc = disc,
                    trackNumber = trackNumber,
                )
                songs += song
                tagsCache.put(cacheKey, JSONObject().apply {
                    put("tam", file.length())
                    put("data", file.lastModified())
                    put("titulo", song.title)
                    put("artista", song.artist)
                    put("artistaAlbum", song.albumArtist)
                    put("album", song.album)
                    put("genero", song.genre)
                    put("ano", song.year)
                    put("faixa", song.track)
                    put("disco", song.disc)
                    put("faixaNumero", song.trackNumber)
                    put("duracao", song.durationMs)
                    put("capa", artworkUri?.path?.substringAfterLast('/') ?: "")
                    put("semCapa", coverConfirmedNone)
                })
                tagsDirty = true
            } catch (_: Exception) {
            } finally {
                try { retriever.release() } catch (_: Exception) {}
            }
        }
        if (tagsDirty) {
            CacheStore.writeTextAtomically(tagsFile, tagsCache.toString())
        }
        migrateFolderIds(context, oldToNew)
        CacheStore.prune(context)
        return songs.sortedWith(
            compareBy(
                { normalize(it.artist) }, { normalize(it.album) },
                { it.disc }, { it.trackNumber }, { it.titleKey }
            )
        )
    }
}

fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

fun formatTotalDuration(ms: Long): String {
    val totalMinutes = ms / 60000
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "$hours h $minutes min" else "$minutes min"
}
