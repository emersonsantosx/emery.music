package com.emery.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayMeterTest {
    private fun PlayMeter.listen(id: String, from: Long, to: Long, duration: Long = 200_000): Int {
        var times = 0
        var now = from
        while (now <= to) {
            if (tick(id, true, now, duration)) times++
            now += 2000
        }
        return times
    }

    @Test fun contaUmaVezDepoisDeTrintaSegundos() {
        val meter = PlayMeter()
        assertEquals(0, meter.listen("a", 0, 28_000))
        assertEquals(1, meter.listen("a", 30_000, 120_000))
    }

    @Test fun musicaCurtaContaNaMetade() {
        assertEquals(1, PlayMeter().listen("a", 0, 12_000, duration = 20_000))
    }

    @Test fun pausaNaoContaComoOuvir() {
        val meter = PlayMeter()
        meter.listen("a", 0, 20_000)
        assertFalse(meter.tick("a", false, 22_000, 200_000))
        assertFalse(meter.tick("a", true, 500_000, 200_000))
        assertFalse(meter.tick("a", true, 502_000, 200_000))
        assertEquals(1, meter.listen("a", 504_000, 520_000))
    }

    @Test fun repetirContaDeNovo() {
        val meter = PlayMeter()
        assertEquals(1, meter.listen("a", 0, 40_000))
        meter.restart()
        assertEquals(1, meter.listen("a", 40_000, 80_000))
    }

    @Test fun juntarCopiaNaoSomaDobrado() {
        val now = mapOf("x" to PlayCount(5, 10, 1))
        val merged = mergePlayCounts(
            now, mapOf("x" to PlayCount(3, 20, 9), "y" to PlayCount(2, 5, 9))
        )
        assertEquals(PlayCount(5, 20, 1), merged["x"])
        assertTrue("y" in merged)
    }

    @Test fun desligarAleatorioVoltaAOrdemDeOrigem() {
        val source = listOf(1L, 2L, 3L, 4L)
        val queue = listOf(3L, 1L, 4L, 9L, 2L)
        assertEquals(
            listOf(1L, 2L, 3L, 4L, 9L),
            reorderForShuffle(queue, source, 0, false) { it }
        )
    }

    @Test fun ligarAleatorioMantemOQueJaPassou() {
        val queue = (1L..20L).toList()
        val result = reorderForShuffle(queue, queue, 4, true) { it }
        assertEquals(queue.take(5), result.take(5))
        assertEquals(queue.toSet(), result.toSet())
    }
}
