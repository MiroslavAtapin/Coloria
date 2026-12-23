
package com.example.coloria.Screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.coloria.Components.AppBar
import com.example.coloria.R
import com.example.coloria.ui.theme.ColoriaDimensions
import com.example.coloria.ui.theme.ColoriaRadii
import com.example.coloria.ui.theme.ColoriaShadowRenderer
import com.example.coloria.ui.theme.ColoriaShadows
import com.example.coloria.ui.theme.ColoriaSpacing
import com.example.coloria.ui.theme.ColoriaTheme
import com.example.coloria.utils.AppSettings

private val SettingIconRadius = 14.dp

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onHomeClick: () -> Unit,
    onTimerChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
) {
    BackHandler(onBack = onHomeClick)

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            title = stringResource(R.string.settings_title),
            onLeftIconClick = onHomeClick,
        )

        val shape = RoundedCornerShape(ColoriaRadii.Card)
        val cardColor = ColoriaTheme.colors.backgroundSurface

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = ColoriaSpacing.md),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        ColoriaShadowRenderer.run {
                            drawShadow(
                                size = size,
                                cornerRadiusPx = ColoriaRadii.Card.toPx(),
                                shadow = ColoriaShadows.Small,
                            )
                        }
                    }
                    .background(cardColor, shape)
                    .padding(ColoriaSpacing.md),
                verticalArrangement = Arrangement.spacedBy(ColoriaSpacing.md),
            ) {
                SettingRow(
                    iconRes = R.drawable.ic_timer,
                    label = stringResource(R.string.settings_timer),
                    checked = settings.preparationTimerEnabled,
                    onCheckedChange = onTimerChange,
                )
                SettingRow(
                    iconRes = R.drawable.ic_vibration,
                    label = stringResource(R.string.settings_vibration),
                    checked = settings.vibrationEnabled,
                    onCheckedChange = onVibrationChange,
                )
            }
        }
    }
}

@Composable
private fun SettingRow(
    @DrawableRes iconRes: Int,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val shape = RoundedCornerShape(SettingIconRadius)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ColoriaDimensions.minTouchTarget)
            .clip(shape)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(horizontal = ColoriaSpacing.settingsRowHorizontal),
        horizontalArrangement = Arrangement.spacedBy(ColoriaSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(ColoriaDimensions.settingsIconContainer)
                .background(ColoriaTheme.colors.backgroundContainer, shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = ColoriaTheme.colors.textPrimary,
                modifier = Modifier.size(ColoriaDimensions.iconMedium),
            )
        }

        Text(
            text = label,
            style = ColoriaTheme.typography.titleMedium,
            color = ColoriaTheme.colors.textPrimary,
            modifier = Modifier.weight(1f),
        )

        Switch(
            checked = checked,
            onCheckedChange = null,
        )
    }
}
