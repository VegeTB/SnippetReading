package com.example.model

enum class AppTab(val label: String) {
    PRACTICE("练习"),
    REVIEW("错题与收藏"),
    VOCAB("生词本"),
    STATS("数据统计")
}

object DrillFilters {
    val questionTypes = listOf(
        "综合随机",
        "例证目的",
        "语境词义",
        "转折推理",
        "作者态度",
        "细节指代"
    )

    val topics = listOf(
        "综合随机",
        "科技与AI伦理",
        "商业与经济",
        "教育与文化",
        "公共政策与社会"
    )

    val difficulties = listOf(
        "热身档",
        "进阶档"
    )
}

data class FilterState(
    val questionType: String = "综合随机",
    val topic: String = "综合随机",
    val difficulty: String = "进阶档",
    val deepReadingMode: Boolean = false
)

data class DrillOption(
    val label: String,
    val text: String,
    val isCorrect: Boolean,
    val trapType: String,
    val explanation: String
)

data class SentenceAnalysis(
    val en: String,
    val zh: String,
    val logicTag: String,
    val syntaxNote: String
)

data class KeyVocabItem(
    val term: String,
    val meaning: String,
    val note: String
)

data class MicroDrill(
    val id: String,
    val topic: String,
    val questionType: String,
    val difficulty: String,
    val passage: String,
    val targetPhrase: String,
    val evidenceQuote: String,
    val questionStem: String,
    val options: List<DrillOption>,
    val sentenceBreakdown: List<SentenceAnalysis>,
    val keyVocab: List<KeyVocabItem>,
    val isStarter: Boolean = false
)

data class DrillHistoryItem(
    val drillId: String,
    val drill: MicroDrill,
    val selectedOptionLabel: String,
    val isCorrect: Boolean,
    val timeSpentSeconds: Int,
    val userSummary: String,
    val aiSummaryFeedback: String,
    val isBookmarked: Boolean,
    val timestamp: Long
)

data class SavedVocabItem(
    val term: String,
    val meaning: String,
    val note: String,
    val sourceTopic: String,
    val savedAt: Long
)

data class QuestionTypeStat(
    val questionType: String,
    val total: Int,
    val correct: Int,
    val avgSeconds: Int
) {
    val accuracyPercent: Int
        get() = if (total == 0) 0 else ((correct * 100f) / total).toInt()
}
