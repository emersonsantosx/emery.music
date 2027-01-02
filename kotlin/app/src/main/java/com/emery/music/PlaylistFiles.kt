package com.emery.music

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns

/** Caminho de cada musica no armazenamento, como os outros apps
 *  escrevem nas playlists. Serve para o aparelho e o modo pasta. */
internal fun songPaths(context: Context, songs: List<Song>): Map<Long, String> {
    val media = HashMap<Long, String>()
    if (songs.any { it.uri.authority == MediaStore.AUTHORITY }) {
        try {
            @Suppress("DEPRECATION")
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.DATA),
                null, null, null
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    cursor.getString(1)?.let { media[cursor.getLong(0)] = it }
                }
            }
        } catch (_: Exception) {
        }
    }
    return songs.associate { song ->
        val path = if (song.uri.authority == MediaStore.AUTHORITY) {
            media[song.uri.lastPathSegment?.toLongOrNull()]
        } else try {
            val id = DocumentsContract.getDocumentId(song.uri)
            val volume = id.substringBefore(':')
            val root = if (volume == "primary") "/storage/emulated/0" else "/storage/$volume"
            if (':' in id) "$root/${id.substringAfter(':')}" else null
        } catch (_: Exception) {
            null
        }
        song.id to (path ?: "")
    }
}

internal fun writePlaylist(context: Context, uri: Uri, name: String, songs: List<Song>): Boolean = try {
    val paths = songPaths(context, songs)
    val entries = songs.map {
        val label = "${it.artist} - ${it.title}"
        M3uEntry(paths[it.id].orEmpty().ifEmpty { "$label.mp3" }, label, it.durationMs / 1000)
    }
    context.contentResolver.openOutputStream(uri, "wt")?.use {
        it.write(encodeM3u(name, entries).toByteArray())
        true
    } ?: false
} catch (_: Exception) { false }

/** Playlists lidas, quantas musicas foram achadas e o total. */
internal class PlaylistImport(
    val playlists: List<UserPlaylist>,
    val found: Int,
    val total: Int,
    val invalid: Int
)

internal fun readPlaylists(context: Context, uris: List<Uri>, songs: List<Song>): PlaylistImport {
    val paths = songPaths(context, songs)
    val known = songs.map { M3uSong(it.id, it.title, it.artist, paths[it.id].orEmpty()) }
    val byId = songs.associateBy { it.id }
    val playlists = mutableListOf<UserPlaylist>()
    var found = 0
    var total = 0
    var invalid = 0
    uris.forEach { uri ->
        val file = try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                // Playlist e texto pequeno: um arquivo enorme e engano.
                val buffer = ByteArray(2_000_001)
                var size = 0
                while (size < buffer.size) {
                    val read = input.read(buffer, size, buffer.size - size)
                    if (read < 0) break
                    size += read
                }
                if (size == buffer.size) null
                else parseM3u(decodeM3uBytes(buffer.copyOf(size)), fileName(context, uri))
            }
        } catch (_: Exception) { null }
        if (file == null) {
            invalid++
            return@forEach
        }
        val matches = matchM3u(file.entries, known)
        total += matches.size
        found += matches.count { it != null }
        val list = matches.filterNotNull().distinct().mapNotNull { byId[it] }
        if (list.isNotEmpty()) {
            playlists += UserPlaylist(
                0L, file.name.take(60), list.map { it.id }, list.map { songReserveKey(it) }
            )
        }
    }
    return PlaylistImport(playlists, found, total, invalid)
}

private fun fileName(context: Context, uri: Uri): String {
    val name = try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { if (it.moveToFirst()) it.getString(0) else null }
    } catch (_: Exception) { null }
    return name?.substringBeforeLast('.')?.ifBlank { null } ?: "Playlist importada"
}
