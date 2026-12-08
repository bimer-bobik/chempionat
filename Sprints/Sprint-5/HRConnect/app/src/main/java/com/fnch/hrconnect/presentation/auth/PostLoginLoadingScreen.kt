package com.fnch.hrconnect.presentation.auth

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.presentation.common.HrConnectBrandHeader
import com.fnch.uikit.theme.HrTheme
import kotlinx.coroutines.delay

/**
 * Описание назначения класса: Экран загрузки после авторизации (Спринт 4, макет Figma Post-Login Loading) с бегущим прогресс-баром.
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun PostLoginLoadingScreen(
    onFinished: () -> Unit,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val transition = rememberInfiniteTransition(label = "post_login_loader")
    val progressShift by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "progress_shift",
    )

    LaunchedEffect(Unit) {
        AppLogger.info("PostLoginLoadingScreen", "Загрузка профиля и рабочего пространства")
        delay(1300L)
        AppLogger.info("PostLoginLoadingScreen", "Загрузка завершена, переход в рабочую область")
        onFinished()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.white)
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HrConnectBrandHeader()
        Spacer(modifier = Modifier.height(32.dp))

        // Бегущая полоса прогресса слева направо согласно макету Figma Post-Login Loading.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(colors.grey),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.38f)
                    .fillMaxHeight()
                    .offset { IntOffset(x = (progressShift * 650).toInt(), y = 0) }
                    .clip(RoundedCornerShape(100.dp))
                    .background(colors.primary),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Загрузка данных рабочего пространства...",
            style = typography.bodySmall.copy(color = colors.secondary),
        )
    }
}
