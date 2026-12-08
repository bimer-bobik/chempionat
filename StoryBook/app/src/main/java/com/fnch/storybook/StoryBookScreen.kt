:package com.fnch.storybook

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.fnch.uikit.common.HrLogger
import com.fnch.uikit.components.avatar.HrAvatar
import com.fnch.uikit.components.avatar.HrAvatarSize
import com.fnch.uikit.components.button.DestructiveButton
import com.fnch.uikit.components.button.HrButton
import com.fnch.uikit.components.button.HrButtonVariant
import com.fnch.uikit.components.button.PrimaryButton
import com.fnch.uikit.components.button.SecondaryButton
import com.fnch.uikit.components.card.HrListCard
import com.fnch.uikit.components.checkbox.HrCheckbox
import com.fnch.uikit.components.feedback.HrSnackbar
import com.fnch.uikit.components.feedback.HrStepProgressBar
import com.fnch.uikit.components.input.HrInput
import com.fnch.uikit.components.input.HrTextArea
import com.fnch.uikit.components.navigation.HrBottomBar
import com.fnch.uikit.components.navigation.HrBottomTab
import com.fnch.uikit.components.navigation.HrTopAppBar
import com.fnch.uikit.components.pagination.HrPagination
import com.fnch.uikit.components.select.HrSelect
import com.fnch.uikit.components.select.HrSelectOption
import com.fnch.uikit.theme.HrTheme

/**
 * Описание назначения класса: Экран StoryBook, визуально представляющий все компоненты UIKit и их состояния согласно макету Figma.
 * Дата создания: 07-12-2026
 * Автор создания: Участник
 */
