package com.fnch.uikit.components.input

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.fnch.uikit.theme.HrTheme

/**
 * Описание назначения класса: Поле ввода UIKit, поддерживающее состояния default, focused, filled, error, disabled, а также режимы пароля и поиска.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
@Composable
fun HrInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    errorText: String? = null,
    enabled: Boolean = true,
    isPassword: Boolean = false,
    isSearch: Boolean = false,
    singleLine: Boolean = true,
    forceFocusedStyle: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens

    var isFocused by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    val effectiveFocused = (isFocused || forceFocusedStyle) && enabled
    val isError = !errorText.isNullOrBlank() && enabled

    // Вычисляем цвет рамки, толщину и фон согласно состоянию макета Figma.
    val borderColor = when {
        !enabled -> colors.borderDefault
        isError -> colors.error
        effectiveFocused -> colors.primary
        else -> colors.borderDefault
    }
    val borderWidth = if (effectiveFocused || isError) dimens.borderFocused else dimens.borderThin
    val containerColor = if (enabled) colors.darkerWhite else colors.inputDisabledBackground
    val textColor = if (enabled) colors.black else colors.textMuted
    val labelColor = when {
        !enabled -> colors.textMuted
        isError -> colors.error
        effectiveFocused -> colors.primary
        else -> colors.secondary
    }
    val shape = RoundedCornerShape(dimens.radiusMd)

    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = typography.caption.copy(color = labelColor),
            )
            Spacer(modifier = Modifier.height(dimens.spaceXs))
        }

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            textStyle = typography.bodySmall.copy(color = textColor),
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused },
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = dimens.inputHeight)
                        .background(color = containerColor, shape = shape)
                        .border(width = borderWidth, color = borderColor, shape = shape)
                        .padding(horizontal = dimens.spaceMd, vertical = dimens.spaceSm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isSearch) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Поиск",
                            tint = colors.textMuted,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(dimens.spaceSm))
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                text = placeholder,
                                style = typography.bodySmall.copy(color = colors.textMuted),
                            )
                        }
                        innerTextField()
                    }

                    if (isPassword) {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            enabled = enabled,
                            modifier = Modifier.size(24.dp),
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Outlined.VisibilityOff
                                } else {
                                    Icons.Outlined.Visibility
                                },
                                contentDescription = if (passwordVisible) "Скрыть пароль" else "Показать пароль",
                                tint = colors.secondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            },
        )

        if (!errorText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(dimens.spaceXs))
            Text(
                text = errorText,
                style = typography.caption.copy(color = colors.error),
            )
        }
    }
}

/**
 * Многострочное поле ввода (Textarea) по макету Figma FNCH_2026.
 *
 * @param value Текущий текст.
 * @param onValueChange Обработчик изменения текста.
 * @param modifier Модификатор Compose.
 * @param label Подпись над полем.
 * @param placeholder Подсказка при пустом поле.
 * @param errorText Текст ошибки под полем.
 * @param enabled Активность поля.
 * @param minLines Минимальное количество видимых строк.
 */
@Composable
fun HrTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    errorText: String? = null,
    enabled: Boolean = true,
    minLines: Int = 3,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens

    var isFocused by remember { mutableStateOf(false) }
    val isError = !errorText.isNullOrBlank() && enabled
    val borderColor = when {
        !enabled -> colors.borderDefault
        isError -> colors.error
        isFocused -> colors.primary
        else -> colors.borderDefault
    }
    val shape = RoundedCornerShape(dimens.radiusMd)

    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = typography.caption.copy(
                    color = when {
                        !enabled -> colors.textMuted
                        isError -> colors.error
                        isFocused -> colors.primary
                        else -> colors.secondary
                    },
                ),
            )
            Spacer(modifier = Modifier.height(dimens.spaceXs))
        }

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = false,
            minLines = minLines,
            textStyle = typography.bodySmall.copy(
                color = if (enabled) colors.black else colors.textMuted,
            ),
            cursorBrush = SolidColor(colors.primary),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused },
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 96.dp)
                        .background(
                            color = if (enabled) colors.darkerWhite else colors.inputDisabledBackground,
                            shape = shape,
                        )
                        .border(
                            width = if (isFocused || isError) dimens.borderFocused else dimens.borderThin,
                            color = borderColor,
                            shape = shape,
                        )
                        .padding(dimens.spaceMd),
                ) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = typography.bodySmall.copy(color = colors.textMuted),
                        )
                    }
                    innerTextField()
                }
            },
        )

        if (!errorText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(dimens.spaceXs))
            Text(
                text = errorText,
                style = typography.caption.copy(color = colors.error),
            )
        }
    }
}
