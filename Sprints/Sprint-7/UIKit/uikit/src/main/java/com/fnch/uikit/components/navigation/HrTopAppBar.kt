package com.fnch.uikit.components.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fnch.uikit.common.HrLogger
import com.fnch.uikit.components.avatar.HrAvatar
import com.fnch.uikit.components.avatar.HrAvatarSize
import com.fnch.uikit.theme.HrTheme

/**
 * Описание назначения класса: Верхняя панель навигации (TopAppBar Shell) по макету Figma FNCH_2026 (главный и детальный режимы).
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
@Composable
fun HrTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = false,
    onNavigationClick: (() -> Unit)? = null,
    avatarName: String? = null,
    avatarPainter: Painter? = null,
    onMoreClick: (() -> Unit)? = null,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.pureWhite),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.spaceSm, vertical = dimens.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                if (onNavigationClick != null) {
                    IconButton(
                        onClick = {
                            HrLogger.info(
                                "HrTopAppBar",
                                if (showBackButton) "Назад" else "Меню",
                                title,
                            )
                            onNavigationClick()
                        },
                    ) {
                        Icon(
                            imageVector = if (showBackButton) {
                                Icons.AutoMirrored.Outlined.ArrowBack
                            } else {
                                Icons.Outlined.Menu
                            },
                            contentDescription = if (showBackButton) "Назад" else "Меню",
                            tint = if (showBackButton) colors.black else colors.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(dimens.spaceXs))
                }
                Text(
                    text = title,
                    style = typography.subheader.copy(color = colors.black),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (!avatarName.isNullOrBlank()) {
                HrAvatar(
                    fullName = avatarName,
                    painter = avatarPainter,
                    size = HrAvatarSize.SMALL,
                )
            } else if (onMoreClick != null) {
                IconButton(
                    onClick = {
                        HrLogger.info("HrTopAppBar", "Дополнительное меню", title)
                        onMoreClick()
                    },
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = "Ещё",
                        tint = colors.black,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
        HorizontalDivider(thickness = dimens.borderThin, color = colors.borderDefault)
    }
}
