package com.example.coloria.utils

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorDifferenceTest {

    @Test
    fun identicalColorsAreFullySimilar() {
        assertEquals(100, colorSimilarityPercent(Color.Red, Color.Red))
    }

    @Test
    fun blackAndWhiteAreFullyDifferent() {
        assertEquals(0, colorSimilarityPercent(Color.Black, Color.White))
    }

    @Test
    fun similarityIsSymmetric() {
        val first = Color(0xFF3366CC)
        val second = Color(0xFF99CC33)

        assertEquals(
            colorSimilarityPercent(first, second),
            colorSimilarityPercent(second, first),
        )
    }

    @Test
    fun similarColorsScoreHigherThanDistantOnes() {
        val base = Color(0xFF3366CC)
        val close = Color(0xFF3A6DD0)
        val distant = Color(0xFFCC6633)

        assertTrue(colorSimilarityPercent(base, close) > colorSimilarityPercent(base, distant))
    }
}