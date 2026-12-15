package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.SavedVocabItem
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialTagPill
import com.example.ui.theme.CardSurface
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineBorderStrong
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.PaperSubtle
import com.example.ui.theme.RacingGreen
import com.example.ui.theme.RacingGreenSoft

@Composable
fun VocabScreen(
    vocabList: List<SavedVocabItem>,
    onDeleteVocab: (String) -> Unit,
    onExportMarkdown: () -> String,
    onGoPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showMarkdownDialog by remember { mutableStateOf(false) }

    val filteredVocab = remember(vocabList, searchQuery) {
        val query = searchQuery.trim().lowercase()
        if (query.isEmpty()) {
            vocabList
        } else {
            vocabList.filter {
                it.term.lowercase().contains(query) ||
                    it.meaning.lowercase().contains(query) ||
                    it.note.lowercase().contains(query) ||
                    it.sourceTopic.lowercase().contains(query)
            }
        }
    }

    if (showMarkdownDialog) {
        val markdownText = remember(vocabList) { onExportMarkdown() }
        MarkdownExportDialog(
            markdownText = markdownText,
            onDismiss = { showMarkdownDialog = false },
            onCopy = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("SnippetRead Vocab Markdown", markdownText))
                Toast.makeText(context, "已复制 Markdown 生词本到剪贴板", Toast.LENGTH_SHORT).show()
            },
            onShare = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "SnippetRead 考研英语一核心生词本")
                    putExtra(Intent.EXTRA_TEXT, markdownText)
                }
                context.startActivity(Intent.createChooser(shareIntent, "导出 Markdown 生词本"))
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "vocab_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "核心词块与熟词僻义",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = "已收录 ${vocabList.size} 条外刊高频表达",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }

                Button(
                    onClick = { showMarkdownDialog = true },
                    enabled = vocabList.isNotEmpty(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RacingGreen,
                        contentColor = CardSurface
                    ),
                    modifier = Modifier.testTag("export_markdown_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = "导出 Markdown",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("导出 MD", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (vocabList.isNotEmpty()) {
            item(key = "vocab_search") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("搜索词块、中文释义或话题…") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "搜索生词本",
                            tint = InkSecondary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RacingGreen,
                        unfocusedBorderColor = HairlineBorderStrong,
                        focusedContainerColor = CardSurface,
                        unfocusedContainerColor = CardSurface,
                        cursorColor = RacingGreen
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vocab_search_input")
                )
            }
        }

        if (vocabList.isEmpty()) {
            item(key = "vocab_empty") {
                EditorialEmptyState(
                    title = "生词本还是空的",
                    subtitle = "在每道精读题解析底部的「核心词块」中点击收藏，积累你的外刊熟词僻义库，并支持一键导出 Markdown。",
                    action = {
                        Button(
                            onClick = onGoPractice,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RacingGreen,
                                contentColor = CardSurface
                            ),
                            modifier = Modifier.testTag("vocab_go_practice_button")
                        ) {
                            Text("开始刷题积累词块")
                        }
                    }
                )
            }
        } else if (filteredVocab.isEmpty()) {
            item(key = "vocab_no_match") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "未找到匹配「$searchQuery」的词块",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(filteredVocab, key = { it.term }) { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = item.term,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = MerriweatherFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = RacingGreen
                                )
                                if (item.sourceTopic.isNotBlank()) {
                                    EditorialTagPill(
                                        text = item.sourceTopic,
                                        bgColor = RacingGreenSoft,
                                        textColor = RacingGreen
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.meaning,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary
                            )
                            if (item.note.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }

                        IconButton(
                            onClick = { onDeleteVocab(item.term) },
                            modifier = Modifier.testTag("delete_vocab_${item.term.lowercase().replace(" ", "_")}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "移出生词本",
                                tint = InkTertiary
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
private fun MarkdownExportDialog(
    markdownText: String,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = {
            Text(
                text = "导出 Markdown 生词本",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "可直接复制到 Notion、Obsidian 或转发至备忘录复习。",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PaperSubtle,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                ) {
                    Text(
                        text = markdownText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace
                        ),
                        color = InkPrimary,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onCopy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RacingGreen,
                    contentColor = CardSurface
                ),
                modifier = Modifier.testTag("copy_markdown_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "复制",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("一键复制")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onShare,
                    border = BorderStroke(1.dp, RacingGreen),
                    modifier = Modifier.testTag("share_markdown_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "分享",
                        tint = RacingGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("分享", color = RacingGreen)
                }
                TextButton(onClick = onDismiss) {
                    Text("关闭", color = InkSecondary)
                }
            }
        }
    )
}
