package com.epictrump.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object EpicPalette {
    val Ink = Color(0xFF101820)
    val Panel = Color(0xFF1B252E)
    val Maroon = Color(0xFF581D2B)
    val RoyalBlue = Color(0xFF183B63)
    val Gold = Color(0xFFD6B56D)
    val Bronze = Color(0xFF8A6841)
    val Parchment = Color(0xFFF3E9D2)
    val Muted = Color(0xFFB7AA91)
    val Warning = Color(0xFFE18A68)
}

@Composable
fun EpicTrumpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = EpicPalette.Gold,
            onPrimary = EpicPalette.Ink,
            secondary = EpicPalette.Bronze,
            background = EpicPalette.Ink,
            surface = EpicPalette.Panel,
            onSurface = EpicPalette.Parchment,
            error = EpicPalette.Warning
        ),
        content = content
    )
}
