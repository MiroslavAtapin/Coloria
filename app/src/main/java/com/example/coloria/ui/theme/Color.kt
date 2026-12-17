package com.example.coloria.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import kotlin.math.pow


@Immutable
object ColoriaPalette {

    val BackgroundPrimary = Color(0xFFFFFDFB)


    val BackgroundSurface = Color(0xFFFFFFFF)


    val BackgroundContainer = Color(0xFFF7F6F2)

    val AccentPrimary = Color(0xFFFF6E4A)


    val AccentSecondary = Color(0xFFF6C6BB)

    val TextPrimary = Color(0xFF242522)


    val TextSecondary = Color(0xFF77766F)

    val Border = Color(0xFFBCBCBC)

    val StateGood = Color(0xFF278A55)


    val StateBad = Color(0xFFD94F4F)


    val StateGoodSoft = Color(0xFFD9EAE1)

    val OnAccent = Color(0xFFFFFFFF)

    val GameMemory = Color(0xFF464DEB)

    val GameAttention = Color(0xFFDCEC92)

    val ShadowColor = Color(0x1F18274B)
}


@Immutable
data class ColoriaColors(
    val backgroundPrimary: Color = ColoriaPalette.BackgroundPrimary,
    val backgroundSurface: Color = ColoriaPalette.BackgroundSurface,
    val backgroundContainer: Color = ColoriaPalette.BackgroundContainer,
    val accentPrimary: Color = ColoriaPalette.AccentPrimary,
    val accentSecondary: Color = ColoriaPalette.AccentSecondary,
    val textPrimary: Color = ColoriaPalette.TextPrimary,
    val textSecondary: Color = ColoriaPalette.TextSecondary,
    val stateGood: Color = ColoriaPalette.StateGood,
    val stateGoodSoft: Color = ColoriaPalette.StateGoodSoft,
    val stateBad: Color = ColoriaPalette.StateBad,
    val onAccent: Color = ColoriaPalette.OnAccent,
)


internal val ColoriaColorTokens = ColoriaColors()


internal val LocalColoriaColors = staticCompositionLocalOf { ColoriaColorTokens }


fun Color.contentColor(): Color =
    if (relativeLuminance() > 0.5f) ColoriaPalette.TextPrimary else Color.White

private fun Color.relativeLuminance(): Float =
    0.2126f * red.toLinear() + 0.7152f * green.toLinear() + 0.0722f * blue.toLinear()

private fun Float.toLinear(): Float =
    if (this <= 0.04045f) this / 12.92f else ((this + 0.055f) / 1.055f).pow(2.4f)
