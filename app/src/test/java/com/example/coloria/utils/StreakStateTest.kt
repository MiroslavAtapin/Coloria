package com.example.coloria.utils

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreakStateTest {

    private fun createStreak(storedRecord: Int = 0): StreakState = StreakState(
        storage = InMemoryStreakStorage(storedRecord),
        scope = CoroutineScope(Dispatchers.Unconfined),
    )

    @Test
    fun successfulRoundsGrowStreak() {
        val streak = createStreak()

        streak.applyRound(90)
        streak.applyRound(100)

        assertEquals(2, streak.soccer)
        assertEquals(2, streak.record)
    }

    @Test
    fun roundBelowThresholdResetsStreak() {
        val streak = createStreak()

        streak.applyRound(95)
        streak.applyRound(84)

        assertEquals(0, streak.soccer)
        assertEquals(1, streak.record)
    }

    @Test
    fun recordKeepsStoredValueUntilBeaten() {
        val streak = createStreak(storedRecord = 5)

        streak.applyRound(90)

        assertEquals(1, streak.soccer)
        assertEquals(5, streak.record)
    }

    @Test
    fun recordBeatIsReportedOncePerStreak() {
        val streak = createStreak(storedRecord = 1)

        streak.applyRound(90)
        streak.applyRound(90)
        assertTrue(streak.isRecordBeatenJustNow)

        streak.consumeRecordBeaten()
        assertFalse(streak.isRecordBeatenJustNow)

        streak.applyRound(90)
        assertFalse(streak.isRecordBeatenJustNow)
    }

    @Test
    fun newStreakReportsRecordBeatAgain() {
        val streak = createStreak(storedRecord = 1)

        streak.applyRound(90)
        streak.applyRound(90)
        streak.consumeRecordBeaten()

        streak.applyRound(0)
        repeat(3) { streak.applyRound(90) }

        assertTrue(streak.isRecordBeatenJustNow)
    }
}