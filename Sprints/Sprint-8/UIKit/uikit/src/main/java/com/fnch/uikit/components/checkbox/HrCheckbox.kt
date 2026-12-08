package com.fnch.uikit.components.checkbox

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.fnch.uikit.theme.HrTheme

/**
 * Описание назначения класса: Компонент Checkbox дизайн-системы UIKit со состояниями checked, unchecked и disabled.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
@Composable
fun HrCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val boxShape = RoundedCornerShape(4.dp)

    val boxColor = when {
        !enabled && checked -> colors.grey
        !enabled -> colors.inputDisabledBackground
        checked -> colors.primary
        else -> colors.pureWhite
    }
    val borderColor = when {
        !enabled -> colors.borderDefault
        checked -> colors.primary
        else -> colors.secondary
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(dimens.radiusSm))
            .clickable(enabled = enabled) { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(boxShape)
                .background(boxColor)
                .border(width = 1.5.dp, color = borderColor, shape = boxShape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Выбрано",
                    tint = colors.pureWhite,
                    modifier = Modifier.size(14.dp),
                )
            }
        }

        if (!label.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(dimens.spaceSm))
            Text(
                text = label,
                style = typography.bodySmall.copy(
                    color = if (enabled) colors.black else colors.textMuted,
                ),
            )
        }
    }
}
