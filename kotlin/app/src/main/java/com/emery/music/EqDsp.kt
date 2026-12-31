package com.emery.music

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * A matematica do equalizador, sem nada de Android, para poder ser
 * testada sozinha. O som passa por: folga automatica, 10 bandas,
 * reforco de graves, som aberto e um limitador no fim.
 */

/** Frequencias das 10 bandas, em Hz. */
internal val EQ_FREQUENCIES = listOf(31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000)

internal val EQ_FLAT_BANDS: List<Int> = List(EQ_FREQUENCIES.size) { 0 }

internal val EQ_PRESETS: List<Pair<String, List<Int>>> = listOf(
    "Plano" to EQ_FLAT_BANDS,
    "Graves" to listOf(6, 5, 4, 2, 0, 0, 0, 0, 0, 0),
    "Brilho" to listOf(0, 0, 0, 0, 0, 1, 2, 4, 5, 6),
    "Voz" to listOf(-2, -2, -1, 1, 3, 4, 4, 3, 1, 0),
    "Fones" to listOf(4, 3, 2, 0, -1, 0, 1, 2, 3, 3),
    "Caixa de som" to listOf(-4, 0, 3, 3, 1, 0, 1, 2, 2, 1),
    "Carro" to listOf(4, 4, 2, 0, -1, 0, 1, 2, 3, 2),
    "Rock" to listOf(4, 3, 2, 0, -1, -1, 1, 3, 4, 4),
    "Pop" to listOf(-1, 0, 1, 2, 3, 3, 2, 1, 0, 0),
    "Eletrônica" to listOf(5, 4, 2, 0, -1, 0, 0, 2, 3, 4),
    "Acústico" to listOf(3, 2, 1, 1, 2, 1, 2, 3, 2, 1)
)

internal const val EQ_CUSTOM = "Personalizado"

internal val SURROUND_MODES = listOf("Desligado", "Estúdio", "Clube", "Show", "Arena")

internal data class ReverbPreset(val name: String, val mix: Int, val size: Int, val damp: Int, val pre: Int)

internal val REVERB_PRESETS = listOf(
    ReverbPreset("Desligado", 0, 50, 50, 0),
    ReverbPreset("Sala pequena", 18, 30, 60, 5),
    ReverbPreset("Sala grande", 22, 60, 50, 15),
    ReverbPreset("Salão", 28, 78, 40, 25),
    ReverbPreset("Igreja", 34, 94, 30, 45)
)

/**
 * O que a tela guarda para um aparelho. Percentuais de 0 a 100,
 * [reverbPre] em milissegundos e [balance] de -100 (esquerda) a 100.
 */
