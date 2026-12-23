package com.example.coloria.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.coloria.R
import com.example.coloria.ui.theme.ColoriaDimensions
import com.example.coloria.ui.theme.ColoriaShapes
import com.example.coloria.ui.theme.ColoriaShadowRenderer
import com.example.coloria.ui.theme.ColoriaShadows
import com.example.coloria.ui.theme.ColoriaSpacing
import com.example.coloria.ui.theme.ColoriaTheme
import com.example.coloria.utils.LocalAppSettings
import com.example.coloria.utils.LocalSettingsStorage
import kotlinx.coroutines.launch

@Composable
fun AppBar(
    modifier: Modifier = Modifier,
    soccer: Int = 0,
    record: Int = 0,
    isRecordBeaten: Boolean = false,
    isRecordVisible: Boolean = true,
    onLeftIconClick: () -> Unit = {},
    title: String? = null,
) {
    if (title != null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = ColoriaSpacing.appBarTop),
        ) {
            IconButton(
                iconResId = R.drawable.ic_home,
                onClick = onLeftIconClick,
                modifier = Modifier.align(Alignment.CenterStart),
                contentDescription = stringResource(R.string.nav_home),
            )
            Text(
                text = title,
                style = ColoriaTheme.typography.titleLarge,
                color = ColoriaTheme.colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = ColoriaSpacing.appBarTitleInset),
            )
        }
        return
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = ColoriaSpacing.appBarTop),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            iconResId = R.drawable.ic_home,
            onClick = onLeftIconClick,
            contentDescription = stringResource(R.string.nav_home),
        )

        ScoreCapsule(
            soccer = soccer,
            record = record,
            isRecordBeaten = isRecordBeaten,
            isRecordVisible = isRecordVisible,
        )

        VibrationMenu()
    }
}

@Composable
private fun VibrationMenu() {
    var expanded by remember { mutableStateOf(false) }
    val enabled = LocalAppSettings.current.vibrationEnabled
    val storage = LocalSettingsStorage.current
    val scope = rememberCoroutineScope()

    Box(Modifier.size(ColoriaDimensions.controlSize)) {
        IconButton(
            iconResId = R.drawable.ic_setting,
            onClick = { expanded = !expanded },
            contentDescription = stringResource(R.string.settings_title),
        )

        if (expanded) {
            val gap = ColoriaSpacing.sm
            val shadowPadding = ColoriaSpacing.md
            // Keep the top shadow padding inside the gap so the popup clears the gear.
            val offsetY = with(LocalDensity.current) { ColoriaDimensions.controlSize.roundToPx() }
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, offsetY),
                onDismissRequest = { expanded = false },
                properties = PopupProperties(focusable = true),
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = shadowPadding, top = gap, end = shadowPadding, bottom = shadowPadding)
                        .drawBehind {
                            ColoriaShadowRenderer.run {
                                drawShadow(size, size.minDimension / 2f, ColoriaShadows.ExtraSmall)
                            }
                        }
                        .size(ColoriaDimensions.controlSize)
                        .clip(ColoriaShapes.Circle)
                        .background(ColoriaTheme.colors.backgroundSurface)
                        .toggleable(value = enabled, role = Role.Switch) { checked ->
                            scope.launch { storage?.setVibrationEnabled(checked) }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(if (enabled) R.drawable.ic_vibration else R.drawable.ic_vibro_off),
                        contentDescription = stringResource(R.string.settings_vibration),
                        tint = if (enabled) ColoriaTheme.colors.stateGood else ColoriaTheme.colors.stateBad,
                        modifier = Modifier.size(ColoriaDimensions.iconMedium),
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreCapsule(
    soccer: Int,
    record: Int,
    isRecordBeaten: Boolean,
    isRecordVisible: Boolean,
) {
    val shape = ColoriaShapes.Pill
    val background = ColoriaTheme.colors.backgroundSurface
    val isNewRecord = isRecordBeaten && isRecordVisible
    val contentColor = if (isNewRecord) {
        ColoriaTheme.colors.accentPrimary
    } else {
        ColoriaTheme.colors.textPrimary
    }

    val value = when {
        isRecordBeaten -> soccer.toString()
        isRecordVisible -> "$soccer/$record"
        else -> soccer.toString()
    }

    Row(
        modifier = Modifier
            .drawBehind {
                ColoriaShadowRenderer.run {
                    drawShadow(
                        size = size,
                        cornerRadiusPx = size.height / 2f,
                        shadow = ColoriaShadows.ExtraSmall,
                    )
                }
            }
            .background(background, shape)
            .clip(shape)
            .padding(
                horizontal = ColoriaSpacing.scoreCapsuleHorizontal,
                vertical = ColoriaSpacing.scoreCapsuleVertical,
            ),
        horizontalArrangement = Arrangement.spacedBy(ColoriaSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = value,
            style = ColoriaTheme.typography.titleSmall,
            color = contentColor,
        )

        Icon(
            painter = painterResource(id = R.drawable.ic_cup),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(ColoriaDimensions.iconSmall),
        )
    }
}
