package com.emery.music

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateMapOf
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Ajuste de sincronia da letra, por musica. Positivo adianta a
 *  letra, negativo atrasa. Estado observavel: a letra aberta muda
 *  na hora. */
internal object LyricOffsets {
    private const val KEY = "letra-ajustes-v1"
    const val LIMIT_MS = 15_000L
    private val values = mutableStateMapOf<String, Long>()
    private var loaded = false

    private fun load(context: Context) {
        if (loaded) return
        loaded = true
        try {
            val prefs = context.getSharedPreferences("emery", Context.MODE_PRIVATE)
            val obj = JSONObject(prefs.getString(KEY, "{}") ?: "{}")
            for (key in obj.keys()) values[key] = obj.optLong(key, 0L)
        } catch (_: Exception) {}
    }

    fun get(context: Context, key: String, legacyKey: String? = null): Long {
        load(context)
        // Ajuste guardado na chave antiga de titulo quebrado
        // continua valendo depois do reparo.
        return values[key] ?: legacyKey?.let { values[it] } ?: 0L
    }

    fun set(context: Context, key: String, offsetMs: Long, legacyKey: String? = null) {
        load(context)
        val value = offsetMs.coerceIn(-LIMIT_MS, LIMIT_MS)
        if (legacyKey != null) values.remove(legacyKey)
        if (value == 0L) values.remove(key) else values[key] = value
        save(context)
    }

    fun all(context: Context): Map<String, Long> {
        load(context)
        return values.toMap()
    }

    /** Da copia restaurada so entra o que ainda nao tem ajuste. */
    fun merge(context: Context, other: Map<String, Long>) {
        load(context)
        for ((key, value) in other) {
            if (value != 0L && key !in values) {
                values[key] = value.coerceIn(-LIMIT_MS, LIMIT_MS)
            }
        }
        save(context)
    }

    private fun save(context: Context) {
        val obj = JSONObject()
        values.forEach { (key, value) -> obj.put(key, value) }
        context.getSharedPreferences("emery", Context.MODE_PRIVATE)
            .edit().putString(KEY, obj.toString()).apply()
    }
}

// Retomar pelo fone ou pelo carro com o aplicativo fechado: o
// servico nao tem a biblioteca, entao a fila fica guardada ja
// pronta, com endereco e dados de cada musica. Chamar na
// queueSaver.

private fun queueItemsFile(context: Context) = File(context.filesDir, "fila-itens.json")

internal fun hasQueueItems(context: Context): Boolean = queueItemsFile(context).exists()

internal fun saveQueueItems(context: Context, queue: List<Song>) {
    try {
        val arr = JSONArray()
        queue.forEach { song ->
            arr.put(
                JSONObject().put("id", song.id).put("uri", song.uri.toString())
                    .put("titulo", song.title).put("artista", song.artist)
                    .put("album", song.album)
                    .put("capa", song.albumArtUri?.toString() ?: "")
                    .put("faixa", song.track)
            )
        }
        val target = queueItemsFile(context)
        val temp = File(target.path + ".tmp")
        temp.writeText(arr.toString())
        temp.renameTo(target)
    } catch (_: Exception) {}
}

private fun queueItem(
    id: Long, uri: Uri, title: String, artist: String, album: String, art: Uri?,
    track: Int = 0
): MediaItem = MediaItem.Builder()
    .setMediaId(id.toString())
    .setUri(uri)
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setTrackNumber(track)
            .setArtworkUri(art)
            .build()
    )
    .build()

/** A fila guardada, na ordem em que estava tocando. */
internal fun loadQueueItems(context: Context): List<MediaItem> {
    try {
        val file = queueItemsFile(context)
        if (file.exists()) {
            val arr = JSONArray(file.readText())
            return (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val art = o.optString("capa")
                queueItem(
                    o.getLong("id"), Uri.parse(o.getString("uri")),
                    repairMojibake(o.optString("titulo")), repairMojibake(o.optString("artista")),
                    repairMojibake(o.optString("album")),
                    if (art.isEmpty()) null else Uri.parse(art),
                    o.optInt("faixa")
                )
            }
        }
    } catch (_: Exception) {}
    // Fila guardada por versao anterior, so com os ids: le a
    // biblioteca uma vez para montar os itens.
    val ids = queuePrefs(context).getString("retomar-fila", "")?.split(",")
        ?.mapNotNull { it.toLongOrNull() } ?: emptyList()
    if (ids.isEmpty()) return emptyList()
    val folder = context.getSharedPreferences("emery", Context.MODE_PRIVATE)
        .getString("pasta", null)
    val songs = if (folder == null) {
        Library.loadFromMediaStore(context)
    } else {
        Library.loadFromFolder(context, Uri.parse(folder))
    }
    val byId = songs.associateBy { it.id }
    return ids.mapNotNull { byId[it] }.map {
        queueItem(it.id, it.uri, it.title, it.artist, it.album, it.albumArtUri)
    }
}

// Copia de seguranca de playlists, favoritas, letras e ajustes.
// As musicas sao reconhecidas pela chave titulo/artista/album,
// entao a copia vale em outro aparelho.

internal data class BackupData(
    val favoriteKeys: Set<String>,
    val favoriteDates: Map<String, Long>,
    val playlists: List<UserPlaylist>,
    val lyricOffsets: Map<String, Long>,
    // Nome e ajuste codificado. Copia antiga nao tem.
    val eqPresets: List<Pair<String, String>> = emptyList(),
    // Aparencia, reproducao, letras e o som de cada aparelho.
    val settings: Map<String, Any> = emptyMap(),
    // Mais tocadas, por chave da musica.
    val playCounts: Map<String, PlayCount> = emptyMap()
)

