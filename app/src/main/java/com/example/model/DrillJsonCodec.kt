package com.example.model

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object DrillJsonCodec {

    fun decodeDrill(jsonString: String, id: String = UUID.randomUUID().toString(), isStarter: Boolean = false): MicroDrill {
        val root = JSONObject(jsonString)

        val optionsArray = root.getJSONArray("options")
        val options = (0 until optionsArray.length()).map { idx ->
            val obj = optionsArray.getJSONObject(idx)
            DrillOption(
                label = obj.optString("label", ('A' + idx).toString()),
                text = obj.getString("text"),
                isCorrect = obj.getBoolean("isCorrect"),
                trapType = obj.optString("trapType", ""),
                explanation = obj.getString("explanation")
            )
        }

        val sentenceArray = root.getJSONArray("sentenceBreakdown")
        val sentences = (0 until sentenceArray.length()).map { idx ->
            val obj = sentenceArray.getJSONObject(idx)
            SentenceAnalysis(
                en = obj.getString("en"),
                zh = obj.getString("zh"),
                logicTag = obj.getString("logicTag"),
                syntaxNote = obj.getString("syntaxNote")
            )
        }

        val vocabArray = root.getJSONArray("keyVocab")
        val keyVocab = (0 until vocabArray.length()).map { idx ->
            val obj = vocabArray.getJSONObject(idx)
            KeyVocabItem(
                term = obj.getString("term"),
                meaning = obj.getString("meaning"),
                note = obj.getString("note")
            )
        }

        return MicroDrill(
            id = root.optString("id").takeIf { it.isNotBlank() } ?: id,
            topic = root.getString("topic"),
            questionType = root.getString("questionType"),
            difficulty = root.getString("difficulty"),
            passage = root.getString("passage").trim(),
            targetPhrase = root.optString("targetPhrase", "").trim(),
            evidenceQuote = root.getString("evidenceQuote").trim(),
            questionStem = root.getString("questionStem").trim(),
            options = options,
            sentenceBreakdown = sentences,
            keyVocab = keyVocab,
            isStarter = isStarter
        )
    }

    fun encodeDrill(drill: MicroDrill): String {
        val root = JSONObject().apply {
            put("id", drill.id)
            put("topic", drill.topic)
            put("questionType", drill.questionType)
            put("difficulty", drill.difficulty)
            put("passage", drill.passage)
            put("targetPhrase", drill.targetPhrase)
            put("evidenceQuote", drill.evidenceQuote)
            put("questionStem", drill.questionStem)
            put("options", JSONArray().apply {
                drill.options.forEach { opt ->
                    put(JSONObject().apply {
                        put("label", opt.label)
                        put("text", opt.text)
                        put("isCorrect", opt.isCorrect)
                        put("trapType", opt.trapType)
                        put("explanation", opt.explanation)
                    })
                }
            })
            put("sentenceBreakdown", JSONArray().apply {
                drill.sentenceBreakdown.forEach { s ->
                    put(JSONObject().apply {
                        put("en", s.en)
                        put("zh", s.zh)
                        put("logicTag", s.logicTag)
                        put("syntaxNote", s.syntaxNote)
                    })
                }
            })
            put("keyVocab", JSONArray().apply {
                drill.keyVocab.forEach { v ->
                    put(JSONObject().apply {
                        put("term", v.term)
                        put("meaning", v.meaning)
                        put("note", v.note)
                    })
                }
            })
        }
        return root.toString()
    }
}
