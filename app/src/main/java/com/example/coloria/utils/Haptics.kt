
package com.example.coloria.utils

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

interface Haptics {
    fun press()
    fun selection()
    fun toggle()
    fun success()
    fun error()
    fun record()
    fun timerStart()
    fun timerPulse(intensity: Float)
    fun resultPulse(intensity: Float)
    fun cancel()
}

object NoHaptics : Haptics {
    override fun press() = Unit
    override fun selection() = Unit
    override fun toggle() = Unit
    override fun success() = Unit
    override fun error() = Unit
    override fun record() = Unit
    override fun timerStart() = Unit
    override fun timerPulse(intensity: Float) = Unit
    override fun resultPulse(intensity: Float) = Unit
    override fun cancel() = Unit
}

val LocalHaptics = compositionLocalOf<Haptics> { NoHaptics }

class AndroidHaptics(
    context: Context,
    private val view: View?,
) : Haptics {

    var enabled: Boolean = true
        set(value) {
            if (field && !value) cancel()
            field = value
        }

    private val vibrator: Vibrator? = resolveVibrator(context)

    private val hasAmplitudeControl: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                vibrator?.hasAmplitudeControl() == true

    override fun press() {
        if (!isActive()) return
        if (performSystemHaptic(HapticFeedbackConstants.VIRTUAL_KEY)) return

        oneShot(PressDurationMs, PressIntensity)
    }

    override fun selection() {
        if (!isActive()) return
        if (performSystemHaptic(HapticFeedbackConstants.CLOCK_TICK)) return

        oneShot(SelectionDurationMs, SelectionIntensity)
    }

    override fun toggle() {
        if (!isActive()) return

        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.SEGMENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }

        if (performSystemHaptic(constant)) return

        oneShot(ToggleDurationMs, ToggleIntensity)
    }

    override fun success() {
        if (!isActive()) return
        oneShot(SuccessDurationMs, SuccessIntensity)
    }

    override fun error() {
        if (!isActive()) return

        waveform(
            timings = longArrayOf(0L, ErrorPulseDurationMs, ErrorGapMs, ErrorPulseDurationMs),
            amplitudes = intArrayOf(
                0,
                amplitude(ErrorIntensity),
                0,
                amplitude(ErrorIntensity),
            ),
        )
    }

    override fun record() {
        if (!isActive()) return

        waveform(
            timings = longArrayOf(
                0L,
                RecordFirstDurationMs,
                RecordGapMs,
                RecordSecondDurationMs,
                RecordGapMs,
                RecordThirdDurationMs,
            ),
            amplitudes = intArrayOf(
                0,
                amplitude(RecordFirstIntensity),
                0,
                amplitude(RecordSecondIntensity),
                0,
                amplitude(RecordThirdIntensity),
            ),
        )
    }

    override fun timerStart() {
        if (!isActive()) return
        oneShot(TimerStartDurationMs, TimerStartIntensity)
    }

    override fun timerPulse(intensity: Float) {
        resultPulse(intensity)
    }

    override fun resultPulse(intensity: Float) {
        if (!isActive()) return

        val progress = intensity.coerceIn(0f, 1f)

        oneShot(
            durationMs = lerp(
                ResultPulseMinDurationMs,
                ResultPulseMaxDurationMs,
                progress,
            ).toLong(),
            intensity = lerp(
                ResultPulseMinIntensity,
                ResultPulseMaxIntensity,
                progress,
            ),
        )
    }

    override fun cancel() {
        vibrator?.cancel()
    }

    private fun isActive(): Boolean =
        enabled && vibrator?.hasVibrator() == true

    private fun performSystemHaptic(constant: Int): Boolean {
        val target = view ?: return false
        if (!target.isHapticFeedbackEnabled) return false
        return target.performHapticFeedback(constant)
    }

    private fun oneShot(
        durationMs: Long,
        intensity: Float,
    ) {
        val target = vibrator ?: return
        val duration = durationMs.coerceAtLeast(1L)
        val level = amplitude(intensity)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            target.vibrate(VibrationEffect.createOneShot(duration, level))
        } else {
            @Suppress("DEPRECATION")
            target.vibrate(duration)
        }
    }

    private fun waveform(
        timings: LongArray,
        amplitudes: IntArray,
    ) {
        val target = vibrator ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            target.vibrate(
                VibrationEffect.createWaveform(timings, amplitudes, NoRepeat),
            )
        } else {
            @Suppress("DEPRECATION")
            target.vibrate(timings, NoRepeat)
        }
    }

    private fun amplitude(intensity: Float): Int {
        val clamped = intensity.coerceIn(0f, 1f)

        if (!hasAmplitudeControl) return MaxAmplitude

        return (MaxAmplitude * clamped)
            .toInt()
            .coerceIn(1, MaxAmplitude)
    }

    private fun resolveVibrator(context: Context): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(
                Context.VIBRATOR_MANAGER_SERVICE,
            ) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    private companion object {
        const val NoRepeat = -1
        const val MaxAmplitude = 255

        const val PressDurationMs = 7L
        const val PressIntensity = 0.16f

        const val SelectionDurationMs = 6L
        const val SelectionIntensity = 0.12f

        const val ToggleDurationMs = 7L
        const val ToggleIntensity = 0.12f

        const val SuccessDurationMs = 14L
        const val SuccessIntensity = 0.42f

        const val ErrorPulseDurationMs = 10L
        const val ErrorGapMs = 68L
        const val ErrorIntensity = 0.24f

        const val RecordFirstDurationMs = 10L
        const val RecordSecondDurationMs = 12L
        const val RecordThirdDurationMs = 14L
        const val RecordGapMs = 58L
        const val RecordFirstIntensity = 0.18f
        const val RecordSecondIntensity = 0.25f
        const val RecordThirdIntensity = 0.34f

        const val TimerStartDurationMs = 12L
        const val TimerStartIntensity = 0.32f

        const val ResultPulseMinDurationMs = 12f
        const val ResultPulseMaxDurationMs = 30f
        const val ResultPulseMinIntensity = 0.25f
        const val ResultPulseMaxIntensity = 0.85f
    }
}

private fun lerp(
    start: Float,
    end: Float,
    fraction: Float,
): Float = start + (end - start) * fraction

@Composable
fun HapticsProvider(
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current.applicationContext
    val view = LocalView.current

    val haptics = remember(context, view) {
        AndroidHaptics(context, view)
    }

    SideEffect {
        haptics.enabled = enabled
    }

    CompositionLocalProvider(
        LocalHaptics provides haptics,
        content = content,
    )
}