internal fun encodeBackup(data: BackupData): String {
    val dates = JSONObject()
    data.favoriteDates.forEach { (key, date) -> dates.put(key, date) }
    val offsets = JSONObject()
    data.lyricOffsets.forEach { (key, value) -> offsets.put(key, value) }
    val playlists = JSONArray()
    data.playlists.forEach { pl ->
        playlists.put(
            JSONObject().put("nome", pl.name)
                .put("musicas", JSONArray(pl.songIds))
                .put("chaves", JSONArray(pl.songKeys))
        )
    }
    val presets = JSONArray()
    data.eqPresets.forEach { (name, eq) ->
        presets.put(JSONObject().put("nome", name).put("ajuste", eq))
    }
    val settings = JSONObject()
    data.settings.forEach { (key, value) -> settings.put(key, value) }
    return JSONObject()
        .put("app", "e.music")
        .put("versao", 1)
        .put("favoritas", JSONArray(data.favoriteKeys.toList()))
        .put("favoritas-datas", dates)
        .put("playlists", playlists)
        .put("letra-ajustes", offsets)
        .put("predefinicoes-eq", presets)
        .put("ajustes", settings)
        .put("contagem", JSONObject().also { counts ->
            data.playCounts.forEach { (key, c) ->
                counts.put(key, JSONArray().put(c.plays).put(c.lastAt))
            }
        })
        .toString()
}

/** Nulo quando o arquivo nao e uma copia do e. music. */
internal fun decodeBackup(text: String): BackupData? = try {
    val root = JSONObject(text)
    require(root.optString("app") == "e.music")
    val favorites = root.getJSONArray("favoritas")
    fun longs(name: String): Map<String, Long> {
        val obj = root.optJSONObject(name) ?: return emptyMap()
        return obj.keys().asSequence().associateWith { obj.optLong(it, 0L) }
    }
    val lists = root.getJSONArray("playlists")
    BackupData(
        favoriteKeys = (0 until favorites.length()).map { favorites.getString(it) }.toSet(),
        favoriteDates = longs("favoritas-datas"),
        playlists = (0 until lists.length()).map { i ->
            val o = lists.getJSONObject(i)
            val ids = o.getJSONArray("musicas")
            val keys = o.getJSONArray("chaves")
            UserPlaylist(
                0L, o.getString("nome"),
                (0 until ids.length()).map { ids.getLong(it) },
                (0 until keys.length()).map { keys.optString(it) }
            )
        },
        lyricOffsets = longs("letra-ajustes"),
        eqPresets = root.optJSONArray("predefinicoes-eq")?.let { array ->
            (0 until array.length()).mapNotNull { i ->
                val o = array.optJSONObject(i) ?: return@mapNotNull null
                o.optString("nome") to o.optString("ajuste")
            }
        } ?: emptyList(),
        settings = root.optJSONObject("ajustes")?.let { obj ->
            backupSettings(obj.keys().asSequence().associateWith { obj.opt(it) })
        } ?: emptyMap(),
        playCounts = root.optJSONObject("contagem")?.let { obj ->
            obj.keys().asSequence().mapNotNull { key ->
                val a = obj.optJSONArray(key) ?: return@mapNotNull null
                key to PlayCount(a.optInt(0), a.optLong(1), Long.MIN_VALUE)
            }.toMap()
        } ?: emptyMap()
    )
} catch (_: Exception) { null }

/** Junta as playlists da copia as atuais, sem apagar nem
 *  duplicar. Musica que nao esta no aparelho fica guardada pela
 *  chave, com um id que nao bate com nenhuma, e aparece quando
 *  o arquivo chegar. */
internal fun mergePlaylists(
    current: List<UserPlaylist>,
    incoming: List<UserPlaylist>,
    songs: List<Song>
): List<UserPlaylist> {
    val byId = songs.associateBy { it.id }
    val byKey = songs.flatMap {
        listOf(songReserveKey(it) to it, legacySongReserveKey(it) to it)
    }.groupBy({ it.first }, { it.second }).mapValues { it.value.first() }
    val result = current.toMutableList()
    var nextId = System.currentTimeMillis()
    for (playlist in incoming) {
        val entries = playlist.songIds.mapIndexedNotNull { index, id ->
            val key = playlist.songKeys.getOrElse(index) { "" }
            val same = byId[id]?.takeIf { songReserveKey(it) == key }
            val found = same ?: byKey[key]
            when {
                found != null -> found.id to songReserveKey(found)
                key.isNotEmpty() ->
                    (Long.MIN_VALUE + 1 + (key.hashCode().toLong() and 0xffffffffL)) to key
                else -> null
            }
        }.distinctBy { it.first }
        val at = result.indexOfFirst { it.name == playlist.name }
        if (at < 0) {
            while (result.any { it.id == nextId }) nextId++
            result += UserPlaylist(
                nextId++, playlist.name, entries.map { it.first }, entries.map { it.second }
            )
        } else {
            val old = result[at]
            val oldKeys = old.songIds.mapIndexed { index, id ->
                old.songKeys.getOrElse(index) { "" }
                    .ifEmpty { byId[id]?.let { songReserveKey(it) } ?: "" }
            }
            val added = entries.filter { it.first !in old.songIds && it.second !in oldKeys }
            if (added.isNotEmpty()) {
                result[at] = old.copy(
                    songIds = old.songIds + added.map { it.first },
                    songKeys = oldKeys + added.map { it.second }
                )
            }
        }
    }
    return result
}
