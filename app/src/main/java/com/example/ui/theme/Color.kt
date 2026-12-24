package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.SubjectTag

// Light palette — Warm Academic Notebook
val PaperBackground = Color(0xFFFAF6F0)
val VellumSurface = Color(0xFFFFFDF9)
val PaperTintLow = Color(0xFFF5EFE6)
val PaperTintContainer = Color(0xFFEDE4D6)
val PaperTintHigh = Color(0xFFE5DAC9)
val HairlineBorder = Color(0xFFE2D7C6)
val NotebookRuleLine = Color(0xFFEDE5D8)
val NotebookMarginLine = Color(0xFFE6C5BA)

val TerracottaInk = Color(0xFFB85334)
val TerracottaContainer = Color(0xFFF7E0D7)
val OnTerracottaContainer = Color(0xFF4A1A0B)

val AcademicSage = Color(0xFF3D6B59)
val SageContainer = Color(0xFFDCECE4)
val OnSageContainer = Color(0xFF143326)

val OchreAccent = Color(0xFF9E6E24)
val OchreContainer = Color(0xFFF4E6CC)

val EspressoInk = Color(0xFF2C241E)
val EspressoMuted = Color(0xFF6B5D51)
val ErrorCrimson = Color(0xFFA63232)
val ErrorCrimsonContainer = Color(0xFFF9DEDC)

// Dark palette — Calm Walnut Study Desk
val WalnutBackground = Color(0xFF1C1714)
val WalnutSurface = Color(0xFF251F1B)
val WalnutTintLow = Color(0xFF2B241F)
val WalnutTintContainer = Color(0xFF332B25)
val WalnutTintHigh = Color(0xFF3E342D)
val WalnutBorder = Color(0xFF473C33)
val WalnutRuleLine = Color(0xFF2D2621)
val WalnutMarginLine = Color(0xFF4E352D)

val TerracottaLight = Color(0xFFE38B6E)
val TerracottaDarkContainer = Color(0xFF5A2515)
val SageLight = Color(0xFF8EC2AB)
val SageDarkContainer = Color(0xFF1F4032)
val CreamInk = Color(0xFFF4ECE1)
val CreamMuted = Color(0xFFC2B5A5)
val OchreLight = Color(0xFFE4B96E)

@Immutable
data class SubjectColorPair(
    val container: Color,
    val content: Color,
    val stripe: Color
)

@Immutable
data class SubjectColors(
    val physics: SubjectColorPair,
    val chemistry: SubjectColorPair,
    val math: SubjectColorPair,
    val english: SubjectColorPair,
    val general: SubjectColorPair
) {
    fun forTag(tag: SubjectTag): SubjectColorPair = when (tag) {
        SubjectTag.PHYSICS -> physics
        SubjectTag.CHEMISTRY -> chemistry
        SubjectTag.MATH -> math
        SubjectTag.ENGLISH -> english
        SubjectTag.GENERAL -> general
    }
}

val LightSubjectColors = SubjectColors(
    physics = SubjectColorPair(
        container = Color(0xFFE1E8F2),
        content = Color(0xFF2E496E),
        stripe = Color(0xFF4A6B94)
    ),
    chemistry = SubjectColorPair(
        container = Color(0xFFDCF0E8),
        content = Color(0xFF235746),
        stripe = Color(0xFF3D7A66)
    ),
    math = SubjectColorPair(
        container = Color(0xFFF6E8CF),
        content = Color(0xFF704B12),
        stripe = Color(0xFFB37D2A)
    ),
    english = SubjectColorPair(
        container = Color(0xFFF1E2EA),
        content = Color(0xFF6A3853),
        stripe = Color(0xFF995B7B)
    ),
    general = SubjectColorPair(
        container = Color(0xFFECE5DA),
        content = Color(0xFF5A4E43),
        stripe = Color(0xFF8C7E70)
    )
)

val DarkSubjectColors = SubjectColors(
    physics = SubjectColorPair(
        container = Color(0xFF26354A),
        content = Color(0xFFB7CBE6),
        stripe = Color(0xFF6F95C2)
    ),
    chemistry = SubjectColorPair(
        container = Color(0xFF1F3D33),
        content = Color(0xFFAAD9C6),
        stripe = Color(0xFF5DA389)
    ),
    math = SubjectColorPair(
        container = Color(0xFF473317),
        content = Color(0xFFF0CE95),
        stripe = Color(0xFFD49F4A)
    ),
    english = SubjectColorPair(
        container = Color(0xFF422635),
        content = Color(0xFFE6B7CE),
        stripe = Color(0xFFB87697)
    ),
    general = SubjectColorPair(
        container = Color(0xFF383029),
        content = Color(0xFFD4C9BA),
        stripe = Color(0xFF9E9080)
    )
)
