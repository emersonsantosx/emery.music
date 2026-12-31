package com.emery.music

import android.content.Context
import android.content.SharedPreferences
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import java.nio.ByteBuffer

/**
 * Equalizador proprio, dentro do caminho do audio de cada
 * reprodutor. Os dois do crossfade leem o mesmo ajuste daqui, e o
 * som fica igual em qualquer aparelho.
 */
internal object Eq {
    @Volatile
    var params: EqParams = EqParams.FLAT
        private set
    @Volatile
    private var applied = false

    fun apply(settings: EqSettings) {
        applied = true
        params = settings.toParams()
    }

    /** O servico pode nascer sem a tela: le o que ficou salvo. */
    fun load(context: Context) {
        if (!applied) {
            apply(loadEqSettings(context.getSharedPreferences("emery", Context.MODE_PRIVATE)))
        }
    }
}

private fun SharedPreferences.bands(key: String, size: Int): List<Int>? =
    getString(key, null)?.split(",")?.mapNotNull { it.toIntOrNull() }
        ?.takeIf { it.size == size }?.map { it.coerceIn(-12, 12) }

internal fun loadEqSettings(prefs: SharedPreferences): EqSettings {
    val saved = prefs.bands("eqBandas10", 10)
    if (saved != null) {
        return EqSettings(
            on = prefs.getBoolean("eqLigado", true),
            preset = prefs.getString("eqPreset", "Plano") ?: "Plano",
            bands = saved,
            custom = prefs.bands("eqPersonal", 10) ?: EQ_FLAT_BANDS,
            bass = prefs.getInt("eqGraves", 0).coerceIn(0, 100),
            wide = prefs.getInt("eqAberto", 0).coerceIn(0, 100)
        )
    }
    // Vindo das 5 bandas antigas. O padrao de antes, gravado so por
    // abrir as configuracoes, conta como Plano.
    val name = prefs.getString("eqPreset", "Plano") ?: "Plano"
    val old = prefs.bands("eqBandas", 5) ?: return EqSettings()
    if (old == listOf(4, 2, 0, 1, 3) && name == EQ_CUSTOM) return EqSettings()
    if (EQ_PRESETS.any { it.first == name }) return EqSettings().withPreset(name)
    val converted = eqFromFiveBands(old)
    return EqSettings(preset = EQ_CUSTOM, bands = converted, custom = converted)
}

internal fun SharedPreferences.Editor.putEqSettings(eq: EqSettings): SharedPreferences.Editor =
    putBoolean("eqLigado", eq.on)
        .putString("eqPreset", eq.preset)
        .putString("eqBandas10", eq.bands.joinToString(","))
        .putString("eqPersonal", eq.custom.joinToString(","))
        .putInt("eqGraves", eq.bass)
        .putInt("eqAberto", eq.wide)

@UnstableApi
private class EqProcessor : BaseAudioProcessor() {
    private var chain: EqChain? = null
    private var scratch = ShortArray(0)

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat =
        if (inputAudioFormat.encoding == C.ENCODING_PCM_16BIT) inputAudioFormat
        else AudioProcessor.AudioFormat.NOT_SET

    override fun queueInput(inputBuffer: ByteBuffer) {
        val size = inputBuffer.remaining()
        if (size == 0) return
        val output = replaceOutputBuffer(size)
        val eq = chain
        eq?.setTarget(Eq.params)
        if (eq == null || eq.bypass) {
            output.put(inputBuffer)
        } else {
            val count = size / 2
            if (scratch.size < count) scratch = ShortArray(count)
            inputBuffer.asShortBuffer().get(scratch, 0, count)
            inputBuffer.position(inputBuffer.limit())
            eq.process(scratch, count)
            output.asShortBuffer().put(scratch, 0, count)
            output.position(count * 2)
        }
        output.flip()
    }

    override fun onFlush() {
        chain = if (inputAudioFormat.sampleRate > 0 && inputAudioFormat.channelCount > 0) {
            EqChain(inputAudioFormat.sampleRate, inputAudioFormat.channelCount).also {
                it.setTarget(Eq.params)
                it.reset()
            }
        } else null
    }
}

/** Reprodutor com o equalizador no meio do caminho do audio. */
@UnstableApi
internal class EqRenderersFactory(context: Context) : DefaultRenderersFactory(context) {
    override fun buildAudioSink(
        context: Context,
        enableFloatOutput: Boolean,
        enableAudioTrackPlaybackParams: Boolean
    ): AudioSink = DefaultAudioSink.Builder(context)
        .setEnableFloatOutput(enableFloatOutput)
        .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
        .setAudioProcessors(arrayOf<AudioProcessor>(EqProcessor()))
        .build()
}