internal data class EqSettings(
    val on: Boolean = true,
    val preset: String = "Plano",
    val bands: List<Int> = EQ_FLAT_BANDS,
    val custom: List<Int> = EQ_FLAT_BANDS,
    val bass: Int = 0,
    val wide: Int = 0,
    val surround: Int = 0,
    val surroundAmount: Int = 60,
    val reverbPreset: String = "Desligado",
    val reverbMix: Int = 0,
    val reverbSize: Int = 50,
    val reverbDamp: Int = 50,
    val reverbPre: Int = 0,
    val balance: Int = 0,
    val mono: Boolean = false
) {
    fun withPreset(name: String): EqSettings = copy(
        on = true,
        preset = name,
        bands = EQ_PRESETS.firstOrNull { it.first == name }?.second ?: custom
    )

    fun withBand(index: Int, db: Int): EqSettings {
        val next = bands.toMutableList()
        next[index] = db.coerceIn(-12, 12)
        // Numa predefinicao salva o nome fica, para dar para salvar
        // a alteracao nela mesma.
        val builtIn = preset == EQ_CUSTOM || EQ_PRESETS.any { it.first == preset }
        return if (builtIn) copy(on = true, preset = EQ_CUSTOM, bands = next, custom = next)
        else copy(on = true, bands = next)
    }

    /**
     * Aplica uma predefinicao salva: barras e efeitos. Balanco e mono
     * ficam como estao, porque sao do fone e do ouvido de quem usa.
     */
    fun withSaved(name: String, saved: EqSettings): EqSettings = copy(
        on = true, preset = name, bands = saved.bands, bass = saved.bass, wide = saved.wide,
        surround = saved.surround, surroundAmount = saved.surroundAmount,
        reverbPreset = saved.reverbPreset, reverbMix = saved.reverbMix,
        reverbSize = saved.reverbSize, reverbDamp = saved.reverbDamp, reverbPre = saved.reverbPre
    )

    fun withReverb(preset: ReverbPreset): EqSettings = copy(
        on = true, reverbPreset = preset.name, reverbMix = preset.mix,
        reverbSize = preset.size, reverbDamp = preset.damp, reverbPre = preset.pre
    )

    fun toParams(): EqParams = if (!on) EqParams.FLAT else EqParams(
        gains = bands.map { it.toFloat() },
        bass = bass / 100f,
        wide = wide / 100f,
        // Efeito desligado zera os controles dele, para o som plano
        // passar sem ser tocado.
        surround = if (surroundAmount > 0) surround else 0,
        amount = if (surround > 0) surroundAmount / 100f else 0f,
        reverbMix = reverbMix / 100f,
        reverbSize = if (reverbMix > 0) reverbSize / 100f else 0f,
        reverbDamp = if (reverbMix > 0) reverbDamp / 100f else 0f,
        reverbPre = if (reverbMix > 0) reverbPre else 0,
        balance = balance / 100f,
        mono = mono
    )

    fun encode(): String = listOf(
        "on" to if (on) 1 else 0, "preset" to preset,
        "bands" to bands.joinToString(","), "custom" to custom.joinToString(","),
        "bass" to bass, "wide" to wide, "sur" to surround, "surq" to surroundAmount,
        "rev" to reverbPreset, "revm" to reverbMix, "revs" to reverbSize,
        "revd" to reverbDamp, "revp" to reverbPre, "bal" to balance,
        "mono" to if (mono) 1 else 0
    ).joinToString(";") { "${it.first}=${it.second}" }

    companion object {
        fun decode(text: String): EqSettings {
            val map = text.split(";").mapNotNull {
                val at = it.indexOf('=')
                if (at < 0) null else it.substring(0, at) to it.substring(at + 1)
            }.toMap()
            val base = EqSettings()
            fun int(key: String, range: IntRange, fallback: Int) =
                map[key]?.toIntOrNull()?.coerceIn(range.first, range.last) ?: fallback
            fun list(key: String) = map[key]?.split(",")?.mapNotNull { it.toIntOrNull() }
                ?.takeIf { it.size == EQ_FREQUENCIES.size }?.map { it.coerceIn(-12, 12) }
                ?: EQ_FLAT_BANDS
            return EqSettings(
                on = int("on", 0..1, 1) == 1,
                preset = map["preset"] ?: base.preset,
                bands = list("bands"),
                custom = list("custom"),
                bass = int("bass", 0..100, 0),
                wide = int("wide", 0..100, 0),
                surround = int("sur", 0..SURROUND_MODES.lastIndex, 0),
                surroundAmount = int("surq", 0..100, base.surroundAmount),
                reverbPreset = map["rev"] ?: base.reverbPreset,
                reverbMix = int("revm", 0..100, 0),
                reverbSize = int("revs", 0..100, base.reverbSize),
                reverbDamp = int("revd", 0..100, base.reverbDamp),
                reverbPre = int("revp", 0..150, 0),
                balance = int("bal", -100..100, 0),
                mono = int("mono", 0..1, 0) == 1
            )
        }
    }
}

/** Nome como vai ser gravado: sem os sinais que o formato usa. */
internal fun cleanPresetName(name: String): String =
    name.replace(Regex("[;=\\s]+"), " ").trim().take(30).trim()

/**
 * Junta as predefinicoes de uma copia as atuais sem apagar nada:
 * nome que ja existe fica como esta no aparelho.
 */
