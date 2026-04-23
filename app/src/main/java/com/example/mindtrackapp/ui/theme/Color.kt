package com.example.mindtrackapp.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val BluePrimary = Color(0xFF2174EA)
val BlueDark = Color(0xFF0F3D73)
val BlueSoft = Color(0xFFBFD7FF)

val OrangeAccent = Color(0xFFFF9800)
val GreenAccent = Color(0xFF2E7D32)

val AppBackground = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF82ECFF).copy(alpha = 0.5f),
        Color(0xFF8B5CFF).copy(alpha = 0.5f),
        Color(0xFFFF66C4).copy(alpha = 0.5f)
    )
)

val BgTop = Color(0xFFF4F8FF)
val BgBottom = Color(0xFFE9F1FF)

val CardBg = Color(0xFFFFFFFF)
val TextDark = Color(0xFF0D1B2A)

val EnergyColor = Color(0xFFFFB300)
val SleepColor = Color(0xFF3A66B7)
val AnxietyColor = Color(0xFF8E24AA)