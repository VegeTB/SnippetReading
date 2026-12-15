package com.example.data

import com.example.data.local.DrillHistoryEntity
import com.example.data.local.SavedVocabEntity
import com.example.data.local.SnippetReadDao
import com.example.model.DrillHistoryItem
import com.example.model.DrillJsonCodec
import com.example.model.KeyVocabItem
import com.example.model.MicroDrill
import com.example.model.SavedVocabItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SnippetReadRepository(
    private val dao: SnippetReadDao
) {
    val historyFlow: Flow<List<DrillHistoryItem>> = dao.observeAllHistory().map { entities ->
        entities.mapNotNull { entity ->
            runCatching {
                DrillHistoryItem(
                    drillId = entity.drillId,
                    drill = DrillJsonCodec.decodeDrill(entity.drillJson, id = entity.drillId),
                    selectedOptionLabel = entity.selectedOptionLabel,
                    isCorrect = entity.isCorrect,
                    timeSpentSeconds = entity.timeSpentSeconds,
                    userSummary = entity.userSummary,
                    aiSummaryFeedback = entity.aiSummaryFeedback,
                    isBookmarked = entity.isBookmarked,
                    timestamp = entity.timestamp
                )
            }.getOrNull()
        }
    }

    val vocabFlow: Flow<List<SavedVocabItem>> = dao.observeAllVocab().map { entities ->
        entities.map { entity ->
            SavedVocabItem(
                term = entity.term,
                meaning = entity.meaning,
                note = entity.note,
                sourceTopic = entity.sourceTopic,
                savedAt = entity.savedAt
            )
        }
    }

    suspend fun saveAttempt(
        drill: MicroDrill,
        selectedOptionLabel: String,
        isCorrect: Boolean,
        timeSpentSeconds: Int,
        userSummary: String,
        aiSummaryFeedback: String,
        isBookmarked: Boolean
    ) {
        dao.upsertHistory(
            DrillHistoryEntity(
                drillId = drill.id,
                topic = drill.topic,
                questionType = drill.questionType,
                difficulty = drill.difficulty,
                selectedOptionLabel = selectedOptionLabel,
                isCorrect = isCorrect,
                timeSpentSeconds = timeSpentSeconds,
                userSummary = userSummary,
                aiSummaryFeedback = aiSummaryFeedback,
                isBookmarked = isBookmarked,
                drillJson = DrillJsonCodec.encodeDrill(drill),
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun setBookmarked(drillId: String, bookmarked: Boolean) {
        dao.updateBookmark(drillId, bookmarked)
    }

    suspend fun updateSummaryFeedback(drillId: String, feedback: String) {
        dao.updateSummaryFeedback(drillId, feedback)
    }

    suspend fun saveVocab(item: KeyVocabItem, sourceTopic: String) {
        dao.upsertVocab(
            SavedVocabEntity(
                term = item.term.trim(),
                meaning = item.meaning.trim(),
                note = item.note.trim(),
                sourceTopic = sourceTopic,
                savedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeVocab(term: String) {
        dao.deleteVocab(term.trim())
    }

    fun exportVocabAsMarkdown(items: List<SavedVocabItem>): String {
        val sb = StringBuilder()
        sb.appendLine("# SnippetRead 考研英语一核心生词本")
        sb.appendLine()
        sb.appendLine("共收录 **${items.size}** 个高频词块与熟词僻义：")
        sb.appendLine()
        items.forEachIndexed { index, item ->
            sb.appendLine("${index + 1}. **${item.term}** — ${item.meaning}")
            if (item.note.isNotBlank()) {
                sb.appendLine("   - 解析：${item.note}")
            }
            if (item.sourceTopic.isNotBlank()) {
                sb.appendLine("   - 话题：`#${item.sourceTopic}`")
            }
            sb.appendLine()
        }
        return sb.toString().trim()
    }
}