internal fun mergePresets(
    current: List<Pair<String, EqSettings>>,
    incoming: List<Pair<String, EqSettings>>
): List<Pair<String, EqSettings>> {
    val taken = (current.map { it.first } + EQ_PRESETS.map { it.first } + EQ_CUSTOM).toMutableSet()
    val added = incoming.mapNotNull { (name, eq) ->
        val clean = cleanPresetName(name)
        if (clean.isEmpty() || !taken.add(clean)) null else clean to eq.copy(preset = clean)
    }
    return current + added
}

/** Converte as 5 bandas do equalizador antigo nas 10 novas. */
internal fun eqFromFiveBands(old: List<Int>): List<Int> {
    val centers = listOf(60.0, 230.0, 910.0, 3600.0, 14000.0)
    return EQ_FREQUENCIES.map { f ->
        val freq = f.toDouble()
        val db = when {
            freq <= centers.first() -> old.first().toDouble()
            freq >= centers.last() -> old.last().toDouble()
            else -> {
                val upper = centers.indexOfFirst { freq <= it }
                val t = (ln(freq) - ln(centers[upper - 1])) /
                    (ln(centers[upper]) - ln(centers[upper - 1]))
                old[upper - 1] + (old[upper] - old[upper - 1]) * t
            }
        }
        db.roundToInt().coerceIn(-12, 12)
    }
}

/** O que o processador de audio aplica. */
internal data class EqParams(
    val gains: List<Float> = List(10) { 0f },
    val bass: Float = 0f,
    val wide: Float = 0f,
    val surround: Int = 0,
    val amount: Float = 0f,
    val reverbMix: Float = 0f,
    val reverbSize: Float = 0f,
    val reverbDamp: Float = 0f,
    val reverbPre: Int = 0,
    val balance: Float = 0f,
    val mono: Boolean = false
) {
    companion object {
        val FLAT = EqParams()
    }
}

internal class Biquad(
    val b0: Double, val b1: Double, val b2: Double,
    val a1: Double, val a2: Double
) {
    /** Ganho deste filtro na frequencia [w], em radianos por amostra. */
    fun magnitude(w: Double): Double {
        val c1 = cos(w)
        val s1 = sin(w)
        val c2 = cos(2 * w)
        val s2 = sin(2 * w)
        val numRe = b0 + b1 * c1 + b2 * c2
        val numIm = b1 * s1 + b2 * s2
        val denRe = 1 + a1 * c1 + a2 * c2
        val denIm = a1 * s1 + a2 * s2
        return sqrt((numRe * numRe + numIm * numIm) / (denRe * denRe + denIm * denIm))
    }

    companion object {
        private fun of(b0: Double, b1: Double, b2: Double, a0: Double, a1: Double, a2: Double) =
            Biquad(b0 / a0, b1 / a0, b2 / a0, a1 / a0, a2 / a0)

        fun peaking(freq: Double, rate: Int, db: Double, q: Double = 1.41): Biquad {
            val a = 10.0.pow(db / 40)
            val w = 2 * PI * freq / rate
            val alpha = sin(w) / (2 * q)
            return of(
                1 + alpha * a, -2 * cos(w), 1 - alpha * a,
                1 + alpha / a, -2 * cos(w), 1 - alpha / a
            )
        }

        fun lowShelf(freq: Double, rate: Int, db: Double): Biquad {
            val a = 10.0.pow(db / 40)
            val w = 2 * PI * freq / rate
            val c = cos(w)
            val alpha = sin(w) / 2 * sqrt((a + 1 / a) * (1 / 0.8 - 1) + 2)
            val k = 2 * sqrt(a) * alpha
            return of(
                a * ((a + 1) - (a - 1) * c + k),
                2 * a * ((a - 1) - (a + 1) * c),
                a * ((a + 1) - (a - 1) * c - k),
                (a + 1) + (a - 1) * c + k,
                -2 * ((a - 1) + (a + 1) * c),
                (a + 1) + (a - 1) * c - k
            )
        }

        fun highPass(freq: Double, rate: Int): Biquad {
            val w = 2 * PI * freq / rate
            val c = cos(w)
            val alpha = sin(w) / (2 * 0.707)
            return of((1 + c) / 2, -(1 + c), (1 + c) / 2, 1 + alpha, -2 * c, 1 - alpha)
        }
    }
}

