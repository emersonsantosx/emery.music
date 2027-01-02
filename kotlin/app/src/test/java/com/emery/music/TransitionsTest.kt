package com.emery.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TransitionsTest {
    @Test fun faixaSeguinteDoAlbumFicaEmendada() {
        assertTrue(continuesAlbum("X", "a", 1003, "X", "a", 1004))
        assertTrue(continuesAlbum("X", "a", 0, "X", "a", 0))
        assertTrue(continuesAlbum("X", "a", null, "X", "a", 7))
    }

    @Test fun outraOrdemOuOutroAlbumMisturam() {
        assertFalse(continuesAlbum("X", "a", 1, "X", "a", 5))
        assertFalse(continuesAlbum("X", "a", 2, "X", "a", 1))
        assertFalse(continuesAlbum("X", "a", 1, "Y", "a", 2))
        assertFalse(continuesAlbum("X", "a", 1, "X", "b", 2))
        assertFalse(continuesAlbum("Álbum desconhecido", "a", 1, "Álbum desconhecido", "a", 2))
        assertFalse(continuesAlbum(null, null, 1, null, null, 2))
    }

    @Test fun duracaoDaTrocaManual() {
        assertEquals(0L, manualFadeMs("nenhum", 400, 8))
        assertEquals(400L, manualFadeMs("curto", 400, 8))
        assertEquals(8000L, manualFadeMs("crossfade", 400, 8))
        assertEquals(5000L, manualFadeMs("crossfade", 400, 0))
    }
}
