package com.lichvannien.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class HeritageAccents(
    val vermilion: Color,
    val vermilionSoft: Color,
    val jade: Color,
    val jadeSoft: Color,
    val gold: Color,
    val goldSoft: Color,
    val indigo: Color,
    val indigoSoft: Color,
    val plum: Color,
    val plumSoft: Color,
    val border: Color,
    val navBar: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroText: Color,
    val isDark: Boolean,
)

private val LightAccents = HeritageAccents(
    vermilion = Vermilion,
    vermilionSoft = VermilionSoft,
    jade = JadeGreen,
    jadeSoft = JadeSoft,
    gold = AntiqueGold,
    goldSoft = GoldSoft,
    indigo = IndigoTag,
    indigoSoft = IndigoSoft,
    plum = PlumTag,
    plumSoft = PlumSoft,
    border = HairlineLight,
    navBar = NavBarLight,
    heroStart = Color(0xFFBA352A),
    heroEnd = VermilionDark,
    heroText = Color(0xFFFFF9F2),
    isDark = false,
)

private val DarkAccents = HeritageAccents(
    vermilion = DarkVermilion,
    vermilionSoft = DarkVermilionSoft,
    jade = DarkJade,
    jadeSoft = DarkJadeSoft,
    gold = DarkGold,
    goldSoft = DarkGoldSoft,
    indigo = DarkIndigo,
    indigoSoft = DarkIndigoSoft,
    plum = DarkPlum,
    plumSoft = DarkPlumSoft,
    border = DarkBorder,
    navBar = NavBarDark,
    heroStart = Color(0xFF9F2B21),
    heroEnd = Color(0xFF6B1912),
    heroText = Color(0xFFFFF7EE),
    isDark = true,
)

private val LightColors = lightColorScheme(
    primary = Vermilion,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFCE8E5),
    onPrimaryContainer = VermilionDark,
    secondary = JadeGreen,
    onSecondary = Color.White,
    background = IvoryBg,
    onBackground = CharcoalInk,
    surface = PaperWhite,
    onSurface = CharcoalInk,
    surfaceVariant = WarmParchment,
    onSurfaceVariant = WarmMuted,
    outline = HairlineLight,
)

private val DarkColors = darkColorScheme(
    primary = DarkVermilion,
    onPrimary = Color(0xFF1F110F),
    primaryContainer = Color(0xFF47201C),
    onPrimaryContainer = Color(0xFFFFD8D3),
    secondary = DarkJade,
    onSecondary = Color(0xFF0A241C),
    background = DarkBg,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceAlt,
    onSurfaceVariant = DarkMuted,
    outline = DarkBorder,
)

val LocalHeritageAccents = staticCompositionLocalOf { LightAccents }

@Composable
fun LichVanNienTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val accents = if (darkTheme) DarkAccents else LightAccents
    val colorScheme = if (darkTheme) DarkColors else LightColors

    CompositionLocalProvider(LocalHeritageAccents provides accents) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HeritageTypography,
            content = content,
        )
    }
}
