package com.example.coloria.Screens

import androidx.compose.ui.graphics.Color
import com.example.coloria.utils.colorSimilarityPercent
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class SpotColorTest {

    private val baseColors = listOf(
        Color(0xFFB33A3A),
        Color(0xFF3A6DB3),
        Color(0xFF4CAF50),
        Color(0xFF8E44AD),
        Color(0xFFCC8800),
    )

    @Test
    fun spotColorMatchesRequestedSimilarity() {
        for (base in baseColors) {
            for (target in listOf(78, 84, 90, 94, 97)) {
                val spot = spotColorFor(base, target)
                val actual = colorSimilarityPercent(base, spot)

                assertTrue(
                    "base=$base target=$target actual=$actual",
                    abs(actual - target) <= 2,
                )
            }
        }
    }

    @Test
    fun spotColorDiffersFromBase() {
        for (base in baseColors) {
            assertTrue(spotColorFor(base, 90) != base)
        }
    }
}