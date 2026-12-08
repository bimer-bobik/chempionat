package com.fnch.uikit.components.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fnch.uikit.common.HrLogger
import com.fnch.uikit.theme.HrTheme

/**
 * Описание назначения класса: Варианты отображения кнопки дизайн-системы UIKit (Primary, Secondary, Destructive).
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
enum class HrButtonVariant {
    PRIMARY,
    SECONDARY,
    DESTRUCTIVE,
}

/**
 * Базовый компонент кнопки UIKit, поддерживающий все состояния макета: primary, secondary, destructive, disabled и loading.
 *
 * @param text Текст на кнопке.
 * @param onClick Обработчик нажатия.
 * @param modifier Модификатор Compose.
 * @param variant Визуальный вариант кнопки.
 * @param enabled Активность кнопки.
 * @param isLoading Состояние загрузки (отображает индикатор и блокирует нажатие).
 */
@Composable
fun HrButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: HrButtonVariant = HrButtonVariant.PRIMARY,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    val colors = HrTheme.colors
    val dimens = HrTheme.dimens
    val typography = HrTheme.typography
    val isInteractive = enabled && !isLoading
    val shape = RoundedCornerShape(dimens.radiusMd)

    val handleClick: () -> Unit = {
        if (isInteractive) {
            HrLogger.info("HrButton", "Нажатие кнопки", "variant=$variant, text=$text")
            onClick()
        }
    }

    // Единое содержимое кнопки для всех вариантов (DRY).
    val buttonContent: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (isLoading) {
                val indicatorColor = when (variant) {
                    HrButtonVariant.SECONDARY -> colors.primary
                    HrButtonVariant.PRIMARY, HrButtonVariant.DESTRUCTIVE -> colors.pureWhite
                }
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = indicatorColor,
                    strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(dimens.spaceSm))
            }
            Text(
                text = text,
                style = typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }

    if (variant == HrButtonVariant.SECONDARY) {
        OutlinedButton(
            onClick = handleClick,
            enabled = isInteractive,
            modifier = modifier.defaultMinSize(minHeight = dimens.buttonHeight),
            shape = shape,
            border = BorderStroke(
                width = dimens.borderThin,
                color = if (isInteractive) colors.primary else colors.grey,
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = colors.pureWhite,
                contentColor = colors.primary,
                disabledContainerColor = colors.white,
                disabledContentColor = colors.grey,
            ),
            contentPadding = PaddingValues(horizontal = dimens.spaceLg, vertical = dimens.spaceSm),
        ) {
            buttonContent()
        }
    } else {
        val containerColor = when (variant) {
            HrButtonVariant.PRIMARY -> colors.primary
            HrButtonVariant.DESTRUCTIVE -> colors.error
            HrButtonVariant.SECONDARY -> Color.Transparent
        }
        val disabledContainer = when (variant) {
            HrButtonVariant.PRIMARY -> colors.primaryDisabled
            HrButtonVariant.DESTRUCTIVE -> colors.error.copy(alpha = 0.55f)
            HrButtonVariant.SECONDARY -> colors.white
        }
        Button(
            onClick = handleClick,
            enabled = isInteractive,
            modifier = modifier.defaultMinSize(minHeight = dimens.buttonHeight),
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = colors.pureWhite,
                disabledContainerColor = disabledContainer,
                disabledContentColor = colors.pureWhite.copy(alpha = 0.9f),
            ),
            contentPadding = PaddingValues(horizontal = dimens.spaceLg, vertical = dimens.spaceSm),
        ) {
            buttonContent()
        }
    }
}

/**
 * Основная кнопка (Primary) — взаимозаменяема с базовой HrButton (Liskov Substitution).
 *
 * @param text Текст кнопки.
 * @param onClick Обработчик нажатия.
 * @param modifier Модификатор Compose.
 * @param enabled Флаг активности.
 * @param isLoading Флаг загрузки.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) = HrButton(
    text = text,
    onClick = onClick,
    modifier = modifier,
    variant = HrButtonVariant.PRIMARY,
    enabled = enabled,
    isLoading = isLoading,
)

/**
 * Вторичная кнопка (Secondary) с обводкой Primary.
 *
 * @param text Текст кнопки.
 * @param onClick Обработчик нажатия.
 * @param modifier Модификатор Compose.
 * @param enabled Флаг активности.
 * @param isLoading Флаг загрузки.
 */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) = HrButton(
    text = text,
    onClick = onClick,
    modifier = modifier,
    variant = HrButtonVariant.SECONDARY,
    enabled = enabled,
    isLoading = isLoading,
)

/**
 * Деструктивная кнопка (Destructive) для опасных действий (удаление).
 *
 * @param text Текст кнопки.
 * @param onClick Обработчик нажатия.
 * @param modifier Модификатор Compose.
 * @param enabled Флаг активности.
 * @param isLoading Флаг загрузки.
 */
@Composable
fun DestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) = HrButton(
    text = text,
    onClick = onClick,
    modifier = modifier,
    variant = HrButtonVariant.DESTRUCTIVE,
    enabled = enabled,
    isLoading = isLoading,
)
