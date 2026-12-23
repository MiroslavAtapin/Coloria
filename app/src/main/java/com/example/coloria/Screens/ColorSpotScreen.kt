package com.example.coloria.Screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.example.coloria.Components.AppBar
import com.example.coloria.Components.Button
import com.example.coloria.Components.RecordCapsule
import com.example.coloria.Components.SecondaryButton
import com.example.coloria.R
import com.example.coloria.ui.theme.ColoriaDimensions
import com.example.coloria.ui.theme.ColoriaRadii
import com.example.coloria.ui.theme.ColoriaShadowRenderer
import com.example.coloria.ui.theme.ColoriaShadows
import com.example.coloria.ui.theme.ColoriaShapes
import com.example.coloria.ui.theme.ColoriaSpacing
import com.example.coloria.ui.theme.ColoriaTheme
import com.example.coloria.ui.theme.contentColor
import com.example.coloria.utils.StreakState
import com.example.coloria.utils.rememberHaptics
import com.example.coloria.utils.colorSimilarityPercent
import com.example.coloria.utils.rgbChannels
import kotlin.math.abs
import kotlin.random.Random

private const val GridSize = 3
private val MaxGridWidth = ColoriaDimensions.spotTile * GridSize + ColoriaSpacing.spotTileGap * (GridSize - 1)
private const val WIN_PERCENT = 100
private const val LOSE_PERCENT = 0
private const val MaxChannelShift = 255
private const val CoarseChannelShift = 8

enum class ColorSpotStage {
    Playing,
    Lost,
    Comparing,
}

