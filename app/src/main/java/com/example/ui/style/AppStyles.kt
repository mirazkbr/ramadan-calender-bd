package com.example.ui.style

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily

/**
 * Global styling tokens for spacing, radii, typography modifiers, and layout bounds.
 * Keeps the entire app visually consistent and prevents duplicated styling magic numbers.
 */
object AppStyles {

    // 8dp-aligned spacing rhythm
    val SpaceXs = 4.dp
    val SpaceSm = 8.dp
    val SpaceMd = 12.dp
    val SpaceLg = 16.dp
    val SpaceXl = 20.dp
    val Space2xl = 24.dp
    val Space3xl = 32.dp

    // Layout constraints
    val ScreenHorizontalPadding = 16.dp
    val MaxContentWidth = 640.dp
    val CardPadding = 18.dp
    val CardPaddingCompact = 14.dp
    val MinTouchTarget = 48.dp

    // Corner radii
    val RadiusPill = RoundedCornerShape(percent = 50)
    val RadiusSm = RoundedCornerShape(12.dp)
    val RadiusMd = RoundedCornerShape(18.dp)
    val RadiusLg = RoundedCornerShape(24.dp)
    val RadiusHero = RoundedCornerShape(28.dp)

    // Hairline border width for crisp minimal elevation
    val HairlineBorder = 1.dp

    fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

    @Composable
    fun arabicDuaStyle(fontSizeSp: Float = 24f): TextStyle = TextStyle(
        fontFamily = AmiriFontFamily,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * 1.78f).sp,
        color = MaterialTheme.colorScheme.onSurface,
        textDirection = TextDirection.Rtl
    )
}
