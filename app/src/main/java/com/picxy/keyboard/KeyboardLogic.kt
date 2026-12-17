package com.picxy.keyboard

/**
 * Pure keyboard layout & state logic — no Android dependencies (unit-testable on JVM).
 * The InputMethodService only renders what this object decides.
 */
object KeyboardLogic {

    val letterRows: List<List<String>> = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("z", "x", "c", "v", "b", "n", "m")
    )

    val symbolRows: List<List<String>> = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("-", "/", ":", ";", "(", ")", "$", "&", "@", "\""),
        listOf("+", "=", "*", "#", "%", "?", "!", "'", ".")
    )

    fun rows(symbols: Boolean): List<List<String>> = if (!symbols) letterRows else symbolRows

    /** Letter keys honor shift; symbol keys never case-transform. */
    fun displayChar(base: String, shift: Boolean, isLetter: Boolean): String =
        if (isLetter && shift) base.uppercase() else base

    /** Mode key caption: "123" on the letter page, "ABC" on the symbol page. */
    fun modeLabel(symbols: Boolean): String = if (symbols) "ABC" else "123"

    fun nextShift(shift: Boolean): Boolean = !shift

    fun nextMode(symbols: Boolean): Boolean = !symbols
}
