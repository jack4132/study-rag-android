package com.studynotes.assistant.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle

val LocalStudyNotesColors = staticCompositionLocalOf { LightStudyNotesColors }

// Typography matching the design spec's scale (section 2.2)
val StudyNotesTypography = Typography(
    headlineMedium = TextStyle( // App Title / H1 - 20px/700
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle( // Section / Card Title - 15px/600
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle( // Body / Chat Text - 14px/400
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
    ),
    labelMedium = TextStyle( // UI Label / Tab - 12px/600
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle( // Badge / Citation Pill - 11px/600
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
)

@Composable
fun StudyNotesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val customColors = if (darkTheme) DarkStudyNotesColors else LightStudyNotesColors

    // Map our custom tokens onto Material3's scheme too, so standard
    // Material components (buttons, etc) stay visually consistent.
    val materialScheme = if (darkTheme) {
        darkColorScheme(
            background = customColors.bgCanvas,
            surface = customColors.bgSurface,
            onSurface = customColors.textPrimary,
            primary = customColors.accentBtnBg,
            onPrimary = customColors.accentBtnText,
        )
    } else {
        lightColorScheme(
            background = customColors.bgCanvas,
            surface = customColors.bgSurface,
            onSurface = customColors.textPrimary,
            primary = customColors.accentBtnBg,
            onPrimary = customColors.accentBtnText,
        )
    }

    CompositionLocalProvider(LocalStudyNotesColors provides customColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = StudyNotesTypography,
            content = content,
        )
    }
}

/** Shortcut accessor: AppColors.colors.textPrimary etc inside Composables */
object AppColors {
    val colors: StudyNotesColors
        @Composable get() = LocalStudyNotesColors.current
}
