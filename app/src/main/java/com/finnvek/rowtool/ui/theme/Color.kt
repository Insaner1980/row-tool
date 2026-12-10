package com.finnvek.rowtool.ui.theme

import androidx.compose.ui.graphics.Color

internal val DarkBackground = Color(0xFF1E1E12)
internal val DarkSurface = Color(0xFF2E2E20)
internal val DarkSurfaceRaised = Color(0xFF3A3A2A)
internal val DarkSurfaceHighest = Color(0xFF454535)
internal val DarkPrimary = Color(0xFFC45100)
internal val DarkPrimaryContainer = Color(0xFFD4722A)
internal val DarkSecondary = Color(0xFF93AE4F)
internal val DarkSecondaryContainer = Color(0xFF3A4020)
internal val DarkTertiary = Color(0xFFC9A435)
internal val DarkTertiaryContainer = Color(0xFF3A3520)
internal val DarkText = Color(0xFFE8E4D0)
internal val DarkTextSecondary = Color(0xFFB8B4A0)
internal val DarkTextMuted = Color(0xFFA8A491)
internal val DarkError = Color(0xFFC44D4D)
internal val DarkErrorContainer = Color(0xFF3A2020)
internal val DarkNavigation = Color(0xFF161610)

internal val LightBackground = Color(0xFFE8E4D0)
internal val LightSurface = Color(0xFFD2CDB5)
internal val LightSurfaceRaised = Color(0xFFBBB59A)
internal val LightSurfaceMediumHigh = Color(0xFFC8C3A8)
internal val LightSurfaceHighest = Color(0xFFA49D80)
internal val LightPrimary = Color(0xFFC45100)
internal val LightSecondary = Color(0xFF394B18)
internal val LightSecondaryContainer = Color(0xFFD0DDB5)
internal val LightTertiary = Color(0xFF9A7B18)
internal val LightTertiaryContainer = Color(0xFFE8DFB5)
internal val LightText = Color(0xFF2E2A1E)
internal val LightTextSecondary = Color(0xFF4C4634)
internal val LightTextMuted = Color(0xFF4A473C)
internal val LightError = Color(0xFF8B3030)
internal val LightErrorContainer = Color(0xFFEAD0D0)
internal val LightDivider = Color(0xFFC5C0A8)

internal data class RowToolColors(
    val projectCard: Color,
    val projectAction: Color,
    val sectionLabel: Color,
    val primaryReadable: Color,
    val dialogConfirm: Color,
    val errorText: Color,
    val inputFill: Color,
)

internal val LightRowToolColors =
    RowToolColors(
        projectCard = Color(0xFFD6D0B8),
        projectAction = Color(0xFFC4D9D0),
        sectionLabel = Color(0xFF7F5452),
        primaryReadable = Color(0xFF9A3F00),
        dialogConfirm = Color(0xFF803400),
        errorText = LightError,
        inputFill = Color(0xFFF3F0E3),
    )

internal val DarkRowToolColors =
    RowToolColors(
        projectCard = DarkSurfaceRaised,
        projectAction = Color(0xFF1A2E2B),
        sectionLabel = Color(0xFFB8908F),
        primaryReadable = Color(0xFFE8823A),
        dialogConfirm = Color(0xFFFFAE75),
        errorText = Color(0xFFFDA4A4),
        inputFill = DarkSurfaceHighest,
    )
