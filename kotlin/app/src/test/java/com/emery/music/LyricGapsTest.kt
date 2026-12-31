package com.emery.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LyricGapsTest {
    private val sung = "frase comprida cantada bem devagar"

    private fun line(ms: Long, text: String = sung, end: Long = 0L) =
        LyricLine(ms, text, endMs = end)

    private fun dots(lines: List<LyricLine>) =
        lines.filter { it.text.isBlank() }.map { it.timeMs }

    @Test fun musicaLentaSoComComecoNaoGanhaPontinhos() {
        val lines = listOf(8240L, 13570L, 22060L, 27150L, 32930L).map { line(it) }
        assertEquals(listOf(0L), dots(withInterludes(lines)))
    }

    @Test fun pontinhosAntigosDoCacheSaem() {
        val lines = listOf(line(500), line(9990), line(10390, ""), line(19310))
        assertEquals(emptyList<Long>(), dots(withInterludes(lines)))
    }

    @Test fun instrumentalLongoSemMarcaContinuaComPontinhos() {
        val found = dots(withInterludes(listOf(line(1000), line(40000))))
        assertEquals(1, found.size)
        assertTrue(found[0] >= 7000)
    }

    @Test fun linhaVaziaLongaDaFonteFica() {
        val lines = listOf(line(1000), line(6000, ""), line(40000))
        assertEquals(listOf(6000L), dots(withInterludes(lines)))
    }

    @Test fun linhaVaziaCurtaViraFimDaFrase() {
        val out = withInterludes(listOf(line(1000), line(6000, ""), line(8000)))
        assertEquals(emptyList<Long>(), dots(out))
        assertEquals(6000L, out.first().endMs)
    }

    @Test fun fimMarcadoPelaFonteContinuaValendo() {
        val lines = listOf(line(1000, end = 3000), line(9000))
        assertEquals(listOf(3400L), dots(withInterludes(lines)))
    }
}
