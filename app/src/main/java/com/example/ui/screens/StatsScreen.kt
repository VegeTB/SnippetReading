package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DrillHistoryItem
import com.example.model.QuestionTypeStat
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialSectionTitle
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.formatElapsed
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.PaperMuted
import com.example.ui.theme.RacingGreen
import com.example.ui.theme.RacingGreenSoft
import com.example.ui.theme.TrapOchre
import com.example.ui.theme.WrongCrimson
import com.example.ui.theme.WrongCrimsonSoft

@Composable
fun StatsScreen(
    historyList: List<DrillHistoryItem>,
    questionTypeStats: List<QuestionTypeStat>,
    savedVocabCount: Int,
    onPracticeQuestionType: (String) -> Unit,
    onOpenReviewItem: (DrillHistoryItem) -> Unit,
    onGoPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val answeredList = historyList.filter { it.selectedOptionLabel.isNotBlank() }
    val totalAnswered = answeredList.size
    val totalCorrect = answeredList.count { it.isCorrect }
    val overallAccuracy = if (totalAnswered == 0) 0 else ((totalCorrect * 100f) / totalAnswered).toInt()
    val avgSeconds = if (totalAnswered == 0) 0 else answeredList.sumOf { it.timeSpentSeconds } / totalAnswered

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Overview Metrics Grid (2x2)
        item(key = "stats_overview") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EditorialStatCard(
                        label = "累计微精读",
                        value = "$totalAnswered 篇",
                        accent = RacingGreen,
                        modifier = Modifier.weight(1f)
                    )
                    EditorialStatCard(
                        label = "综合正确率",
                        value = if (totalAnswered == 0) "—" else "$overallAccuracy%",
                        accent = when {
                            totalAnswered == 0 -> InkSecondary
                            overallAccuracy >= 75 -> CorrectGreen
                            overallAccuracy >= 50 -> TrapOchre
                            else -> WrongCrimson
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EditorialStatCard(
                        label = "篇均答题用时",
                        value = if (totalAnswered == 0) "—" else "${avgSeconds}s",
                        accent = InkPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    EditorialStatCard(
                        label = "已收录词块",
                        value = "$savedVocabCount 个",
                        accent = RacingGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2. Accuracy by Question Type
        item(key = "stats_by_type") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorialSectionTitle(
                    title = "分题型正确率诊断",
                    subtitle = "精准定位考研英语一五大题型薄弱环节"
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        questionTypeStats.forEachIndexed { index, stat ->
                            if (index > 0) {
                                HorizontalDivider(
                                    color = HairlineBorder,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            }
                            QuestionTypeProgressRow(
                                stat = stat,
                                onQuickDrill = { onPracticeQuestionType(stat.questionType) }
                            )
                        }
                    }
                }
            }
        }

        // 3. Recent History
        if (answeredList.isEmpty()) {
            item(key = "stats_empty") {
                EditorialEmptyState(
                    title = "完成第一篇微精读后生成诊断报告",
                    subtitle = "每道题的用时、题型正确率与错题归因都会自动本地留存，帮你追踪阅读语感提升曲线。",
                    action = {
                        Button(
                            onClick = onGoPractice,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RacingGreen,
                                contentColor = CardSurface
                            ),
                            modifier = Modifier.testTag("stats_go_practice_button")
                        ) {
                            Text("立即开始今日微精读")
                        }
                    }
                )
            }
        } else {
            item(key = "recent_header") {
                EditorialSectionTitle(
                    title = "近期刷题记录",
                    subtitle = "点击任意记录可重新查看原文高亮与逐句精解"
                )
            }

            items(answeredList.take(15), key = { it.drillId }) { item ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenReviewItem(item) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                EditorialTagPill(
                                    text = item.drill.questionType,
                                    bgColor = RacingGreenSoft,
                                    textColor = RacingGreen
                                )
                                EditorialTagPill(
                                    text = item.drill.topic,
                                    bgColor = PaperMuted,
                                    textColor = InkSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.drill.questionStem,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            EditorialTagPill(
                                text = if (item.isCorrect) "正确" else "误选 ${item.selectedOptionLabel}",
                                bgColor = if (item.isCorrect) CorrectGreenSoft else WrongCrimsonSoft,
                                textColor = if (item.isCorrect) CorrectGreen else WrongCrimson
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatElapsed(item.timeSpentSeconds),
                                style = MaterialTheme.typography.labelSmall,
                                color = InkTertiary
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun EditorialStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = InkSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = MerriweatherFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
        }
    }
}

@Composable
private fun QuestionTypeProgressRow(
    stat: QuestionTypeStat,
    onQuickDrill: () -> Unit
) {
    val barColor = when {
        stat.total == 0 -> PaperMuted
        stat.accuracyPercent >= 75 -> CorrectGreen
        stat.accuracyPercent >= 50 -> TrapOchre
        else -> WrongCrimson
    }
    val progress = if (stat.total == 0) 0f else (stat.accuracyPercent / 100f).coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stat.questionType,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (stat.total == 0) "尚未练习" else "${stat.correct}/${stat.total} · 均时 ${stat.avgSeconds}s",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (stat.total == 0) "—" else "${stat.accuracyPercent}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (stat.total == 0) InkTertiary else barColor
                )
                Spacer(modifier = Modifier.width(4.dp))
                TextButton(
                    onClick = onQuickDrill,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.testTag("stats_drill_${stat.questionType}")
                ) {
                    Text(
                        text = "专练",
                        style = MaterialTheme.typography.labelMedium,
                        color = RacingGreen
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(PaperMuted)
        ) {
            if (progress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(barColor)
                )
            }
        }
    }
}
