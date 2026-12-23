package com.example.coloria.Components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.example.coloria.ui.theme.ColoriaDimensions
import com.example.coloria.ui.theme.ColoriaShapes
import com.example.coloria.ui.theme.ColoriaSpacing
import com.example.coloria.ui.theme.ColoriaTheme
import com.example.coloria.utils.rememberHaptics

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color? = null,
) {
    val haptics = rememberHaptics()
    val contentColor = color ?: ColoriaTheme.colors.textSecondary

    Box(
        modifier = modifier
            .heightIn(min = ColoriaDimensions.minTouchTarget)
            .clip(ColoriaShapes.Pill)
            .clickable(
                role = Role.Button,
                onClick = {
                    haptics.buttonTap()
                    onClick()
                },
            )
            .padding(horizontal = ColoriaSpacing.lg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = ColoriaTheme.typography.titleMedium,
            color = contentColor,
            textAlign = TextAlign.Center,
        )
    }
}