package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DrillOption
import com.example.model.KeyVocabItem
import com.example.model.MicroDrill
import com.example.model.SentenceAnalysis
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenBorder
import com.example.ui.theme.CorrectGreenSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LogicBadgeBg
import com.example.ui.theme.LogicBadgeText
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.PaperSubtle
import com.example.ui.theme.PassageSentenceTextStyle
import com.example.ui.theme.RacingGreen
import com.example.ui.theme.RacingGreenSoft
import com.example.ui.theme.TrapOchre
import com.example.ui.theme.TrapOchreSoft
import com.example.ui.theme.WrongCrimson
import com.example.ui.theme.WrongCrimsonBorder
import com.example.ui.theme.WrongCrimsonSoft

@Composable
fun ResultStatusBanner(
    isCorrect: Boolean,
    selectedLabel: String,
    correctLabel: String,
    elapsedSeconds: Int,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isCorrect) CorrectGreenSoft else WrongCrimsonSoft
    val borderColor = if (isCorrect) CorrectGreenBorder else WrongCrimsonBorder
    val accentColor = if (isCorrect) CorrectGreen else WrongCrimson

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Close,
                    contentDescription = if (isCorrect) "回答正确" else "回答有误",
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isCorrect) "回答正确 · 精准命中考点" else "回答有误 · 你的选择 $selectedLabel / 正确答案 $correctLabel",
                        style = MaterialTheme.typography.titleSmall,
                        color = accentColor
                    )
                    Text(
                        text = "本次用时 ${formatElapsed(elapsedSeconds)} · 原文依据已用柔光黄高亮",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun AiSummaryFeedbackCard(
    userSummary: String,
    feedback: String,
    isEvaluating: Boolean,
    errorMessage: String?,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (userSummary.isBlank() && feedback.isBlank() && !isEvaluating) return

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "AI 精读点评",
                    tint = RacingGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "精读打卡 · AI 一句话总结点评",
                    style = MaterialTheme.typography.titleSmall,
                    color = RacingGreen
                )
            }

            if (userSummary.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PaperSubtle,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "我的总结：$userSummary",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when {
                isEvaluating -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = RacingGreen
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "教练正在审阅你的主旨提炼…",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
                errorMessage != null -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = WrongCrimson,
                            modifier = Modifier.weight(1f)
                        )
                        if (onRetry != null) {
                            TextButton(
                                onClick = onRetry,
                                modifier = Modifier.testTag("retry_summary_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "重试点评",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("重试")
                            }
                        }
                    }
                }
                feedback.isNotBlank() -> {
                    Text(
                        text = feedback,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun DrillBreakdownContent(
    drill: MicroDrill,
    selectedOptionLabel: String,
    savedVocabTerms: Set<String>,
    onToggleVocab: (KeyVocabItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. 逐句逻辑拆解 (Sentence Breakdown)
        SentenceBreakdownSection(sentences = drill.sentenceBreakdown)

        // 2. 干扰项排雷 (Option & Trap Analysis)
        OptionTrapAnalysisSection(
            options = drill.options,
            selectedOptionLabel = selectedOptionLabel
        )

        // 3. 核心词块 (Key Vocabulary)
        KeyVocabSection(
            vocabList = drill.keyVocab,
            savedTerms = savedVocabTerms,
            onToggleVocab = onToggleVocab
        )
    }
}

@Composable
private fun SentenceBreakdownSection(sentences: List<SentenceAnalysis>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        EditorialSectionTitle(
            title = "逐句逻辑拆解",
            subtitle = "把握行文起承转合与考研长难句骨架"
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, HairlineBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                sentences.forEachIndexed { index, sentence ->
                    if (index > 0) {
                        HorizontalDivider(
                            color = HairlineBorder,
                            modifier = Modifier.padding(vertical = 14.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(RacingGreen)
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CardSurface
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            EditorialTagPill(
                                text = sentence.logicTag,
                                bgColor = LogicBadgeBg,
                                textColor = LogicBadgeText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = sentence.en,
                        style = PassageSentenceTextStyle
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = sentence.zh,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary
                    )
                    if (sentence.syntaxNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = PaperSubtle,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "句法精讲：${sentence.syntaxNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionTrapAnalysisSection(
    options: List<DrillOption>,
    selectedOptionLabel: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        EditorialSectionTitle(
            title = "干扰项排雷",
            subtitle = "识别同义改写与考研英语一经典命题陷阱"
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { option ->
                val isUserPick = option.label == selectedOptionLabel
                val borderColor = when {
                    option.isCorrect -> CorrectGreenBorder
                    isUserPick -> WrongCrimsonBorder
                    else -> HairlineBorder
                }
                val badgeBg = if (option.isCorrect) CorrectGreenSoft else TrapOchreSoft
                val badgeText = if (option.isCorrect) CorrectGreen else TrapOchre

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(if (option.isCorrect || isUserPick) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(
                                            when {
                                                option.isCorrect -> CorrectGreen
                                                isUserPick -> WrongCrimson
                                                else -> PaperSubtle
                                            }
                                        )
                                ) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (option.isCorrect || isUserPick) CardSurface else InkPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (option.trapType.isNotBlank()) {
                                    EditorialTagPill(
                                        text = option.trapType,
                                        bgColor = badgeBg,
                                        textColor = badgeText
                                    )
                                }
                            }
                            if (isUserPick) {
                                Text(
                                    text = if (option.isCorrect) "你的选择 ✓" else "你的误选",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (option.isCorrect) CorrectGreen else WrongCrimson
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = option.text,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = MerriweatherFontFamily,
                                fontWeight = if (option.isCorrect) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = option.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyVocabSection(
    vocabList: List<KeyVocabItem>,
    savedTerms: Set<String>,
    onToggleVocab: (KeyVocabItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        EditorialSectionTitle(
            title = "核心词块与熟词僻义",
            subtitle = "点击一键收入生词本，支持导出 Markdown 复习"
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            vocabList.forEach { vocab ->
                val isSaved = savedTerms.contains(vocab.term.trim().lowercase())
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = vocab.term,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = MerriweatherFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = RacingGreen
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = vocab.meaning,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary
                            )
                            if (vocab.note.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = vocab.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        OutlinedButton(
                            onClick = { onToggleVocab(vocab) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSaved) RacingGreen else HairlineBorder
                            ),
                            modifier = Modifier.testTag("vocab_save_${vocab.term.lowercase().replace(" ", "_")}")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Check else Icons.Filled.Add,
                                contentDescription = if (isSaved) "已收藏" else "收藏词块",
                                tint = RacingGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isSaved) "已收藏" else "收藏",
                                style = MaterialTheme.typography.labelMedium,
                                color = RacingGreen
                            )
                        }
                    }
                }
            }
        }
    }
}
