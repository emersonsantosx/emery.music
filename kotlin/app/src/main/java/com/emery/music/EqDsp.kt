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

/** O que a tela guarda. [bass] e [wide] vao de 0 a 100. */
internal data class EqSettings(
    val on: Boolean = true,
    val preset: String = "Plano",
    val bands: List<Int> = EQ_FLAT_BANDS,
    val custom: List<Int> = EQ_FLAT_BANDS,
    val bass: Int = 0,
    val wide: Int = 0
) {
    fun withPreset(name: String): EqSettings = copy(
        on = true,
        preset = name,
        bands = EQ_PRESETS.firstOrNull { it.first == name }?.second ?: custom
    )

    fun withBand(index: Int, db: Int): EqSettings {
        val next = bands.toMutableList()
        next[index] = db.coerceIn(-12, 12)
        return copy(on = true, preset = EQ_CUSTOM, bands = next, custom = next)
    }

    fun toParams(): EqParams = if (!on) EqParams.FLAT else EqParams(
        gains = bands.map { it.toFloat() },
        bass = bass / 100f,
        wide = wide / 100f
    )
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
internal data class EqParams(val gains: List<Float>, val bass: Float, val wide: Float) {
    companion object {
        val FLAT = EqParams(List(10) { 0f }, 0f, 0f)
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
 * passos curtos para nao estalar enquanto o dedo arrasta a banda.
 */
internal class EqChain(private val rate: Int, private val channels: Int) {
    private var target = EqParams.FLAT
    private var current = EqParams.FLAT
    private var filters: List<Biquad> = emptyList()
    private var states = Array(0) { Array(channels) { DoubleArray(2) } }
    private var preamp = 1.0
    private var limiterGain = 1.0
    private val release = 1 - exp(-1.0 / (rate * 0.12))
    private val sideFilter = Biquad.highPass(min(200.0, rate * 0.4), rate)
    private val sideState = DoubleArray(2)
    private val frame = DoubleArray(channels)

    val bypass: Boolean get() = current == EqParams.FLAT && target == EqParams.FLAT

    fun setTarget(params: EqParams) {
        target = params
    }

    /** Comeco de faixa ou salto: ja entra no ajuste final, sem resto do som anterior. */
    fun reset() {
        current = target
        states.forEach { band -> band.forEach { it.fill(0.0) } }
        sideState.fill(0.0)
        limiterGain = 1.0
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

    private fun step() {
        if (current == target) return
        fun near(from: Float, to: Float, max: Float) =
            if (abs(to - from) <= max) to else from + if (to > from) max else -max
        current = EqParams(
            gains = current.gains.indices.map { near(current.gains[it], target.gains[it], 0.75f) },
            bass = near(current.bass, target.bass, 0.06f),
            wide = near(current.wide, target.wide, 0.06f)
        )
        rebuild()
        // Voltou ao plano: limpa a memoria dos filtros.
        if (bypass) {
            states.forEach { band -> band.forEach { it.fill(0.0) } }
            sideState.fill(0.0)
            limiterGain = 1.0
        }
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
        // Folga automatica: abaixa o volume geral na medida do maior
        // reforco da curva, para nao estourar.
        val peak = responsePeakDb(list)
        preamp = 10.0.pow(-(max(0.0, peak) * 0.75 + current.wide * 1.5) / 20)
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
        val sideGain = current.wide * 0.7
        var i = start
        while (i + channels <= end) {
            for (ch in 0 until channels) frame[ch] = samples[i + ch] * preamp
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
                side += high * sideGain
                frame[0] = mid + side
                frame[1] = mid - side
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
