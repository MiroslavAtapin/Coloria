package com.example.coloria.utils

import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalView

@Composable
internal fun rememberHaptics(): Haptics {
    val view = LocalView.current
    val enabled = rememberUpdatedState(LocalAppSettings.current.vibrationEnabled)
    return remember(view) { Haptics(view) { enabled.value } }
}

internal class Haptics(private val view: View, private val isEnabled: () -> Boolean) {
    private val device by lazy {
        val context = view.context
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }
    }

    private val touch by lazy {
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
    }

    fun buttonTap() = play(HapticFeedbackConstants.CLOCK_TICK) {
        VibrationEffect.createOneShot(7L, 22)
    }

    fun progress(fraction: Float) {
        val fallback = if (fraction >= 0.5f) HapticFeedbackConstants.CLOCK_TICK else null
        play(fallback) { VibrationEffect.createOneShot(9L, progressAmplitude(fraction)) }
    }

    fun newRecord() = play(
        if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.VIRTUAL_KEY
    ) {
        VibrationEffect.createWaveform(longArrayOf(12, 54, 18), intArrayOf(36, 0, 65), -1)
    }

    fun error() = play(
        if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
    ) {
        VibrationEffect.createOneShot(42L, 145)
    }

    @Suppress("DEPRECATION")
    private inline fun play(fallback: Int?, effect: () -> VibrationEffect) {
        if (!isEnabled() || !view.hasWindowFocus() || !view.isHapticFeedbackEnabled) return
        try {
            val motor = device ?: return
            if (!motor.hasVibrator()) return
            if (Build.VERSION.SDK_INT < 26 || !motor.hasAmplitudeControl()) {
                if (fallback != null) view.performHapticFeedback(fallback)
                return
            }
            if (Build.VERSION.SDK_INT < 33 && Settings.System.getInt(
                    view.context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1
                ) == 0) return
            motor.vibrate(effect(), touch)
        } catch (_: SecurityException) {
            return
        }
    }
}

internal fun progressAmplitude(fraction: Float): Int {
    val progress = fraction.coerceIn(0f, 1f)
    return 8 + (40 * progress * progress).toInt()
}

internal class ProgressPulses {
    companion object {
        const val Steps = 6
    }

    private var lastStep = -1
    private var lastTime = -100L

    fun next(current: Float, target: Int, elapsedMs: Long): Float? {
        if (target <= 0) return null
        val fraction = (current / target).coerceIn(0f, 1f)
        val step = ((current * Steps / target) + 0.000001f).toInt().coerceIn(0, Steps)
        if (step <= lastStep || elapsedMs - lastTime < 75L) return null
        lastStep = step
        lastTime = elapsedMs
        return fraction
    }
}
