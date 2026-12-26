package com.emery.music

import android.content.ContentUris
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.runtime.Immutable
import androidx.documentfile.provider.DocumentFile
import java.text.Normalizer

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
) {
    // Chaves prontas, calculadas uma vez na leitura (thread de IO).
    // Antes normalize() com regex rodava em cada linha, busca e agrupamento.
    val albumKey: String = normalize(album) + "|" + normalize(artist)
    val searchKey: String = normalize("$title $artist $album")
    val artistKey: String = normalize(artist)
    val albumArtUri: Uri?
        get() = if (albumId > 0) ContentUris.withAppendedId(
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
        )
        if (Build.VERSION.SDK_INT >= 30) projection += MediaStore.Audio.Media.GENRE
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
        for ((index, file) in files.withIndex()) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, file.uri)
                val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    ?.takeIf { it.isNotBlank() } ?: "Artista desconhecido"
                val rawTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                    ?.takeIf { it.isNotBlank() }
                    ?: file.name?.substringBeforeLast('.') ?: "Sem título"
                songs += Song(
                    id = -(index + 1).toLong(),
                    title = cleanTitle(rawTitle, artist),
                    artist = artist,
                    album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                        ?.takeIf { it.isNotBlank() } ?: "Álbum desconhecido",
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
                )
            } catch (_: Exception) {
            } finally {
                try { retriever.release() } catch (_: Exception) {}
            }
        }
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
