package com.example.coloria.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProgressPulsesTest {
    @Test
    fun countdownAndScoresUseTheSameRamp() {
        for (target in listOf(25, 80, 100, 2000, 3000)) {
            val pulses = ProgressPulses()
            val amplitudes = (0..6).map { step ->
                val value = target * step / 6f
                progressAmplitude(requireNotNull(pulses.next(value, target, step * 100L)))
            }
            assertEquals(listOf(60, 63, 72, 87, 108, 135, 168), amplitudes)
        }
    }

    @Test
    fun skipsZeroTargetsRepeatedStepsAndRapidFrames() {
        val pulses = ProgressPulses()
        assertNull(pulses.next(0f, 0, 0L))
        assertEquals(0f, pulses.next(0f, 80, 0L))
        assertNull(pulses.next(20f, 80, 16L))
        assertNull(pulses.next(1f, 80, 100L))
        assertEquals(1f, pulses.next(80f, 80, 800L))
        assertNull(pulses.next(80f, 80, 900L))
    }
}