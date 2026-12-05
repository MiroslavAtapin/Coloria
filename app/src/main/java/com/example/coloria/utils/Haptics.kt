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
    override fun success() = Unit
    override fun error() = Unit
    override fun record() = Unit
    override fun timerStart() = Unit
    override fun timerPulse(intensity: Float) = Unit
    override fun resultPulse(intensity: Float) = Unit
    override fun cancel() = Unit
}

val LocalHaptics = compositionLocalOf<Haptics> { NoHaptics }

/**
 * Soft, short and clearly noticeable haptic feedback for Coloria.
 *
 * The timer deliberately uses the same pulse curve as the result animation,
 * so both interactions have the same soft tactile character.
 */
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

        // Prefer Android's system-managed, subtle touch feedback.
        if (performSystemHaptic(HapticFeedbackConstants.VIRTUAL_KEY)) return

        oneShot(
            durationMs = PressDurationMs,
            intensity = PressIntensity,
        )
    }

    override fun selection() {
        if (!isActive()) return

        if (performSystemHaptic(HapticFeedbackConstants.CLOCK_TICK)) return

        oneShot(
            durationMs = SelectionDurationMs,
            intensity = SelectionIntensity,
        )
    }

    override fun success() {
        if (!isActive()) return

        oneShot(
            durationMs = SuccessDurationMs,
            intensity = SuccessIntensity,
        )
    }

    override fun error() {
        if (!isActive()) return

        waveform(
            timings = longArrayOf(
                0L,
                ErrorPulseDurationMs,
                ErrorGapMs,
                ErrorPulseDurationMs,
            ),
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

        oneShot(
            durationMs = TimerStartDurationMs,
            intensity = TimerStartIntensity,
        )
    }

    override fun timerPulse(intensity: Float) {
        // Keep timer pulses identical in character to result pulses.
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

        // performHapticFeedback can return false; only treat it as handled
        // when Android confirms that feedback was performed.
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
            target.vibrate(
                VibrationEffect.createOneShot(duration, level),
            )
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
                VibrationEffect.createWaveform(
                    timings,
                    amplitudes,
                    NoRepeat,
                ),
            )
        } else {
            // Use the legacy waveform API rather than one long vibration.
            // This preserves the pauses between soft pulses on older Android.
            @Suppress("DEPRECATION")
            target.vibrate(timings, NoRepeat)
        }
    }

    private fun amplitude(intensity: Float): Int {
        val clamped = intensity.coerceIn(0f, 1f)

        // Devices without amplitude control cannot vary strength in software.
        // Short pulse durations still help keep their feedback restrained.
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

        // Subtle interaction feedback.
        const val PressDurationMs = 9L
        const val PressIntensity = 0.25f

        const val SelectionDurationMs = 7L
        const val SelectionIntensity = 0.18f

        // A single, warm-feeling confirmation pulse.
        const val SuccessDurationMs = 17L
        const val SuccessIntensity = 0.55f

        // Two short, gentle pulses instead of a harsh warning buzz.
        const val ErrorPulseDurationMs = 12L
        const val ErrorGapMs = 68L
        const val ErrorIntensity = 0.34f

        // Three restrained pulses with a gradual increase.
        const val RecordFirstDurationMs = 12L
        const val RecordSecondDurationMs = 14L
        const val RecordThirdDurationMs = 17L
        const val RecordGapMs = 58L
        const val RecordFirstIntensity = 0.25f
        const val RecordSecondIntensity = 0.34f
        const val RecordThirdIntensity = 0.44f

        const val TimerStartDurationMs = 16L
        const val TimerStartIntensity = 0.48f

        // Preserve the existing result-pulse feel; timerPulse uses this curve too.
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
