
package com.example.coloria.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import com.example.coloria.ui.theme.ColoriaRadii
import com.example.coloria.ui.theme.ColoriaShadowRenderer
import com.example.coloria.ui.theme.ColoriaShadows
import com.example.coloria.ui.theme.ColoriaTheme
import com.example.coloria.utils.LocalHaptics
import com.example.coloria.utils.LocalSoundPlayer

private const val GlassAlpha = 0.60f

@Composable
fun IconButton(
    iconResId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val backgroundColor = Color.White.copy(alpha = GlassAlpha)
    val haptics = LocalHaptics.current
    val sounds = LocalSoundPlayer.current

    val iconPainter: Painter = painterResource(id = iconResId)

    Box(
        modifier = modifier
//            .drawBehind {
//                ColoriaShadowRenderer.run {
//                    drawShadow(
//                        size = size,
//                        cornerRadiusPx = ColoriaRadii.Maximal.toPx(),
//                        shadow = ColoriaShadows.ExtraSmall,
//                        shapeColor = backgroundColor,
//                    )
//                }
//            }
            .size(46.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f),
                        Color.White.copy(alpha = 0.45f),
                        Color(0xFFB9C5D1).copy(alpha = 0.35f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(46.dp.value, 46.dp.value)
                ),
                shape = CircleShape
            )
            .drawWithCache {
                val highlight = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.30f),
                        Color.White.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )

                onDrawWithContent {
                    drawContent()

                    drawCircle(
                        brush = highlight,
                        radius = size.minDimension / 2f - 1.dp.toPx(),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
            .clickable(
                role = Role.Button,
                onClick = {
                    haptics.press()
                    sounds.playTap()
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = iconPainter,
            contentDescription = contentDescription,
            tint = ColoriaTheme.colors.textPrimary,
            modifier = Modifier.size(24.dp)
        )
    }
}
