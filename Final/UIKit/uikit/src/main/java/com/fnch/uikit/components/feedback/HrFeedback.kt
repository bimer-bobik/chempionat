package com.fnch.uikit.components.feedback

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fnch.uikit.common.HrLogger
import com.fnch.uikit.theme.HrTheme

/**
 * Описание назначения класса: Компонент шагового индикатора прогресса (Candidate Progress) по макету Figma FNCH_2026.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
@Composable
fun HrStepProgressBar(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier,
    title: String = "Candidate Progress",
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val safeTotal = totalSteps.coerceAtLeast(1)
    val safeStep = currentStep.coerceIn(0, safeTotal)
    val progress = safeStep.toFloat() / safeTotal.toFloat()

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "$title (Step $safeStep of $safeTotal)",
            style = typography.caption.copy(color = colors.secondary),
        )
        Spacer(modifier = Modifier.height(dimens.spaceXs))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(colors.grey),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(6.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(colors.secondary),
            )
        }
    }
}

/**
 * Компонент уведомления Snackbar / Success Toast Notification по макету Figma FNCH_2026.
 *
 * @param message Текст уведомления.
 * @param modifier Модификатор Compose.
 * @param actionLabel Текст действия справа (например, "UNDO").
 * @param onActionClick Обработчик нажатия на действие.
 */
@Composable
fun HrSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val shape = RoundedCornerShape(dimens.radiusMd)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.black)
            .padding(horizontal = dimens.spaceMd, vertical = dimens.spaceMd),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = "Успех",
                tint = colors.pureWhite,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(dimens.spaceSm))
            Text(
                text = message,
                style = typography.caption.copy(color = colors.pureWhite),
            )
        }

        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Spacer(modifier = Modifier.width(dimens.spaceMd))
            Text(
                text = actionLabel,
                style = typography.caption.copy(
                    fontWeight = FontWeight.Bold,
                    color = colors.grey,
                ),
                modifier = Modifier.clickable {
                    HrLogger.info("HrSnackbar", "Нажатие действия", actionLabel)
                    onActionClick()
                },
            )
        }
    }
}
