package com.emery.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CarModeWidthTest {

    // S21 FE em paisagem: 891 dp. Capa 106 + respiro 22 = 128 dp
    // antes do texto. Caso do print: "See the Sky (feat. HALIENE)"
    // e "Breathe Carolina & Jay Cosmic" nasciam cortados mesmo no
    // estado normal, porque a coluna dos controles reservava 48%
    // da tela invisivel e sobravam so ~239 dp para o texto.
    private fun textWidth(
        controls: Boolean, lyrics: Boolean, queue: Boolean
    ): Float = carInfoRowWidthDp(891f, controls, lyrics, queue) - 128f

    @Test
    fun ociosoUsaLarguraLivre() {
        assertEquals(703f, textWidth(false, false, false), 0.1f)
    }

    @Test
    fun controlesEncolhemParaEsquerda() {
        assertEquals(239.3f, textWidth(true, false, false), 0.1f)
    }

    @Test
    fun letraSemControlesFicaNaColunaEsquerda() {
        // Antes do painel da letra, que ocupa 49% da direita.
        assertEquals(296.4f, textWidth(false, true, false), 0.1f)
        assertEquals(239.3f, textWidth(true, true, false), 0.1f)
    }

    @Test
    fun filaAbertaNaoInvadePainel() {
        assertEquals(239.3f, textWidth(false, false, true), 0.1f)
    }

    @Test
    fun ociosoSempreMaisLargoQueOsOutrosEstados() {
        val ocioso = textWidth(false, false, false)
        assertTrue(ocioso > textWidth(true, false, false))
        assertTrue(ocioso > textWidth(false, true, false))
        assertTrue(ocioso > textWidth(false, false, true))
    }
}
