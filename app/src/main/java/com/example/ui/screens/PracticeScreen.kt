package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DrillFilters
import com.example.model.DrillOption
import com.example.model.FilterState
import com.example.model.KeyVocabItem
import com.example.ui.components.AiSummaryFeedbackCard
import com.example.ui.components.DrillBreakdownContent
import com.example.ui.components.PassageEditorialCard
import com.example.ui.components.ResultStatusBanner
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBorder
import com.example.ui.theme.CorrectGreenSoft
import com.example.ui.theme.GoldBookmark
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineBorderStrong
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.PaperMuted
import com.example.ui.theme.PaperSubtle
import com.example.ui.theme.RacingGreen
import com.example.ui.theme.RacingGreenSoft
import com.example.ui.theme.WrongCrimson
import com.example.ui.theme.WrongCrimsonBorder
import com.example.ui.theme.WrongCrimsonSoft
import com.example.viewmodel.PracticeUiState
import com.example.viewmodel.PrefetchStatus

@Composable
fun PracticeScreen(
    state: PracticeUiState,
    savedVocabTerms: Set<String>,
    onQuestionTypeChange: (String) -> Unit,
    onTopicChange: (String) -> Unit,
    onDifficultyChange: (String) -> Unit,
    onDeepReadingToggle: (Boolean) -> Unit,
    onSelectOption: (String) -> Unit,
    onSummaryChange: (String) -> Unit,
    onSubmitAnswer: () -> Unit,
    onRetrySummaryEvaluation: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleVocab: (KeyVocabItem) -> Unit,
    onNextDrill: () -> Unit,
    onRegenerateDrill: () -> Unit,
    modifier: Modifier = Modifier
) {
    var filtersExpanded by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(state.currentDrill.id) {
        listState.animateScrollToItem(0)
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Editorial Filter Bar
        item(key = "filter_bar") {
            EditorialFilterPanel(
                filter = state.filter,
                expanded = filtersExpanded,
                prefetchStatus = state.prefetchStatus,
                filterChangedNotice = state.filterChangedNotice,
                onToggleExpanded = { filtersExpanded = !filtersExpanded },
                onQuestionTypeChange = onQuestionTypeChange,
                onTopicChange = onTopicChange,
                onDifficultyChange = onDifficultyChange,
                onDeepReadingToggle = onDeepReadingToggle,
                onRegenerateNow = onRegenerateDrill
            )
        }

        // 2. Loading or Error Banner for Next Drill
        if (state.isLoadingNextDrill) {
            item(key = "loading_card") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = RacingGreen,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "正在撰写考研英语一微精读短篇…",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${state.filter.topic} · ${state.filter.questionType} · ${state.filter.difficulty}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
            }
            return@LazyColumn
        }

        if (state.generationError != null) {
            item(key = "error_card") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WrongCrimsonSoft,
                    border = BorderStroke(1.dp, WrongCrimsonBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.generationError,
                            style = MaterialTheme.typography.bodySmall,
                            color = WrongCrimson,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onRegenerateDrill,
                            border = BorderStroke(1.dp, WrongCrimson),
                            modifier = Modifier.testTag("retry_generate_button")
                        ) {
                            Text("重试", color = WrongCrimson)
                        }
                    }
                }
            }
        }

        // 3. Passage Card (Merriweather 18sp, 1.8x line height, targetPhrase & Amber evidenceQuote)
        item(key = "passage_${state.currentDrill.id}") {
            PassageEditorialCard(
                drill = state.currentDrill,
                elapsedSeconds = state.elapsedSeconds,
                highlightEvidence = state.isSubmitted,
                showTimer = true
            )
        }

        // 4. Question Stem, Options, and Optional Deep Reading Input
        item(key = "question_${state.currentDrill.id}") {
            QuestionAndOptionsCard(
                questionStem = state.currentDrill.questionStem,
                options = state.currentDrill.options,
                selectedLabel = state.selectedOptionLabel,
                isSubmitted = state.isSubmitted,
                deepReadingMode = state.filter.deepReadingMode,
                userSummary = state.userSummary,
                onSelectOption = onSelectOption,
                onSummaryChange = onSummaryChange,
                onSubmitAnswer = onSubmitAnswer
            )
        }

        // 5. Post-Submission Instant Breakdown
        if (state.isSubmitted) {
            item(key = "result_banner_${state.currentDrill.id}") {
                val correctLabel = state.currentDrill.options.firstOrNull { it.isCorrect }?.label.orEmpty()
                ResultStatusBanner(
                    isCorrect = state.isCorrect,
                    selectedLabel = state.selectedOptionLabel.orEmpty(),
                    correctLabel = correctLabel,
                    elapsedSeconds = state.elapsedSeconds
                )
            }

            if (state.userSummary.isNotBlank() || state.isEvaluatingSummary || state.aiSummaryFeedback.isNotBlank()) {
                item(key = "ai_summary_${state.currentDrill.id}") {
                    AiSummaryFeedbackCard(
                        userSummary = state.userSummary,
                        feedback = state.aiSummaryFeedback,
                        isEvaluating = state.isEvaluatingSummary,
                        errorMessage = state.summaryError,
                        onRetry = onRetrySummaryEvaluation
                    )
                }
            }

            item(key = "breakdown_${state.currentDrill.id}") {
                DrillBreakdownContent(
                    drill = state.currentDrill,
                    selectedOptionLabel = state.selectedOptionLabel.orEmpty(),
                    savedVocabTerms = savedVocabTerms,
                    onToggleVocab = onToggleVocab
                )
            }
        }

        // 6. Bottom Action Bar (Bookmark + Next Drill)
        item(key = "action_bar_${state.currentDrill.id}") {
            DrillActionBar(
                isBookmarked = state.isBookmarked,
                isSubmitted = state.isSubmitted,
                prefetchReady = state.prefetchStatus == PrefetchStatus.READY,
                onToggleBookmark = onToggleBookmark,
                onNextDrill = onNextDrill
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditorialFilterPanel(
    filter: FilterState,
    expanded: Boolean,
    prefetchStatus: PrefetchStatus,
    filterChangedNotice: Boolean,
    onToggleExpanded: () -> Unit,
    onQuestionTypeChange: (String) -> Unit,
    onTopicChange: (String) -> Unit,
    onDifficultyChange: (String) -> Unit,
    onDeepReadingToggle: (Boolean) -> Unit,
    onRegenerateNow: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onToggleExpanded)
                    .testTag("filter_toggle_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "展开筛选",
                        tint = RacingGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "${filter.questionType} · ${filter.topic} · ${filter.difficulty}",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val dotColor = when (prefetchStatus) {
                                PrefetchStatus.READY -> CorrectGreen
                                PrefetchStatus.PREFETCHING -> RacingGreen
                                else -> InkTertiary
                            }
                            val statusText = when {
                                filter.deepReadingMode && prefetchStatus == PrefetchStatus.READY -> "精读打卡已开 · 已预加载下一题"
                                filter.deepReadingMode -> "精读打卡模式已开启"
                                prefetchStatus == PrefetchStatus.READY -> "已预加载下一题（零等待切换）"
                                prefetchStatus == PrefetchStatus.PREFETCHING -> "后台静默备题中…"
                                else -> "点击展开题型、话题与打卡设置"
                            }
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "收起筛选" else "展开筛选",
                    tint = InkSecondary
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)) {
                    HorizontalDivider(color = HairlineBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    FilterChipGroup(
                        label = "考查题型",
                        options = DrillFilters.questionTypes,
                        selected = filter.questionType,
                        onSelect = onQuestionTypeChange
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FilterChipGroup(
                        label = "外刊话题",
                        options = DrillFilters.topics,
                        selected = filter.topic,
                        onSelect = onTopicChange
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FilterChipGroup(
                        label = "难度档位",
                        options = DrillFilters.difficulties,
                        selected = filter.difficulty,
                        onSelect = onDifficultyChange
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = HairlineBorder)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = "精读打卡模式",
                                    tint = RacingGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "精读打卡模式",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary
                                )
                            }
                            Text(
                                text = "答题前写一句中文主旨总结，揭晓答案时获 AI 简评",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = filter.deepReadingMode,
                            onCheckedChange = onDeepReadingToggle,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CardSurface,
                                checkedTrackColor = RacingGreen
                            ),
                            modifier = Modifier.testTag("deep_reading_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = {
                                onToggleExpanded()
                                onRegenerateNow()
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, RacingGreen),
                            modifier = Modifier.testTag("regenerate_with_filter_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "按筛选出新题",
                                tint = RacingGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("按当前筛选立即出新题", color = RacingGreen)
                        }
                    }
                }
            }

            if (filterChangedNotice && !expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RacingGreenSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "筛选已变更，下一题将按新条件出题",
                            style = MaterialTheme.typography.bodySmall,
                            color = RacingGreen,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onRegenerateNow,
                            modifier = Modifier.testTag("apply_filter_now_button")
                        ) {
                            Text("立即换题", color = RacingGreen, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterChipGroup(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = InkSecondary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(option) },
                    label = {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    leadingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RacingGreen,
                        selectedLabelColor = CardSurface,
                        selectedLeadingIconColor = CardSurface,
                        containerColor = PaperSubtle,
                        labelColor = InkPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = HairlineBorder,
                        selectedBorderColor = RacingGreen
                    )
                )
            }
        }
    }
}

