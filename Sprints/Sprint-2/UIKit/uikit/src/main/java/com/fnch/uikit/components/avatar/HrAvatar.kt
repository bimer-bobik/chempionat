package com.fnch.uikit.components.avatar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fnch.uikit.theme.HrFontFamily
import com.fnch.uikit.theme.HrTheme

/**
 * Описание назначения класса: Предустановленные размеры компонента аватара UIKit.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
enum class HrAvatarSize(val diameter: Dp, val fontSize: TextUnit) {
    SMALL(diameter = 36.dp, fontSize = 12.sp),
    MEDIUM(diameter = 44.dp, fontSize = 14.sp),
    LARGE(diameter = 72.dp, fontSize = 22.sp),
}

/**
 * Извлекает до двух заглавных инициалов из полного имени или названия.
 *
 * @param fullName Полное имя пользователя или название позиции.
 * @return Строка инициалов (например, "ER", "PD" или "?" при пустом имени).
 */
fun extractAvatarInitials(fullName: String): String {
    val words = fullName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return "?"
    if (words.size == 1) return words[0].take(2).uppercase()
    return "${words[0].first()}${words[1].first()}".uppercase()
}

/**
 * Компонент Avatar (фото пользователя с fallback-инициалами) по макету Figma.
 * Сохраняет строгое соотношение сторон 1:1 (круглая форма).
 *
 * @param fullName Имя для генерации fallback-инициалов и contentDescription.
 * @param modifier Модификатор Compose.
 * @param painter Изображение профиля (если null — отображаются инициалы).
 * @param size Размер аватара.
 */
@Composable
fun HrAvatar(
    fullName: String,
    modifier: Modifier = Modifier,
    painter: Painter? = null,
    size: HrAvatarSize = HrAvatarSize.MEDIUM,
) {
    val colors = HrTheme.colors

    Box(
        modifier = modifier
            .size(size.diameter)
            .clip(CircleShape)
            .background(colors.avatarFallbackBackground),
        contentAlignment = Alignment.Center,
    ) {
        if (painter != null) {
            Image(
                painter = painter,
                contentDescription = fullName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size.diameter)
                    .clip(CircleShape),
            )
        } else {
            Text(
                text = extractAvatarInitials(fullName),
                fontFamily = HrFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = size.fontSize,
                color = colors.primary,
                maxLines = 1,
            )
        }
    }
}
