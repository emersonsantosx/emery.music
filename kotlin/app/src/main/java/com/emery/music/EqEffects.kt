package com.emery.music

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.roundToInt

/* Efeitos de espaco do equalizador, sem nada de Android. */

/** Linha de atraso simples: le o que entrou [delay] amostras antes. */
private class Delay(size: Int) {
    private val data = DoubleArray(size + 1)
    private var head = 0

    fun push(value: Double) {
        head = if (head + 1 == data.size) 0 else head + 1
        data[head] = value
    }

    fun read(delay: Int): Double {
        var i = head - delay.coerceIn(0, data.size - 1)
        if (i < 0) i += data.size
        return data[i]
    }

    fun clear() = data.fill(0.0)
}

/** Reverberacao no desenho do Freeverb: 8 pentes e 4 passa-tudo por lado. */
internal class Reverb(private val rate: Int) {
    private fun scaled(samples: Int) = max(1, (samples * rate / 44100.0).roundToInt())

    private class Comb(size: Int) {
        private val data = DoubleArray(size)
        private var index = 0
        private var low = 0.0

        fun process(input: Double, feedback: Double, damp: Double): Double {
            val out = data[index]
            low = out * (1 - damp) + low * damp
            data[index] = input + low * feedback
            index = if (index + 1 == data.size) 0 else index + 1
            return out
        }

        fun clear() {
            data.fill(0.0)
            low = 0.0
        }
    }

    private class AllPass(size: Int) {
        private val data = DoubleArray(size)
        private var index = 0

        fun process(input: Double): Double {
            val old = data[index]
            data[index] = input + old * 0.5
            index = if (index + 1 == data.size) 0 else index + 1
            return old - input
        }

        fun clear() = data.fill(0.0)
    }

    private val combs = Array(2) { side ->
        intArrayOf(1116, 1188, 1277, 1356, 1422, 1491, 1557, 1617)
            .map { Comb(scaled(it + side * 23)) }
    }
    private val passes = Array(2) { side ->
        intArrayOf(556, 441, 341, 225).map { AllPass(scaled(it + side * 23)) }
    }
    private val pre = Delay(rate / 5)
    private var preSamples = 0
    private var feedback = 0.84
    private var damping = 0.2
    private var wet = 0.0
    private var dry = 1.0

    fun configure(mix: Double, size: Double, damp: Double, preMs: Int) {
        wet = mix * 2.5
        dry = 1 - mix * 0.3
        feedback = 0.7 + size * 0.28
        damping = damp * 0.4
        preSamples = preMs * rate / 1000
    }

    fun process(pair: DoubleArray) {
        pre.push((pair[0] + pair[1]) * 0.015)
        val input = pre.read(preSamples)
        for (side in 0..1) {
            var out = 0.0
            for (comb in combs[side]) out += comb.process(input, feedback, damping)
            for (pass in passes[side]) out = pass.process(out)
            pair[side] = pair[side] * dry + out * wet
        }
    }

    fun clear() {
        combs.forEach { side -> side.forEach { it.clear() } }
        passes.forEach { side -> side.forEach { it.clear() } }
        pre.clear()
    }
}

/**
 * Surround para fone: imita duas caixas a frente (um pouco de cada
 * lado chega no outro ouvido, atrasado e mais abafado) dentro de uma
 * sala, com os primeiros reflexos e a cauda conforme o modo.
 */
internal class Surround(private val rate: Int) {
    private class Mode(
        val left: DoubleArray, val right: DoubleArray, val gains: DoubleArray,
        val early: Double, val tail: Double, val size: Double
    )

    private val left = Delay(rate / 6)
    private val right = Delay(rate / 6)
    private val tail = Reverb(rate)
    private val tailPair = DoubleArray(2)
    private val cross = max(1, (rate * 0.00027).roundToInt())
    private val crossSmooth = 1 - exp(-2 * PI * 900 / rate)
    private val wallSmooth = 1 - exp(-2 * PI * 4500 / rate)
    private var crossL = 0.0
    private var crossR = 0.0
    private var wallL = 0.0
    private var wallR = 0.0
    private var tapsL = IntArray(4)
    private var tapsR = IntArray(4)
    private var mode = MODES[0]
    private var amount = 0.0

    fun configure(index: Int, strength: Double) {
        mode = MODES[(index - 1).coerceIn(0, MODES.lastIndex)]
        amount = strength
        tapsL = IntArray(4) { (mode.left[it] * rate / 1000).toInt() }
        tapsR = IntArray(4) { (mode.right[it] * rate / 1000).toInt() }
        tail.configure(1.0, mode.size, 0.55, 20)
    }

    fun process(pair: DoubleArray) {
        val inL = pair[0]
        val inR = pair[1]
        left.push(inL)
        right.push(inR)
        crossL += (right.read(cross) - crossL) * crossSmooth
        crossR += (left.read(cross) - crossR) * crossSmooth
        val feed = 0.4 * amount
        // Abre os lados para compensar a mistura entre os ouvidos.
        val extra = (inL - inR) * 0.3 * amount
        var outL = (inL + crossL * feed) / (1 + feed * 0.6) + extra
        var outR = (inR + crossR * feed) / (1 + feed * 0.6) - extra

        var echoL = 0.0
        var echoR = 0.0
        for (i in 0 until 4) {
            // Alterna o lado de origem, como paredes opostas.
            echoL += (if (i % 2 == 0) right else left).read(tapsL[i]) * mode.gains[i]
            echoR += (if (i % 2 == 0) left else right).read(tapsR[i]) * mode.gains[i]
        }
        wallL += (echoL - wallL) * wallSmooth
        wallR += (echoR - wallR) * wallSmooth
        outL += wallL * mode.early * amount
        outR += wallR * mode.early * amount

        // A cauda entra por fora: o configure com mix 1 devolve o
        // efeito somado a 70% do seco, que e descontado aqui.
        tailPair[0] = inL
        tailPair[1] = inR
        tail.process(tailPair)
        outL += (tailPair[0] - inL * 0.7) * mode.tail * amount
        outR += (tailPair[1] - inR * 0.7) * mode.tail * amount
        pair[0] = outL
        pair[1] = outR
    }

    fun clear() {
        left.clear()
        right.clear()
        tail.clear()
        crossL = 0.0
        crossR = 0.0
        wallL = 0.0
        wallR = 0.0
    }

    private companion object {
        private fun ms(vararg values: Double) = values

        val MODES = listOf(
            // Estudio
            Mode(ms(4.3, 7.9, 11.7, 16.1), ms(5.1, 8.9, 13.3, 17.9),
                ms(0.5, 0.35, 0.25, 0.18), 0.5, 0.015, 0.2),
            // Clube
            Mode(ms(9.7, 17.3, 26.9, 37.1), ms(11.3, 19.9, 29.3, 41.7),
                ms(0.55, 0.42, 0.3, 0.22), 0.6, 0.05, 0.45),
            // Show
            Mode(ms(17.9, 29.3, 43.1, 61.7), ms(21.1, 34.7, 49.9, 67.3),
                ms(0.55, 0.42, 0.32, 0.24), 0.6, 0.09, 0.72),
            // Arena
            Mode(ms(31.3, 53.9, 79.7, 113.1), ms(37.9, 61.3, 89.1, 127.7),
                ms(0.55, 0.45, 0.35, 0.28), 0.65, 0.13, 0.9)
        )
    }
}
