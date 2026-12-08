package com.fnch.uikit.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.fnch.uikit.R

/**
 * Описание назначения класса: Шрифтовое семейство Inter, встроенное в ресурсы UIKit для точного соответствия макету.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
val HrFontFamily = FontFamily(
    Font(resId = R.font.inter_regular, weight = FontWeight.Normal),
    Font(resId = R.font.inter_medium, weight = FontWeight.Medium),
    Font(resId = R.font.inter_semibold, weight = FontWeight.SemiBold),
    Font(resId = R.font.inter_bold, weight = FontWeight.Bold),
)

/**
 * Описание назначения класса: Неизменяемая типографическая шкала дизайн-системы UIKit по макету Figma FNCH_2026.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
@Immutable
data class HrTypography(
    val screenHeader: TextStyle = TextStyle(
        fontFamily = HrFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    val subheader: TextStyle = TextStyle(
        fontFamily = HrFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    val bodyMedium: TextStyle = TextStyle(
        fontFamily = HrFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    val bodySmall: TextStyle = TextStyle(
        fontFamily = HrFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    val fieldLabel: TextStyle = TextStyle(
        fontFamily = HrFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    val caption: TextStyle = TextStyle(
        fontFamily = HrFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
)

/**
 * Описание назначения класса: Провайдер CompositionLocal для доступа к типографике UIKit.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
val LocalHrTypography = staticCompositionLocalOf { HrTypography() }
