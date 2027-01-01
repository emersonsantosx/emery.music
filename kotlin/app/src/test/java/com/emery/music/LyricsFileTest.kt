package com.emery.music

import org.junit.Assert.assertEquals
import org.junit.Test

class LyricsFileTest {
    private val file = """
version: "1.0"
metadata:
  title: Teste
  duration_ms: 20000
lines:
- text: "uma frase "
  start_ms: 1000
  end_ms: 3000
  words:
  - text: "uma "
    start_ms: 1000
    end_ms: 1500
  - text: "fra"
    start_ms: 1600
  - text: "se "
    start_ms: 2000
    end_ms: 3000
- text: 'd''agua'
  start_ms: 5000
  end_ms: 6000
plain: |
  uma frase
""".trimIndent()

    @Test fun lePalavrasEEspacos() {
        val lines = parseLyricsFile(file)
        assertEquals(2, lines.size)
        assertEquals("uma frase", lines[0].text)
        assertEquals(3, lines[0].words.size)
        assertEquals(2000L, lines[0].words[1].endMs)
        assertEquals(3000L, lines[0].endMs)
        assertEquals("d'agua", lines[1].text)
    }
}
