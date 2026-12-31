package com.emery.music

import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min

/* Medida de volume de uma faixa, sem nada de Android. */

/** Volume medio e pico de uma faixa, em dB abaixo do maximo. */
internal data class Loudness(val level: Float, val peak: Float)

/** Quantos dB somar para a faixa soar no mesmo volume das outras. */
internal fun levelGainDb(loudness: Loudness): Float {
    var gain = (-14f - loudness.level).coerceIn(-12f, 8f)
    // Aumentar so ate onde o pico aguenta, com 3 dB para o limitador.
    if (gain > 0f) gain = min(gain, max(0f, 3f - loudness.peak))
    return gain
}

/**
 * Junta o volume em blocos de 400 ms, sem o grave fundo, e ignora
 * silencios e trechos muito baixos, para uma introducao calma nao
 * fazer a musica inteira ser aumentada.
 */
internal class LoudnessMeter(rate: Int, private val channels: Int) {
    private val filter = Biquad.highPass(100.0, rate)
    private val states = Array(channels) { DoubleArray(2) }
    private val blockFrames = max(1, rate * 2 / 5)
    private val blocks = ArrayList<Double>()
    private var sum = 0.0
    private var frames = 0
    private var peak = 0.0
    private var channel = 0

    fun add(sample: Float) {
        val x = sample.toDouble()
        peak = max(peak, abs(x))
        val s = states[channel]
        val y = filter.b0 * x + s[0]
        s[0] = filter.b1 * x - filter.a1 * y + s[1]
        s[1] = filter.b2 * x - filter.a2 * y
        sum += y * y
        channel++
        if (channel == channels) {
            channel = 0
            if (++frames == blockFrames) {
                blocks.add(sum / (frames * channels))
                sum = 0.0
                frames = 0
            }
        }
    }

    fun result(): Loudness? {
        val all = if (blocks.isEmpty() && frames > 0) listOf(sum / (frames * channels)) else blocks
        val audible = all.filter { it > 1e-5 }
        if (audible.isEmpty() || peak <= 0.0) return null
        val floor = audible.average() / 10
        val loud = audible.filter { it >= floor }.average()
        return Loudness((10 * log10(loud)).toFloat(), (20 * log10(peak)).toFloat())
    }
}
