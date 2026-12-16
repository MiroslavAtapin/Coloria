
package com.example.coloria.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.example.coloria.ui.theme.ColoriaDimensions
import com.example.coloria.ui.theme.ColoriaRadii
import com.example.coloria.ui.theme.ColoriaSpacing
import com.example.coloria.ui.theme.ColoriaShadowRenderer
import com.example.coloria.ui.theme.ColoriaShadows
import com.example.coloria.ui.theme.ColoriaTheme

@Composable
fun Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = ColoriaTheme.colors.accentPrimary
    val shape = RoundedCornerShape(ColoriaRadii.Maximal)

    Box(
        modifier = modifier
            .drawBehind {
                ColoriaShadowRenderer.run {
                    drawShadow(
                        size = size,
                        cornerRadiusPx = ColoriaRadii.Maximal.toPx(),
                        shadow = ColoriaShadows.Small,
                        shapeColor = backgroundColor,
                    )
                }
            }
            .background(backgroundColor, shape)
            .height(ColoriaDimensions.controlSize)
            .clip(shape)
            .clickable(
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = ColoriaSpacing.buttonContentHorizontal),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = ColoriaTheme.typography.titleMedium,
            color = ColoriaTheme.colors.onAccent,
            textAlign = TextAlign.Center,
        )
    }
}
