
package com.example.coloria.Screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.coloria.R
import com.example.coloria.ui.theme.ColoriaShadowRenderer
import com.example.coloria.ui.theme.ColoriaShadows
import com.example.coloria.ui.theme.ColoriaSpacing
import com.example.coloria.ui.theme.ColoriaTheme
import com.example.coloria.ui.theme.proportionalScreenWidth
import com.example.coloria.utils.LocalHaptics
import com.example.coloria.utils.LocalSoundPlayer

private const val CardAspectRatio = 295f / 176f

private val CardCornerRadius = 24.dp

private val CardGap = ColoriaSpacing.lg

private const val TextBlockWidthFraction = 0.53f

private val TitleToCardsGap = 80.dp

@Composable
fun HomeScreen(
    onGameOneClick: () -> Unit,
    onGameTwoClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val haptics = LocalHaptics.current
    val sounds = LocalSoundPlayer.current

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
            val cardWidth = minOf(proportionalScreenWidth(), maxWidth)
            val cardHeight = cardWidth / CardAspectRatio

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(vertical = ColoriaSpacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(id = R.string.app_name),
                    style = ColoriaTheme.typography.headlineMedium,
                    color = ColoriaTheme.colors.textPrimary,
                )

                Spacer(modifier = Modifier.height(TitleToCardsGap))

                GameEntryCard(
                    width = cardWidth,
                    minHeight = cardHeight,
                    backgroundRes = R.drawable.back_card_1,
                    backgroundColor = Color(0xFF464DEB),
                    textColor = Color.White,
                    label = "01 / ПАМЯТЬ",
                    title = "Подбери цвет",
                    description = "Запомни. Повтори. Попади в тон.",
                    onClick = onGameOneClick,
                )

                Spacer(modifier = Modifier.height(CardGap))

                GameEntryCard(
                    width = cardWidth,
                    minHeight = cardHeight,
                    backgroundRes = R.drawable.back_card_2,
                    backgroundColor = Color(0xFFDCEC92),
                    textColor = ColoriaTheme.colors.textPrimary,
                    label = "02 / ВНИМАНИЕ",
                    title = "Найди отличие",
                    description = "Один оттенок не такой, как все.",
                    onClick = onGameTwoClick,
                )
            }
        }

        Text(
            text = stringResource(R.string.settings_title),
            style = ColoriaTheme.typography.bodyMedium,
            color = ColoriaTheme.colors.textSecondary,
            modifier = Modifier
                .clickable(role = Role.Button) {
                    haptics.press()
                    sounds.playTap()
                    onSettingsClick()
                }
                .padding(horizontal = ColoriaSpacing.lg, vertical = ColoriaSpacing.lg),
        )
    }
}

@Composable
private fun GameEntryCard(
    width: Dp,
    minHeight: Dp,
    @DrawableRes backgroundRes: Int,
    backgroundColor: Color,
    textColor: Color,
    label: String,
    title: String,
    description: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(CardCornerRadius)
    val haptics = LocalHaptics.current
    val sounds = LocalSoundPlayer.current

    Box(
        modifier = Modifier
            .width(width)
            .drawBehind {
                ColoriaShadowRenderer.run {
                    drawShadow(
                        size = size,
                        cornerRadiusPx = CardCornerRadius.toPx(),
                        shadow = ColoriaShadows.Small,
                        shapeColor = backgroundColor,
                    )
                }
            }
            .clip(shape)
            .background(backgroundColor)
            .clickable(
                role = Role.Button,
                onClick = {
                    haptics.press()
                    sounds.playTap()
                    onClick()
                }
            ),
    ) {
        Image(
            painter = painterResource(id = backgroundRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.matchParentSize(),
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth(TextBlockWidthFraction)
                .heightIn(min = minHeight)
                .padding(
                    start = ColoriaSpacing.lg,
                    end = ColoriaSpacing.xs,
                    top = ColoriaSpacing.lg,
                    bottom = ColoriaSpacing.lg,
                ),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = ColoriaTheme.typography.bodySmall,
                color = textColor,
            )
            Text(
                text = title,
                style = ColoriaTheme.typography.titleLarge,
                color = textColor,
            )
            Text(
                text = description,
                style = ColoriaTheme.typography.bodySmall,
                color = textColor,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomePreview(){
    HomeScreen(
        onGameOneClick = {},
        onGameTwoClick = {},
        onSettingsClick = {},
    )
}