/**
 * Processa PCM de 16 bits intercalado. Mudancas de ajuste entram em
 * passos curtos para nao estalar enquanto o dedo arrasta um controle.
 * A ordem e: volume da faixa e folga, bandas e graves, som aberto,
 * surround, reverberacao, balanco e limitador.
 */
internal class EqChain(private val rate: Int, private val channels: Int) {
    private var target = EqParams.FLAT
    private var current = EqParams.FLAT
    private var targetLevel = 0f
    private var level = 0f
    private var levelGain = 1.0
    private var filters: List<Biquad> = emptyList()
    private var states = Array(0) { Array(channels) { DoubleArray(2) } }
    private var preamp = 1.0
    private var limiterGain = 1.0
    private val release = 1 - exp(-1.0 / (rate * 0.12))
    private val sideFilter = Biquad.highPass(min(200.0, rate * 0.4), rate)
    private val sideState = DoubleArray(2)
    private val frame = DoubleArray(channels)
    private val pair = DoubleArray(2)
    private var surround: Surround? = null
    private var reverb: Reverb? = null

    val bypass: Boolean
        get() = current == EqParams.FLAT && target == EqParams.FLAT &&
            level == 0f && targetLevel == 0f

    fun setTarget(params: EqParams) {
        target = params
    }

    /** Ajuste de volume da faixa que esta tocando, em dB. */
    fun setLevel(db: Float) {
        targetLevel = db
    }

    /** Comeco de faixa ou salto: ja entra no ajuste final, sem resto do som anterior. */
    fun reset() {
        current = target
        level = targetLevel
        clear()
        rebuild()
    }

    fun process(samples: ShortArray, length: Int) {
        var start = 0
        val block = BLOCK_FRAMES * channels
        while (start + channels <= length) {
            val end = min(length, start + block)
            step()
            if (!bypass) processBlock(samples, start, end)
            start = end
        }
    }

    private fun clear() {
        states.forEach { band -> band.forEach { it.fill(0.0) } }
        sideState.fill(0.0)
        limiterGain = 1.0
        surround?.clear()
        reverb?.clear()
    }

    private fun near(from: Float, to: Float, max: Float) =
        if (abs(to - from) <= max) to else from + if (to > from) max else -max

    private fun step() {
        if (current == target && level == targetLevel) return
        level = near(level, targetLevel, 0.75f)
        // Para trocar de modo de surround, primeiro abaixa o efeito
        // ate zero, troca, e sobe de novo.
        val switching = current.surround != target.surround && current.amount > 0f
        val mode = if (switching) current.surround else target.surround
        current = EqParams(
            gains = current.gains.indices.map { near(current.gains[it], target.gains[it], 0.75f) },
            bass = near(current.bass, target.bass, 0.06f),
            wide = near(current.wide, target.wide, 0.06f),
            surround = mode,
            amount = near(current.amount, if (switching) 0f else target.amount, 0.06f),
            reverbMix = near(current.reverbMix, target.reverbMix, 0.03f),
            reverbSize = target.reverbSize,
            reverbDamp = target.reverbDamp,
            reverbPre = target.reverbPre,
            balance = near(current.balance, target.balance, 0.08f),
            mono = target.mono
        )
        rebuild()
        if (bypass) clear()
    }

