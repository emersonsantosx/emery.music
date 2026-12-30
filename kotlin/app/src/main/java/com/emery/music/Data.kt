package com.emery.music

import android.content.ContentUris
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.runtime.Immutable
import androidx.documentfile.provider.DocumentFile
import java.io.File
import java.security.MessageDigest
import java.text.Normalizer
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

fun cleanTitle(rawTitle: String, artist: String): String {
    val title = rawTitle.trim()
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
    prefs.getString("retomar-fila", null)?.let { queue ->
        editor.putString(
            "retomar-fila",
            queue.split(",").mapNotNull { it.toLongOrNull() }
                .map { mapId(it) }.joinToString(",")
        )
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
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} > 10000"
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
                    val artist = cursor.getString(artistCol)?.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "Artista desconhecido"
                    val rawTitle = cursor.getString(titleCol)?.takeIf { it.isNotBlank() } ?: "Sem título"
                    songs += Song(
                        id = id,
                        title = cleanTitle(rawTitle, artist),
                        artist = artist,
                        album = cursor.getString(albumCol)?.takeIf { it.isNotBlank() } ?: "Álbum desconhecido",
                        albumId = cursor.getLong(albumIdCol),
                        genre = (if (genreCol >= 0) cursor.getString(genreCol) else null)
                            ?.takeIf { it.isNotBlank() } ?: "Gênero desconhecido",
                        year = cursor.getInt(yearCol),
                        track = cursor.getInt(trackCol) % 1000,
                        durationMs = cursor.getLong(durationCol),
                        uri = ContentUris.withAppendedId(collection, id),
                        addedAt = if (addedCol >= 0) cursor.getLong(addedCol) else 0,
                        albumArtist = (if (albumArtistCol >= 0) cursor.getString(albumArtistCol) else null)
                            ?.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "",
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
                    if (name.endsWith(".mp3") || name.endsWith(".flac") || name.endsWith(".m4a") ||
                        name.endsWith(".ogg") || name.endsWith(".opus") || name.endsWith(".wav")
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
        // Cache das tags: reler todas com MediaMetadataRetriever a
        // cada abertura era o custo do modo pasta. Vale enquanto o
        // arquivo nao muda de tamanho nem de data; mudou, relê so ele.
        val tagsFile = File(CacheStore.dir(context, "pasta-tags"), "tags-v1.json")
        val tagsCache = try {
            if (tagsFile.exists()) JSONObject(tagsFile.readText()) else JSONObject()
        } catch (_: Exception) { JSONObject() }
        var tagsDirty = false
        for ((index, file) in files.withIndex()) {
            val stableId = stableFolderId(file.uri)
            oldToNew[-(index + 1).toLong()] = stableId
            val cacheKey = shortHash(file.uri.toString())
            val hit = tagsCache.optJSONObject(cacheKey)?.takeIf {
                it.optLong("tam") == file.length() &&
                    it.optLong("data") == file.lastModified()
            }
            if (hit != null) {
                val coverName = hit.optString("capa")
                val coverFile = if (coverName.isNotBlank()) File(coverDir, coverName) else null
                songs += Song(
                    id = stableId,
                    title = hit.optString("titulo", "Sem título"),
                    artist = hit.optString("artista", "Artista desconhecido"),
                    album = hit.optString("album", "Álbum desconhecido"),
                    albumId = 0,
                    genre = hit.optString("genero", "Gênero desconhecido"),
                    year = hit.optInt("ano"),
                    track = hit.optInt("faixa"),
                    durationMs = hit.optLong("duracao"),
                    uri = file.uri,
                    artworkUri = coverFile?.takeIf { it.exists() && it.length() > 0 }
                        ?.let { CacheStore.touch(it); Uri.fromFile(it) },
                    addedAt = file.lastModified() / 1000,
                    albumArtist = hit.optString("artistaAlbum"),
                )
                continue
            }
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, file.uri)
                val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    ?.takeIf { it.isNotBlank() } ?: "Artista desconhecido"
                val rawTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                    ?.takeIf { it.isNotBlank() }
                    ?: file.name?.substringBeforeLast('.') ?: "Sem título"
                val albumArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)
                    ?.takeIf { it.isNotBlank() } ?: ""
                val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                    ?.takeIf { it.isNotBlank() } ?: "Álbum desconhecido"
                val coverKey = normalize(album) + "|" + normalize(albumArtist.ifBlank { artist })
                val artworkUri = if (covers.containsKey(coverKey)) {
                    covers[coverKey]
                } else {
                    val coverFile = File(coverDir, shortHash(coverKey) + ".jpg")
                    val uri = try {
                        if (!coverFile.exists() || coverFile.length() == 0L) {
                            retriever.embeddedPicture?.let { bytes ->
                                coverFile.writeBytes(bytes)
                            }
                        }
                        if (coverFile.exists() && coverFile.length() > 0) {
                            CacheStore.touch(coverFile)
                            Uri.fromFile(coverFile)
                        } else null
                    } catch (_: Exception) { null }
                    covers[coverKey] = uri
                    uri
                }
                val song = Song(
                    id = stableId,
                    title = cleanTitle(rawTitle, artist),
                    artist = artist,
                    album = album,
                    albumId = 0,
                    genre = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)
                        ?.takeIf { it.isNotBlank() } ?: "Gênero desconhecido",
                    year = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_YEAR)
                        ?.filter { it.isDigit() }?.take(4)?.toIntOrNull() ?: 0,
                    track = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER)
                        ?.substringBefore('/')?.filter { it.isDigit() }?.toIntOrNull() ?: 0,
                    durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull() ?: 0,
                    uri = file.uri,
                    artworkUri = artworkUri,
                    addedAt = file.lastModified() / 1000,
                    albumArtist = albumArtist,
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
                    put("duracao", song.durationMs)
                    put("capa", artworkUri?.path?.substringAfterLast('/') ?: "")
                })
                tagsDirty = true
            } catch (_: Exception) {
            } finally {
                try { retriever.release() } catch (_: Exception) {}
            }
        }
        if (tagsDirty) {
            try { tagsFile.writeText(tagsCache.toString()) } catch (_: Exception) {}
        }
        migrateFolderIds(context, oldToNew)
        CacheStore.prune(context)
        return songs.sortedWith(compareBy({ normalize(it.artist) }, { normalize(it.album) }, { it.track }))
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
