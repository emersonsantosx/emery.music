package com.emery.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaylistFileTest {
    private val songs = listOf(
        M3uSong(1, "Canção", "Ana", "/storage/emulated/0/Music/Ana/01.mp3"),
        M3uSong(2, "Outra", "Bia", "/storage/emulated/0/Music/Bia/01.mp3"),
        M3uSong(3, "Terceira", "Caio", "/storage/emulated/0/Music/c.mp3")
    )

    @Test
    fun oQueSaiVolta() {
        val entries = listOf(M3uEntry(songs[1].path, "Bia - Outra", 200), M3uEntry(songs[0].path, "Ana - Canção", 100))
        val file = parseM3u(encodeM3u("Minha", entries), "x")!!
        assertEquals("Minha", file.name)
        assertEquals(entries, file.entries)
        assertEquals(listOf<Long?>(2, 1), matchM3u(file.entries, songs))
    }

    @Test
    fun outroAparelhoCasaPelaPastaEPeloNome() {
        val text = "C:\\Musicas\\Bia\\01.mp3\r\nfile:///sd/Ana/01.mp3\r\n" +
            "#EXTINF:10,Caio - Terceira\r\nzzz.flac\r\nnaoexiste.mp3\r\n"
        val file = parseM3u(text, "Do PC")!!
        assertEquals("Do PC", file.name)
        assertEquals(listOf<Long?>(2, 1, 3, null), matchM3u(file.entries, songs))
    }

    @Test
    fun latin1EArquivoErrado() {
        assertEquals("Canção", decodeM3uBytes("Canção".toByteArray(Charsets.ISO_8859_1)))
        assertNull(parseM3u("<html>\n</html>", "x"))
        assertNull(parseM3u("#EXTM3U\n", "x"))
    }
}