    private fun rebuild() {
        // As 10 bandas ficam sempre na mesma posicao, para a memoria
        // de cada filtro nao trocar de dono no meio da musica.
        val list = ArrayList<Biquad>(EQ_FREQUENCIES.size + 1)
        EQ_FREQUENCIES.forEachIndexed { i, f ->
            val db = if (f < rate * 0.45) current.gains[i].toDouble() else 0.0
            list.add(Biquad.peaking(min(f.toDouble(), rate * 0.45), rate, db))
        }
        list.add(Biquad.lowShelf(min(100.0, rate * 0.4), rate, current.bass * 9.0))
        filters = list
        if (states.size != list.size) {
            states = Array(list.size) { Array(channels) { DoubleArray(2) } }
        }
        if (current.surround > 0 && channels == 2) {
            val effect = surround ?: Surround(rate).also { surround = it }
            effect.configure(current.surround, current.amount.toDouble())
        } else {
            surround = null
        }
        if (current.reverbMix > 0f && channels <= 2) {
            val effect = reverb ?: Reverb(rate).also { reverb = it }
            effect.configure(
                current.reverbMix.toDouble(), current.reverbSize.toDouble(),
                current.reverbDamp.toDouble(), current.reverbPre
            )
        } else {
            reverb = null
        }
        // Folga automatica: abaixa o volume geral na medida do maior
        // reforco da curva, para nao estourar.
        val peak = responsePeakDb(list)
        preamp = 10.0.pow(-(max(0.0, peak) * 0.75 + current.wide * 1.5 + current.amount * 2.0) / 20)
        levelGain = 10.0.pow(level / 20.0)
    }

    private fun responsePeakDb(list: List<Biquad>): Double {
        val low = 20.0
        val high = min(20000.0, rate * 0.45)
        var best = -100.0
        for (i in 0..96) {
            val w = 2 * PI * low * (high / low).pow(i / 96.0) / rate
            var magnitude = 1.0
            for (filter in list) magnitude *= filter.magnitude(w)
            best = max(best, 20 * log10(magnitude))
        }
        return best
    }

    private fun processBlock(samples: ShortArray, start: Int, end: Int) {
        val wideGain = current.wide * 0.7
        val gain = preamp * levelGain
        val balance = current.balance.toDouble()
        val leftGain = if (balance > 0) 1 - balance else 1.0
        val rightGain = if (balance < 0) 1 + balance else 1.0
        var i = start
        while (i + channels <= end) {
            for (ch in 0 until channels) frame[ch] = samples[i + ch] * gain
            for (f in filters.indices) {
                val q = filters[f]
                val bandState = states[f]
                for (ch in 0 until channels) {
                    val s = bandState[ch]
                    val x = frame[ch]
                    val y = q.b0 * x + s[0]
                    s[0] = q.b1 * x - q.a1 * y + s[1]
                    s[1] = q.b2 * x - q.a2 * y
                    frame[ch] = y
                }
            }
            if (channels == 2) {
                // Abre o estereo pelos lados; o grave fica no centro.
                val mid = (frame[0] + frame[1]) / 2
                var side = (frame[0] - frame[1]) / 2
                val high = sideFilter.b0 * side + sideState[0]
                sideState[0] = sideFilter.b1 * side - sideFilter.a1 * high + sideState[1]
                sideState[1] = sideFilter.b2 * side - sideFilter.a2 * high
                side += high * wideGain
                pair[0] = mid + side
                pair[1] = mid - side
                surround?.process(pair)
                reverb?.process(pair)
                if (current.mono) {
                    val mono = (pair[0] + pair[1]) / 2
                    pair[0] = mono
                    pair[1] = mono
                }
                frame[0] = pair[0] * leftGain
                frame[1] = pair[1] * rightGain
            } else if (channels == 1) {
                pair[0] = frame[0]
                pair[1] = frame[0]
                reverb?.process(pair)
                frame[0] = (pair[0] + pair[1]) / 2
            }
            var peak = 0.0
            for (ch in 0 until channels) peak = max(peak, abs(frame[ch]))
            val needed = if (peak > CEILING) CEILING / peak else 1.0
            limiterGain = min(needed, limiterGain + (1 - limiterGain) * release)
            for (ch in 0 until channels) {
                samples[i + ch] = (frame[ch] * limiterGain).roundToInt()
                    .coerceIn(-32768, 32767).toShort()
            }
            i += channels
        }
    }

    private companion object {
        const val BLOCK_FRAMES = 256
        const val CEILING = 32200.0
    }
}
