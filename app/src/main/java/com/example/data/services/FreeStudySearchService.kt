package com.example.data.services

import androidx.core.text.HtmlCompat
import com.example.core.AppLanguage
import com.example.data.content.ExamPrepRepository
import com.example.data.content.IndiaHaryanaMapData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class FreeStudySearchService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    suspend fun searchUnlimitedKnowledge(
        query: String,
        subject: String,
        language: AppLanguage
    ): String = withContext(Dispatchers.IO) {
        val clean = query.trim()
        val isHi = language == AppLanguage.HINDI

        // 1. Search built-in ANRIT STUDY library first (Haryana, SSC, HSSC CET, Banking, Railway, UPSC, Maps)
        val localHits = buildLocalStudyMatches(clean, isHi)

        // 2. Query 100% free, unlimited Wikipedia API (Hindi or English)
        val wikiResult = fetchWikipediaSummary(clean, isHi)
            ?: if (isHi) fetchWikipediaSummary(clean, false) else null

        buildString {
            if (wikiResult != null) {
                appendLine("📘 ${wikiResult.title}")
                appendLine()
                appendLine(wikiResult.extract)
                appendLine()
                appendLine("🔗 ${if (isHi) "स्रोत (निःशुल्क खुला ज्ञान):" else "Source (Free Open Knowledge):"} ${wikiResult.url}")
            }
            if (localHits.isNotEmpty()) {
                if (isNotEmpty()) {
                    appendLine()
                    appendLine("— — —")
                }
                appendLine(if (isHi) "📚 ANRIT STUDY पुस्तकालय से संबंधित नोट्स:" else "📚 Related Notes from ANRIT STUDY Library:")
                localHits.take(2).forEach { (title, body) ->
                    appendLine()
                    appendLine("• $title")
                    appendLine(body)
                }
            }
            if (isEmpty()) {
                appendLine(
                    if (isHi) {
                        "\"$clean\" ($subject) के लिए सीधा वेब सारांश नहीं मिला, लेकिन आप किसी मुख्य शब्द (जैसे \"Newton's laws\", \"Photosynthesis\", \"Haryana\", \"Fundamental Rights\") से असीमित बार खोज सकते हैं।"
                    } else {
                        "No exact encyclopedia article matched \"$clean\" ($subject). Try a concise topic keyword (for example: \"Newton's laws of motion\", \"Photosynthesis\", \"Fundamental Rights\", or \"Haryana\") for unlimited free results."
                    }
                )
            }
        }.trim()
    }

    suspend fun fetchUnlimitedQuizQuestions(
        subject: String,
        language: AppLanguage,
        count: Int = 5
    ): List<GeneratedQuizQuestion> = withContext(Dispatchers.IO) {
        val isHi = language == AppLanguage.HINDI
        val pool = mutableListOf<GeneratedQuizQuestion>()

        // 1. Pull real curated exam & map questions matching subject
        val subjectLower = subject.lowercase()
        val examMatches = ExamPrepRepository.practiceQuestions.filter { q ->
            subjectLower.contains("mix") ||
                q.subject.lowercase().contains(subjectLower) ||
                subjectLower.contains(q.subject.lowercase()) ||
                q.exam.tag.lowercase().contains(subjectLower) ||
                subjectLower.contains(q.exam.tag.lowercase())
        }
        examMatches.forEach { q ->
            pool += GeneratedQuizQuestion(
                question = if (isHi) q.questionHi else q.questionEn,
                options = if (isHi) q.optionsHi else q.optionsEn,
                correctIndex = q.correctIndex,
                explanation = if (isHi) q.explanationHi else q.explanationEn
            )
        }

        // Include map quizzes for Geography / Haryana GK / India
        if (subjectLower.contains("haryana") || subjectLower.contains("geo") || subjectLower.contains("mix")) {
            IndiaHaryanaMapData.mapQuizzes.forEach { mq ->
                val targetRegion = (IndiaHaryanaMapData.indiaRegions + IndiaHaryanaMapData.haryanaDistricts)
                    .firstOrNull { it.id == mq.targetRegionId }
                if (targetRegion != null) {
                    val distractors = (if (mq.id.startsWith("mq_h")) IndiaHaryanaMapData.haryanaDistricts else IndiaHaryanaMapData.indiaRegions)
                        .filter { it.id != targetRegion.id }
                        .shuffled()
                        .take(3)
                    val allChoices = (listOf(targetRegion) + distractors).shuffled()
                    val correctIdx = allChoices.indexOfFirst { it.id == targetRegion.id }.coerceAtLeast(0)
                    pool += GeneratedQuizQuestion(
                        question = if (isHi) mq.promptHi else mq.promptEn,
                        options = allChoices.map { if (isHi) it.nameHi else it.nameEn },
                        correctIndex = correctIdx,
                        explanation = if (isHi) targetRegion.historyHi else targetRegion.historyEn
                    )
                }
            }
        }

        // 2. Also fetch live unlimited questions from Open Trivia DB (zero key, free open API)
        val liveTrivia = fetchOpenTriviaQuestions(subject, count)
        pool.addAll(liveTrivia)

        // 3. Fallback to all ExamPrepRepository questions if subject filter was narrow
        if (pool.size < count) {
            ExamPrepRepository.practiceQuestions.shuffled().forEach { q ->
                val item = GeneratedQuizQuestion(
                    question = if (isHi) q.questionHi else q.questionEn,
                    options = if (isHi) q.optionsHi else q.optionsEn,
                    correctIndex = q.correctIndex,
                    explanation = if (isHi) q.explanationHi else q.explanationEn
                )
                if (pool.none { it.question == item.question }) {
                    pool += item
                }
            }
        }

        pool.shuffled().take(count)
    }

    private data class WikiSummary(val title: String, val extract: String, val url: String)

    private fun fetchWikipediaSummary(query: String, hindi: Boolean): WikiSummary? {
        if (query.isBlank()) return null
        val host = if (hindi) "hi.wikipedia.org" else "en.wikipedia.org"
        // Clean common conversational prefixes so Wikipedia finds exact concept
        val cleanedTerm = query
            .replace(Regex("(?i)^(explain|what is|define|solve|tell me about|write about|describe)\\s+"), "")
            .replace(Regex("(?i)\\s+(step by step|with daily examples|with examples|briefly|quickly)$"), "")
            .trim()
            .ifBlank { query }

        val encoded = URLEncoder.encode(cleanedTerm, "UTF-8")
        val searchUrl = "https://$host/w/api.php?action=query&list=search&srsearch=$encoded&srlimit=1&format=json"
        val searchJson = getJson(searchUrl) ?: return null
        val results = searchJson.optJSONObject("query")?.optJSONArray("search") ?: return null
        if (results.length() == 0) return null
        val topTitle = results.getJSONObject(0).optString("title").takeIf { it.isNotBlank() } ?: return null

        val encodedTitle = URLEncoder.encode(topTitle, "UTF-8")
        val extractUrl = "https://$host/w/api.php?action=query&prop=extracts|info&inprop=url&exintro=1&explaintext=1&titles=$encodedTitle&format=json"
        val extractJson = getJson(extractUrl) ?: return null
        val pages = extractJson.optJSONObject("query")?.optJSONObject("pages") ?: return null
        val firstKey = pages.keys().asSequence().firstOrNull() ?: return null
        val pageObj = pages.optJSONObject(firstKey) ?: return null
        val extract = pageObj.optString("extract").trim()
        if (extract.isBlank()) return null
        val fullUrl = pageObj.optString("fullurl").ifBlank {
            "https://$host/wiki/${URLEncoder.encode(topTitle.replace(' ', '_'), "UTF-8")}"
        }
        return WikiSummary(topTitle, extract.take(1600), fullUrl)
    }

    private fun fetchOpenTriviaQuestions(subject: String, count: Int): List<GeneratedQuizQuestion> {
        val categoryParam = when {
            subject.contains("Science", ignoreCase = true) -> "&category=17"
            subject.contains("History", ignoreCase = true) -> "&category=23"
            subject.contains("Maths", ignoreCase = true) -> "&category=19"
            subject.contains("Geo", ignoreCase = true) -> "&category=22"
            subject.contains("Computer", ignoreCase = true) -> "&category=18"
            else -> ""
        }
        val url = "https://opentdb.com/api.php?amount=$count$categoryParam&type=multiple"
        val json = getJson(url) ?: return emptyList()
        if (json.optInt("response_code", -1) != 0) return emptyList()
        val arr = json.optJSONArray("results") ?: return emptyList()
        val out = mutableListOf<GeneratedQuizQuestion>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val q = decodeHtml(obj.optString("question"))
            val correct = decodeHtml(obj.optString("correct_answer"))
            val incArr = obj.optJSONArray("incorrect_answers") ?: continue
            val incorrect = (0 until incArr.length()).map { decodeHtml(incArr.optString(it)) }
            val opts = (incorrect + correct).shuffled()
            val idx = opts.indexOf(correct).coerceAtLeast(0)
            out += GeneratedQuizQuestion(
                question = q,
                options = opts,
                correctIndex = idx,
                explanation = "Verified answer: $correct (${decodeHtml(obj.optString("category"))})"
            )
        }
        return out
    }

    private fun buildLocalStudyMatches(query: String, isHi: Boolean): List<Pair<String, String>> {
        val terms = query.lowercase().split(Regex("\\s+")).filter { it.length >= 3 }
        if (terms.isEmpty()) return emptyList()
        val results = mutableListOf<Pair<String, String>>()
        ExamPrepRepository.freeNotes.forEach { note ->
            val haystack = "${note.titleEn} ${note.titleHi} ${note.bodyEn} ${note.subject}".lowercase()
            if (terms.any { haystack.contains(it) }) {
                results += (if (isHi) note.titleHi else note.titleEn) to (if (isHi) note.bodyHi else note.bodyEn)
            }
        }
        (IndiaHaryanaMapData.indiaRegions + IndiaHaryanaMapData.haryanaDistricts).forEach { reg ->
            val haystack = "${reg.nameEn} ${reg.nameHi} ${reg.historyEn} ${reg.geographyEn}".lowercase()
            if (terms.any { haystack.contains(it) }) {
                val title = if (isHi) "${reg.nameHi} (${reg.capitalOrHqHi})" else "${reg.nameEn} (${reg.capitalOrHqEn})"
                val body = if (isHi) "${reg.historyHi}\n${reg.geographyHi}" else "${reg.historyEn}\n${reg.geographyEn}"
                results += title to body
            }
        }
        return results
    }

    private fun getJson(url: String): JSONObject? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "AnritStudyAndroid/1.0 (Free Education App)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string() ?: return null
                JSONObject(body)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeHtml(raw: String): String {
        return HtmlCompat.fromHtml(raw, HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim()
    }
}
