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

    private fun rms(samples: ShortArray, channel: Int): Double {
        var sum = 0.0
        var n = 0
        for (i in samples.size / 2 + channel until samples.size step 2) {
            sum += samples[i].toDouble() * samples[i]
            n++
        }
        return kotlin.math.sqrt(sum / n)
    }

    @Test fun balancoAbaixaSoUmLado() {
        val input = sine(440.0, 10000)
        val out = run(EqSettings(balance = 100).toParams(), input)
        assertEquals(0.0, rms(out, 0), 0.01)
        assertEquals(rms(input, 1), rms(out, 1), 1.0)
    }

    @Test fun monoIgualaOsLados() {
        val input = ShortArray(rate * 2) { if (it % 2 == 0) 8000 else 0 }
        val out = run(EqSettings(mono = true).toParams(), input)
        for (i in out.indices step 2) assertEquals(out[i], out[i + 1])
    }

    @Test fun surroundEReverbSoamSemEstourar() {
        for (mode in 1..4) {
            val params = EqSettings(surround = mode, surroundAmount = 100).toParams()
            val input = sine(500.0, 12000)
            val out = run(params, input)
            assertTrue(!out.contentEquals(input))
            val ratio = rms(out, 0) / rms(input, 0)
            assertTrue("modo $mode: $ratio", ratio in 0.3..2.2)
        }
        for (preset in REVERB_PRESETS.drop(1)) {
            // Um estalo seguido de silencio precisa deixar cauda.
            val input = ShortArray(rate) { if (it < 400) 20000 else 0 }
            val out = run(EqSettings().withReverb(preset).toParams(), input)
            assertTrue(preset.name, (rate / 4 until rate).any { out[it].toInt() != 0 })
            assertTrue(out.all { abs(it.toInt()) <= 32201 })
        }
    }

    @Test fun ajusteGravadoVoltaIgual() {
        val eq = EqSettings(surround = 3, balance = -40, mono = true, reverbMix = 20, reverbPre = 45)
            .withPreset("Caixa de som")
        assertEquals(eq, EqSettings.decode(eq.encode()))
        assertEquals(EqSettings(), EqSettings.decode("lixo"))
    }

    @Test fun nivelamentoAproximaOsVolumes() {
        fun measure(amplitude: Int): Loudness {
            val meter = LoudnessMeter(rate, 2)
            sine(1000.0, amplitude).forEach { meter.add(it / 32768f) }
            return meter.result()!!
        }
        val loud = measure(30000)
        val quiet = measure(3000)
        assertEquals(20.0, (loud.level - quiet.level).toDouble(), 0.2)
        assertTrue(levelGainDb(loud) < 0f)
        assertTrue(levelGainDb(quiet) > 0f)
    }

    @Test fun predefinicaoSalvaTrazBarrasEEfeitosSemMexerNoBalanco() {
        val mine = EqSettings(surround = 2, bass = 40).withBand(0, 7)
        val now = EqSettings(balance = -20).withSaved("Meu fone", mine)
        assertEquals(mine.bands, now.bands)
        assertEquals(2, now.surround)
        assertEquals(40, now.bass)
        assertEquals(-20, now.balance)
        // Mexer numa barra mantem o nome, para dar para salvar nela.
        assertEquals("Meu fone", now.withBand(3, 2).preset)
        assertEquals("Personalizado", EqSettings().withBand(3, 2).preset)
        assertEquals("a b c", cleanPresetName("  a;b=\nc  "))
    }

    @Test fun restaurarPredefinicoesSoAcrescenta() {
        val mine = listOf("Meu" to EqSettings(preset = "Meu", bass = 10))
        val merged = mergePresets(
            mine,
            listOf("Meu" to EqSettings(bass = 90), "Plano" to EqSettings(), "Carro novo" to EqSettings(wide = 5))
        )
        assertEquals(listOf("Meu", "Carro novo"), merged.map { it.first })
        assertEquals(10, merged[0].second.bass)
        assertEquals(5, merged[1].second.wide)
    }

    @Test fun copiaLevaSoAjustesConhecidosEDoTipoCerto() {
        val kept = backupSettings(
            mapOf(
                "tema" to "claro", "letras" to false, "crossfade-segundos" to 4,
                "eqAparelho:fone" to "on=1", "pasta" to "content://x",
                "retomar-fila" to "1,2", "fotosFundo" to "sim"
            )
        )
        assertEquals(
            setOf("tema", "letras", "crossfade-segundos", "eqAparelho:fone"), kept.keys
        )
    }
}
