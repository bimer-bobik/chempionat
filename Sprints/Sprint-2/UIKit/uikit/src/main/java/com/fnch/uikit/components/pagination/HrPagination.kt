package com.fnch.uikit.components.pagination

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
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
 * Описание назначения класса: Компонент пагинации UIKit со состояниями первой/средней/последней страницы и загрузки.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
@Composable
fun HrPagination(
    currentPage: Int,
    totalPages: Int,
    onPageSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val safeTotal = totalPages.coerceAtLeast(1)
    val safeCurrent = currentPage.coerceIn(1, safeTotal)
    val itemShape = RoundedCornerShape(dimens.radiusMd)

    val canGoPrev = safeCurrent > 1 && !isLoading
    val canGoNext = safeCurrent < safeTotal && !isLoading

    // Вычисляем окно отображаемых страниц (максимум 5 кнопок).
    val visiblePages = computeVisiblePages(safeCurrent, safeTotal)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(itemShape)
                .background(if (canGoPrev) colors.pureWhite else colors.inputDisabledBackground)
                .border(dimens.borderThin, colors.borderDefault, itemShape)
                .clickable(enabled = canGoPrev) {
                    HrLogger.info("HrPagination", "Переход назад", "page=${safeCurrent - 1}")
                    onPageSelected(safeCurrent - 1)
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = "Предыдущая страница",
                tint = if (canGoPrev) colors.black else colors.grey,
                modifier = Modifier.size(18.dp),
            )
        }

        if (isLoading) {
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = colors.primary,
                    strokeWidth = 2.dp,
                )
            }
        } else {
            visiblePages.forEach { page ->
                val isSelected = page == safeCurrent
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(itemShape)
                        .background(if (isSelected) colors.primary else colors.pureWhite)
                        .border(
                            width = dimens.borderThin,
                            color = if (isSelected) colors.primary else colors.borderDefault,
                            shape = itemShape,
                        )
                        .clickable(enabled = !isSelected) {
                            HrLogger.info("HrPagination", "Выбор страницы", "page=$page")
                            onPageSelected(page)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = page.toString(),
                        style = typography.bodySmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) colors.pureWhite else colors.black,
                        ),
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(itemShape)
                .background(if (canGoNext) colors.pureWhite else colors.inputDisabledBackground)
                .border(dimens.borderThin, colors.borderDefault, itemShape)
                .clickable(enabled = canGoNext) {
                    HrLogger.info("HrPagination", "Переход вперёд", "page=${safeCurrent + 1}")
                    onPageSelected(safeCurrent + 1)
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "Следующая страница",
                tint = if (canGoNext) colors.black else colors.grey,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

private fun computeVisiblePages(current: Int, total: Int): List<Int> {
    if (total <= 5) return (1..total).toList()
    val start = (current - 2).coerceIn(1, total - 4)
    return (start..(start + 4)).toList()
}
