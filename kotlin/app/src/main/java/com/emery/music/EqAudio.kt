package com.emery.music

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import java.nio.ByteBuffer
import org.json.JSONArray
import org.json.JSONObject

/** Para onde o som esta saindo. Cada um pode ter o proprio ajuste. */
internal data class EqDevice(val key: String, val label: String)

private val SPEAKER = EqDevice("alto", "Alto-falante")

/**
 * Equalizador proprio, dentro do caminho do audio de cada
 * reprodutor. Os dois do crossfade leem o mesmo ajuste daqui, e o
 * som fica igual em qualquer aparelho.
 */
internal object Eq {
    @Volatile
    var params: EqParams = EqParams.FLAT
        private set

    var settings by mutableStateOf(EqSettings())
        private set
    var device by mutableStateOf(SPEAKER)
        private set
    var perDevice by mutableStateOf(true)
        private set
    var level by mutableStateOf(false)
        private set
    /** Predefinicoes que o usuario salvou, na ordem em que criou. */
    var saved by mutableStateOf(listOf<Pair<String, EqSettings>>())
        private set

    /** O servico ouve para refazer o volume das faixas. */
    var levelListener: (() -> Unit)? = null

    private var prefs: SharedPreferences? = null

    /** Chamado pela tela e pelo servico; so a primeira vez faz algo. */
    fun init(context: Context) {
        if (prefs != null) return
        val app = context.applicationContext
        val stored = app.getSharedPreferences("emery", Context.MODE_PRIVATE)
        prefs = stored
        perDevice = stored.getBoolean("eqPorAparelho", true)
        level = stored.getBoolean("eqNivelar", false)
        saved = readSaved(stored)
        val audio = app.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val handler = Handler(Looper.getMainLooper())
        val check = Runnable { use(currentDevice(audio)) }
        use(currentDevice(audio))
        load()
        audio.registerAudioDeviceCallback(object : AudioDeviceCallback() {
            // A rota do som as vezes muda um instante depois do
            // aviso, entao confere de novo.
            override fun onAudioDevicesAdded(added: Array<out AudioDeviceInfo>?) = changed()
            override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>?) = changed()
            private fun changed() {
                check.run()
                handler.removeCallbacks(check)
                handler.postDelayed(check, 1200)
            }
        }, handler)
    }

    private fun use(next: EqDevice) {
        if (next == device) return
        device = next
        if (perDevice) load()
    }

    private fun load() {
        val stored = prefs ?: return
        val own = if (perDevice) stored.getString("eqAparelho:" + device.key, null) else null
        settings = own?.let { EqSettings.decode(it) } ?: loadEqSettings(stored)
        params = settings.toParams()
    }

    /** Vale na hora; [save] grava, o que se faz quando o dedo solta. */
    fun update(next: EqSettings, save: Boolean = true) {
        settings = next
        params = next.toParams()
        if (save) save()
    }

    fun save() {
        val stored = prefs ?: return
        val key = if (perDevice) "eqAparelho:" + device.key else "eqGeral"
        stored.edit().putString(key, settings.encode()).apply()
    }

    /** Nome a mostrar: predefinicao apagada vira Personalizado. */
    val presetName: String
        get() = settings.preset.takeIf { name ->
            name == EQ_CUSTOM || EQ_PRESETS.any { it.first == name } || saved.any { it.first == name }
        } ?: EQ_CUSTOM

    /** A predefinicao salva em uso foi mexida depois de escolhida. */
    val changed: Boolean
        get() {
            val own = saved.firstOrNull { it.first == settings.preset }?.second ?: return false
            return settings.withSaved(settings.preset, own) != settings.copy(on = true)
        }

    fun pick(name: String) {
        val own = saved.firstOrNull { it.first == name }?.second
        update(if (own != null) settings.withSaved(name, own) else settings.withPreset(name))
    }

    /** Guarda o som atual com um nome; o mesmo nome e substituido. */
    fun savePreset(name: String) {
        val clean = cleanPresetName(name)
        if (clean.isEmpty()) return
        val entry = clean to settings.copy(preset = clean)
        saved = if (saved.any { it.first == clean }) saved.map { if (it.first == clean) entry else it }
        else saved + entry
        writeSaved()
        update(settings.copy(on = true, preset = clean))
    }

    fun deletePreset(name: String) {
        saved = saved.filter { it.first != name }
        writeSaved()
        if (settings.preset == name) {
            update(settings.copy(preset = EQ_CUSTOM, custom = settings.bands))
        }
    }

    /** O ajuste geral, mesmo que ainda esteja no formato antigo. */
    fun generalEncoded(context: Context): String =
        loadEqSettings(context.getSharedPreferences("emery", Context.MODE_PRIVATE)).encode()

    /** Rele tudo depois de restaurar uma copia. */
    fun reload() {
        val stored = prefs ?: return
        perDevice = stored.getBoolean("eqPorAparelho", true)
        level = stored.getBoolean("eqNivelar", false)
        load()
        levelListener?.invoke()
    }

    /** Predefinicoes vindas de uma copia de seguranca. */
    fun restorePresets(incoming: List<Pair<String, EqSettings>>) {
        saved = mergePresets(saved, incoming)
        writeSaved()
    }

    private fun writeSaved() {
        val array = JSONArray()
        saved.forEach { (name, eq) -> array.put(JSONObject().put("n", name).put("d", eq.encode())) }
        prefs?.edit()?.putString("eqMinhas", array.toString())?.apply()
    }

    private fun readSaved(stored: SharedPreferences): List<Pair<String, EqSettings>> = try {
        val array = JSONArray(stored.getString("eqMinhas", "[]"))
        (0 until array.length()).map {
            val item = array.getJSONObject(it)
            item.getString("n") to EqSettings.decode(item.getString("d"))
        }
    } catch (_: Exception) {
        emptyList()
    }

    fun changePerDevice(on: Boolean) {
        val stored = prefs ?: return
        // Ao desligar, o que esta tocando agora vira o ajuste geral.
        if (!on) stored.edit().putString("eqGeral", settings.encode()).apply()
        perDevice = on
        stored.edit().putBoolean("eqPorAparelho", on).apply()
        load()
    }

    fun changeLevel(on: Boolean) {
        level = on
        prefs?.edit()?.putBoolean("eqNivelar", on)?.apply()
        levelListener?.invoke()
    }

    private fun currentDevice(audio: AudioManager): EqDevice {
        val outputs: List<AudioDeviceInfo> = if (Build.VERSION.SDK_INT >= 33) {
            audio.getAudioDevicesForAttributes(
                android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
        } else {
            audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS).toList()
        }
        val wireless = outputs.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                (Build.VERSION.SDK_INT >= 31 && (it.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                    it.type == AudioDeviceInfo.TYPE_BLE_SPEAKER))
        }
        if (wireless != null) {
            val name = wireless.productName?.toString()?.trim().orEmpty().ifEmpty { "Bluetooth" }
            return EqDevice("bt:$name", name)
        }
        val wired = outputs.any {
            it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_USB_DEVICE
        }
        return if (wired) EqDevice("fone", "Fone com fio") else SPEAKER
    }
}

