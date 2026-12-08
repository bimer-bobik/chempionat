package com.fnch.uikit.components.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fnch.uikit.common.HrLogger
import com.fnch.uikit.theme.HrTheme

/**
 * Описание назначения класса: Вкладки нижней навигационной панели приложения (HR доска, Соискатели, Вакансии).
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
enum class HrBottomTab(
    val title: String,
    val icon: ImageVector,
) {
    HR_BOARD(title = "HR доска", icon = Icons.Outlined.Dashboard),
    APPLICANTS(title = "Соискатели", icon = Icons.Outlined.Groups),
    VACANCIES(title = "Вакансии", icon = Icons.Outlined.WorkOutline),
}

/**
 * Компонент нижней навигационной панели (Bottom Bar) с тремя вкладками по макету Figma FNCH_2026.
 *
 * @param selectedTab Текущая активная вкладка.
 * @param onTabSelected Обработчик переключения вкладки.
 * @param modifier Модификатор Compose.
 */
@Composable
fun HrBottomBar(
    selectedTab: HrBottomTab,
    onTabSelected: (HrBottomTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.pureWhite)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(thickness = dimens.borderThin, color = colors.borderDefault)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimens.spaceSm),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HrBottomTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val itemColor = if (isSelected) colors.primary else colors.secondary
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            if (!isSelected) {
                                HrLogger.info("HrBottomBar", "Переключение вкладки", tab.title)
                                onTabSelected(tab)
                            }
                        }
                        .padding(vertical = dimens.spaceXs),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.title,
                        tint = itemColor,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.height(dimens.spaceXs))
                    Text(
                        text = tab.title,
                        style = typography.caption.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = itemColor,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
