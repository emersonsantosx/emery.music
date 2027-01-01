package com.emery.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LyricSpacingTest {
    private fun glued(vararg pieces: String): LyricLine {
        val words = pieces.mapIndexed { i, p -> LyricWord(p, i * 500L, i * 500L + 400, spaceBefore = false) }
        return LyricLine(0L, joinLyricWords(words), words)
    }

    private val broken = listOf(
        glued("uma", "frase", "gru", "dada"),
        glued("outra", "frase", "grudada"),
        glued("mais", "uma", "frase", "assim")
    )

    @Test fun percebeLetraGrudada() {
        assertTrue(isGlued(broken))
        assertFalse(isGlued(listOf(LyricLine(0, "uma frase normal"), LyricLine(1, "outra frase normal"))))
    }

    @Test fun japonesSemEspacoNaoEGrudado() {
        val line = LyricLine(0, "これはとてもながいにほんごのぶんです")
        assertFalse(isGlued(listOf(line, line, line, line)))
    }

    @Test fun copiaEspacosDaReferenciaSemPartirSilaba() {
        val reference = listOf(LyricLine(0, "Uma frase, grudada"))
        assertEquals("uma frase grudada", respace(broken, listOf(reference))[0].text)
    }

    @Test fun semReferenciaCadaPedacoViraPalavra() {
        assertEquals("outra frase grudada", respace(broken, emptyList())[1].text)
    }
}
