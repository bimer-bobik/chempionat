package com.fnch.hrconnect.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fnch.uikit.theme.HrTheme

/**
 * Описание назначения класса: Фирменный заголовок с логотипом HR Connect (соответствует макетам Figma).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun HrConnectBrandHeader(
    title: String? = null,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "HR",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = "HR Connect",
                style = typography.screenHeader.copy(color = colors.black),
            )
        }
        if (!title.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = typography.screenHeader.copy(color = colors.black),
            )
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = typography.bodySmall.copy(color = colors.secondary),
            )
        }
    }
}
