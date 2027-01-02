package com.emery.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetLayoutTest {
    @Test
    fun umaLinhaVaiDeitado() {
        assertEquals(WidgetShape.ROW, widgetPlan(313, 78).shape)
    }

    @Test
    fun duasLinhasPoeACapaAoLado() {
        assertEquals(WidgetPlan(WidgetShape.SIDE, 142), widgetPlan(313, 170))
    }

    @Test
    fun grandeEmpilhaEACapaCresce() {
        val small = widgetPlan(313, 320)
        val big = widgetPlan(313, 420)
        assertEquals(WidgetShape.TALL, small.shape)
        assertTrue(big.cover > small.cover)
    }

    @Test
    fun capaSempreCabe() {
        for (width in 150..600 step 7) for (height in 48..600 step 7) {
            val cover = widgetPlan(width, height).cover
            assertTrue("$width x $height", cover == 0 || (cover <= width && cover <= height))
        }
    }
}
