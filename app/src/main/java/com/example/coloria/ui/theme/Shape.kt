package com.example.coloria.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp


object ColoriaRadii {
    val Small = 16.dp
    val Card = 24.dp
    val Field = 48.dp
}

object ColoriaShapes {

    val Small = RoundedCornerShape(ColoriaRadii.Small)


    val Card = RoundedCornerShape(ColoriaRadii.Card)


    val Field = RoundedCornerShape(ColoriaRadii.Field)


    val Circle = CircleShape


    val Pill = RoundedCornerShape(percent = 50)
}


val ColoriaMaterialShapes = Shapes(
    extraSmall = ColoriaShapes.Small,
    small = ColoriaShapes.Small,
    medium = ColoriaShapes.Small,
    large = ColoriaShapes.Card,
    extraLarge = ColoriaShapes.Card,
)
