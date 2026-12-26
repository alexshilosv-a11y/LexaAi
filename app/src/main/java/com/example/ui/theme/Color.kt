package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.model.LexaTheme

@Immutable
data class LexaExtendedColors(
    val theme: LexaTheme,
    val isDark: Boolean,
    val isMulticolor: Boolean,
    val gradientColors: List<Color>,
    val userBubbleStart: Color,
    val userBubbleEnd: Color,
    val onUserBubble: Color,
    val assistantBubble: Color,
    val assistantBubbleBorder: Color,
    val codeBackground: Color,
    val codeHeaderBackground: Color,
    val codeBorder: Color,
    val codeText: Color,
    val inlineCodeBg: Color,
    val inlineCodeText: Color,
    val glowPrimary: Color,
    val glowSecondary: Color,
    val swatchColors: List<Color>
)

@Immutable
data class ThemePalette(
    val colorScheme: ColorScheme,
    val extended: LexaExtendedColors
)

val RainbowStops = listOf(
    Color(0xFFFF3B6B),
    Color(0xFFFF8A00),
    Color(0xFFFFD600),
    Color(0xFF00E676),
    Color(0xFF00D4FF),
    Color(0xFF7C4DFF)
)

fun themeSwatchColors(theme: LexaTheme): List<Color> = when (theme) {
    LexaTheme.RED -> listOf(Color(0xFFFF3B5C), Color(0xFFFF7A59))
    LexaTheme.PURPLE -> listOf(Color(0xFF9C5BFF), Color(0xFFE066FF))
    LexaTheme.ORANGE -> listOf(Color(0xFFFF6D00), Color(0xFFFFB300))
    LexaTheme.YELLOW -> listOf(Color(0xFFFFD600), Color(0xFFFFEA61))
    LexaTheme.GREEN -> listOf(Color(0xFF00C875), Color(0xFF3EF2A5))
    LexaTheme.CYAN -> listOf(Color(0xFF00C2FF), Color(0xFF47E6FF))
    LexaTheme.BLUE -> listOf(Color(0xFF2D72FF), Color(0xFF5DA4FF))
    LexaTheme.BLACK -> listOf(Color(0xFF050507), Color(0xFF383C46))
    LexaTheme.MULTICOLOR -> RainbowStops
}

fun buildThemePalette(theme: LexaTheme, requestedDark: Boolean): ThemePalette {
    val isDark = if (theme == LexaTheme.BLACK) true else requestedDark
    return if (isDark) buildDarkPalette(theme) else buildLightPalette(theme)
}