@Composable
fun ColorSpotScreen(
    onHomeClick: () -> Unit,
    streak: StreakState,
    gameModifier: Modifier = Modifier.fillMaxSize(),
) {
    val haptics = rememberHaptics()
    var round by remember { mutableStateOf(1) }
    var baseColor by remember { mutableStateOf(randomBaseColor()) }
    var spotColor by remember { mutableStateOf(spotColorFor(baseColor, randomSimilarityForRound(1))) }
    var spotIndex by remember { mutableStateOf(randomSpotIndex()) }
    var stage by remember { mutableStateOf(ColorSpotStage.Playing) }
    var pickedIndex by remember { mutableStateOf<Int?>(null) }
    var showRecordCapsule by remember { mutableStateOf(false) }

    fun startRound(roundNumber: Int) {
        round = roundNumber
        baseColor = randomBaseColor()
        spotColor = spotColorFor(baseColor, randomSimilarityForRound(roundNumber))
        spotIndex = randomSpotIndex()
        pickedIndex = null
        stage = ColorSpotStage.Playing
    }

    fun nextRound() {
        startRound(round + 1)
    }

    fun restartGame() {
        startRound(1)
        showRecordCapsule = false
    }

    fun onTileClick(index: Int) {
        if (stage != ColorSpotStage.Playing) return

        if (index == spotIndex) {
            streak.applyRound(WIN_PERCENT)
            showRecordCapsule = streak.isRecordBeatenJustNow
            if (showRecordCapsule) haptics.newRecord() else haptics.buttonTap()
            streak.consumeRecordBeaten()
            nextRound()
        } else {
            streak.applyRound(LOSE_PERCENT)
            haptics.error()
            pickedIndex = index
            stage = ColorSpotStage.Lost
        }
    }

    if (stage == ColorSpotStage.Comparing) {
        ColorSpotComparison(
            baseColor = baseColor,
            spotColor = spotColor,
            onClose = { stage = ColorSpotStage.Lost },
        )
        return
    }

    Column(
        modifier = gameModifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppBar(
            soccer = streak.soccer,
            record = streak.record,
            isRecordBeaten = streak.isRecordBeaten,
            isRecordVisible = streak.isRecordLoaded,
            onLeftIconClick = onHomeClick,
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            val tileGap = ColoriaSpacing.spotTileGap
            val gridWidth = minOf(maxWidth, MaxGridWidth, maxHeight * 0.6f)
                .coerceAtLeast(tileGap * (GridSize - 1))
            val tileSize = (gridWidth - tileGap * (GridSize - 1)) / GridSize
            val isLost = stage == ColorSpotStage.Lost

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()).padding(vertical = ColoriaSpacing.sm),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(ColoriaSpacing.sm),
                    ) {
                        if (isLost) {
                            Text(
                                text = stringResource(R.string.color_spot_game_over),
                                style = ColoriaTheme.typography.titleLarge,
                                color = ColoriaTheme.colors.textPrimary,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = stringResource(R.string.color_spot_try_again),
                                style = ColoriaTheme.typography.bodyMedium,
                                color = ColoriaTheme.colors.textSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }

                        if (showRecordCapsule) {
                            RecordCapsule(text = stringResource(R.string.record_new))
                        }
                    }
                }

                ColorSpotGrid(
                    baseColor = baseColor,
                    spotColor = spotColor,
                    spotIndex = spotIndex,
                    pickedIndex = pickedIndex,
                    tileSize = tileSize,
                    tileGap = tileGap,
                    isRevealed = isLost,
                    onTileClick = ::onTileClick,
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = ColoriaSpacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(ColoriaSpacing.sm, Alignment.CenterVertically),
                ) {
                    if (isLost) {
                        Button(
                            text = stringResource(R.string.action_retry),
                            onClick = ::restartGame,
                            modifier = Modifier.width(gridWidth),
                        )
                        SecondaryButton(
                            text = stringResource(R.string.color_spot_show_colors),
                            onClick = { stage = ColorSpotStage.Comparing },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorSpotComparison(baseColor: Color, spotColor: Color, onClose: () -> Unit) {
    BackHandler(onBack = onClose)

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            val half = Modifier.fillMaxWidth().weight(1f)
            ComparisonHalf(baseColor, stringResource(R.string.color_compare_yours), half)
            ComparisonHalf(spotColor, stringResource(R.string.color_compare_target), half)
        }
        Button(
            text = stringResource(R.string.action_back),
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(horizontal = ColoriaSpacing.screenHorizontal)
                .padding(bottom = ColoriaSpacing.lg)
                .width(MaxGridWidth),
        )
    }
}

@Composable
private fun ComparisonHalf(color: Color, label: String, modifier: Modifier) {
    val textColor = color.contentColor()
    Column(
        modifier = modifier.background(color),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ColoriaSpacing.xs, Alignment.CenterVertically),
    ) {
        Text(
            text = label,
            style = ColoriaTheme.typography.titleLarge,
            color = textColor,
        )
        Text(
            text = color.rgbChannels(),
            style = ColoriaTheme.typography.bodyMedium,
            color = textColor,
        )
    }
}

@Composable
private fun ColorSpotGrid(
    baseColor: Color,
    spotColor: Color,
    spotIndex: Int,
    pickedIndex: Int?,
    tileSize: Dp,
    tileGap: Dp,
    isRevealed: Boolean,
    onTileClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(tileGap),
    ) {
        repeat(GridSize) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(tileGap)) {
                repeat(GridSize) { column ->
                    val index = row * GridSize + column

                    val markIconRes = when {
                        isRevealed && index == spotIndex -> R.drawable.ic_check
                        isRevealed && index == pickedIndex -> R.drawable.ic_x
                        else -> null
                    }

                    ColorSpotTile(
                        color = if (index == spotIndex) spotColor else baseColor,
                        markIconRes = markIconRes,
                        tileSize = tileSize,
                        isClickable = !isRevealed,
                        onClick = { onTileClick(index) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorSpotTile(
    color: Color,
    markIconRes: Int?,
    tileSize: Dp,
    isClickable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(tileSize)
            .drawBehind {
                ColoriaShadowRenderer.run {
                    drawShadow(
                        size = size,
                        cornerRadiusPx = ColoriaRadii.Small.toPx(),
                        shadow = ColoriaShadows.Small,
                    )
                }
            }
            .background(color, ColoriaShapes.Small)
            .clip(ColoriaShapes.Small)
            .clickable(enabled = isClickable, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (markIconRes != null) {
            Icon(
                painter = painterResource(markIconRes),
                contentDescription = null,
                tint = color.contentColor(),
                modifier = Modifier.size(ColoriaDimensions.iconMedium),
            )
        }
    }
}

private fun randomSpotIndex(): Int = (0 until GridSize * GridSize).random()

private fun similarityRangeForRound(round: Int): IntRange = when {
    round <= 3 -> 76..80
    round <= 6 -> 82..86
    round <= 9 -> 88..92
    round <= 12 -> 93..96
    else -> 96..98
}

private fun randomSimilarityForRound(round: Int): Int = similarityRangeForRound(round).random()

private fun randomBaseColor(): Color {
    val hue = (0 until 360).random().toFloat()
    val saturation = 0.35f + Random.nextFloat() * 0.45f
    val value = 0.55f + Random.nextFloat() * 0.30f

    return Color.hsv(hue, saturation, value)
}

internal fun spotColorFor(base: Color, targetSimilarity: Int): Color {
    var bestChannel = 0
    var bestShift = 0
    var bestGap = Int.MAX_VALUE

    for (channel in 0..2) {
        for (sign in ShiftDirections) {
            var shift = 0
            while (shift <= MaxChannelShift) {
                val gap = similarityGap(base, channel, sign * shift, targetSimilarity)
                if (gap < bestGap) {
                    bestGap = gap
                    bestChannel = channel
                    bestShift = sign * shift
                }
                shift += CoarseChannelShift
            }
        }
    }

    val from = (bestShift - CoarseChannelShift).coerceAtLeast(-MaxChannelShift)
    val to = (bestShift + CoarseChannelShift).coerceAtMost(MaxChannelShift)

    for (shift in from..to) {
        val gap = similarityGap(base, bestChannel, shift, targetSimilarity)
        if (gap < bestGap) {
            bestGap = gap
            bestShift = shift
        }
    }

    return shiftedChannelColor(base, bestChannel, bestShift)
}

private val ShiftDirections = intArrayOf(1, -1)

private fun similarityGap(base: Color, channel: Int, shift: Int, target: Int): Int =
    abs(colorSimilarityPercent(base, shiftedChannelColor(base, channel, shift)) - target)

private fun shiftedChannelColor(base: Color, channel: Int, shift: Int): Color {
    val delta = shift / 255f

    return when (channel) {
        0 -> base.copy(red = (base.red + delta).coerceIn(0f, 1f))
        1 -> base.copy(green = (base.green + delta).coerceIn(0f, 1f))
        else -> base.copy(blue = (base.blue + delta).coerceIn(0f, 1f))
    }
}

@Preview(showBackground = true)
@Composable
fun ColorSpotPreview() {
    ColorSpotScreen(
        onHomeClick = {},
        streak = remember { StreakState() },
    )
}
