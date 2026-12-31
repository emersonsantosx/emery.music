package com.emery.music

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

class EqDspTest {
    private val rate = 44100

    private fun sine(freq: Double, amplitude: Int): ShortArray = ShortArray(rate * 2) { i ->
        (amplitude * sin(2 * PI * freq * (i / 2) / rate)).roundToInt().toShort()
    }

    private fun run(params: EqParams, input: ShortArray): ShortArray {
        val out = input.copyOf()
        val chain = EqChain(rate, 2)
        chain.setTarget(params)
        chain.reset()
        chain.process(out, out.size)
        return out
    }

    private fun peak(samples: ShortArray) =
        samples.drop(samples.size / 2).maxOf { abs(it.toInt()) }

    @Test fun planoNaoMexeNoSom() {
        val input = sine(440.0, 30000)
        assertArrayEquals(input, run(EqParams.FLAT, input))
    }

    @Test fun bandaReforcaSoAFaixaDela() {
        val bands = EQ_FLAT_BANDS.toMutableList().also { it[5] = 8 }
        val params = EqSettings(bands = bands).toParams()
        val at1k = peak(run(params, sine(1000.0, 4000)))
        val at60 = peak(run(params, sine(60.0, 4000)))
        // Com a folga automatica, a diferenca entre as duas fica em 8 dB.
        assertEquals(2.5, at1k.toDouble() / at60, 0.2)
        assertTrue(at1k > 4000)
    }

    @Test fun tudoNoMaximoNaoEstoura() {
        val params = EqSettings(bands = List(10) { 12 }, bass = 100, wide = 100).toParams()
        for (freq in listOf(40.0, 250.0, 1000.0, 9000.0)) {
            assertTrue(peak(run(params, sine(freq, 32767))) <= 32201)
        }
    }

    @Test fun somAbertoNaoMexeNoQueEstaNoCentro() {
        val input = sine(80.0, 8000)
        val out = run(EqSettings(wide = 100).toParams(), input)
        for (i in out.indices step 2) assertEquals(out[i], out[i + 1])
    }

    @Test fun cincoBandasViramDez() {
        assertEquals(List(10) { 3 }, eqFromFiveBands(List(5) { 3 }))
        assertEquals(10, eqFromFiveBands(listOf(7, 5, 1, 0, 1)).size)
    }
}
