package com.emery.music

import org.junit.Assert.assertEquals
import org.junit.Test

class CarModeWidthTest {

    // S21 FE em paisagem: 891 dp. Capa 106 + respiro 22 = 128 dp
    // antes do texto.
    private fun textWidth(lyrics: Boolean): Float = carInfoRowWidthDp(891f, lyrics) - 128f

    @Test
    fun semLetraUsaATelaInteira() {
        assertEquals(703f, textWidth(false), 0.1f)
    }

    @Test
    fun comLetraFicaNaColunaEsquerda() {
        // Antes do painel da letra, que ocupa 49% da direita.
        assertEquals(296.4f, textWidth(true), 0.1f)
    }
}
