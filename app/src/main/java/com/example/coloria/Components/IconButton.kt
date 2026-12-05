package com.example.coloria.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.coloria.ui.theme.ColoriaRadii
import com.example.coloria.ui.theme.ColoriaShadowRenderer
import com.example.coloria.ui.theme.ColoriaShadows
import com.example.coloria.ui.theme.ColoriaTheme
import com.example.coloria.utils.LocalHaptics
import kotlin.math.cos
import kotlin.math.sin

private const val GlassAlpha = 0.60f
private const val GlassLightAngle = -45.0
private const val GlassLightIntensity = 0.80f
private const val GlassRefraction = 0.80f
private const val GlassDepth = 0.20f
private const val GlassDispersion = 0.50f
private const val GlassFrost = 0.04f
// Splay is zero: every layer keeps the same circular silhouette.

@Composable
fun IconButton(
    iconResId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val backgroundColor = Color.White.copy(alpha = GlassAlpha)
    val shape = CircleShape
    val haptics = LocalHaptics.current

    val iconPainter: Painter = painterResource(id = iconResId)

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
            .size(46.dp)
            .clip(shape)
            .background(backgroundColor)
            .glassFinish()
            .clickable(
                role = Role.Button,
                onClick = {
                    haptics.press()
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Icon(
            painter = iconPainter,
            contentDescription = contentDescription,
            tint = ColoriaTheme.colors.textPrimary,
            modifier = Modifier.size(24.dp),
        )
    }
}

// The app bar sits over a flat background. Approximate Figma's lens with
// directional reflections and a tinted rim, without sampling the backdrop.
private fun Modifier.glassFinish(): Modifier = drawWithCache {
    val radius = size.minDimension / 2f
    val center = Offset(size.width / 2f, size.height / 2f)
    val angle = Math.toRadians(GlassLightAngle)
    val lightDirection = Offset(cos(angle).toFloat(), sin(angle).toFloat())
    val litEdge = center + lightDirection * radius
    val shadedEdge = center - lightDirection * radius
    val rimWidth = (1.dp + 2.dp * GlassDepth).toPx()
    val frost = Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = GlassFrost), Color.Transparent),
        center = center,
        radius = radius.coerceAtLeast(1f),
    )
    val bevel = Brush.linearGradient(
        0f to Color.White.copy(alpha = GlassLightIntensity),
        0.48f to Color.White.copy(alpha = 0.16f),
        1f to Color(0xFF687E94).copy(alpha = GlassDepth),
        start = litEdge,
        end = shadedEdge,
    )
    val innerRim = Brush.linearGradient(
        0f to Color(0xFFB7D9F0).copy(alpha = 0.32f * GlassDispersion),
        0.5f to Color.Transparent,
        1f to Color(0xFFF4C9B7).copy(alpha = 0.48f * GlassDispersion),
        start = litEdge,
        end = shadedEdge,
    )

    onDrawBehind {
        if (radius <= 0f) return@onDrawBehind
        drawCircle(frost, radius, center)
        drawCircle(bevel, (radius - rimWidth / 2f).coerceAtLeast(0f), center, style = Stroke(rimWidth))
        drawCircle(
            brush = innerRim,
            radius = (radius - rimWidth - (2.dp * GlassRefraction).toPx()).coerceAtLeast(0f),
            center = center,
            style = Stroke(1.dp.toPx()),
        )
    }
}
