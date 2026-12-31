package com.emery.music

import android.content.Context
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.os.Process
import java.nio.ByteOrder
import java.util.Collections
import java.util.concurrent.Executors

/**
 * Mede o volume das faixas em segundo plano, uma por vez, e guarda o
 * resultado: cada musica e lida inteira uma unica vez.
 */
internal object LevelStore {
    private val worker = Executors.newSingleThreadExecutor()
    private val pending = Collections.synchronizedSet(HashSet<String>())

    private fun prefs(context: Context) =
        context.getSharedPreferences("emery-volume", Context.MODE_PRIVATE)

    fun cached(context: Context, id: String): Loudness? {
        val parts = prefs(context).getString(id, null)?.split(";") ?: return null
        val level = parts.getOrNull(0)?.toFloatOrNull() ?: return null
        val peak = parts.getOrNull(1)?.toFloatOrNull() ?: return null
        return Loudness(level, peak)
    }

    /** [done] roda na thread de medida, so quando a medida deu certo. */
    fun measure(context: Context, id: String, uri: Uri, done: () -> Unit) {
        val app = context.applicationContext
        if (cached(app, id) != null || !pending.add(id)) return
        worker.execute {
            Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND)
            val result = try {
                decode(app, uri)
            } catch (_: Exception) {
                null
            }
            if (result != null) {
                prefs(app).edit().putString(id, "${result.level};${result.peak}").apply()
                done()
            }
            pending.remove(id)
        }
    }

    private fun decode(context: Context, uri: Uri): Loudness? {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            extractor.setDataSource(context, uri, null)
            val track = (0 until extractor.trackCount).firstOrNull {
                extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)
                    ?.startsWith("audio/") == true
            } ?: return null
            extractor.selectTrack(track)
            val format = extractor.getTrackFormat(track)
            val decoder = MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME)!!)
            codec = decoder
            decoder.configure(format, null, null, 0)
            decoder.start()
            var meter: LoudnessMeter? = null
            var float = false
            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var idle = 0
            while (idle < 500) {
                if (!inputDone) {
                    val index = decoder.dequeueInputBuffer(5_000)
                    if (index >= 0) {
                        val size = extractor.readSampleData(decoder.getInputBuffer(index)!!, 0)
                        // Arquivo muito longo: os primeiros 10 minutos bastam.
                        val time = extractor.sampleTime
                        if (size < 0 || time > 600_000_000L) {
                            decoder.queueInputBuffer(index, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            decoder.queueInputBuffer(index, 0, size, time, 0)
                            extractor.advance()
                        }
                    }
                }
                val index = decoder.dequeueOutputBuffer(info, 5_000)
                if (index >= 0) {
                    idle = 0
                    if (info.size > 0) {
                        val out = decoder.getOutputBuffer(index)!!
                        out.position(info.offset)
                        out.limit(info.offset + info.size)
                        out.order(ByteOrder.nativeOrder())
                        val active = meter ?: newMeter(decoder.outputFormat).also { meter = it }
                        if (float) {
                            val data = out.asFloatBuffer()
                            while (data.hasRemaining()) active.add(data.get())
                        } else {
                            val data = out.asShortBuffer()
                            while (data.hasRemaining()) active.add(data.get() / 32768f)
                        }
                    }
                    decoder.releaseOutputBuffer(index, false)
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
                } else if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    val next = decoder.outputFormat
                    float = next.containsKey(MediaFormat.KEY_PCM_ENCODING) &&
                        next.getInteger(MediaFormat.KEY_PCM_ENCODING) == AudioFormat.ENCODING_PCM_FLOAT
                } else {
                    idle++
                }
            }
            return meter?.result()
        } finally {
            try { codec?.release() } catch (_: Exception) {}
            extractor.release()
        }
    }

    private fun newMeter(format: MediaFormat) = LoudnessMeter(
        format.getInteger(MediaFormat.KEY_SAMPLE_RATE),
        format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
    )
}