private fun buildDarkPalette(theme: LexaTheme): ThemePalette = when (theme) {
    LexaTheme.RED -> ThemePalette(
        colorScheme = darkColorScheme(
            primary = Color(0xFFFF4D6D),
            onPrimary = Color(0xFF2E000A),
            primaryContainer = Color(0xFF5A1124),
            onPrimaryContainer = Color(0xFFFFD9E0),
            secondary = Color(0xFFFF8F70),
            onSecondary = Color(0xFF331100),
            secondaryContainer = Color(0xFF4A1F18),
            onSecondaryContainer = Color(0xFFFFDDD4),
            tertiary = Color(0xFFFFB4A2),
            background = Color(0xFF12080B),
            onBackground = Color(0xFFFBEFF1),
            surface = Color(0xFF170B0F),
            onSurface = Color(0xFFFBEFF1),
            surfaceVariant = Color(0xFF29141A),
            onSurfaceVariant = Color(0xFFD8B8BF),
            surfaceContainerLowest = Color(0xFF0E0508),
            surfaceContainerLow = Color(0xFF1B0D12),
            surfaceContainer = Color(0xFF221117),
            surfaceContainerHigh = Color(0xFF2D161E),
            surfaceContainerHighest = Color(0xFF381C26),
            outline = Color(0xFF6B3E4A),
            outlineVariant = Color(0xFF3F2028)
        ),
        extended = darkExtended(
            theme = theme,
            gradient = listOf(Color(0xFFFF3B5C), Color(0xFFFF7A59)),
            userStart = Color(0xFFB81D3F),
            userEnd = Color(0xFFE0484D),
            onUser = Color(0xFFFFFFFF),
            bubble = Color(0xFF1E0F14),
            bubbleBorder = Color(0xFF44222B),
            inlineText = Color(0xFFFF8FA3),
            glow1 = Color(0x55FF3B5C),
            glow2 = Color(0x33FF7A59)
        )
    )

    LexaTheme.PURPLE -> ThemePalette(
        colorScheme = darkColorScheme(
            primary = Color(0xFFB388FF),
            onPrimary = Color(0xFF23005C),
            primaryContainer = Color(0xFF421A8A),
            onPrimaryContainer = Color(0xFFEBDDFF),
            secondary = Color(0xFFE27CFF),
            onSecondary = Color(0xFF390049),
            secondaryContainer = Color(0xFF4C1C5E),
            onSecondaryContainer = Color(0xFFF7D9FF),
            tertiary = Color(0xFF7BE7FF),
            background = Color(0xFF0D0817),
            onBackground = Color(0xFFF3EEFF),
            surface = Color(0xFF120C1F),
            onSurface = Color(0xFFF3EEFF),
            surfaceVariant = Color(0xFF221836),
            onSurfaceVariant = Color(0xFFCBBCE6),
            surfaceContainerLowest = Color(0xFF090512),
            surfaceContainerLow = Color(0xFF161026),
            surfaceContainer = Color(0xFF1C1430),
            surfaceContainerHigh = Color(0xFF251B3E),
            surfaceContainerHighest = Color(0xFF2F234D),
            outline = Color(0xFF5D4A82),
            outlineVariant = Color(0xFF34274E)
        ),
        extended = darkExtended(
            theme = theme,
            gradient = listOf(Color(0xFF8B4DFF), Color(0xFFD95BFF)),
            userStart = Color(0xFF6B2FD9),
            userEnd = Color(0xFF9F47E8),
            onUser = Color(0xFFFFFFFF),
            bubble = Color(0xFF18112B),
            bubbleBorder = Color(0xFF39295B),
            inlineText = Color(0xFFCDB4FF),
            glow1 = Color(0x558B4DFF),
            glow2 = Color(0x33D95BFF)
        )
    )

    LexaTheme.ORANGE -> ThemePalette(
        colorScheme = darkColorScheme(
            primary = Color(0xFFFF8F2B),
            onPrimary = Color(0xFF301400),
            primaryContainer = Color(0xFF5E2B00),
            onPrimaryContainer = Color(0xFFFFE1C6),
            secondary = Color(0xFFFFC145),
            onSecondary = Color(0xFF2F1D00),
            secondaryContainer = Color(0xFF4B3008),
            onSecondaryContainer = Color(0xFFFFE8BD),
            tertiary = Color(0xFFFF6D5A),
            background = Color(0xFF130B06),
            onBackground = Color(0xFFFFF1E6),
            surface = Color(0xFF180F09),
            onSurface = Color(0xFFFFF1E6),
            surfaceVariant = Color(0xFF2B1B10),
            onSurfaceVariant = Color(0xFFDDC0AB),
            surfaceContainerLowest = Color(0xFF0E0804),
            surfaceContainerLow = Color(0xFF1C110A),
            surfaceContainer = Color(0xFF24160D),
            surfaceContainerHigh = Color(0xFF2F1E12),
            surfaceContainerHighest = Color(0xFF3B2618),
            outline = Color(0xFF704C32),
            outlineVariant = Color(0xFF412A19)
        ),
        extended = darkExtended(
            theme = theme,
            gradient = listOf(Color(0xFFFF6D00), Color(0xFFFFB300)),
            userStart = Color(0xFFC94B00),
            userEnd = Color(0xFFEB7A14),
            onUser = Color(0xFFFFFFFF),
            bubble = Color(0xFF20130B),
            bubbleBorder = Color(0xFF4A2E1A),
            inlineText = Color(0xFFFFB978),
            glow1 = Color(0x55FF6D00),
            glow2 = Color(0x33FFB300)
        )
    )

    LexaTheme.YELLOW -> ThemePalette(
        colorScheme = darkColorScheme(
            primary = Color(0xFFFFDC33),
            onPrimary = Color(0xFF261E00),
            primaryContainer = Color(0xFF524200),
            onPrimaryContainer = Color(0xFFFFF3B3),
            secondary = Color(0xFFFFB800),
            onSecondary = Color(0xFF2A1C00),
            secondaryContainer = Color(0xFF473700),
            onSecondaryContainer = Color(0xFFFFEAB0),
            tertiary = Color(0xFF9DF282),
            background = Color(0xFF121006),
            onBackground = Color(0xFFFFF8DF),
            surface = Color(0xFF171408),
            onSurface = Color(0xFFFFF8DF),
            surfaceVariant = Color(0xFF2A250E),
            onSurfaceVariant = Color(0xFFDCD3A6),
            surfaceContainerLowest = Color(0xFF0D0B04),
            surfaceContainerLow = Color(0xFF1B1709),
            surfaceContainer = Color(0xFF231E0C),
            surfaceContainerHigh = Color(0xFF2E2810),
            surfaceContainerHighest = Color(0xFF3A3215),
            outline = Color(0xFF6E6230),
            outlineVariant = Color(0xFF3E3619)
        ),
        extended = darkExtended(
            theme = theme,
            gradient = listOf(Color(0xFFFFD600), Color(0xFFFFA800)),
            userStart = Color(0xFFE6BE00),
            userEnd = Color(0xFFFFD93B),
            onUser = Color(0xFF1D1600),
            bubble = Color(0xFF1F1B0B),
            bubbleBorder = Color(0xFF483F1A),
            inlineText = Color(0xFFFFE670),
            glow1 = Color(0x4DFFDC33),
            glow2 = Color(0x33FFA800)
        )
    )

    LexaTheme.GREEN -> ThemePalette(
        colorScheme = darkColorScheme(
            primary = Color(0xFF2EE68F),
            onPrimary = Color(0xFF002A16),
            primaryContainer = Color(0xFF00522D),
            onPrimaryContainer = Color(0xFFBDF7D7),
            secondary = Color(0xFF6BF2C9),
            onSecondary = Color(0xFF002A1E),
            secondaryContainer = Color(0xFF0A4736),
            onSecondaryContainer = Color(0xFFC8FAE9),
            tertiary = Color(0xFF7DD3FC),
            background = Color(0xFF06110C),
            onBackground = Color(0xFFE6FAF0),
            surface = Color(0xFF091610),
            onSurface = Color(0xFFE6FAF0),
            surfaceVariant = Color(0xFF12281D),
            onSurfaceVariant = Color(0xFFAAD1BE),
            surfaceContainerLowest = Color(0xFF040C08),
            surfaceContainerLow = Color(0xFF0C1C14),
            surfaceContainer = Color(0xFF10241A),
            surfaceContainerHigh = Color(0xFF163023),
            surfaceContainerHighest = Color(0xFF1D3D2D),
            outline = Color(0xFF31664D),
            outlineVariant = Color(0xFF1A3A2B)
        ),
        extended = darkExtended(
            theme = theme,
            gradient = listOf(Color(0xFF00C875), Color(0xFF3EF2B6)),
            userStart = Color(0xFF007E49),
            userEnd = Color(0xFF0FA86B),
            onUser = Color(0xFFFFFFFF),
            bubble = Color(0xFF0D1F17),
            bubbleBorder = Color(0xFF1E4433),
            inlineText = Color(0xFF6FF7B8),
            glow1 = Color(0x4D00D67D),
            glow2 = Color(0x333EF2B6)
        )
    )

    LexaTheme.CYAN -> ThemePalette(
        colorScheme = darkColorScheme(
            primary = Color(0xFF33D6FF),
            onPrimary = Color(0xFF002633),
            primaryContainer = Color(0xFF004C61),
            onPrimaryContainer = Color(0xFFC4F3FF),
            secondary = Color(0xFF70EBFF),
            onSecondary = Color(0xFF002A33),
            secondaryContainer = Color(0xFF0C4350),
            onSecondaryContainer = Color(0xFFD1FAFF),
            tertiary = Color(0xFFA5B4FC),
            background = Color(0xFF051015),
            onBackground = Color(0xFFE7F9FF),
            surface = Color(0xFF08151C),
            onSurface = Color(0xFFE7F9FF),
            surfaceVariant = Color(0xFF112630),
            onSurfaceVariant = Color(0xFFA9CDD9),
            surfaceContainerLowest = Color(0xFF030B0E),
            surfaceContainerLow = Color(0xFF0B1A22),
            surfaceContainer = Color(0xFF0F222C),
            surfaceContainerHigh = Color(0xFF152E3A),
            surfaceContainerHighest = Color(0xFF1C3A49),
            outline = Color(0xFF2E6173),
            outlineVariant = Color(0xFF193845)
        ),
        extended = darkExtended(
            theme = theme,
            gradient = listOf(Color(0xFF00B8FF), Color(0xFF47F0E8)),
            userStart = Color(0xFF006D94),
            userEnd = Color(0xFF0099B8),
            onUser = Color(0xFFFFFFFF),
            bubble = Color(0xFF0C1E27),
            bubbleBorder = Color(0xFF1D4152),
            inlineText = Color(0xFF7CE8FF),
            glow1 = Color(0x4D00C2FF),
            glow2 = Color(0x3347F0E8)
        )
    )

    LexaTheme.BLUE -> ThemePalette(
        colorScheme = darkColorScheme(
            primary = Color(0xFF5D9CFF),
            onPrimary = Color(0xFF001C4D),
            primaryContainer = Color(0xFF13387D),
            onPrimaryContainer = Color(0xFFD8E6FF),
            secondary = Color(0xFF79C0FF),
            onSecondary = Color(0xFF002344),
            secondaryContainer = Color(0xFF14345E),
            onSecondaryContainer = Color(0xFFD9EDFF),
            tertiary = Color(0xFFA78BFA),
            background = Color(0xFF060B17),
            onBackground = Color(0xFFEAF1FF),
            surface = Color(0xFF0A1021),
            onSurface = Color(0xFFEAF1FF),
            surfaceVariant = Color(0xFF14203B),
            onSurfaceVariant = Color(0xFFB3C3E6),
            surfaceContainerLowest = Color(0xFF040710),
            surfaceContainerLow = Color(0xFF0E162B),
            surfaceContainer = Color(0xFF121D36),
            surfaceContainerHigh = Color(0xFF192646),
            surfaceContainerHighest = Color(0xFF213158),
            outline = Color(0xFF3A5285),
            outlineVariant = Color(0xFF1E2D4D)
        ),
        extended = darkExtended(
            theme = theme,
            gradient = listOf(Color(0xFF2D6DFF), Color(0xFF5BA8FF)),
            userStart = Color(0xFF1C4ED8),
            userEnd = Color(0xFF2F76F5),
            onUser = Color(0xFFFFFFFF),
            bubble = Color(0xFF101930),
            bubbleBorder = Color(0xFF22345E),
            inlineText = Color(0xFF91C2FF),
            glow1 = Color(0x552D6DFF),
            glow2 = Color(0x335BA8FF)
        )
    )

    LexaTheme.BLACK -> ThemePalette(
        colorScheme = darkColorScheme(
            primary = Color(0xFFF2F3F7),
            onPrimary = Color(0xFF0A0A0D),
            primaryContainer = Color(0xFF26282F),
            onPrimaryContainer = Color(0xFFF2F3F7),
            secondary = Color(0xFFAEB4C2),
            onSecondary = Color(0xFF121317),
            secondaryContainer = Color(0xFF1E2026),
            onSecondaryContainer = Color(0xFFE1E4EC),
            tertiary = Color(0xFF8C94A6),
            background = Color(0xFF000000),
            onBackground = Color(0xFFF5F6F8),
            surface = Color(0xFF060608),
            onSurface = Color(0xFFF5F6F8),
            surfaceVariant = Color(0xFF14151A),
            onSurfaceVariant = Color(0xFFA9AEBA),
            surfaceContainerLowest = Color(0xFF000000),
            surfaceContainerLow = Color(0xFF0A0B0E),
            surfaceContainer = Color(0xFF111216),
            surfaceContainerHigh = Color(0xFF181A20),
            surfaceContainerHighest = Color(0xFF21242C),
            outline = Color(0xFF3E424E),
            outlineVariant = Color(0xFF22252C)
        ),
        extended = LexaExtendedColors(
            theme = theme,
            isDark = true,
            isMulticolor = false,
            gradientColors = listOf(Color(0xFFFFFFFF), Color(0xFF9CA3B4)),
            userBubbleStart = Color(0xFF23252C),
            userBubbleEnd = Color(0xFF2F323C),
            onUserBubble = Color(0xFFF8F9FA),
            assistantBubble = Color(0xFF0D0E12),
            assistantBubbleBorder = Color(0xFF252830),
            codeBackground = Color(0xFF050507),
            codeHeaderBackground = Color(0xFF121318),
            codeBorder = Color(0xFF2A2D36),
            codeText = Color(0xFFE5E8EF),
            inlineCodeBg = Color(0xFF1C1E26),
            inlineCodeText = Color(0xFFE2E6F0),
            glowPrimary = Color(0x28FFFFFF),
            glowSecondary = Color(0x188892A6),
            swatchColors = themeSwatchColors(theme)
        )
    )

    LexaTheme.MULTICOLOR -> ThemePalette(
        colorScheme = darkColorScheme(
            primary = Color(0xFF47D7FF),
            onPrimary = Color(0xFF04222D),
            primaryContainer = Color(0xFF2B1C54),
            onPrimaryContainer = Color(0xFFEEE8FF),
            secondary = Color(0xFFFF5C8D),
            onSecondary = Color(0xFF2E0012),
            secondaryContainer = Color(0xFF4A1836),
            onSecondaryContainer = Color(0xFFFFD9E6),
            tertiary = Color(0xFFFFC933),
            background = Color(0xFF080A14),
            onBackground = Color(0xFFF2F4FF),
            surface = Color(0xFF0D1020),
            onSurface = Color(0xFFF2F4FF),
            surfaceVariant = Color(0xFF1A1F38),
            onSurfaceVariant = Color(0xFFBAC3E2),
            surfaceContainerLowest = Color(0xFF05060D),
            surfaceContainerLow = Color(0xFF101426),
            surfaceContainer = Color(0xFF151A30),
            surfaceContainerHigh = Color(0xFF1D2440),
            surfaceContainerHighest = Color(0xFF262F52),
            outline = Color(0xFF4C5785),
            outlineVariant = Color(0xFF252D4D)
        ),
        extended = LexaExtendedColors(
            theme = theme,
            isDark = true,
            isMulticolor = true,
            gradientColors = RainbowStops,
            userBubbleStart = Color(0xFF6B38FB),
            userBubbleEnd = Color(0xFFFF3D7F),
            onUserBubble = Color(0xFFFFFFFF),
            assistantBubble = Color(0xFF11162B),
            assistantBubbleBorder = Color(0xFF2F3763),
            codeBackground = Color(0xFF090C18),
            codeHeaderBackground = Color(0xFF171D36),
            codeBorder = Color(0xFF333D6E),
            codeText = Color(0xFFEAF0FF),
            inlineCodeBg = Color(0xFF20284A),
            inlineCodeText = Color(0xFF7BE7FF),
            glowPrimary = Color(0x557C4DFF),
            glowSecondary = Color(0x4D00D4FF),
            swatchColors = themeSwatchColors(theme)
        )
    )
}