@Composable
fun StoryBookScreen() {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens

    var selectedTab by remember { mutableStateOf(HrBottomTab.HR_BOARD) }
    var buttonLoading by remember { mutableStateOf(false) }

    var defaultInput by remember { mutableStateOf("") }
    var focusedInput by remember { mutableStateOf("Active typing state") }
    var filledInput by remember { mutableStateOf("hr.specialist@company.ru") }
    var errorInput by remember { mutableStateOf("Wrong data") }
    var passwordInput by remember { mutableStateOf("SecretPass123") }
    var searchInput by remember { mutableStateOf("") }
    var textAreaInput by remember { mutableStateOf("") }

    val statusOptions = remember {
        listOf(
            HrSelectOption("new", "New Applicants"),
            HrSelectOption("interviewing", "Interviewing"),
            HrSelectOption("tech", "Technical Interview"),
            HrSelectOption("test", "Test Task"),
            HrSelectOption("offer", "Offer Sent"),
            HrSelectOption("hired", "Hired"),
            HrSelectOption("rejected", "Rejected"),
            HrSelectOption("not_selected", "Not Selected"),
        )
    }
    var selectedStatus by remember { mutableStateOf<HrSelectOption?>(statusOptions[1]) }
    var emptyStatus by remember { mutableStateOf<HrSelectOption?>(null) }

    var checkedState by remember { mutableStateOf(true) }
    var uncheckedState by remember { mutableStateOf(false) }

    var currentPage by remember { mutableIntStateOf(2) }
    var paginationLoading by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = colors.pureWhite,
        topBar = {
            HrTopAppBar(
                title = "HR Design System",
                onNavigationClick = { HrLogger.info("StoryBook", "Клик", "Menu") },
                avatarName = "Elena Rodriguez",
                avatarPainter = painterResource(id = R.drawable.ic_sample_avatar),
                modifier = Modifier.statusBarsPadding(),
            )
        },
        bottomBar = {
            HrBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimens.spaceLg, vertical = dimens.spaceMd),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceXl),
        ) {
            // 1. Цвета
            StorySection(title = "1. Typography & Colors") {
                val swatches = listOf(
                    "Primary" to colors.primary,
                    "Secondary" to colors.secondary,
                    "Tertiary" to colors.tertiary,
                    "Error" to colors.error,
                    "White" to colors.white,
                    "Black" to colors.black,
                    "Grey" to colors.grey,
                    "darkerWhite" to colors.darkerWhite,
                )
                Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceSm)) {
                    swatches.chunked(4).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
                        ) {
                            rowItems.forEach { (name, color) ->
                                ColorSwatchItem(
                                    name = name,
                                    color = color,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(dimens.spaceMd))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(dimens.radiusLg))
                        .background(colors.grey)
                        .padding(dimens.spaceLg),
                    verticalArrangement = Arrangement.spacedBy(dimens.spaceSm),
                ) {
                    Text("Screen Header (24sp)", style = typography.screenHeader, color = colors.black)
                    Text("Subheader (18sp)", style = typography.subheader, color = colors.black)
                    Text(
                        "Body Medium (16sp) - Modern Corporate clarity for HR professionals.",
                        style = typography.bodyMedium,
                        color = colors.black,
                    )
                    Text(
                        "Body Small (14sp) - Used for metadata and dense candidate information.",
                        style = typography.bodySmall,
                        color = colors.secondary,
                    )
                    Text("Field Label (14sp Bold)", style = typography.fieldLabel, color = colors.black)
                }
            }

            // 2. Кнопки
            StorySection(title = "2. Buttons") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
                ) {
                    PrimaryButton(
                        text = "Primary Default",
                        onClick = { HrLogger.info("StoryBook", "Клик", "Primary Default") },
                        modifier = Modifier.weight(1f),
                    )
                    PrimaryButton(
                        text = "Primary Disabled",
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
                ) {
                    SecondaryButton(
                        text = "Secondary",
                        onClick = { HrLogger.info("StoryBook", "Клик", "Secondary") },
                        modifier = Modifier.weight(1f),
                    )
                    HrButton(
                        text = if (buttonLoading) "Загрузка..." else "Loading State",
                        onClick = { buttonLoading = !buttonLoading },
                        variant = HrButtonVariant.PRIMARY,
                        isLoading = buttonLoading,
                        modifier = Modifier.weight(1f),
                    )
                }
                DestructiveButton(
                    text = "Destructive Solid",
                    onClick = { HrLogger.info("StoryBook", "Клик", "Destructive Solid") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // 3. Поля ввода
            StorySection(title = "3. Input Fields") {
                HrInput(
                    value = defaultInput,
                    onValueChange = { defaultInput = it },
                    label = "Default Input",
                    placeholder = "Enter text...",
                )
                HrInput(
                    value = focusedInput,
                    onValueChange = { focusedInput = it },
                    label = "Focused State",
                    forceFocusedStyle = true,
                )
                HrInput(
                    value = filledInput,
                    onValueChange = { filledInput = it },
                    label = "Filled State",
                )
                HrInput(
                    value = errorInput,
                    onValueChange = { errorInput = it },
                    label = "Error State",
                    errorText = "Invalid input",
                )
                HrInput(
                    value = "Cannot edit this",
                    onValueChange = {},
                    label = "Disabled Input",
                    enabled = false,
                )
                HrInput(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = "Password Field",
                    isPassword = true,
                )
                HrInput(
                    value = searchInput,
                    onValueChange = { searchInput = it },
                    label = "Searching Field",
                    placeholder = "Search by title...",
                    isSearch = true,
                )
            }

            // 4. Select & Checkboxes
            StorySection(title = "4. Select & Checkboxes") {
                HrSelect(
                    options = statusOptions,
                    selectedOption = selectedStatus,
                    onOptionSelected = { selectedStatus = it },
                    label = "Select Status (тап открывает BottomSheet)",
                    sheetTitle = "Select Status",
                )
                HrSelect(
                    options = statusOptions,
                    selectedOption = emptyStatus,
                    onOptionSelected = { emptyStatus = it },
                    label = "Select Error State",
                    placeholder = "Не выбрано",
                    errorText = "Обязательное поле",
                )
                HrSelect(
                    options = statusOptions,
                    selectedOption = statusOptions.first(),
                    onOptionSelected = {},
                    label = "Select Disabled State",
                    enabled = false,
                )

                Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceSm)) {
                    HrCheckbox(
                        checked = checkedState,
                        onCheckedChange = { checkedState = it },
                        label = "Checked",
                    )
                    HrCheckbox(
                        checked = uncheckedState,
                        onCheckedChange = { uncheckedState = it },
                        label = "Unchecked",
                    )
                    HrCheckbox(
                        checked = false,
                        onCheckedChange = {},
                        label = "Disabled (Unchecked)",
                        enabled = false,
                    )
                    HrCheckbox(
                        checked = true,
                        onCheckedChange = {},
                        label = "Disabled (Checked)",
                        enabled = false,
                    )
                }
            }

            // 5. Avatar
            StorySection(title = "5. Avatar (Photo & Fallback Initials)") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(dimens.spaceLg),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HrAvatar(
                        fullName = "Elena Rodriguez",
                        painter = painterResource(id = R.drawable.ic_sample_avatar),
                        size = HrAvatarSize.LARGE,
                    )
                    HrAvatar(fullName = "Product Designer", size = HrAvatarSize.SMALL)
                    HrAvatar(fullName = "Elena Rodriguez", size = HrAvatarSize.MEDIUM)
                    HrAvatar(fullName = "Alexander Volkov", size = HrAvatarSize.LARGE)
                }
            }

            // 6. ListCard
            StorySection(title = "6. ListCard (Вакансии и соискатели)") {
                HrListCard(
                    title = "Senior Product Designer",
                    subtitle = "Product Team • Full-time",
                    statusText = "Active",
                    primaryMeta = "$120k - $160k",
                    primaryMetaIcon = Icons.Outlined.Payments,
                    secondaryMeta = "24 Applicants",
                    secondaryMetaIcon = Icons.Outlined.Group,
                    onClick = { HrLogger.info("StoryBook", "Клик по карточке", "Vacancy Full") },
                )
                HrListCard(
                    title = "Senior Product Designer",
                    subtitle = "Product Team • Full-time • $120k - $160k",
                    avatarName = "Product Designer",
                    secondaryMeta = "24 APPLICANTS",
                    showChevron = true,
                    onClick = { HrLogger.info("StoryBook", "Клик по карточке", "Vacancy Compact") },
                )
                HrListCard(
                    title = "Alexander Volkov",
                    subtitle = "Senior Product",
                    avatarName = "Alexander Volkov",
                    avatarPainter = painterResource(id = R.drawable.ic_sample_avatar),
                    statusText = "Интервью",
                    primaryMeta = "San Francisco, CA",
                    primaryMetaIcon = Icons.Outlined.LocationOn,
                    secondaryMeta = "+1 415 555 0128",
                    secondaryMetaIcon = Icons.Outlined.Phone,
                    onCopySecondaryMeta = {
                        HrLogger.info("StoryBook", "Копирование телефона", "+1 415 555 0128")
                    },
                    onClick = { HrLogger.info("StoryBook", "Клик по карточке", "Applicant") },
                )
            }

            // 7. Pagination
            StorySection(title = "7. Pagination (все состояния)") {
                Text("Первая страница (назад отключена):", style = typography.caption, color = colors.secondary)
                HrPagination(currentPage = 1, totalPages = 8, onPageSelected = {})

                Text("Интерактивная страница ($currentPage из 8):", style = typography.caption, color = colors.secondary)
                HrPagination(
                    currentPage = currentPage,
                    totalPages = 8,
                    onPageSelected = { currentPage = it },
                )

                Text("Последняя страница (вперёд отключена):", style = typography.caption, color = colors.secondary)
                HrPagination(currentPage = 8, totalPages = 8, onPageSelected = {})

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HrPagination(
                        currentPage = currentPage,
                        totalPages = 8,
                        isLoading = paginationLoading,
                        onPageSelected = { currentPage = it },
                        modifier = Modifier.weight(1f),
                    )
                    SecondaryButton(
                        text = if (paginationLoading) "Стоп" else "Loading",
                        onClick = { paginationLoading = !paginationLoading },
                    )
                }
            }

            // 8. Navigation & Feedback (с нижней части HR UIKit & Storybook в Figma)
            StorySection(title = "8. Navigation & Feedback") {
                HrTopAppBar(
                    title = "Settings",
                    showBackButton = true,
                    onNavigationClick = { HrLogger.info("StoryBook", "Клик", "Back") },
                    onMoreClick = { HrLogger.info("StoryBook", "Клик", "More") },
                )
                HrStepProgressBar(
                    currentStep = 2,
                    totalSteps = 3,
                    title = "Candidate Progress",
                )
                HrTextArea(
                    value = textAreaInput,
                    onValueChange = { textAreaInput = it },
                    label = "Textarea",
                    placeholder = "Brief overview of the practical task if applicable...",
                )
                HrSnackbar(
                    message = "Candidate card successfully removed from the board",
                    actionLabel = "UNDO",
                    onActionClick = { HrLogger.info("StoryBook", "Snackbar", "UNDO") },
                )
                Text(
                    text = "Bottom Bar — выбрана вкладка: ${selectedTab.title}",
                    style = typography.bodySmall.copy(color = colors.primary),
                )
            }
        }
    }
}

@Composable
private fun StorySection(
    title: String,
    content: @Composable () -> Unit,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
    ) {
        Text(
            text = title,
            style = typography.subheader.copy(color = colors.primary),
        )
        content()
    }
}

@Composable
private fun ColorSwatchItem(
    name: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val colors = HrTheme.colors
    val typography = HrTheme.typography
    val dimens = HrTheme.dimens

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(RoundedCornerShape(dimens.radiusSm))
                .background(color)
                .border(dimens.borderThin, colors.borderDefault, RoundedCornerShape(dimens.radiusSm)),
        )
        Spacer(modifier = Modifier.height(dimens.spaceXs))
        Text(
            text = name,
            style = typography.caption.copy(color = colors.secondary),
            maxLines = 1,
        )
    }
}
