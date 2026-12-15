package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MicroDrill
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberText
import com.example.ui.theme.CardSurface
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.PaperMuted
import com.example.ui.theme.PassageTextStyle
import com.example.ui.theme.RacingGreen
import com.example.ui.theme.RacingGreenSoft

fun formatElapsed(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "%02d:%02d".format(mins, secs)
}

fun buildAnnotatedPassage(
    passage: String,
    targetPhrase: String,
    evidenceQuote: String,
    highlightEvidence: Boolean
): AnnotatedString {
    return buildAnnotatedString {
        append(passage)

        if (highlightEvidence && evidenceQuote.isNotBlank()) {
            val evStart = passage.indexOf(evidenceQuote, ignoreCase = false).let { idx ->
                if (idx >= 0) idx else passage.indexOf(evidenceQuote, ignoreCase = true)
            }
            if (evStart >= 0) {
                addStyle(
                    style = SpanStyle(
                        background = AmberHighlight,
                        color = InkPrimary
                    ),
                    start = evStart,
                    end = (evStart + evidenceQuote.length).coerceAtMost(passage.length)
                )
            }
        }

        if (targetPhrase.isNotBlank()) {
            val phraseStart = passage.indexOf(targetPhrase, ignoreCase = false).let { idx ->
                if (idx >= 0) idx else passage.indexOf(targetPhrase, ignoreCase = true)
            }
            if (phraseStart >= 0) {
                addStyle(
                    style = SpanStyle(
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline,
                        color = RacingGreen
                    ),
                    start = phraseStart,
                    end = (phraseStart + targetPhrase.length).coerceAtMost(passage.length)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PassageEditorialCard(
    drill: MicroDrill,
    elapsedSeconds: Int,
    highlightEvidence: Boolean,
    showTimer: Boolean = true,
    modifier: Modifier = Modifier
) {
    val annotatedPassage = remember(drill.passage, drill.targetPhrase, drill.evidenceQuote, highlightEvidence) {
        buildAnnotatedPassage(
            passage = drill.passage,
            targetPhrase = drill.targetPhrase,
            evidenceQuote = drill.evidenceQuote,
            highlightEvidence = highlightEvidence
        )
    }
    val wordCount = remember(drill.passage) {
        drill.passage.split(Regex("\\s+")).count { it.isNotBlank() }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EditorialTagPill(
                        text = drill.topic,
                        bgColor = RacingGreenSoft,
                        textColor = RacingGreen
                    )
                    EditorialTagPill(
                        text = drill.questionType,
                        bgColor = PaperMuted,
                        textColor = InkPrimary
                    )
                    EditorialTagPill(
                        text = drill.difficulty,
                        bgColor = PaperMuted,
                        textColor = InkSecondary
                    )
                }

                if (showTimer) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PaperMuted)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = "用时计时",
                            tint = InkSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatElapsed(elapsedSeconds),
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = annotatedPassage,
                style = PassageTextStyle,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$wordCount words · 考研英语一微精读",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkTertiary
                )

                if (highlightEvidence && drill.evidenceQuote.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(AmberSoft)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(AmberHighlight)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "已定位原文依据",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberText
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditorialTagPill(
    text: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = bgColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EditorialSectionTitle(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.5.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(RacingGreen)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
        }
    }
}

@Composable
fun EditorialEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_editorial_empty_1797328645480),
            contentDescription = title,
            modifier = Modifier
                .size(width = 210.dp, height = 158.dp)
                .clip(RoundedCornerShape(14.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = InkPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(modifier = Modifier.height(18.dp))
            action()
        }
    }
}