private fun buildLightPalette(theme: LexaTheme): ThemePalette = when (theme) {
    LexaTheme.RED -> ThemePalette(
        colorScheme = lightColorScheme(
            primary = Color(0xFFD91E46),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFD9E0),
            onPrimaryContainer = Color(0xFF400010),
            secondary = Color(0xFFE05A3A),
            onSecondary = Color(0xFFFFFFFF),
            background = Color(0xFFFFF7F8),
            onBackground = Color(0xFF241216),
            surface = Color(0xFFFFF9FA),
            onSurface = Color(0xFF241216),
            surfaceVariant = Color(0xFFF6E2E6),
            onSurfaceVariant = Color(0xFF64434A),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFF1F3),
            surfaceContainer = Color(0xFFFBE9EC),
            surfaceContainerHigh = Color(0xFFF5DFE3),
            surfaceContainerHighest = Color(0xFFEFD5DA),
            outline = Color(0xFF9C727B),
            outlineVariant = Color(0xFFE4C5CC)
        ),
        extended = lightExtended(
            theme = theme,
            gradient = listOf(Color(0xFFD91E46), Color(0xFFFF6E4A)),
            userStart = Color(0xFFD91E46),
            userEnd = Color(0xFFF24B5B),
            onUser = Color(0xFFFFFFFF),
            bubble = Color(0xFFFFFFFF),
            bubbleBorder = Color(0xFFEFD3D9),
            inlineBg = Color(0xFFFCE4E9),
            inlineText = Color(0xFFB51236),
            glow1 = Color(0x28FF3B5C),
            glow2 = Color(0x1FFF7A59)
        )
    )

    LexaTheme.PURPLE -> ThemePalette(
        colorScheme = lightColorScheme(
            primary = Color(0xFF6F2EE0),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFEBDDFF),
            onPrimaryContainer = Color(0xFF23005C),
            secondary = Color(0xFFAC39E0),
            onSecondary = Color(0xFFFFFFFF),
            background = Color(0xFFFAF7FF),
            onBackground = Color(0xFF1A1228),
            surface = Color(0xFFFCFAFF),
            onSurface = Color(0xFF1A1228),
            surfaceVariant = Color(0xFFEDE4FA),
            onSurfaceVariant = Color(0xFF53436D),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF4EEFF),
            surfaceContainer = Color(0xFFEEE6FC),
            surfaceContainerHigh = Color(0xFFE6DCF7),
            surfaceContainerHighest = Color(0xFFDFD2F2),
            outline = Color(0xFF8370A1),
            outlineVariant = Color(0xFFD5C7EB)
        ),
        extended = lightExtended(
            theme = theme,
            gradient = listOf(Color(0xFF6F2EE0), Color(0xFFC24BFF)),
            userStart = Color(0xFF6B2FD9),
            userEnd = Color(0xFF9642E8),
            onUser = Color(0xFFFFFFFF),
            bubble = Color(0xFFFFFFFF),
            bubbleBorder = Color(0xFFE0D2F7),
            inlineBg = Color(0xFFEEE5FF),
            inlineText = Color(0xFF5A21B8),
            glow1 = Color(0x288B4DFF),
            glow2 = Color(0x1FD95BFF)
        )
    )

    LexaTheme.ORANGE -> ThemePalette(
        colorScheme = lightColorScheme(
            primary = Color(0xFFDA5B00),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFDFC7),
            onPrimaryContainer = Color(0xFF331400),
            secondary = Color(0xFFC98A00),
            onSecondary = Color(0xFFFFFFFF),
            background = Color(0xFFFFF9F4),
            onBackground = Color(0xFF26170C),
            surface = Color(0xFFFFFBF8),
            onSurface = Color(0xFF26170C),
            surfaceVariant = Color(0xFFF8E6D7),
            onSurfaceVariant = Color(0xFF684A35),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFF2E8),
            surfaceContainer = Color(0xFFFCEADE),
            surfaceContainerHigh = Color(0xFFF6E0D0),
            surfaceContainerHighest = Color(0xFFF0D6C4),
            outline = Color(0xFF9D775C),
            outlineVariant = Color(0xFFE5CBB7)
        ),
        extended = lightExtended(
            theme = theme,
            gradient = listOf(Color(0xFFE86100), Color(0xFFFFA000)),
            userStart = Color(0xFFD95800),
            userEnd = Color(0xFFF58216),
            onUser = Color(0xFFFFFFFF),
            bubble = Color(0xFFFFFFFF),
            bubbleBorder = Color(0xFFF0D6C2),
            inlineBg = Color(0xFFFFEBDC),
            inlineText = Color(0xFFB34700),
            glow1 = Color(0x28FF6D00),
            glow2 = Color(0x1FFFB300)
        )
    )

    LexaTheme.YELLOW -> ThemePalette(
        colorScheme = lightColorScheme(
            primary = Color(0xFFC29200),
            onPrimary = Color(0xFF1F1600),
            primaryContainer = Color(0xFFFFF1A8),
            onPrimaryContainer = Color(0xFF2D2200),
            secondary = Color(0xFFA67800),
            onSecondary = Color(0xFFFFFFFF),
            background = Color(0xFFFFFDF3),
            onBackground = Color(0xFF211C0A),
            surface = Color(0xFFFFFEF8),
            onSurface = Color(0xFF211C0A),
            surfaceVariant = Color(0xFFF5EED1),
            onSurfaceVariant = Color(0xFF5D532B),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFCF7E1),
            surfaceContainer = Color(0xFFF7F0D5),
            surfaceContainerHigh = Color(0xFFF1E8C7),
            surfaceContainerHighest = Color(0xFFEAE0B9),
            outline = Color(0xFF93844D),
            outlineVariant = Color(0xFFE0D5A8)
        ),
        extended = lightExtended(
            theme = theme,
            gradient = listOf(Color(0xFFFFC800), Color(0xFFFFE14D)),
            userStart = Color(0xFFFFD11A),
            userEnd = Color(0xFFFFE04D),
            onUser = Color(0xFF241B00),
            bubble = Color(0xFFFFFFFF),
            bubbleBorder = Color(0xFFE9DFB2),
            inlineBg = Color(0xFFFCF2C5),
            inlineText = Color(0xFF7D5D00),
            glow1 = Color(0x30FFD600),
            glow2 = Color(0x20FFA800)
        )
    )

    LexaTheme.GREEN -> ThemePalette(
        colorScheme = lightColorScheme(
            primary = Color(0xFF008F52),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFC2F7DC),
            onPrimaryContainer = Color(0xFF002916),
            secondary = Color(0xFF008C76),
            onSecondary = Color(0xFFFFFFFF),
            background = Color(0xFFF4FCF8),
            onBackground = Color(0xFF0C2117),
            surface = Color(0xFFF8FEFB),
            onSurface = Color(0xFF0C2117),
            surfaceVariant = Color(0xFFDCF2E7),
            onSurfaceVariant = Color(0xFF355C49),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFEAF7F0),
            surfaceContainer = Color(0xFFE2F2E9),
            surfaceContainerHigh = Color(0xFFD8EBE1),
            surfaceContainerHighest = Color(0xFFCFE4D9),
            outline = Color(0xFF5D8C75),
            outlineVariant = Color(0xFFBBD9CA)
        ),
        extended = lightExtended(
            theme = theme,
            gradient = listOf(Color(0xFF009B5A), Color(0xFF18D18E)),
            userStart = Color(0xFF00874E),
            userEnd = Color(0xFF14B374),
            onUser = Color(0xFFFFFFFF),
            bubble = Color(0xFFFFFFFF),
            bubbleBorder = Color(0xFFC8E6D7),
            inlineBg = Color(0xFFDDF7EA),
            inlineText = Color(0xFF006B3E),
            glow1 = Color(0x2600C875),
            glow2 = Color(0x1E3EF2B6)
        )
    )

    LexaTheme.CYAN -> ThemePalette(
        colorScheme = lightColorScheme(
            primary = Color(0xFF0087B3),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFC2F1FF),
            onPrimaryContainer = Color(0xFF002430),
            secondary = Color(0xFF0099A8),
            onSecondary = Color(0xFFFFFFFF),
            background = Color(0xFFF3FBFF),
            onBackground = Color(0xFF0B1E26),
            surface = Color(0xFFF8FDFF),
            onSurface = Color(0xFF0B1E26),
            surfaceVariant = Color(0xFFDCEFF6),
            onSurfaceVariant = Color(0xFF365966),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFE8F6FC),
            surfaceContainer = Color(0xFFE0F1F8),
            surfaceContainerHigh = Color(0xFFD6EAF2),
            surfaceContainerHighest = Color(0xFFCCE3EC),
            outline = Color(0xFF5C8797),
            outlineVariant = Color(0xFFB8D6E2)
        ),
        extended = lightExtended(
            theme = theme,
            gradient = listOf(Color(0xFF0095D9), Color(0xFF1AD1D1)),
            userStart = Color(0xFF0082B3),
            userEnd = Color(0xFF0FAED1),
            onUser = Color(0xFFFFFFFF),
            bubble = Color(0xFFFFFFFF),
            bubbleBorder = Color(0xFFC8E3EE),
            inlineBg = Color(0xFFDDF4FC),
            inlineText = Color(0xFF00658A),
            glow1 = Color(0x2600B8FF),
            glow2 = Color(0x1F47F0E8)
        )
    )

    LexaTheme.BLUE -> ThemePalette(
        colorScheme = lightColorScheme(
            primary = Color(0xFF1C56E0),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD9E4FF),
            onPrimaryContainer = Color(0xFF00194A),
            secondary = Color(0xFF2873D9),
            onSecondary = Color(0xFFFFFFFF),
            background = Color(0xFFF5F8FF),
            onBackground = Color(0xFF10192E),
            surface = Color(0xFFF9FBFF),
            onSurface = Color(0xFF10192E),
            surfaceVariant = Color(0xFFE1E9FA),
            onSurfaceVariant = Color(0xFF3F4F73),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFECF1FC),
            surfaceContainer = Color(0xFFE5ECFA),
            surfaceContainerHigh = Color(0xFFDCE5F7),
            surfaceContainerHighest = Color(0xFFD3DEF2),
            outline = Color(0xFF697CA6),
            outlineVariant = Color(0xFFC1CEE8)
        ),
        extended = lightExtended(
            theme = theme,
            gradient = listOf(Color(0xFF1C56E0), Color(0xFF4291FF)),
            userStart = Color(0xFF1A4ED4),
            userEnd = Color(0xFF3276F2),
            onUser = Color(0xFFFFFFFF),
            bubble = Color(0xFFFFFFFF),
            bubbleBorder = Color(0xFFCDD9F2),
            inlineBg = Color(0xFFE3ECFF),
            inlineText = Color(0xFF1745BA),
            glow1 = Color(0x282D6DFF),
            glow2 = Color(0x1F5BA8FF)
        )
    )

    LexaTheme.BLACK -> buildDarkPalette(LexaTheme.BLACK)

    LexaTheme.MULTICOLOR -> ThemePalette(
        colorScheme = lightColorScheme(
            primary = Color(0xFF6C3AF0),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFEBDDFF),
            onPrimaryContainer = Color(0xFF21005E),
            secondary = Color(0xFFE02B72),
            onSecondary = Color(0xFFFFFFFF),
            tertiary = Color(0xFF0096C7),
            background = Color(0xFFF8F8FF),
            onBackground = Color(0xFF131528),
            surface = Color(0xFFFCFCFF),
            onSurface = Color(0xFF131528),
            surfaceVariant = Color(0xFFE8E9FA),
            onSurfaceVariant = Color(0xFF4A4E70),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF1F1FC),
            surfaceContainer = Color(0xFFEAEBF9),
            surfaceContainerHigh = Color(0xFFE2E4F5),
            surfaceContainerHighest = Color(0xFFDADCF0),
            outline = Color(0xFF767AA3),
            outlineVariant = Color(0xFFCACDE8)
        ),
        extended = LexaExtendedColors(
            theme = theme,
            isDark = false,
            isMulticolor = true,
            gradientColors = RainbowStops,
            userBubbleStart = Color(0xFF6B38FB),
            userBubbleEnd = Color(0xFFE83A7A),
            onUserBubble = Color(0xFFFFFFFF),
            assistantBubble = Color(0xFFFFFFFF),
            assistantBubbleBorder = Color(0xFFD7D9F2),
            codeBackground = Color(0xFF111526),
            codeHeaderBackground = Color(0xFF1C233D),
            codeBorder = Color(0xFF343E6B),
            codeText = Color(0xFFEAF0FF),
            inlineCodeBg = Color(0xFFE9EBFF),
            inlineCodeText = Color(0xFF5328CC),
            glowPrimary = Color(0x287C4DFF),
            glowSecondary = Color(0x2400B8FF),
            swatchColors = themeSwatchColors(theme)
        )
    )
}

