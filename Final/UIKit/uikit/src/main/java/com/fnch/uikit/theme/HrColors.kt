package com.fnch.uikit.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Описание назначения класса: Неизменяемая палитра цветов дизайн-системы UIKit, соответствующая макету Figma FNCH_2026.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
@Immutable
data class HrColors(
    val primary: Color = Color(0xFF004AC6),
    val secondary: Color = Color(0xFF505F76),
    val tertiary: Color = Color(0xFF943700),
    val error: Color = Color(0xFFBA1A1A),
    val white: Color = Color(0xFFFFFFFF),
    val black: Color = Color(0xFF191B23),
    val grey: Color = Color(0xFFC3C6D7),
    val darkerWhite: Color = Color(0xFFFAF8FF),
    val pureWhite: Color = Color(0xFFFFFFFF),
    val primaryDisabled: Color = Color(0xFF4077D4),
    val borderDefault: Color = Color(0xFFE1E2EB),
    val inputDisabledBackground: Color = Color(0xFFF2F3F7),
    val textMuted: Color = Color(0xFF6B7280),
    val avatarFallbackBackground: Color = Color(0xFFE4ECFA),
    val badgeBackground: Color = Color(0xFFEBEEF5),
    val success: Color = Color(0xFF1E8E5A),
)

/**
 * Описание назначения класса: Провайдер CompositionLocal для доступа к цветам дизайн-системы.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
val LocalHrColors = staticCompositionLocalOf { HrColors() }
