package com.fnch.hrconnect.presentation.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.fnch.hrconnect.domain.model.AiChatMessage
import com.fnch.hrconnect.domain.repository.IOnDeviceAiEngine
import com.fnch.uikit.components.button.HrButton
import com.fnch.uikit.components.button.HrButtonVariant
import com.fnch.uikit.components.input.HrInput
import com.fnch.uikit.theme.HrTheme
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Описание назначения класса: Чат-интерфейс локального AI-помощника (Модуль Д, Спринт 7 — on-device inference без сети).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun AiAssistantDialog(
    aiEngine: IOnDeviceAiEngine,
    onDismiss: () -> Unit,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val scope = rememberCoroutineScope()

    val messages = remember {
        mutableStateListOf(
            AiChatMessage(
                id = "welcome",
                text = "Здравствуйте! Я локальный AI-помощник HR Connect. Все запросы обрабатываются на вашем устройстве без передачи данных на внешние серверы.",
                isFromUser = false,
            ),
        )
    }
    var input by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }
    val hardwareNotice = remember { aiEngine.getHardwareNotice() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Локальный AI-помощник", style = typography.subheader) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!hardwareNotice.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(dimens.radiusMd))
                            .background(colors.tertiary.copy(alpha = 0.12f))
                            .padding(8.dp),
                    ) {
                        Text(hardwareNotice, style = typography.caption.copy(color = colors.tertiary))
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(messages, key = { it.id }) { msg ->
                        val bg = if (msg.isFromUser) colors.primary else colors.darkerWhite
                        val fg = if (msg.isFromUser) colors.white else colors.black
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.isFromUser) Arrangement.End else Arrangement.Start,
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .padding(10.dp),
                            ) {
                                Text(msg.text, style = typography.bodySmall.copy(color = fg))
                            }
                        }
                    }
                    if (isThinking) {
                        item(key = "thinking") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CircularProgressIndicator(color = colors.primary, strokeWidth = 2.dp)
                                Text("Локальная модель формирует ответ...", style = typography.caption)
                            }
                        }
                    }
                }

                HrInput(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = "Задайте вопрос (интервью, вакансия, отказ...)",
                )
                Spacer(modifier = Modifier.height(2.dp))
                HrButton(
                    text = "Отправить",
                    onClick = {
                        val prompt = input.trim()
                        if (prompt.isNotEmpty() && !isThinking) {
                            messages.add(AiChatMessage(UUID.randomUUID().toString(), prompt, true))
                            input = ""
                            isThinking = true
                            scope.launch {
                                val reply = aiEngine.generateReply(prompt)
                                messages.add(AiChatMessage(UUID.randomUUID().toString(), reply, false))
                                isThinking = false
                            }
                        }
                    },
                    variant = HrButtonVariant.PRIMARY,
                    enabled = input.isNotBlank() && !isThinking,
                    isLoading = isThinking,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Закрыть", color = colors.primary) }
        },
    )
}
