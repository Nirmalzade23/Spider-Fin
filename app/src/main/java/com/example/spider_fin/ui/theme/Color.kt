package com.example.spider_fin.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

object SpiderFinPalette{
    val SpiderRed = Color(0xFFC81D25)
    val SpiderRedBright = Color(0xFFE23636)
    val SpiderRedDeep = Color(0xFF8E1117)
    val InkBlack = Color(0xFF0E0E12)
    val InkWhite = Color(0xFFFFFFFF)
    val DarkBackground = Color(0xFF131317)
    val DarkSurface = Color(0xFF131317)
    val DarkSurfaceLowest = Color(0xFF0E0E12)
    val DarkSurfaceLow = Color(0xFF1B1B1F)
    val DarkSurfaceContainer = Color(0xFF1F1F23)
    val DarkSurfaceHigh = Color(0xFF2A292E)
    val DarkSurfaceHighest = Color(0xFF353439)
    val DarkSurfaceBright = Color(0xFF39393D)
    val DarkOnSurface = Color(0xFFE4E1E7)
    val DarkOnSurfaceVariant = Color(0xFFE5BDBA)
    val DarkMutedText = Color(0xFFACAAB0)
    val DarkOutline = Color(0xFFAC8885)
    val DarkOutlineVariant = Color(0xFF2C2B31)
    // Hairline that lets a hero card glow without shouting
    val RedHairline = Color(0x4DC81D25)
    val DarkPrimary = Color(0xFFFFB3AD)
    val DarkPrimaryContainer = Color(0xFFC81D25)
    val DarkOnPrimaryContainer = Color(0xFFFFDDDA)
    val DarkSecondary = Color(0xFFADC6FF)
    val DarkSecondaryContainer = Color(0xFF0566D9)
    val DarkTertiary = Color(0xFF90CDFF)
    val DarkSuccess = Color(0xFF4AE176)
    val DarkSuccessContainer = Color(0xFF005321)
    val DarkOnSuccessContainer = Color(0xFF6BFF8F)
    val DarkWarning = Color(0xFFFFB95F)
    val DarkWarningContainer = Color(0xFF653E00)
    val DarkOnWarningContainer = Color(0xFFFFDDB8)
}


object CategoryPalette {
    private val fixed = mapOf(
        "Food" to Color(0xFFFFB95F),
        "Travel" to Color(0xFF90CDFF),
        "Shopping" to Color(0xFFC9A7FF),
        "Bills" to Color(0xFFFF8A65),
        "Transfer" to Color(0xFF4AE176),
        "Other" to Color(0xFF8E8D93)
    )
    private val fallback = listOf(
        Color(0xFFF2C94C),
        Color(0xFF6EE7F9),
        Color(0xFFB6E35C),
        Color(0xFFE58EF5)
    )

    fun colorFor(category: String): Color =
        fixed[category] ?: fallback[abs(category.hashCode()) % fallback.size]
}