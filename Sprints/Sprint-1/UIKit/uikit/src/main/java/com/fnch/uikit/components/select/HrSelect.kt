package com.fnch.uikit.components.select

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.fnch.uikit.common.HrLogger
import com.fnch.uikit.components.button.PrimaryButton
import com.fnch.uikit.components.button.SecondaryButton
import com.fnch.uikit.theme.HrTheme

/**
 * Описание назначения класса: Модель элемента выбора для компонента HrSelect и выпадающего списка BottomSheet.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
data class HrSelectOption(
    val id: String,
    val title: String,
)

/**
 * Компонент Select дизайн-системы UIKit со всеми состояниями (default, focused/open, filled, error, disabled).
 * При нажатии открывает BottomSheet со списком вариантов выбора.
 *
 * @param options Список доступных вариантов.
 * @param selectedOption Текущий выбранный вариант (или null).
 * @param onOptionSelected Обработчик подтверждения нового выбора.
 * @param modifier Модификатор Compose.
 * @param label Заголовок над полем.
 * @param placeholder Текст-подсказка, если ничего не выбрано.
 * @param sheetTitle Заголовок модального окна BottomSheet.
 * @param errorText Текст ошибки под полем.
 * @param enabled Активность поля выбора.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HrSelect(
    options: List<HrSelectOption>,
    selectedOption: HrSelectOption?,
    onOptionSelected: (HrSelectOption) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "Выберите значение",
    sheetTitle: String = "Select Status",
    errorText: String? = null,
    enabled: Boolean = true,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens

    var isSheetVisible by remember { mutableStateOf(false) }

    val isError = !errorText.isNullOrBlank() && enabled
    val borderColor = when {
        !enabled -> colors.borderDefault
        isError -> colors.error
        isSheetVisible -> colors.primary
        else -> colors.borderDefault
    }
    val borderWidth = if (isSheetVisible || isError) dimens.borderFocused else dimens.borderThin
    val containerColor = if (enabled) colors.darkerWhite else colors.inputDisabledBackground
    val labelColor = when {
        !enabled -> colors.textMuted
        isError -> colors.error
        isSheetVisible -> colors.primary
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = dimens.inputHeight)
                .clip(shape)
                .background(containerColor)
                .border(width = borderWidth, color = borderColor, shape = shape)
                .clickable(enabled = enabled) {
                    HrLogger.info("HrSelect", "Открытие списка выбора", "label=${label.orEmpty()}")
                    isSheetVisible = true
                }
                .padding(horizontal = dimens.spaceMd, vertical = dimens.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = selectedOption?.title ?: placeholder,
                style = typography.bodySmall.copy(
                    color = when {
                        !enabled -> colors.textMuted
                        selectedOption == null -> colors.textMuted
                        else -> colors.black
                    },
                ),
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(dimens.spaceSm))
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = "Открыть список",
                tint = if (enabled) colors.secondary else colors.grey,
                modifier = Modifier.size(20.dp),
            )
        }

        if (!errorText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(dimens.spaceXs))
            Text(
                text = errorText,
                style = typography.caption.copy(color = colors.error),
            )
        }
    }

    if (isSheetVisible) {
        HrSelectBottomSheet(
            title = sheetTitle,
            options = options,
            initialSelection = selectedOption,
            onDismiss = { isSheetVisible = false },
            onConfirm = { chosen ->
                HrLogger.info("HrSelect", "Выбран элемент", "id=${chosen.id}, title=${chosen.title}")
                onOptionSelected(chosen)
                isSheetVisible = false
            },
        )
    }
}

/**
 * Модальный BottomSheet выбора значения с радиокнопками и кнопками «Отменить» / «Обновить» по макету Figma.
 *
 * @param title Заголовок шторки.
 * @param options Список вариантов.
 * @param initialSelection Исходно выбранный элемент.
 * @param onDismiss Закрытие без сохранения.
 * @param onConfirm Подтверждение выбора элемента.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HrSelectBottomSheet(
    title: String,
    options: List<HrSelectOption>,
    initialSelection: HrSelectOption?,
    onDismiss: () -> Unit,
    onConfirm: (HrSelectOption) -> Unit,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pendingSelection by remember(initialSelection) { mutableStateOf(initialSelection) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.pureWhite,
        shape = RoundedCornerShape(topStart = dimens.radiusSheet, topEnd = dimens.radiusSheet),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = dimens.spaceMd, bottom = dimens.spaceSm)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.grey),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spaceLg)
                .padding(bottom = dimens.spaceXl),
        ) {
            Text(
                text = title,
                style = typography.subheader.copy(color = colors.black),
            )
            Spacer(modifier = Modifier.height(dimens.spaceMd))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
            ) {
                items(options, key = { it.id }) { option ->
                    val isSelected = pendingSelection?.id == option.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(dimens.radiusMd))
                            .clickable { pendingSelection = option }
                            .padding(vertical = dimens.spaceSm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = option.title,
                            style = typography.bodySmall.copy(
                                color = if (isSelected) colors.primary else colors.black,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        RadioButton(
                            selected = isSelected,
                            onClick = { pendingSelection = option },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = colors.primary,
                                unselectedColor = colors.secondary,
                            ),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimens.spaceMd))
            HorizontalDivider(thickness = dimens.borderThin, color = colors.borderDefault)
            Spacer(modifier = Modifier.height(dimens.spaceMd))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
            ) {
                SecondaryButton(
                    text = "Отменить",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                PrimaryButton(
                    text = "Обновить",
                    onClick = { pendingSelection?.let(onConfirm) },
                    enabled = pendingSelection != null,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
