package com.emery.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LyricMatchTest {
    private val duet = trackSignature(
        "Stephen Sanchez & Em Beihold - Until I Found You", "Stephen Sanchez",
        "Until I Found You (Em Beihold Version) - Single"
    )
    private val original = trackSignature("Until I Found You", "Stephen Sanchez", "Until I Found You")

    private fun m(w: TrackSignature, t: String, a: String, al: String, s: Double = 176.0) =
        matchTrack(w, 176.0, t, a, al, s)

    @Test fun signature() {
        assertEquals("Until I Found You", duet.title)
        assertEquals(listOf("Em Beihold"), duet.guests)
        assertTrue(original.guests.isEmpty() && original.versions.isEmpty())
        assertEquals("Song", trackSignature("Song (Official Video)", "X", "").title)
        assertEquals(listOf("B"), trackSignature("Song (feat. B)", "A", "").guests)
        assertEquals(setOf("live"), trackSignature("Song - Ao Vivo", "A", "").versions)
        assertEquals("Live and Let Die", trackSignature("Live and Let Die", "A", "").title)
        assertTrue(trackSignature("Live and Let Die", "A", "").versions.isEmpty())
        assertTrue(trackSignature("Style (Taylor's Version)", "Taylor Swift", "").guests.isEmpty())
        assertTrue(trackSignature("September", "Earth, Wind & Fire", "Best (Deluxe Version)").guests.isNotEmpty())
    }

    @Test fun duetBeatsOriginal() {
        val old = m(duet, "Until I Found You", "Stephen Sanchez", "Until I Found You")!!
        assertTrue(!old.exact)
        val rows = listOf(
            Triple("Until I Found You (with Em Beihold) - Em Beihold Version", "Em Beihold", "Until I Found You (Em Beihold Version)"),
            Triple("Until I Found You (Em Beihold Version)", "Em Beihold", "Until I Found You (Em Beihold Version)"),
            Triple("Until I Found You (Em Beihold)", "Stephen Sanchez; Em Beihold", "Until I Found You (Em Beihold)"),
            Triple("Until I Found You (Em Beihold Version)", "Stephen Sanchez , Em Beihold Feat. Em Beihold", "Until I Found You (Em Beihold Version)"),
            Triple("Until I Found You (with Em Beihold) - Em Beihold Version", "Stephen Sanchez/Em Beihold", "Until I Found You (Em Beihold Version)")
        )
        for ((t, a, al) in rows) {
            val found = m(duet, t, a, al)
            assertNotNull("$t / $a", found)
            assertTrue("$t / $a", found!!.exact)
            assertTrue(found.score > old.score)
        }
    }

    @Test fun originalIgnoresDuetAndPiano() {
        val plain = m(original, "Until I Found You", "Stephen Sanchez", "Until I Found You")!!
        val duetRow = m(original, "Until I Found You (Em Beihold Version)", "Stephen Sanchez, Em Beihold", "x")!!
        val piano = m(original, "Until I Found You", "Stephen Sanchez", "Until I Found You (Piano Version) - Single")!!
        assertTrue(plain.exact && !duetRow.exact && !piano.exact)
        assertTrue(plain.score > duetRow.score && plain.score > piano.score)
    }

    @Test fun rejects() {
        assertNull(m(original, "Until I Found You", "Someone Else", ""))
        assertNull(m(original, "Another Song", "Stephen Sanchez", ""))
        assertNull(m(original, "Until I Found You", "Stephen Sanchez", "", 333.0))
        val september = trackSignature("September", "Earth, Wind & Fire", "")
        assertTrue(m(september, "September", "Earth, Wind & Fire", "")!!.exact)
    }
}
