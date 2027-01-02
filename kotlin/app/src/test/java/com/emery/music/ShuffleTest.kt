package com.emery.music

import org.junit.Assert.assertEquals
import org.junit.Test

class ShuffleTest {
    private val album = (1L..10L).toList()
    private fun shuffle(current: Int) = reorderForShuffle(album, album, current, true) { it }

    @Test fun noMeioGuardaOQueJaTocou() {
        val result = shuffle(3)
        assertEquals(album.take(4), result.take(4))
        assertEquals(album, result.sorted())
    }

    @Test fun naUltimaFaixaMisturaTudoDeNovo() {
        for (current in listOf(8, 9)) {
            val result = shuffle(current)
            assertEquals(album[current], result.first())
            assertEquals(album, result.sorted())
        }
    }

    @Test fun filaDeUmaMusicaFicaComoEsta() {
        assertEquals(listOf(1L), reorderForShuffle(listOf(1L), listOf(1L), 0, true) { it })
    }
}
