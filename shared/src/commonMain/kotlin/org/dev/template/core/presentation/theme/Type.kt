package org.dev.template.core.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import template.shared.generated.resources.Res
import template.shared.generated.resources.inter_medium
import template.shared.generated.resources.inter_regular
import template.shared.generated.resources.inter_semibold
import template.shared.generated.resources.jetbrains_mono_bold
import template.shared.generated.resources.jetbrains_mono_regular
import template.shared.generated.resources.manrope_bold
import template.shared.generated.resources.manrope_semibold
import template.shared.generated.resources.plus_jakarta_bold
import template.shared.generated.resources.plus_jakarta_light
import template.shared.generated.resources.plus_jakarta_medium
import template.shared.generated.resources.plus_jakarta_regular
import template.shared.generated.resources.plus_jakarta_semibold
import org.jetbrains.compose.resources.Font

// Cambia a false si prefieres volver a Plus Jakarta Sans
const val USE_MODERN_FONTS = true

// Fuente monoespaciada disponible en toda la app vía LocalMonoFontFamily.current
val LocalMonoFontFamily = staticCompositionLocalOf<FontFamily> { FontFamily.Monospace }

@Composable
fun getMonoFontFamily(useModernFonts: Boolean = USE_MODERN_FONTS): FontFamily {
    return if (useModernFonts) {
        FontFamily(
            Font(Res.font.jetbrains_mono_regular, FontWeight.Normal),
            Font(Res.font.jetbrains_mono_bold, FontWeight.Bold)
        )
    } else {
        FontFamily.Monospace
    }
}

@Composable
fun getAppTypography(useModernFonts: Boolean = USE_MODERN_FONTS): Typography {
    val displayFontFamily: FontFamily
    val bodyFontFamily: FontFamily

    if (useModernFonts) {
        displayFontFamily = FontFamily(
            Font(Res.font.manrope_semibold, FontWeight.SemiBold),
            Font(Res.font.manrope_bold, FontWeight.Bold)
        )
        bodyFontFamily = FontFamily(
            Font(Res.font.inter_regular, FontWeight.Light),
            Font(Res.font.inter_regular, FontWeight.Normal),
            Font(Res.font.inter_medium, FontWeight.Medium),
            Font(Res.font.inter_semibold, FontWeight.SemiBold),
            Font(Res.font.inter_semibold, FontWeight.Bold)
        )
    } else {
        val jakarta = FontFamily(
            Font(Res.font.plus_jakarta_light, FontWeight.Light),
            Font(Res.font.plus_jakarta_regular, FontWeight.Normal),
            Font(Res.font.plus_jakarta_medium, FontWeight.Medium),
            Font(Res.font.plus_jakarta_semibold, FontWeight.SemiBold),
            Font(Res.font.plus_jakarta_bold, FontWeight.Bold)
        )
        displayFontFamily = jakarta
        bodyFontFamily = jakarta
    }

    return Typography(
        // Títulos grandes (Manrope)
        displayMedium = TextStyle(
            fontFamily = displayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            lineHeight = 42.sp,
            letterSpacing = (-0.5).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            letterSpacing = (-0.4).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            letterSpacing = (-0.2).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp
        ),

        // Títulos de secciones y barra superior (Manrope / Inter)
        titleLarge = TextStyle(
            fontFamily = displayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            letterSpacing = (-0.1).sp
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),

        // Cuerpo de texto (Inter)
        bodyLarge = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = 20.sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.1.sp
        ),

        // Etiquetas, chips y encabezados de sección (Inter)
        labelLarge = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.2.sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.5.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.2.sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.7.sp
        )
    )
}