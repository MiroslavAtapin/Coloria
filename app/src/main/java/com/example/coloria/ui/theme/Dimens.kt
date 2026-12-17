package com.example.coloria.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.floor

object ColoriaSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val screenHorizontal = 20.dp
    val appBarTitleInset = 54.dp
    val appBarTop = 8.dp
    val scoreCapsuleHorizontal = 14.dp
    val scoreCapsuleVertical = 8.dp
    val buttonContentHorizontal = 56.dp
    val homeTop = 24.dp
    val homeTitleToCards = 56.dp
    val settingsRowHorizontal = 4.dp
    val welcomeBottom = 40.dp
    val spotTileGap = 12.dp
}

object ColoriaDimensions {
    val controlSize = 48.dp
    val minTouchTarget = 48.dp
    val iconSmall = 16.dp
    val iconMedium = 24.dp
    val settingsIconContainer = 48.dp
    val spotTile = 72.dp
}

@Composable
internal fun proportionalScreenWidth(divisor: Double = 1.2): Dp {
    val windowWidthPx = LocalWindowInfo.current.containerSize.width
    val windowWidth = if (windowWidthPx > 0) {
        with(LocalDensity.current) { windowWidthPx.toDp() }
    } else {
        LocalConfiguration.current.screenWidthDp.dp
    }
    return floor(windowWidth.value / divisor).dp
}
