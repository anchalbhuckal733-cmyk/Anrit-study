package com.example.data.services

import android.graphics.Bitmap
import com.example.core.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class GeneratedQuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class PodcastSegment(
    val speaker: String,
    val line: String
)

data class MemoryNotesBundle(
    val mnemonics: String,
    val flashcards: List<Pair<String, String>>,
    val mindMap: String,
    val revisionTable: String
)

class AnritAiService {
    private val fastModel by lazy {
        Firebase.ai.generativeModel("gemini-3.5-flash-lite")
    }

    private val defaultModel by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    private fun languageInstruction(language: AppLanguage): String {
        return if (language == AppLanguage.HINDI) {
            "Respond in clear, natural Hindi (Devanagari script) with key technical terms in parentheses if helpful."
        } else {
            "Respond in clear, structured English suitable for Indian students."
        }
    }

    fun askStudyAssistantStream(
        question: String,
        imageBitmap: Bitmap?,
        gradeLevel: String,
        subject: String,
        language: AppLanguage,
        fastMode: Boolean = true
    ): Flow<String> = flow {
        val systemPrompt = buildString {
            appendLine("You are the Free Study Tutor inside ANRIT STUDY (created by Anchal Datoli).")
            appendLine("Student Level: $gradeLevel | Subject: $subject.")
            appendLine(languageInstruction(language))
            if (fastMode) {
                appendLine("Give a FAST, direct, concise answer right away using short numbered steps and bold key result/formula. Skip long preambles.")
            } else {
                appendLine("Explain thoroughly step by step with numbered steps, formulas or key dates highlighted, and a quick final summary.")
            }
            if (question.isBlank() && imageBitmap != null) {
                appendLine("Analyze the uploaded textbook/handwritten question image carefully and solve every question visible step by step.")
            }
        }

        val inputContent = content {
            text(systemPrompt)
            if (imageBitmap != null) {
                image(imageBitmap)
            }
            if (question.isNotBlank()) {
                text("Student Question: $question")
            }
        }

        val primary = if (fastMode && imageBitmap == null) fastModel else defaultModel
        val secondary = if (primary === fastModel) defaultModel else fastModel

        suspend fun streamWithModel(
            model: com.google.firebase.ai.GenerativeModel,
            emitBlock: suspend (String) -> Unit
        ): String {
            val accumulated = StringBuilder()
            withTimeout(45_000L) {
                model.generateContentStream(inputContent).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        accumulated.append(chunkText)
                        emitBlock(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                val unary = withTimeout(45_000L) { model.generateContent(inputContent) }
                val unaryText = unary.text.orEmpty()
                if (unaryText.isNotBlank()) {
                    accumulated.append(unaryText)
                    emitBlock(unaryText)
                }
            }
            return accumulated.toString()
        }

        var resultText = ""
        var firstError: Exception? = null
        try {
            resultText = streamWithModel(primary) { emit(it) }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            firstError = e
        }

        if (resultText.isBlank()) {
            try {
                resultText = streamWithModel(secondary) { emit(it) }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (fallbackErr: Exception) {
                throw firstError ?: fallbackErr
            }
        }

        if (resultText.isBlank()) {
            throw firstError ?: IllegalStateException("AI returned an empty response. Please try again.")
        }
    }

    private suspend fun generateTextWithFallback(
        prompt: String,
        schema: Schema? = null
    ): String {
        val modelOrder = listOf("gemini-3.5-flash-lite", "gemini-3.8-flash")
        var lastError: Exception? = null
        for (modelName in modelOrder) {
            try {
                val model = if (schema != null) {
                    Firebase.ai.generativeModel(
                        modelName = modelName,
                        generationConfig = generationConfig {
                            responseMimeType = "application/json"
                            responseSchema = schema
                        }
                    )
                } else if (modelName == "gemini-3.5-flash-lite") {
                    fastModel
                } else {
                    defaultModel
                }
                val response = withTimeout(45_000L) { model.generateContent(prompt) }
                val text = response.text
                if (!text.isNullOrBlank()) return text
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("AI returned an empty response.")
    }

    suspend fun generateStructuredQuiz(
        topicOrExam: String,
        subject: String,
        language: AppLanguage,
        count: Int = 5
    ): List<GeneratedQuizQuestion> {
        val quizSchema = Schema.obj(
            properties = mapOf(
                "questions" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "question" to Schema.string(description = "Question stem"),
                            "options" to Schema.array(items = Schema.string(), description = "Exactly 4 options"),
                            "correctIndex" to Schema.integer(description = "0-based index 0..3"),
                            "explanation" to Schema.string(description = "Step-by-step explanation")
                        )
                    ),
                    description = "List of MCQs"
                )
            )
        )
        val prompt = """
            Generate $count high-accuracy multiple-choice practice questions for $topicOrExam ($subject).
            ${languageInstruction(language)}
            Every question must have exactly 4 distinct options, a valid correctIndex (0..3), and a crisp explanation.
        """.trimIndent()

        val jsonStr = generateTextWithFallback(prompt, quizSchema)
        val root = JSONObject(jsonStr)
        val arr = root.getJSONArray("questions")
        return (0 until arr.length()).map { idx ->
            val qObj = arr.getJSONObject(idx)
            val optsArr = qObj.getJSONArray("options")
            val opts = (0 until optsArr.length()).map { optsArr.getString(it) }
            GeneratedQuizQuestion(
                question = qObj.getString("question"),
                options = if (opts.size >= 4) opts.take(4) else opts + List(4 - opts.size) { "Option ${it + 1}" },
                correctIndex = qObj.optInt("correctIndex", 0).coerceIn(0, 3),
                explanation = qObj.getString("explanation")
            )
        }
    }

    suspend fun summarizeNewsAndBuildQuiz(
        headlinesWithSource: List<String>,
        language: AppLanguage
    ): Pair<String, List<GeneratedQuizQuestion>> {
        val schema = Schema.obj(
            properties = mapOf(
                "dailySummary" to Schema.string(description = "Concise bulleted daily news briefing strictly based on provided headlines"),
                "questions" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "question" to Schema.string(),
                            "options" to Schema.array(items = Schema.string()),
                            "correctIndex" to Schema.integer(),
                            "explanation" to Schema.string()
                        )
                    )
                )
            )
        )
        val prompt = """
            Based ONLY on these verified real headlines (do NOT invent any facts outside them):
            ${headlinesWithSource.take(12).joinToString("\n")}

            1. Write a crisp daily briefing summarizing the key exam-relevant takeaways.
            2. Create 4 Current Affairs MCQs grounded in these headlines for UPSC/SSC/HSSC CET students.
            ${languageInstruction(language)}
        """.trimIndent()

        val jsonStr = generateTextWithFallback(prompt, schema)
        val root = JSONObject(jsonStr)
        val summary = root.getString("dailySummary")
        val arr = root.getJSONArray("questions")
        val questions = (0 until arr.length()).map { idx ->
            val qObj = arr.getJSONObject(idx)
            val optsArr = qObj.getJSONArray("options")
            val opts = (0 until optsArr.length()).map { optsArr.getString(it) }
            GeneratedQuizQuestion(
                question = qObj.getString("question"),
                options = if (opts.size >= 4) opts.take(4) else opts + List(4 - opts.size) { "Option ${it + 1}" },
                correctIndex = qObj.optInt("correctIndex", 0).coerceIn(0, 3),
                explanation = qObj.getString("explanation")
            )
        }
        return summary to questions
    }

    fun startInterviewChat(examOrRole: String, language: AppLanguage): Chat {
        val intro = if (language == AppLanguage.HINDI) {
            "नमस्ते! मैं ANRIT STUDY साक्षात्कार पैनल हूँ। आज हम $examOrRole के लिए आपका मॉक इंटरव्यू करेंगे। पहले अपना संक्षिप्त परिचय दें।"
        } else {
            "Welcome to the ANRIT STUDY Mock Interview Board for $examOrRole. Please introduce yourself briefly, and after each of your answers I will give crisp feedback and ask the next panel question."
        }
        return fastModel.startChat(
            history = listOf(
                content("user") {
                    text("Act as a supportive but realistic Indian interview panelist for $examOrRole. ${languageInstruction(language)} Ask one question at a time, rate the previous answer out of 10 with 2 improvement tips, then ask the next question.")
                },
                content("model") { text(intro) }
            )
        )
    }

    suspend fun generatePodcastScript(topic: String, language: AppLanguage): List<PodcastSegment> {
        val schema = Schema.obj(
            properties = mapOf(
                "segments" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "speaker" to Schema.string(description = "Aarav or Diya"),
                            "line" to Schema.string(description = "Short spoken line 1-3 sentences")
                        )
                    )
                )
            )
        )
        val prompt = """
            Create an engaging 6-turn 2-host educational audio podcast script between Aarav and Diya explaining "$topic" for students.
            ${languageInstruction(language)}
            Keep each line natural for Text-to-Speech (no markdown symbols or asterisks).
        """.trimIndent()
        val jsonStr = generateTextWithFallback(prompt, schema)
        val root = JSONObject(jsonStr)
        val arr = root.getJSONArray("segments")
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            PodcastSegment(
                speaker = obj.optString("speaker", if (i % 2 == 0) "Aarav" else "Diya"),
                line = obj.getString("line")
            )
        }
    }

    suspend fun generateResume(
        fullName: String,
        education: String,
        targetRole: String,
        skills: String,
        achievements: String,
        language: AppLanguage
    ): String {
        val prompt = """
            Create a clean, ATS-friendly modern resume for:
            Name: $fullName
            Target Role / Exam Profile: $targetRole
            Education: $education
            Skills: $skills
            Projects / Achievements: $achievements
            ${languageInstruction(language)}
            Format neatly with clear section headings (Career Objective, Education, Key Skills, Achievements & Projects, Declaration).
        """.trimIndent()
        return generateTextWithFallback(prompt)
    }

    suspend fun runCodingLab(
        progLang: String,
        codeOrPrompt: String,
        mode: String,
        language: AppLanguage
    ): String {
        val prompt = """
            You are the AI Coding Lab mentor inside ANRIT STUDY.
            Programming Language: $progLang
            Mode: $mode (Explain / Debug / Solve / Practice Challenge)
            Input:
            $codeOrPrompt
            ${languageInstruction(language)}
            Provide clean working code, line-by-line logic explanation, time/space complexity, and 1 mini practice exercise.
        """.trimIndent()
        return generateTextWithFallback(prompt)
    }

    suspend fun generateMemoryNotes(topicOrText: String, language: AppLanguage): MemoryNotesBundle {
        val schema = Schema.obj(
            properties = mapOf(
                "mnemonics" to Schema.string(description = "Clever memory tricks and acronyms"),
                "flashcards" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "front" to Schema.string(description = "Question or term"),
                            "back" to Schema.string(description = "Concise answer")
                        )
                    )
                ),
                "mindMap" to Schema.string(description = "Structured indented branch summary"),
                "revisionTable" to Schema.string(description = "Compact Key Term -> Quick Fact comparison lines")
            )
        )
        val prompt = """
            Convert this study topic or notes into high-retention AI Memory Notes:
            "$topicOrText"
            ${languageInstruction(language)}
            Include catchy mnemonics, 5 flashcards, a text mind-map, and a quick revision sheet.
        """.trimIndent()

        val jsonStr = generateTextWithFallback(prompt, schema)
        val root = JSONObject(jsonStr)
        val fcArr = root.getJSONArray("flashcards")
        val flashcards = (0 until fcArr.length()).map { i ->
            val o = fcArr.getJSONObject(i)
            o.getString("front") to o.getString("back")
        }
        return MemoryNotesBundle(
            mnemonics = root.getString("mnemonics"),
            flashcards = flashcards,
            mindMap = root.getString("mindMap"),
            revisionTable = root.getString("revisionTable")
        )
    }
}