private fun SharedPreferences.bands(key: String, size: Int): List<Int>? =
    getString(key, null)?.split(",")?.mapNotNull { it.toIntOrNull() }
        ?.takeIf { it.size == size }?.map { it.coerceIn(-12, 12) }

/** O ajuste geral, incluindo o que veio das versoes anteriores. */
private fun loadEqSettings(prefs: SharedPreferences): EqSettings {
    prefs.getString("eqGeral", null)?.let { return EqSettings.decode(it) }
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

/** Volume da faixa que um reprodutor esta tocando, em dB. */
internal class TrackGain {
    @Volatile
    var db = 0f
}

@UnstableApi
private class EqProcessor(private val gain: TrackGain) : BaseAudioProcessor() {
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
        eq?.setLevel(gain.db)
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
                it.setLevel(gain.db)
                it.reset()
            }
        } else null
    }
}

/** Reprodutor com o equalizador no meio do caminho do audio. */
@UnstableApi
internal class EqRenderersFactory(context: Context, private val gain: TrackGain) : DefaultRenderersFactory(context) {
    override fun buildAudioSink(
        context: Context,
        enableFloatOutput: Boolean,
        enableAudioTrackPlaybackParams: Boolean
    ): AudioSink = DefaultAudioSink.Builder(context)
        .setEnableFloatOutput(enableFloatOutput)
        .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
        .setAudioProcessors(arrayOf<AudioProcessor>(EqProcessor(gain)))
        .build()
}
