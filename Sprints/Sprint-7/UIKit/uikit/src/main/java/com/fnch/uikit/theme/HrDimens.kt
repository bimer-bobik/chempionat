package com.fnch.uikit.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Описание назначения класса: Единый источник истины для отступов, радиусов скругления и размеров компонентов (DRY).
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
@Immutable
data class HrDimens(
    val spaceXs: Dp = 4.dp,
    val spaceSm: Dp = 8.dp,
    val spaceMd: Dp = 12.dp,
    val spaceLg: Dp = 16.dp,
    val spaceXl: Dp = 24.dp,
    val radiusSm: Dp = 6.dp,
    val radiusMd: Dp = 8.dp,
    val radiusLg: Dp = 12.dp,
    val radiusSheet: Dp = 20.dp,
    val buttonHeight: Dp = 44.dp,
    val inputHeight: Dp = 48.dp,
    val borderThin: Dp = 1.dp,
    val borderFocused: Dp = 1.5.dp,
)

/**
 * Описание назначения класса: Провайдер CompositionLocal для доступа к размерам UIKit.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
val LocalHrDimens = staticCompositionLocalOf { HrDimens() }