@Composable
private fun QuestionAndOptionsCard(
    questionStem: String,
    options: List<DrillOption>,
    selectedLabel: String?,
    isSubmitted: Boolean,
    deepReadingMode: Boolean,
    userSummary: String,
    onSelectOption: (String) -> Unit,
    onSummaryChange: (String) -> Unit,
    onSubmitAnswer: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "QUESTION",
                style = MaterialTheme.typography.labelSmall,
                color = RacingGreen,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = questionStem,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = MerriweatherFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = InkPrimary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                options.forEach { option ->
                    OptionCardItem(
                        option = option,
                        isSelected = selectedLabel == option.label,
                        isSubmitted = isSubmitted,
                        onClick = { onSelectOption(option.label) }
                    )
                }
            }

            if (deepReadingMode && !isSubmitted) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = userSummary,
                    onValueChange = onSummaryChange,
                    label = { Text("精读打卡：一句话概括本文核心逻辑（选填）") },
                    placeholder = { Text("例如：虽然表面上看似……但实际上作者指出……") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RacingGreen,
                        unfocusedBorderColor = HairlineBorderStrong,
                        focusedLabelColor = RacingGreen,
                        cursorColor = RacingGreen,
                        focusedContainerColor = PaperSubtle,
                        unfocusedContainerColor = PaperSubtle
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deep_reading_summary_input")
                )
            }

            if (!isSubmitted) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onSubmitAnswer,
                    enabled = selectedLabel != null,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RacingGreen,
                        contentColor = CardSurface,
                        disabledContainerColor = PaperMuted,
                        disabledContentColor = InkTertiary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_answer_button")
                ) {
                    Text(
                        text = if (selectedLabel == null) "请先选择一个选项 (A/B/C/D)" else "提交答案 · 查看逐句精解",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun OptionCardItem(
    option: DrillOption,
    isSelected: Boolean,
    isSubmitted: Boolean,
    onClick: () -> Unit
) {
    val bgColor = when {
        isSubmitted && option.isCorrect -> CorrectGreenSoft
        isSubmitted && isSelected && !option.isCorrect -> WrongCrimsonSoft
        isSelected -> RacingGreenSoft
        else -> PaperSubtle
    }
    val borderColor = when {
        isSubmitted && option.isCorrect -> CorrectGreenBorder
        isSubmitted && isSelected && !option.isCorrect -> WrongCrimsonBorder
        isSelected -> RacingGreen
        else -> HairlineBorder
    }
    val badgeBg = when {
        isSubmitted && option.isCorrect -> CorrectGreen
        isSubmitted && isSelected && !option.isCorrect -> WrongCrimson
        isSelected -> RacingGreen
        else -> CardSurface
    }
    val badgeTextColor = when {
        isSubmitted && (option.isCorrect || isSelected) -> CardSurface
        isSelected -> CardSurface
        else -> InkPrimary
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(if (isSelected || (isSubmitted && option.isCorrect)) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = !isSubmitted, onClick = onClick)
            .testTag("option_${option.label}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeBg)
            ) {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = badgeTextColor
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = option.text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = MerriweatherFontFamily
                ),
                color = InkPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DrillActionBar(
    isBookmarked: Boolean,
    isSubmitted: Boolean,
    prefetchReady: Boolean,
    onToggleBookmark: () -> Unit,
    onNextDrill: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onToggleBookmark,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (isBookmarked) GoldBookmark else HairlineBorderStrong),
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .testTag("bookmark_drill_button")
        ) {
            Icon(
                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = "收藏本题",
                tint = if (isBookmarked) GoldBookmark else InkPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isBookmarked) "已收藏本题" else "收藏本题",
                style = MaterialTheme.typography.labelLarge,
                color = if (isBookmarked) GoldBookmark else InkPrimary
            )
        }

        Button(
            onClick = onNextDrill,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isSubmitted) RacingGreen else InkPrimary,
                contentColor = CardSurface
            ),
            modifier = Modifier
                .weight(1.3f)
                .height(50.dp)
                .testTag("next_drill_button")
        ) {
            Text(
                text = if (prefetchReady) "下一题 · 瞬时切换" else "下一题 (Next)",
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "下一题",
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
