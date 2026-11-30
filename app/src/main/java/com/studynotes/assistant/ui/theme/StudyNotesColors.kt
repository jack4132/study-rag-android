package com.studynotes.assistant.ui.theme

import androidx.compose.runtime.Immutable

/**
 * Custom app-specific color tokens, since Material3's ColorScheme doesn't
 * have slots for things like "citation pill" or "highlight passage" -
 * we define our own set and provide it via CompositionLocal (see Theme.kt).
 */
@Immutable
data class StudyNotesColors(
    val bgCanvas: androidx.compose.ui.graphics.Color,
    val bgSurface: androidx.compose.ui.graphics.Color,
    val bgSurfaceSubtle: androidx.compose.ui.graphics.Color,
    val borderDefault: androidx.compose.ui.graphics.Color,
    val borderStrong: androidx.compose.ui.graphics.Color,
    val textPrimary: androidx.compose.ui.graphics.Color,
    val textSecondary: androidx.compose.ui.graphics.Color,
    val textMuted: androidx.compose.ui.graphics.Color,
    val accentBtnBg: androidx.compose.ui.graphics.Color,
    val accentBtnText: androidx.compose.ui.graphics.Color,
    val citationBg: androidx.compose.ui.graphics.Color,
    val citationText: androidx.compose.ui.graphics.Color,
    val citationBorder: androidx.compose.ui.graphics.Color,
    val highlightBg: androidx.compose.ui.graphics.Color,
    val highlightBorder: androidx.compose.ui.graphics.Color,
    val statusOfflineBg: androidx.compose.ui.graphics.Color,
    val statusOfflineText: androidx.compose.ui.graphics.Color,
)

val LightStudyNotesColors = StudyNotesColors(
    bgCanvas = BgCanvasLight,
    bgSurface = BgSurfaceLight,
    bgSurfaceSubtle = BgSurfaceSubtleLight,
    borderDefault = BorderDefaultLight,
    borderStrong = BorderStrongLight,
    textPrimary = TextPrimaryLight,
    textSecondary = TextSecondaryLight,
    textMuted = TextMutedLight,
    accentBtnBg = AccentBtnBgLight,
    accentBtnText = AccentBtnTextLight,
    citationBg = CitationBgLight,
    citationText = CitationTextLight,
    citationBorder = CitationBorderLight,
    highlightBg = HighlightBgLight,
    highlightBorder = HighlightBorderLight,
    statusOfflineBg = StatusOfflineBgLight,
    statusOfflineText = StatusOfflineTextLight,
)

val DarkStudyNotesColors = StudyNotesColors(
    bgCanvas = BgCanvasDark,
    bgSurface = BgSurfaceDark,
    bgSurfaceSubtle = BgSurfaceSubtleDark,
    borderDefault = BorderDefaultDark,
    borderStrong = BorderStrongDark,
    textPrimary = TextPrimaryDark,
    textSecondary = TextSecondaryDark,
    textMuted = TextMutedDark,
    accentBtnBg = AccentBtnBgDark,
    accentBtnText = AccentBtnTextDark,
    citationBg = CitationBgDark,
    citationText = CitationTextDark,
    citationBorder = CitationBorderDark,
    highlightBg = HighlightBgDark,
    highlightBorder = HighlightBorderDark,
    statusOfflineBg = StatusOfflineBgDark,
    statusOfflineText = StatusOfflineTextDark,
)
