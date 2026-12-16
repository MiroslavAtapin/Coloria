package com.example.coloria.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.coloria.R
import com.example.coloria.ui.theme.ColoriaDimensions
import com.example.coloria.ui.theme.ColoriaRadii
import com.example.coloria.ui.theme.ColoriaShadowRenderer
import com.example.coloria.ui.theme.ColoriaShadows
import com.example.coloria.ui.theme.ColoriaSpacing
import com.example.coloria.ui.theme.ColoriaTheme

private val CapsuleVerticalPadding = ColoriaSpacing.sm
private val CupIconSize = ColoriaDimensions.iconSmall

@Composable
fun AppBar(
    modifier: Modifier = Modifier,
    soccer: Int = 0,
    record: Int = 0,
    isRecordBeaten: Boolean = false,
    isRecordVisible: Boolean = true,
    onLeftIconClick: () -> Unit = {},
    onRightIconClick: () -> Unit = {},
    title: String? = null,
) {
    if (title != null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = ColoriaSpacing.sm),
        ) {
            IconButton(
                iconResId = R.drawable.ic_home,
                onClick = onLeftIconClick,
                modifier = Modifier.align(Alignment.CenterStart),
                contentDescription = "Главная",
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
            .padding(top = ColoriaSpacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            iconResId = R.drawable.ic_home,
            onClick = onLeftIconClick,
            contentDescription = "Главная",
        )

        ScoreCapsule(
            soccer = soccer,
            record = record,
            isRecordBeaten = isRecordBeaten,
            isRecordVisible = isRecordVisible,
        )

        IconButton(
            iconResId = R.drawable.ic_setting,
            onClick = onRightIconClick,
            contentDescription = "Настройки",
        )
    }
}

@Composable
private fun ScoreCapsule(
    soccer: Int,
    record: Int,
    isRecordBeaten: Boolean,
    isRecordVisible: Boolean,
) {
    val shape = RoundedCornerShape(ColoriaRadii.Maximal)
    val background = ColoriaTheme.colors.backgroundSurface
    val isNewRecord = isRecordBeaten && isRecordVisible
    val contentColor = if (isNewRecord) {
        ColoriaTheme.colors.accentPrimary
    } else {
        ColoriaTheme.colors.textPrimary
    }

    val value = when {
        isNewRecord -> record.toString()
        isRecordVisible -> "$soccer/$record"
        else -> soccer.toString()
    }

    Row(
        modifier = Modifier
            .drawBehind {
                ColoriaShadowRenderer.run {
                    drawShadow(
                        size = size,
                        cornerRadiusPx = ColoriaRadii.Maximal.toPx(),
                        shadow = ColoriaShadows.ExtraSmall,
                        shapeColor = background,
                    )
                }
            }
            .background(background, shape)
            .clip(shape)
            .padding(
                horizontal = ColoriaSpacing.scoreCapsuleHorizontal,
                vertical = CapsuleVerticalPadding,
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
            modifier = Modifier.size(CupIconSize),
        )
    }
}
