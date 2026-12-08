package com.fnch.uikit.components.card

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fnch.uikit.components.avatar.HrAvatar
import com.fnch.uikit.components.avatar.HrAvatarSize
import com.fnch.uikit.theme.HrTheme

/**
 * Описание назначения класса: Компактный бейдж статуса для карточек вакансий и соискателей.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
@Composable
fun HrStatusBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = HrTheme.colors.grey,
    contentColor: Color = HrTheme.colors.secondary,
) {
    val typography = HrTheme.typography
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = typography.caption.copy(
                fontWeight = FontWeight.Medium,
                color = contentColor,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Универсальная карточка списка (вакансия или соискатель) по макету Figma FNCH_2026.
 *
 * @param title Основной заголовок (название вакансии или ФИО соискателя).
 * @param subtitle Подзаголовок (подразделение/занятость или желаемая должность).
 * @param modifier Модификатор Compose.
 * @param avatarName Имя для fallback-инициалов аватара (если null — аватар скрыт).
 * @param avatarPainter Изображение для аватара (если null — используются инициалы).
 * @param statusText Текст статус-бейджа (например, "Active" или "Интервью").
 * @param primaryMeta Первая строка метаданных (например, зарплата или город).
 * @param primaryMetaIcon Опциональная иконка слева от первой метаданной.
 * @param secondaryMeta Вторая строка метаданных (например, количество откликов или телефон).
 * @param secondaryMetaIcon Опциональная иконка слева от второй метаданной.
 * @param showDivider Показывать ли горизонтальный разделитель перед метаданными.
 * @param showChevron Показывать ли стрелку перехода справа.
 * @param onCopySecondaryMeta Опциональный обработчик кнопки копирования (например, номера телефона).
 * @param onClick Обработчик нажатия на карточку.
 */
@Composable
fun HrListCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    avatarName: String? = null,
    avatarPainter: Painter? = null,
    statusText: String? = null,
    primaryMeta: String? = null,
    primaryMetaIcon: ImageVector? = null,
    secondaryMeta: String? = null,
    secondaryMetaIcon: ImageVector? = null,
    showDivider: Boolean = true,
    showChevron: Boolean = false,
    onCopySecondaryMeta: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val shape = RoundedCornerShape(dimens.radiusLg)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = colors.pureWhite),
        border = BorderStroke(width = dimens.borderThin, color = colors.borderDefault),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spaceLg),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!avatarName.isNullOrBlank()) {
                    HrAvatar(
                        fullName = avatarName,
                        painter = avatarPainter,
                        size = HrAvatarSize.MEDIUM,
                    )
                    Spacer(modifier = Modifier.width(dimens.spaceMd))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = title,
                            style = typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = colors.black,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (!statusText.isNullOrBlank()) {
                            Spacer(modifier = Modifier.width(dimens.spaceSm))
                            HrStatusBadge(text = statusText)
                        }
                    }

                    Spacer(modifier = Modifier.height(dimens.spaceXs))
                    Text(
                        text = subtitle,
                        style = typography.bodySmall.copy(color = colors.secondary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (!primaryMeta.isNullOrBlank() || !secondaryMeta.isNullOrBlank()) {
                if (showDivider) {
                    Spacer(modifier = Modifier.height(dimens.spaceMd))
                    HorizontalDivider(thickness = dimens.borderThin, color = colors.borderDefault)
                }
                Spacer(modifier = Modifier.height(dimens.spaceSm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!primaryMeta.isNullOrBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (primaryMetaIcon != null) {
                                    Icon(
                                        imageVector = primaryMetaIcon,
                                        contentDescription = null,
                                        tint = colors.secondary,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = primaryMeta,
                                    style = typography.caption.copy(color = colors.textMuted),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (!secondaryMeta.isNullOrBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (secondaryMetaIcon != null) {
                                    Icon(
                                        imageVector = secondaryMetaIcon,
                                        contentDescription = null,
                                        tint = colors.secondary,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = secondaryMeta,
                                    style = typography.caption.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = colors.primary,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (onCopySecondaryMeta != null) {
                                    IconButton(
                                        onClick = onCopySecondaryMeta,
                                        modifier = Modifier.size(24.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = "Копировать",
                                            tint = colors.primary,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (showChevron) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Открыть",
                            tint = colors.secondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
