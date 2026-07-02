package com.judith.postit

import androidx.compose.ui.graphics.Color
import java.time.LocalDate

val PaperColors = listOf(
    Color(0xFFFFD93D), // sunshine yellow
    Color(0xFFFF6F91), // hot pink
    Color(0xFF4FC3F7), // sky blue
    Color(0xFF6FCF97), // fresh green
    Color(0xFFFF9F45), // tangerine orange
    Color(0xFFB983FF), // vivid purple
    Color(0xFFFF5C5C), // coral red
    Color(0xFF4DD0C8)  // turquoise
)

val PinRed = Color(0xFFE53935)

private fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

private fun positiveMod(value: Long, modulus: Int): Int =
    (((value % modulus) + modulus) % modulus).toInt()

fun todaysPaperColor(): Color = PaperColors[positiveMod(todayEpochDay(), PaperColors.size)]

fun paperColorFor(overrideIndex: Int?): Color =
    overrideIndex?.let { PaperColors.getOrNull(it) } ?: todaysPaperColor()
