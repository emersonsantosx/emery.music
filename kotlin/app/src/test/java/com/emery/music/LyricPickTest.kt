package com.emery.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LyricPickTest {
    private val texts = listOf("primeira frase", "segunda frase", "terceira frase", "quarta frase", "quinta frase")

    private fun lines(shift: Long, byWord: Boolean) = texts.mapIndexed { i, t ->
        val at = 5000L * (i + 1) + shift
        LyricLine(at, t, if (byWord) listOf(LyricWord(t, at, at + 900)) else emptyList())
    }

    private fun candidate(id: String, shift: Long, byWord: Boolean, exact: Boolean, score: Int = 1000) =
        LyricCandidate(lines(shift, byWord), id, "", exact, score)

    @Test fun mesmosTemposSaoMesmaGravacao() {
        assertTrue(sameRecording(lines(0, false), lines(400, true)))
        assertFalse(sameRecording(lines(0, false), lines(9000, true)))
    }

    @Test fun palavraPorPalavraVenceQuandoOsTemposConferem() {
        val choice = pickLyrics(listOf(
            candidate("linha", 0, false, true),
            candidate("palavra", 300, true, false, 970)
        ))!!
        assertEquals("palavra", choice.candidate.sourceId)
        assertTrue(choice.confirmed)
    }

    @Test fun palavraDeOutraGravacaoNaoVence() {
        val choice = pickLyrics(listOf(
            candidate("palavra", 20000, true, false, 970),
            candidate("linha", 0, false, true)
        ))!!
        assertEquals("linha", choice.candidate.sourceId)
    }

    @Test fun semConfirmadaPalavraGanhaNoQuaseEmpate() {
        val choice = pickLyrics(listOf(
            candidate("linha", 0, false, false, 980),
            candidate("palavra", 0, true, false, 970)
        ))!!
        assertEquals("palavra", choice.candidate.sourceId)
        assertFalse(choice.confirmed)
    }

    private fun timed(times: List<Long>) = times.map { LyricLine(it, "frase") }

    @Test fun temposNormaisPassam() {
        assertTrue(plausibleTiming(timed((0L until 100).map { it * 2000 }), 210000))
    }

    @Test fun temposZeradosOuEmSegundosSaoRecusados() {
        assertFalse(plausibleTiming(timed(List(100) { 0L }), 210000))
        assertFalse(plausibleTiming(timed((0L until 100).map { it * 2 }), 210000))
    }

    @Test fun letraAlemDoFimERecusada() {
        assertFalse(plausibleTiming(timed((0L until 10).map { it * 60000 }), 210000))
    }
}
