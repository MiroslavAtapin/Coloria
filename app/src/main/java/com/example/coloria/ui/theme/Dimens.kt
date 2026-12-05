package com.example.coloria.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.floor


object ColoriaSpacing {
    val none = 0.dp


    val xxs = 2.dp


    val xs = 4.dp


    val sm = 8.dp


    val md = 12.dp


    val lg = 16.dp


    val xl = 24.dp


    val xxl = 32.dp


    val xxxl = 40.dp


    val screenHorizontal = 24.dp


    val screenVertical = 16.dp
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
