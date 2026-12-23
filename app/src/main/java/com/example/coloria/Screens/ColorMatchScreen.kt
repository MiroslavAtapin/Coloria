
package com.example.coloria.Screens

import android.os.SystemClock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp

import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.compose.rememberKonfettiState
import nl.dionsegijn.konfetti.core.Angle
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter

import java.util.concurrent.TimeUnit

import com.example.coloria.Components.AppBar
import com.example.coloria.Components.Button
import com.example.coloria.Components.ColorPicker
import com.example.coloria.Components.GameCard
import com.example.coloria.Components.RecordCapsule
import com.example.coloria.R
import com.example.coloria.ui.theme.ColoriaSpacing
import com.example.coloria.ui.theme.ColoriaTheme
import com.example.coloria.utils.CountdownTimer
import com.example.coloria.utils.ProgressPulses
import com.example.coloria.utils.STREAK_STEP_PERCENT
import com.example.coloria.utils.rememberHaptics
import com.example.coloria.utils.StreakState
import com.example.coloria.utils.colorSimilarityPercent
import com.example.coloria.utils.logRoundColors
import com.example.coloria.utils.randomResultPhrase
import nl.dionsegijn.konfetti.core.models.Size

private const val PreparationSeconds = 3
private const val MemorizeSeconds = 2
private const val CountingBaseDurationMillis = 400
private const val CountingPerPercentMillis = 5

enum class ColorMatchStage {
    Memorize,
    Pick,
    Result,
}

