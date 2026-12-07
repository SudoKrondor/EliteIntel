package elite.intel.hud.ui

import elite.intel.hud.store.Brightness
import org.junit.Assert.assertEquals
import org.junit.Test

class MenuTest {

    @Test
    fun brightnessStepsDownThenBackToFull() {
        val seen = generateSequence(1f) { Brightness.next(it) }.take(Brightness.LEVELS.size + 1).toList()
        assertEquals(Brightness.LEVELS + 1f, seen)
        // A level no longer offered (an older version's) starts again from the top.
        assertEquals(1f, Brightness.next(0.42f))
        assertEquals(listOf(100, 75, 50, 30), Brightness.LEVELS.map(Brightness::percent))
    }

    @Test
    fun aLicenceIsRewrappedIntoParagraphs() {
        val text = "   Apache License\r\n   Version 2.0\r\n\r\n  1. Definitions.\n\n     \"License\" shall mean\n     the terms\n"
        assertEquals("Apache License Version 2.0\n\n1. Definitions.\n\n\"License\" shall mean the terms", rewrap(text))
    }
}
