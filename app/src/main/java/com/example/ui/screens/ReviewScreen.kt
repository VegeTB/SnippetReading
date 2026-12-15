package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DrillHistoryItem
import com.example.model.KeyVocabItem
import com.example.ui.components.AiSummaryFeedbackCard
import com.example.ui.components.DrillBreakdownContent
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.PassageEditorialCard
import com.example.ui.components.ResultStatusBanner
import com.example.ui.components.formatElapsed
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenSoft
import com.example.ui.theme.GoldBookmark
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.PaperMuted
import com.example.ui.theme.PaperSubtle
import com.example.ui.theme.RacingGreen
import com.example.ui.theme.RacingGreenSoft
import com.example.ui.theme.WrongCrimson
import com.example.ui.theme.WrongCrimsonSoft

private enum class ReviewFilter(val label: String) {
    ALL_REVIEW("错题与收藏"),
    WRONG_ONLY("仅错题"),
    BOOKMARKED_ONLY("仅收藏"),
    ALL_HISTORY("全部记录")
}

@Composable
fun ReviewScreen(
    historyList: List<DrillHistoryItem>,
    detailItem: DrillHistoryItem?,
    savedVocabTerms: Set<String>,
    onOpenDetail: (DrillHistoryItem) -> Unit,
    onCloseDetail: () -> Unit,
    onToggleBookmark: (DrillHistoryItem) -> Unit,
    onToggleVocab: (KeyVocabItem, String) -> Unit,
    onGoPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (detailItem != null) {
        DrillReviewDetailView(
            item = detailItem,
            savedVocabTerms = savedVocabTerms,
            onBack = onCloseDetail,
            onToggleBookmark = { onToggleBookmark(detailItem) },
            onToggleVocab = { vocab -> onToggleVocab(vocab, detailItem.drill.topic) },
            modifier = modifier
        )
        return
    }

    var selectedFilter by rememberSaveable { mutableStateOf(ReviewFilter.ALL_REVIEW) }

    val filteredList = remember(historyList, selectedFilter) {
        when (selectedFilter) {
            ReviewFilter.ALL_REVIEW -> historyList.filter { !it.isCorrect || it.isBookmarked }
            ReviewFilter.WRONG_ONLY -> historyList.filter { !it.isCorrect && it.selectedOptionLabel.isNotBlank() }
            ReviewFilter.BOOKMARKED_ONLY -> historyList.filter { it.isBookmarked }
            ReviewFilter.ALL_HISTORY -> historyList
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "review_filter_chips") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReviewFilter.entries.forEach { filter ->
                    val isSelected = selectedFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RacingGreen,
                            selectedLabelColor = CardSurface,
                            containerColor = CardSurface,
                            labelColor = InkPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = HairlineBorder,
                            selectedBorderColor = RacingGreen
                        ),
                        modifier = Modifier.testTag("review_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (filteredList.isEmpty()) {
            item(key = "review_empty") {
                EditorialEmptyState(
                    title = "暂无待复习的错题或收藏",
                    subtitle = "做错的题目会自动归入错题本，精读好题也可一键收藏，方便考前高频回看。",
                    action = {
                        Button(
                            onClick = onGoPractice,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RacingGreen,
                                contentColor = CardSurface
                            ),
                            modifier = Modifier.testTag("review_go_practice_button")
                        ) {
                            Text("去练习一篇微精读")
                        }
                    }
                )
            }
        } else {
            items(filteredList, key = { it.drillId }) { item ->
                ReviewDrillSummaryCard(
                    item = item,
                    onClick = { onOpenDetail(item) },
                    onToggleBookmark = { onToggleBookmark(item) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ReviewDrillSummaryCard(
    item: DrillHistoryItem,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("review_card_${item.drillId}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    EditorialTagPill(
                        text = item.drill.topic,
                        bgColor = RacingGreenSoft,
                        textColor = RacingGreen
                    )
                    EditorialTagPill(
                        text = item.drill.questionType,
                        bgColor = PaperMuted,
                        textColor = InkPrimary
                    )
                    if (item.selectedOptionLabel.isNotBlank()) {
                        EditorialTagPill(
                            text = if (item.isCorrect) "答对" else "错题",
                            bgColor = if (item.isCorrect) CorrectGreenSoft else WrongCrimsonSoft,
                            textColor = if (item.isCorrect) CorrectGreen else WrongCrimson
                        )
                    }
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = if (item.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (item.isBookmarked) "取消收藏" else "收藏本题",
                        tint = if (item.isBookmarked) GoldBookmark else InkTertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.drill.passage,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = MerriweatherFontFamily
                ),
                color = InkPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.drill.questionStem,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatElapsed(item.timeSpentSeconds),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkTertiary
                )
            }
        }
    }
}

@Composable
private fun DrillReviewDetailView(
    item: DrillHistoryItem,
    savedVocabTerms: Set<String>,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleVocab: (KeyVocabItem) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "detail_top_bar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PaperSubtle,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onBack)
                        .testTag("review_detail_back_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回列表",
                            tint = InkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "返回错题与收藏",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkPrimary
                        )
                    }
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("review_detail_bookmark_button")
                ) {
                    Icon(
                        imageVector = if (item.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (item.isBookmarked) "取消收藏" else "收藏本题",
                        tint = if (item.isBookmarked) GoldBookmark else InkSecondary
                    )
                }
            }
        }

        item(key = "detail_passage") {
            PassageEditorialCard(
                drill = item.drill,
                elapsedSeconds = item.timeSpentSeconds,
                highlightEvidence = true,
                showTimer = true
            )
        }

        if (item.selectedOptionLabel.isNotBlank()) {
            item(key = "detail_result") {
                val correctLabel = item.drill.options.firstOrNull { it.isCorrect }?.label.orEmpty()
                ResultStatusBanner(
                    isCorrect = item.isCorrect,
                    selectedLabel = item.selectedOptionLabel,
                    correctLabel = correctLabel,
                    elapsedSeconds = item.timeSpentSeconds
                )
            }
        }

        if (item.userSummary.isNotBlank() || item.aiSummaryFeedback.isNotBlank()) {
            item(key = "detail_summary") {
                AiSummaryFeedbackCard(
                    userSummary = item.userSummary,
                    feedback = item.aiSummaryFeedback,
                    isEvaluating = false,
                    errorMessage = null
                )
            }
        }

        item(key = "detail_breakdown") {
            DrillBreakdownContent(
                drill = item.drill,
                selectedOptionLabel = item.selectedOptionLabel,
                savedVocabTerms = savedVocabTerms,
                onToggleVocab = onToggleVocab
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
