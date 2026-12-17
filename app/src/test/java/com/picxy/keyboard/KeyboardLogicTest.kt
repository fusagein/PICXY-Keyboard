package com.picxy.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardLogicTest {

    @Test
    fun rows_lettersHaveQwertyShapeSymbolsHaveDigits() {
        val letters = KeyboardLogic.rows(symbols = false)
        assertEquals(3, letters.size)
        assertEquals(10, letters[0].size)
        assertEquals(9, letters[1].size)
        assertEquals(7, letters[2].size)
        assertEquals("q", letters[0].first())
        assertEquals("m", letters[2].last())

        val symbols = KeyboardLogic.rows(symbols = true)
        assertEquals(3, symbols.size)
        assertEquals("1", symbols[0].first())
        assertEquals("0", symbols[0].last())
        assertTrue(symbols.flatten().none { it.length > 1 })
    }

    @Test
    fun displayChar_shiftOnlyAffectsLetters() {
        assertEquals("Q", KeyboardLogic.displayChar("q", shift = true, isLetter = true))
        assertEquals("q", KeyboardLogic.displayChar("q", shift = false, isLetter = true))
        assertEquals("5", KeyboardLogic.displayChar("5", shift = true, isLetter = false))
    }

    @Test
    fun modeLabel_andToggles_flipState() {
        assertEquals("123", KeyboardLogic.modeLabel(symbols = false))
        assertEquals("ABC", KeyboardLogic.modeLabel(symbols = true))
        assertTrue(KeyboardLogic.nextMode(symbols = false))
        assertFalse(KeyboardLogic.nextMode(symbols = true))
        assertTrue(KeyboardLogic.nextShift(shift = false))
        assertFalse(KeyboardLogic.nextShift(shift = true))
    }
}
