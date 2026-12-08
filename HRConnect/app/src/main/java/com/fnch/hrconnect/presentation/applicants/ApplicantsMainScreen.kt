package com.fnch.hrconnect.presentation.applicants

import android.graphics.ImageDecoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.fnch.hrconnect.common.AppLogger
import com.fnch.hrconnect.domain.model.Applicant
import com.fnch.uikit.components.avatar.HrAvatar
import com.fnch.uikit.components.avatar.HrAvatarSize
import com.fnch.uikit.components.button.HrButton
import com.fnch.uikit.components.button.HrButtonVariant
import com.fnch.uikit.components.card.HrStatusBadge
import com.fnch.uikit.components.feedback.HrSnackbar
import com.fnch.uikit.components.input.HrInput
import com.fnch.uikit.theme.HrTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Описание назначения класса: Экран «Соискатели. Главная» (Спринт 6 + Модуль Д: замена фото с камеры/галереи).
 * Дата создания: 08-12-2026
 * Автор создания: Участник
 */
@Composable
fun ApplicantsMainScreen(
    controller: ApplicantsController,
    modifier: Modifier = Modifier,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens
    val uiState = controller.state
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var photoTargetApplicantId by remember { mutableStateOf<String?>(null) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val targetId = photoTargetApplicantId
        if (uri != null && targetId != null) {
            try {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                val bitmap = ImageDecoder.decodeBitmap(source)
                controller.updatePhoto(targetId, bitmap)
            } catch (ex: Exception) {
                AppLogger.error("ApplicantsScreen", "Ошибка декодирования фото из галереи", ex.message.orEmpty(), ex)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        val targetId = photoTargetApplicantId
        if (bitmap != null && targetId != null) {
            controller.updatePhoto(targetId, bitmap)
        }
    }

    LaunchedEffect(Unit) {
        if (uiState.items.isEmpty() && !uiState.isLoading) {
            scope.launch(Dispatchers.IO) { controller.loadFirstPage() }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.darkerWhite)
            .padding(horizontal = dimens.spaceLg, vertical = dimens.spaceMd),
    ) {
        if (!uiState.snackbarMessage.isNullOrBlank()) {
            HrSnackbar(
                message = uiState.snackbarMessage,
                actionLabel = "OK",
                onActionClick = controller::clearSnackbar,
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Строка поиска по всей краткой информации карточки, запуск по «Готово».
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HrInput(
                value = uiState.searchInput,
                onValueChange = controller::onSearchInputChanged,
                placeholder = "Поиск: ФИО, город, позиция, статус, телефон",
                isSearch = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { scope.launch(Dispatchers.IO) { controller.applySearch() } },
                ),
                modifier = Modifier.weight(1f),
            )
            HrButton(
                text = "Готово",
                onClick = { scope.launch(Dispatchers.IO) { controller.applySearch() } },
                variant = HrButtonVariant.PRIMARY,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Показано ${uiState.items.size} из ${uiState.totalCount} соискателей",
            style = typography.caption.copy(color = colors.secondary),
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (uiState.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator(color = colors.primary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(uiState.items, key = { it.id }) { applicant ->
                    ApplicantCard(
                        applicant = applicant,
                        onPhotoClick = {
                            photoTargetApplicantId = applicant.id
                            showPhotoSourceDialog = true
                        },
                        onCopyPhone = {
                            clipboard.setText(AnnotatedString(applicant.phone))
                            controller.onPhoneCopied(applicant.phone)
                        },
                    )
                }

                if (uiState.canLoadMore) {
                    item(key = "load_more") {
                        HrButton(
                            text = "Загрузить ещё",
                            onClick = { scope.launch(Dispatchers.IO) { controller.loadMore() } },
                            variant = HrButtonVariant.SECONDARY,
                            isLoading = uiState.isLoadingMore,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }

    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            title = { Text("Обновить фото соискателя", style = typography.subheader) },
            text = {
                Text(
                    "Выберите источник фотографии профиля (Модуль Д):",
                    style = typography.bodySmall,
                )
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPhotoSourceDialog = false
                        AppLogger.info("ApplicantsScreen", "Выбор фото из галереи")
                        galleryLauncher.launch("image/*")
                    },
                ) {
                    Text("Из галереи", color = colors.primary)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPhotoSourceDialog = false
                        AppLogger.info("ApplicantsScreen", "Съёмка фото с камеры")
                        cameraLauncher.launch(null)
                    },
                ) {
                    Text("Сделать фото", color = colors.primary)
                }
            },
        )
    }
}

@Composable
private fun ApplicantCard(
    applicant: Applicant,
    onPhotoClick: () -> Unit,
    onCopyPhone: () -> Unit,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = colors.pureWhite),
        border = BorderStroke(1.dp, colors.borderDefault),
    ) {
        Column(modifier = Modifier.padding(dimens.spaceLg)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val painter = remember(applicant.avatarBitmap) {
                    applicant.avatarBitmap?.let { BitmapPainter(it.asImageBitmap()) }
                }
                HrAvatar(
                    fullName = applicant.fullName,
                    painter = painter,
                    size = HrAvatarSize.MEDIUM,
                    modifier = Modifier.clickable(onClick = onPhotoClick),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(applicant.fullName, style = typography.subheader.copy(color = colors.black))
                    Text(
                        text = applicant.desiredPosition,
                        style = typography.bodySmall.copy(color = colors.primary),
                    )
                    Text(
                        text = "Город: ${applicant.city}",
                        style = typography.caption.copy(color = colors.secondary),
                    )
                }
                HrStatusBadge(text = applicant.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = applicant.phone,
                    style = typography.bodySmall.copy(color = colors.black),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onPhotoClick) {
                        Text("Фото", color = colors.secondary)
                    }
                    HrButton(
                        text = "Копировать",
                        onClick = onCopyPhone,
                        variant = HrButtonVariant.SECONDARY,
                    )
                }
            }
        }
    }
}
