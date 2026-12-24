package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightStudyColorScheme = lightColorScheme(
    primary = TerracottaInk,
    onPrimary = VellumSurface,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = AcademicSage,
    onSecondary = VellumSurface,
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = OchreAccent,
    onTertiary = VellumSurface,
    tertiaryContainer = OchreContainer,
    onTertiaryContainer = EspressoInk,
    background = PaperBackground,
    onBackground = EspressoInk,
    surface = VellumSurface,
    onSurface = EspressoInk,
    surfaceVariant = PaperTintContainer,
    onSurfaceVariant = EspressoMuted,
    surfaceContainerLowest = VellumSurface,
    surfaceContainerLow = PaperTintLow,
    surfaceContainer = PaperTintContainer,
    surfaceContainerHigh = PaperTintHigh,
    outline = HairlineBorder,
    outlineVariant = NotebookRuleLine,
    error = ErrorCrimson,
    onError = VellumSurface,
    errorContainer = ErrorCrimsonContainer,
    onErrorContainer = EspressoInk
)

private val DarkStudyColorScheme = darkColorScheme(
    primary = TerracottaLight,
    onPrimary = Color(0xFF3E1608),
    primaryContainer = TerracottaDarkContainer,
    onPrimaryContainer = Color(0xFFFCDCD0),
    secondary = SageLight,
    onSecondary = Color(0xFF103023),
    secondaryContainer = SageDarkContainer,
    onSecondaryContainer = Color(0xFFD0ECDF),
    tertiary = OchreLight,
    onTertiary = Color(0xFF3D2706),
    background = WalnutBackground,
    onBackground = CreamInk,
    surface = WalnutSurface,
    onSurface = CreamInk,
    surfaceVariant = WalnutTintContainer,
    onSurfaceVariant = CreamMuted,
    surfaceContainerLowest = WalnutBackground,
    surfaceContainerLow = WalnutTintLow,
    surfaceContainer = WalnutTintContainer,
    surfaceContainerHigh = WalnutTintHigh,
    outline = WalnutBorder,
    outlineVariant = WalnutRuleLine
)

val StudyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

data class NotebookAccentColors(
    val ruleLine: Color,
    val marginLine: Color,
    val isDark: Boolean
)

val LocalSubjectColors = staticCompositionLocalOf { LightSubjectColors }
val LocalNotebookAccents = staticCompositionLocalOf {
    NotebookAccentColors(
        ruleLine = NotebookRuleLine,
        marginLine = NotebookMarginLine,
        isDark = false
    )
}

object StudyTheme {
    val subjectColors: SubjectColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSubjectColors.current

    val notebookAccents: NotebookAccentColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNotebookAccents.current
}

@Composable
fun StudyRoutineTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkStudyColorScheme else LightStudyColorScheme
    val subjectColors = if (darkTheme) DarkSubjectColors else LightSubjectColors
    val notebookAccents = if (darkTheme) {
        NotebookAccentColors(
            ruleLine = WalnutRuleLine,
            marginLine = WalnutMarginLine,
            isDark = true
        )
    } else {
        NotebookAccentColors(
            ruleLine = NotebookRuleLine,
            marginLine = NotebookMarginLine,
            isDark = false
        )
    }

    CompositionLocalProvider(
        LocalSubjectColors provides subjectColors,
        LocalNotebookAccents provides notebookAccents
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = StudyTypography,
            shapes = StudyShapes,
            content = content
        )
    }
}
