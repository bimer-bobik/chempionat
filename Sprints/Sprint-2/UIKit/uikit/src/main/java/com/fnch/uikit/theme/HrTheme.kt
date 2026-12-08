package com.fnch.uikit.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * Описание назначения класса: Корневой объект доступа к токенам темы UIKit (цвета, типографика, размеры).
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
object HrTheme {
    val colors: HrColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHrColors.current

    val typography: HrTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalHrTypography.current

    val dimens: HrDimens
        @Composable
        @ReadOnlyComposable
        get() = LocalHrDimens.current
}

/**
 * Оборачивает контент в тему дизайн-системы FNCH UIKit, предоставляя цвета, типографику и размеры.
 *
 * @param colors Палитра цветов темы.
 * @param typography Типографическая шкала темы.
 * @param dimens Размеры и отступы темы.
 * @param content Вложенный Composable-контент.
 */
@Composable
fun HrTheme(
    colors: HrColors = HrColors(),
    typography: HrTypography = HrTypography(),
    dimens: HrDimens = HrDimens(),
    content: @Composable () -> Unit,
) {
    val materialColors = lightColorScheme(
        primary = colors.primary,
        onPrimary = colors.pureWhite,
        secondary = colors.secondary,
        onSecondary = colors.pureWhite,
        tertiary = colors.tertiary,
        error = colors.error,
        onError = colors.pureWhite,
        background = colors.pureWhite,
        onBackground = colors.black,
        surface = colors.pureWhite,
        onSurface = colors.black,
        surfaceVariant = colors.white,
        onSurfaceVariant = colors.secondary,
        outline = colors.borderDefault,
    )

    CompositionLocalProvider(
        LocalHrColors provides colors,
        LocalHrTypography provides typography,
        LocalHrDimens provides dimens,
    ) {
        MaterialTheme(
            colorScheme = materialColors,
            content = content,
        )
    }
}
