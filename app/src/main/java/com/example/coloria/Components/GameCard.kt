package com.example.coloria.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import com.example.coloria.ui.theme.ColoriaRadii
import com.example.coloria.ui.theme.ColoriaShapes
import com.example.coloria.ui.theme.ColoriaShadowRenderer
import com.example.coloria.ui.theme.ColoriaShadows
import com.example.coloria.ui.theme.ColoriaSpacing
import com.example.coloria.ui.theme.ColoriaTheme
import com.example.coloria.ui.theme.contentColor

private const val CardAspectRatio = 370f / 430f

@Composable
fun GameCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = rememberRandomCardColor(),
    splitColor: Color? = null,
    splitLabels: Pair<String, String>? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val shape = ColoriaShapes.Field

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(CardAspectRatio)
            .drawBehind {
                ColoriaShadowRenderer.run {
                    drawShadow(
                        size = size,
                        cornerRadiusPx = ColoriaRadii.Field.toPx(),
                        shadow = ColoriaShadows.Medium,
                    )
                }
            }
            .background(backgroundColor, shape)
            .clip(shape)
            .drawBehind {
                if (splitColor != null) {
                    drawRect(
                        color = splitColor,
                        topLeft = Offset(size.width / 2f, 0f),
                        size = Size(size.width / 2f, size.height),
                    )
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(ColoriaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(ColoriaSpacing.lg),
            content = content,
        )

        if (splitLabels != null && splitColor != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(
                        start = ColoriaSpacing.lg,
                        end = ColoriaSpacing.lg,
                        bottom = ColoriaSpacing.lg,
                    ),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                SplitLabel(
                    text = splitLabels.first,
                    backgroundColor = backgroundColor,
                    modifier = Modifier.weight(1f),
                )
                SplitLabel(
                    text = splitLabels.second,
                    backgroundColor = splitColor,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SplitLabel(
    text: String,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = ColoriaTheme.typography.bodyMedium,
        color = backgroundColor.contentColor(),
        textAlign = TextAlign.Center,
        modifier = modifier,
    )
}

@Composable
private fun rememberRandomCardColor(): Color = remember {
    Color(
        red = (0..255).random(),
        green = (0..255).random(),
        blue = (0..255).random(),
    )
}
