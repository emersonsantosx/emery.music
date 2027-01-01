package com.emery.music

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/* Mais tocadas: quando uma musica conta, e onde a contagem mora. */

/** Quantas vezes tocou, quando foi a ultima e o id dela aqui. */
internal data class PlayCount(val plays: Int, val lastAt: Long, val songId: Long)

/**
 * Uma reproducao so conta depois de 30 segundos ouvidos, ou metade
 * da musica se ela for curta: pular faixa nao infla a lista. O
 * tempo vem do relogio enquanto ha som, entao buscar dentro da
 * musica nao conta como ouvir.
 */
internal class PlayMeter {
    private var id: String? = null
    private var heardMs = 0L
    private var counted = false
    private var lastMs = -1L

    /** A mesma musica comecando de novo, no repetir. */
    fun restart() {
        id = null
    }

    /** Verdadeiro uma unica vez, quando a reproducao passa a valer. */
    fun tick(mediaId: String, audible: Boolean, nowMs: Long, durationMs: Long): Boolean {
        if (mediaId != id) {
            id = mediaId
            heardMs = 0L
            counted = false
            lastMs = -1L
        }
        // Passo limitado: aparelho dormindo entre duas medidas
        // nao vira tempo ouvido.
        if (lastMs >= 0) heardMs += (nowMs - lastMs).coerceIn(0L, 3000L)
        lastMs = if (audible) nowMs else -1L
        val needed = if (durationMs > 0) minOf(30_000L, durationMs / 2) else 30_000L
        if (counted || heardMs < needed) return false
        counted = true
        return true
    }
}

/** Junta a copia com o que ja ha, sem somar duas vezes a mesma. */
internal fun mergePlayCounts(
    current: Map<String, PlayCount>, incoming: Map<String, PlayCount>
): Map<String, PlayCount> {
    val result = current.toMutableMap()
    incoming.forEach { (key, value) ->
        val old = result[key]
        result[key] = if (old == null) value else PlayCount(
            maxOf(old.plays, value.plays), maxOf(old.lastAt, value.lastAt), old.songId
        )
    }
    return result
}

/** Contagem por chave de titulo, artista e album, que sobrevive a
 *  id trocado e vale em outro aparelho. */
internal object PlayCounts {
    private const val FILE = "emery-contagem"
    private const val KEY = "contagem-v1"

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun read(context: Context): Map<String, PlayCount> = try {
        val root = JSONObject(prefs(context).getString(KEY, "{}") ?: "{}")
        root.keys().asSequence().associateWith { key ->
            val o = root.getJSONObject(key)
            PlayCount(o.optInt("n"), o.optLong("t"), o.optLong("id", Long.MIN_VALUE))
        }
    } catch (_: Exception) { emptyMap() }

    private fun write(context: Context, counts: Map<String, PlayCount>) {
        val root = JSONObject()
        counts.forEach { (key, c) ->
            root.put(key, JSONObject().put("n", c.plays).put("t", c.lastAt).put("id", c.songId))
        }
        prefs(context).edit().putString(KEY, root.toString()).apply()
    }

    fun record(context: Context, key: String, songId: Long, now: Long) {
        val counts = read(context).toMutableMap()
        counts[key] = PlayCount((counts[key]?.plays ?: 0) + 1, now, songId)
        write(context, counts)
    }

    fun merge(context: Context, incoming: Map<String, PlayCount>) {
        if (incoming.isNotEmpty()) write(context, mergePlayCounts(read(context), incoming))
    }
}

/** As musicas da biblioteca que ja contaram, da mais tocada para a
 *  menos; empate, a ouvida por ultimo na frente. */
internal fun mostPlayedSongs(
    songs: List<Song>, counts: Map<String, PlayCount>
): List<Pair<Song, Int>> {
    if (counts.isEmpty()) return emptyList()
    val byId = songs.associateBy { it.id }
    val byKey = uniqueSongsByReserveKey(songs)
    return counts.entries.mapNotNull { (key, count) ->
        val same = byId[count.songId]?.takeIf { songReserveKey(it) == key }
        val song = same ?: byKey[key] ?: return@mapNotNull null
        Triple(song, count.plays, count.lastAt)
    }.sortedWith(
        compareByDescending<Triple<Song, Int, Long>> { it.second }.thenByDescending { it.third }
    ).distinctBy { it.first.id }.map { it.first to it.second }
}

internal fun playsLabel(plays: Int): String =
    if (plays == 1) "1 reprodução" else "$plays reproduções"