@Composable
fun ColorMatchScreen(
    onHomeClick: () -> Unit,
    streak: StreakState,
    preparationTimerEnabled: Boolean = true,
) {
    var isPreparing by remember {
        mutableStateOf(preparationTimerEnabled)
    }

    if (isPreparing) {
        PreparationContent(onFinish = { isPreparing = false })
        return
    }

    val konfettiState = rememberKonfettiState()

    val recordParties = listOf(
        Party(
            speed = 15f,
            maxSpeed = 35f,
            damping = 0.88f,
            angle = Angle.RIGHT - 35,
            spread = 100,
            emitter = Emitter(duration = 1500, TimeUnit.MILLISECONDS).perSecond(80),
            position = Position.Relative(0.0, 0.1),
            colors = listOf(
                0xFFFFD166.toInt(),
                0xFFEF476F.toInt(),
                0xFF06D6A0.toInt(),
                0xFF118AB2.toInt()
            ),
            timeToLive = 3500,
            size = listOf(Size.SMALL, Size.MEDIUM, Size.LARGE)
        ),
        Party(
            speed = 15f,
            maxSpeed = 35f,
            damping = 0.88f,
            angle = Angle.LEFT + 35,
            spread = 100,
            emitter = Emitter(duration = 1500, TimeUnit.MILLISECONDS).perSecond(80),
            position = Position.Relative(1.0, 0.1),
            colors = listOf(
                0xFFFFD166.toInt(),
                0xFFEF476F.toInt(),
                0xFF06D6A0.toInt(),
                0xFF118AB2.toInt()
            ),
            timeToLive = 3500,
            size = listOf(Size.SMALL, Size.MEDIUM, Size.LARGE)
        )
    )

    var targetColor by remember { mutableStateOf(randomColor()) }
    var stage by remember { mutableStateOf(ColorMatchStage.Memorize) }
    var pickedColor by remember { mutableStateOf(Color.White) }
    var round by remember { mutableStateOf(0) }
    var similarityPercent by remember { mutableStateOf<Int?>(null) }
    var showRecordCapsule by remember { mutableStateOf(false) }
    var roundFinished by remember { mutableStateOf(false) }
    var pickerWidth by remember { mutableStateOf<Dp?>(null) }

    fun startNewRound() {
        round += 1
        targetColor = randomColor()
        pickedColor = Color.White
        similarityPercent = null
        showRecordCapsule = false
        roundFinished = false
        stage = ColorMatchStage.Memorize
    }

    fun finishRound() {
        if (stage != ColorMatchStage.Pick || roundFinished) return

        roundFinished = true

        val percent = colorSimilarityPercent(targetColor, pickedColor)

        logRoundColors(
            target = targetColor,
            picked = pickedColor,
            similarityPercent = percent,
        )

        streak.applyRound(percent)

        val isNewRecord = streak.isRecordBeatenJustNow

        showRecordCapsule = isNewRecord

        streak.consumeRecordBeaten()

        if (isNewRecord) {
            konfettiState.start(recordParties)
        }

        similarityPercent = percent
        stage = ColorMatchStage.Result
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppBar(
                soccer = streak.soccer,
                record = streak.record,
                isRecordBeaten = streak.isRecordBeaten,
                isRecordVisible = streak.isRecordLoaded,
                onLeftIconClick = onHomeClick,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = ColoriaSpacing.lg),
            ) {
                when (stage) {
                    ColorMatchStage.Memorize ->
                        GameCard(backgroundColor = targetColor)

                    ColorMatchStage.Pick ->
                        GameCard(backgroundColor = pickedColor)

                    ColorMatchStage.Result ->
                        GameCard(
                            backgroundColor = pickedColor,
                            splitColor = targetColor,
                            splitLabels = stringResource(
                                R.string.color_match_your_variant
                            ) to stringResource(
                                R.string.color_match_target_variant
                            ),
                        )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                when (stage) {
                    ColorMatchStage.Memorize -> CountdownTimer(
                        seconds = MemorizeSeconds,
                        onFinish = {
                            stage = ColorMatchStage.Pick
                        },
                    )

                    ColorMatchStage.Pick -> key(round) {
                        ColorPicker(
                            onColorChange = { pickedColor = it },
                            modifier = Modifier.fillMaxSize(),
                            onWidthChange = { pickerWidth = it },
                        )
                    }

                    ColorMatchStage.Result -> ResultContent(
                        percent = similarityPercent ?: 0,
                        showRecordCapsule = showRecordCapsule,
                    )
                }
            }

            if (stage != ColorMatchStage.Memorize) {
                Button(
                    text = if (stage == ColorMatchStage.Pick) {
                        stringResource(R.string.color_match_check)
                    } else {
                        stringResource(R.string.action_retry)
                    },
                    onClick = {
                        if (stage == ColorMatchStage.Pick) {
                            finishRound()
                        } else {
                            startNewRound()
                        }
                    },
                    modifier = Modifier
                        .then(
                            pickerWidth?.let {
                                Modifier.width(it)
                            } ?: Modifier.fillMaxWidth(),
                        )
                        .padding(
                            top = ColoriaSpacing.sm,
                            bottom = ColoriaSpacing.lg,
                        ),
                )
            }
        }

        // Confetti overlay
        KonfettiView(
            state = konfettiState,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun PreparationContent(onFinish: () -> Unit) {
    val haptics = rememberHaptics()
    var secondsLeft by remember {
        mutableStateOf(PreparationSeconds)
    }

    LaunchedEffect(Unit) {
        val duration = PreparationSeconds * 1000L
        val start = SystemClock.uptimeMillis()
        val pulses = ProgressPulses()
        for (tick in 0..ProgressPulses.Steps) {
            val deadline = start + tick * duration / ProgressPulses.Steps
            delay((deadline - SystemClock.uptimeMillis()).coerceAtLeast(0L))
            val elapsed = SystemClock.uptimeMillis() - start
            secondsLeft = ((duration - elapsed + 999) / 1000).toInt().coerceAtLeast(1)
            pulses.next(elapsed.toFloat(), duration.toInt(), elapsed)?.let(haptics::progress)
        }
        onFinish()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            ColoriaSpacing.md,
            Alignment.CenterVertically,
        ),
    ) {
        Text(
            text = secondsLeft.toString(),
            style = ColoriaTheme.typography.headlineLarge,
            color = ColoriaTheme.colors.accentPrimary,
        )

        Text(
            text = stringResource(R.string.color_match_prepare),
            style = ColoriaTheme.typography.bodyLarge,
            color = ColoriaTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ResultContent(
    percent: Int,
    showRecordCapsule: Boolean,
) {
    val phrase = remember(percent) {
        randomResultPhrase(percent)
    }

    val animatedValue = remember {
        Animatable(0f)
    }

    var displayedPercent by remember {
        mutableStateOf(0)
    }

    val haptics = rememberHaptics()
    LaunchedEffect(percent) {
        val pulses = ProgressPulses()
        val start = SystemClock.uptimeMillis()
        displayedPercent = 0
        animatedValue.snapTo(0f)

        animatedValue.animateTo(
            targetValue = percent.toFloat(),
            animationSpec = tween(
                durationMillis = CountingBaseDurationMillis +
                        percent.coerceIn(0, 100) * CountingPerPercentMillis,
                easing = FastOutSlowInEasing,
            ),
        ) {
            displayedPercent = value.toInt()
            pulses.next(value, percent, SystemClock.uptimeMillis() - start)?.let(haptics::progress)
        }

        displayedPercent = percent
        if (showRecordCapsule || percent < STREAK_STEP_PERCENT) {
            delay(90L)
            if (showRecordCapsule) haptics.newRecord() else haptics.error()
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ColoriaSpacing.lg),
    ) {
        if (showRecordCapsule) {
            RecordCapsule(
                text = stringResource(R.string.record_new)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ColoriaSpacing.sm),
        ) {
            Text(
                text = "$displayedPercent%",
                style = ColoriaTheme.typography.headlineMedium,
                color = ColoriaTheme.colors.textPrimary,
            )

            Text(
                text = phrase,
                style = ColoriaTheme.typography.bodyLarge,
                color = ColoriaTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(
                    horizontal = ColoriaSpacing.lg
                ),
            )
        }
    }
}

private fun randomColor(): Color = Color(
    red = (0..255).random(),
    green = (0..255).random(),
    blue = (0..255).random(),
)

@Preview(showBackground = true)
@Composable
fun ColorMatchPreview() {
    ColorMatchScreen(
        onHomeClick = {},
        streak = remember { StreakState() },
    )
}
