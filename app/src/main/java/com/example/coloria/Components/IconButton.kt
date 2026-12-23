
package com.example.coloria.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.example.coloria.ui.theme.ColoriaDimensions
import com.example.coloria.ui.theme.ColoriaShapes
import com.example.coloria.ui.theme.ColoriaShadowRenderer
import com.example.coloria.ui.theme.ColoriaShadows
import com.example.coloria.ui.theme.ColoriaTheme
import com.example.coloria.utils.rememberHaptics

@Composable
fun IconButton(
    iconResId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val haptics = rememberHaptics()
    val backgroundColor = ColoriaTheme.colors.backgroundSurface

    val iconPainter: Painter = painterResource(id = iconResId)

    Box(
        modifier = modifier
            .drawBehind {
                ColoriaShadowRenderer.run {
                    drawShadow(
                        size = size,
                        cornerRadiusPx = size.minDimension / 2f,
                        shadow = ColoriaShadows.ExtraSmall,
                    )
                }
            }
            .size(ColoriaDimensions.controlSize)
            .clip(ColoriaShapes.Circle)
            .background(backgroundColor)
            .clickable(
                role = Role.Button,
                onClick = {
                    haptics.buttonTap()
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = iconPainter,
            contentDescription = contentDescription,
            tint = ColoriaTheme.colors.textPrimary,
            modifier = Modifier.size(ColoriaDimensions.iconMedium)
        )
    }
}