private fun darkExtended(
    theme: LexaTheme,
    gradient: List<Color>,
    userStart: Color,
    userEnd: Color,
    onUser: Color,
    bubble: Color,
    bubbleBorder: Color,
    inlineText: Color,
    glow1: Color,
    glow2: Color
) = LexaExtendedColors(
    theme = theme,
    isDark = true,
    isMulticolor = false,
    gradientColors = gradient,
    userBubbleStart = userStart,
    userBubbleEnd = userEnd,
    onUserBubble = onUser,
    assistantBubble = bubble,
    assistantBubbleBorder = bubbleBorder,
    codeBackground = Color(0xFF0A0D14),
    codeHeaderBackground = Color(0xFF151A26),
    codeBorder = Color(0xFF283145),
    codeText = Color(0xFFE6ECF7),
    inlineCodeBg = Color(0xFF1C2233),
    inlineCodeText = inlineText,
    glowPrimary = glow1,
    glowSecondary = glow2,
    swatchColors = themeSwatchColors(theme)
)

private fun lightExtended(
    theme: LexaTheme,
    gradient: List<Color>,
    userStart: Color,
    userEnd: Color,
    onUser: Color,
    bubble: Color,
    bubbleBorder: Color,
    inlineBg: Color,
    inlineText: Color,
    glow1: Color,
    glow2: Color
) = LexaExtendedColors(
    theme = theme,
    isDark = false,
    isMulticolor = false,
    gradientColors = gradient,
    userBubbleStart = userStart,
    userBubbleEnd = userEnd,
    onUserBubble = onUser,
    assistantBubble = bubble,
    assistantBubbleBorder = bubbleBorder,
    codeBackground = Color(0xFF111622),
    codeHeaderBackground = Color(0xFF1D2436),
    codeBorder = Color(0xFF2E3852),
    codeText = Color(0xFFE9EEF8),
    inlineCodeBg = inlineBg,
    inlineCodeText = inlineText,
    glowPrimary = glow1,
    glowSecondary = glow2,
    swatchColors = themeSwatchColors(theme)
)
