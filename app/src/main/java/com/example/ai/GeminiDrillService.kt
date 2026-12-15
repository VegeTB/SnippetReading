package com.example.ai

import android.util.Log
import com.example.model.DrillJsonCodec
import com.example.model.FilterState
import com.example.model.MicroDrill
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiDrillService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class GeminiDrillService {

    private val drillSystemInstruction = content {
        text(
            """
            You are a senior test designer for China's National Postgraduate Entrance Examination English I (考研英语一 Part A Reading Comprehension).
            Generate ONE original, authentic micro-reading drill that mirrors the editorial rigor of The Economist, The Guardian, The Atlantic, and Nature.

            Strict Passage Rules:
            1. Write an original English paragraph strictly between 75 and 105 words.
            2. Structure it as 3 to 4 tightly argued sentences featuring authentic journalistic/academic syntax (e.g., concession-then-turn structures like "On paper... In practice, however...", "less A than B", "not because... but because...", dashed parentheticals, or ironic closure).
            3. Include 1 to 2 nuanced idioms or secondary word meanings (熟词僻义).

            Strict Question & Option Rules:
            1. Design ONE authentic high-difficulty Kaoyan English I multiple-choice question (labels A, B, C, D) with exactly ONE correct answer.
            2. The correct option MUST use deep conceptual paraphrasing rather than lifting exact phrases from the passage.
            3. The 3 distractors MUST employ classic Kaoyan exam traps (such as 否定改肯定, 过度绝对化, 因果倒置, 偷换概念, 望文生义, 无中生有) and clearly label each trap in Chinese in `trapType`. For the correct option, set `trapType` to "正确答案（同义改写）" or similar.
            4. `evidenceQuote` MUST be an EXACT, verbatim substring copied character-for-character from `passage` so the app can highlight it directly.
            5. If `questionType` is "语境词义", `targetPhrase` MUST be an exact verbatim word or phrase from `passage` being tested; otherwise set `targetPhrase` to "".
            6. Provide ALL explanations, translations, logic tags (e.g. 背景铺垫, 让步铺垫, 核心转折, 破折号点题, 对策结论), syntax notes, and 2 to 4 key vocabulary entries in crisp, natural, exam-oriented Chinese.
            """.trimIndent()
        )
    }

    private val drillSchema: Schema = Schema.obj(
        properties = mapOf(
            "topic" to Schema.string(description = "中文话题标签，如 科技与AI伦理 / 商业与经济 / 教育与文化 / 公共政策与社会"),
            "questionType" to Schema.string(description = "中文题型标签：例证目的 / 语境词义 / 转折推理 / 作者态度 / 细节指代"),
            "difficulty" to Schema.string(description = "难度档位：热身档 或 进阶档"),
            "passage" to Schema.string(description = "75至105词的原创新闻社科类英文段落，共3至4句"),
            "targetPhrase" to Schema.string(description = "若题型为语境词义，填入passage中完全一致的被考查词组；否则为空字符串"),
            "evidenceQuote" to Schema.string(description = "从passage中逐字完全一致截取的定位证据句或核心从句"),
            "questionStem" to Schema.string(description = "考研英语一风格的英文题干"),
            "options" to Schema.array(
                description = "A/B/C/D四个选项，有且仅有一个isCorrect为true",
                items = Schema.obj(
                    properties = mapOf(
                        "label" to Schema.string(description = "A, B, C, or D"),
                        "text" to Schema.string(description = "英文选项内容"),
                        "isCorrect" to Schema.boolean(description = "是否为唯一正确答案"),
                        "trapType" to Schema.string(description = "中文标签，正确项填如 正确答案（同义改写），干扰项填陷阱类型如 否定改肯定 / 过度绝对化 / 偷换概念 / 因果倒置"),
                        "explanation" to Schema.string(description = "简洁犀利的中文解析")
                    )
                )
            ),
            "sentenceBreakdown" to Schema.array(
                description = "按原文顺序逐句拆解每一句",
                items = Schema.obj(
                    properties = mapOf(
                        "en" to Schema.string(description = "英文原句"),
                        "zh" to Schema.string(description = "流畅精准的中文译文"),
                        "logicTag" to Schema.string(description = "4字逻辑功能标签，如 背景铺垫 / 核心转折 / 破折号点题 / 论点收束"),
                        "syntaxNote" to Schema.string(description = "简短中文长难句或修辞句法点评")
                    )
                )
            ),
            "keyVocab" to Schema.array(
                description = "2至4个高价值语境词块或熟词僻义",
                items = Schema.obj(
                    properties = mapOf(
                        "term" to Schema.string(description = "英文单词或短语"),
                        "meaning" to Schema.string(description = "结合语境的精准中文释义"),
                        "note" to Schema.string(description = "熟词僻义、搭配或真题考法提示")
                    )
                )
            )
        )
    )

    private fun drillConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = drillSchema
        maxOutputTokens = 6144
        temperature = 0.85f
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryDrillModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = drillConfig(ThinkingLevel.LOW),
            systemInstruction = drillSystemInstruction
        )
    }

    private val fallbackDrillModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = drillConfig(ThinkingLevel.MINIMAL),
            systemInstruction = drillSystemInstruction
        )
    }

    private val summaryFeedbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                maxOutputTokens = 512
                temperature = 0.4f
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content {
                text(
                    """
                    你是考研英语一资深阅卷与精读教练。
                    用户刚读完一段外刊短文，并用一句中文总结了文章核心主旨或转折逻辑。
                    请用极其精炼的2句中文给出即时点评：
                    - 先给出简短评级标签（如【精准把握】【基本到位】【遗漏转折】【偏差较大】），肯定用户抓准的要点；
                    - 再点出漏掉的关键转折、作者态度或深层逻辑（若非常精准则补充一句提分建议）。
                    严禁使用 Markdown 标题、编号列表或客套话，总字数控制在 90 字以内。
                    """.trimIndent()
                )
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateDrill(
        filter: FilterState,
        recentStems: List<String> = emptyList()
    ): MicroDrill {
        val requestedType = if (filter.questionType == "综合随机") {
            "从【例证目的、语境词义、转折推理、作者态度、细节指代】中随机挑选一种，并在 questionType 字段填写真实选中的具体题型名"
        } else {
            "必须严格为【${filter.questionType}】，并在 questionType 字段填写 ${filter.questionType}"
        }

        val requestedTopic = if (filter.topic == "综合随机") {
            "从【科技与AI伦理、商业与经济、教育与文化、公共政策与社会】中随机选择一个具体而新颖的外刊切入点，并在 topic 字段填写真实选中的大类名称"
        } else {
            "必须围绕【${filter.topic}】领域选择一个具象且贴近当代外刊议题的切入点，并在 topic 字段填写 ${filter.topic}"
        }

        val difficultyDesc = if (filter.difficulty == "热身档") {
            "热身档：句法清晰自然，核心转折较明确，词汇略低于真题最难题，适合快速建立语感。"
        } else {
            "进阶档：对标考研英语一真题高难题，使用精炼的隐蔽转折、熟词僻义与深度同义改写干扰项。"
        }

        val avoidNote = if (recentStems.isNotEmpty()) {
            "\n请避免与最近出过的题材重复：${recentStems.takeLast(5).joinToString(" | ")}"
        } else {
            ""
        }

        val prompt = """
            请生成一道全新的「考研英语一微精读」训练题：
            - 题型要求：$requestedType
            - 话题要求：$requestedTopic
            - 难度要求：$difficultyDesc（difficulty 字段填 "${filter.difficulty}"）
            - 特别校验：evidenceQuote 必须是 passage 中的逐字原样片段；若为语境词义题，targetPhrase 必须与 passage 中的对应词组逐字一致。$avoidNote
        """.trimIndent()

        val rawJson = runWithFallback(primaryDrillModel, fallbackDrillModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("模型返回了空内容，请重试。")
        }

        val decoded = DrillJsonCodec.decodeDrill(rawJson)
        if (decoded.options.size != 4 || decoded.options.count { it.isCorrect } != 1) {
            throw IllegalStateException("生成的题目选项结构异常，请重新生成。")
        }
        return decoded
    }

    suspend fun evaluateUserSummary(
        passage: String,
        questionStem: String,
        correctOptionText: String,
        userSummary: String
    ): String {
        val prompt = """
            英文短文：
            $passage

            题干与正确理解方向：
            $questionStem -> $correctOptionText

            考生的一句话中文总结：
            $userSummary
        """.trimIndent()

        return withTimeout(25_000L) {
            val buffer = StringBuilder()
            summaryFeedbackModel.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString().trim().ifBlank {
                "【点评暂缺】模型未返回有效点评，建议对照逐句逻辑拆解核对转折重心。"
            }
        }
    }
}
