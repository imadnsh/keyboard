package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.IosTypographyFontManager

val InterFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val CairoArabicFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold)
)

val PlayfairDisplayFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Bold)
)

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium)
)

val PacificoFamily = FontFamily(
    Font(R.font.pacifico, FontWeight.Normal)
)

val TajawalArabicFamily = FontFamily(
    Font(R.font.tajawal, FontWeight.Normal),
    Font(R.font.tajawal, FontWeight.Bold)
)

val AmiriArabicFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Bold)
)

enum class KeyboardKeycapFont(val displayName: String, val previewSample: String) {
    IPHONE_SF("iPhone (SF Pro / Arabic)", "iPhone أبت"),
    MODERN_DEFAULT("Modern (Jakarta / Cairo)", "Abc أبت"),
    EDITORIAL_SERIF("Playfair Serif", "Abc Serif"),
    TECH_MONO("JetBrains Mono", "Abc 01"),
    BRUSH_SCRIPT("Pacifico Hand", "Abc Flow"),
    TAJAWAL_ROUND("Tajawal Clean", "أبت جده"),
    AMIRI_NASKH("Amiri Classic", "أبت نسخ");

    fun resolveFamily(isArabic: Boolean): FontFamily = when (this) {
        IPHONE_SF -> if (isArabic) {
            IosTypographyFontManager.arabicFontFamily.value ?: TajawalArabicFamily
        } else {
            IosTypographyFontManager.latinFontFamily.value ?: InterFamily
        }
        MODERN_DEFAULT -> if (isArabic) CairoArabicFamily else PlusJakartaSansFamily
        EDITORIAL_SERIF -> if (isArabic) AmiriArabicFamily else PlayfairDisplayFamily
        TECH_MONO -> if (isArabic) TajawalArabicFamily else JetBrainsMonoFamily
        BRUSH_SCRIPT -> if (isArabic) CairoArabicFamily else PacificoFamily
        TAJAWAL_ROUND -> if (isArabic) TajawalArabicFamily else PlusJakartaSansFamily
        AMIRI_NASKH -> if (isArabic) AmiriArabicFamily else PlayfairDisplayFamily
    }

    @Composable
    fun resolveReactiveFamily(isArabic: Boolean): FontFamily {
        if (this != IPHONE_SF) return resolveFamily(isArabic)
        val sfArabic by IosTypographyFontManager.arabicFontFamily.collectAsState()
        val sfLatin by IosTypographyFontManager.latinFontFamily.collectAsState()
        return if (isArabic) {
            sfArabic ?: TajawalArabicFamily
        } else {
            sfLatin ?: InterFamily
        }
    }
}

val Typography = Typography(
    displaySmall = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)
