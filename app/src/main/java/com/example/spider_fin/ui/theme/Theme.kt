package com.example.spider_fin.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme

import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

import androidx.compose.ui.text.TextStyle


val DisplayFont = FontFamily.SansSerif
val BodyFont = FontFamily.SansSerif
// Tabular figures keep columns aligned without the "developer tool" look of a monospace face
val TabularNumStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontFeatureSettings = "tnum"
)

val SpiderTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    )
)

@Composable
fun SpiderFinTheme(
    amoledStealth: Boolean = false,
    content: @Composable () -> Unit
) {
    val bg = if (amoledStealth) Color.Black else SpiderFinPalette.DarkBackground
    val lowest = if (amoledStealth) Color.Black else SpiderFinPalette.DarkSurfaceLowest
    val scheme = darkColorScheme(
        primary = SpiderFinPalette.SpiderRed,
        onPrimary = SpiderFinPalette.InkWhite,
        primaryContainer = SpiderFinPalette.DarkPrimaryContainer,
        onPrimaryContainer = SpiderFinPalette.DarkOnPrimaryContainer,
        secondary = SpiderFinPalette.DarkSecondary,
        secondaryContainer = SpiderFinPalette.DarkSecondaryContainer,
        tertiary = SpiderFinPalette.DarkTertiary,
        background = bg,
        onBackground = SpiderFinPalette.DarkOnSurface,
        surface = bg,
        onSurface = SpiderFinPalette.DarkOnSurface,
        surfaceVariant = SpiderFinPalette.DarkSurfaceContainer,
        onSurfaceVariant = SpiderFinPalette.DarkOnSurfaceVariant,
        surfaceContainerLowest = lowest,
        surfaceContainerLow = SpiderFinPalette.DarkSurfaceLow,
        surfaceContainer = SpiderFinPalette.DarkSurfaceContainer,
        surfaceContainerHigh = SpiderFinPalette.DarkSurfaceHigh,
        surfaceContainerHighest = SpiderFinPalette.DarkSurfaceHighest,
        outline = SpiderFinPalette.DarkOutline,
        outlineVariant = SpiderFinPalette.DarkOutlineVariant
    )

    MaterialTheme(
        colorScheme = scheme,
        typography = SpiderTypography,
        content = content
    )
}