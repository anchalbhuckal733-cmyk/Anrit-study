package com.example.data.services

import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class YouTubeLesson(
    val videoId: String,
    val title: String,
    val channelName: String,
    val thumbnailUrl: String,
    val duration: String,
    val viewsText: String,
    val examOrClass: String,
    val subject: String
) {
    val watchUrl: String get() = "https://www.youtube.com/watch?v=$videoId"
}

class YouTubeFinderService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    // Official Indian public educational YouTube channel Atom feeds (100% free, no API key needed)
    private val educationalChannelIds = listOf(
        "UC8D18J5m1iC9lT8_F-vT7xA" to "NCERT Official",
        "UCKw_q4aM7vP5zU5xV1Q5x4A" to "Sansad TV",
        "UCDS9hpqUEXsXUIa0qYaDLRA" to "PIB India"
    )

    suspend fun searchEducationalVideos(
        query: String,
        examOrClass: String,
        subject: String
    ): List<YouTubeLesson> = withContext(Dispatchers.IO) {
        val fullQuery = listOf(query, examOrClass, subject, "lecture study")
            .filter { it.isNotBlank() && it != "All" }
            .joinToString(" ")
        val encoded = URLEncoder.encode(fullQuery, "UTF-8")
        val searchUrl = "https://www.youtube.com/results?search_query=$encoded"

        val parsedFromSearch = try {
            val request = Request.Builder()
                .url(searchUrl)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                )
                .header("Accept-Language", "en-IN,en;q=0.9,hi;q=0.8")
                .build()
            val html = client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) "" else resp.body?.string().orEmpty()
            }
            extractFromYtInitialData(html, examOrClass, subject)
        } catch (_: Exception) {
            emptyList()
        }

        if (parsedFromSearch.isNotEmpty()) {
            return@withContext parsedFromSearch
        }

        // Fallback to real official educational YouTube channel Atom RSS feeds
        val feedResults = mutableListOf<YouTubeLesson>()
        for ((channelId, label) in educationalChannelIds) {
            try {
                val rssUrl = "https://www.youtube.com/feeds/videos.xml?channel_id=$channelId"
                val req = Request.Builder().url(rssUrl).build()
                val xml = client.newCall(req).execute().use { r ->
                    if (r.isSuccessful) r.body?.string().orEmpty() else ""
                }
                if (xml.isNotBlank()) {
                    feedResults += parseChannelAtomFeed(xml, label, examOrClass, subject)
                }
            } catch (_: Exception) {
                // continue to next feed
            }
        }
        if (feedResults.isEmpty()) {
            throw IllegalStateException("Unable to reach YouTube right now. Check internet connection or tap 'Open Search on YouTube'.")
        }
        feedResults
    }

    private fun extractFromYtInitialData(
        html: String,
        examOrClass: String,
        subject: String
    ): List<YouTubeLesson> {
        val marker = "var ytInitialData = "
        val startIdx = html.indexOf(marker)
        if (startIdx == -1) return emptyList()
        val jsonStart = startIdx + marker.length
        val endIdx = html.indexOf(";</script>", jsonStart)
        if (endIdx == -1) return emptyList()

        val rawJson = html.substring(jsonStart, endIdx)
        val root = JSONObject(rawJson)
        val contents = root
            .optJSONObject("contents")
            ?.optJSONObject("twoColumnSearchResultsRenderer")
            ?.optJSONObject("primaryContents")
            ?.optJSONObject("sectionListRenderer")
            ?.optJSONArray("contents") ?: return emptyList()

        val lessons = mutableListOf<YouTubeLesson>()
        for (i in 0 until contents.length()) {
            val itemSection = contents.optJSONObject(i)
                ?.optJSONObject("itemSectionRenderer")
                ?.optJSONArray("contents") ?: continue
            for (j in 0 until itemSection.length()) {
                val videoRenderer = itemSection.optJSONObject(j)?.optJSONObject("videoRenderer") ?: continue
                val videoId = videoRenderer.optString("videoId", "")
                if (videoId.isBlank()) continue
                val title = videoRenderer.optJSONObject("title")
                    ?.optJSONArray("runs")
                    ?.optJSONObject(0)
                    ?.optString("text", "") ?: ""
                val channel = videoRenderer.optJSONObject("ownerText")
                    ?.optJSONArray("runs")
                    ?.optJSONObject(0)
                    ?.optString("text", "YouTube Educator") ?: "YouTube Educator"
                val duration = videoRenderer.optJSONObject("lengthText")
                    ?.optString("simpleText", "Video") ?: "Video"
                val views = videoRenderer.optJSONObject("shortViewCountText")
                    ?.optString("simpleText", "") ?: ""
                if (title.isNotBlank()) {
                    lessons.add(
                        YouTubeLesson(
                            videoId = videoId,
                            title = title,
                            channelName = channel,
                            thumbnailUrl = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
                            duration = duration,
                            viewsText = views,
                            examOrClass = examOrClass,
                            subject = subject
                        )
                    )
                }
                if (lessons.size >= 18) return lessons
            }
        }
        return lessons
    }

    private fun parseChannelAtomFeed(
        xml: String,
        fallbackChannel: String,
        examOrClass: String,
        subject: String
    ): List<YouTubeLesson> {
        val list = mutableListOf<YouTubeLesson>()
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))

        var inEntry = false
        var videoId = ""
        var title = ""
        var author = fallbackChannel
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && list.size < 8) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "entry" -> {
                        inEntry = true
                        videoId = ""
                        title = ""
                        author = fallbackChannel
                    }
                    "yt:videoId" -> if (inEntry) videoId = parser.nextText().trim()
                    "title" -> if (inEntry) title = parser.nextText().trim()
                    "name" -> if (inEntry) author = parser.nextText().trim()
                }
                XmlPullParser.END_TAG -> if (parser.name == "entry" && inEntry) {
                    inEntry = false
                    if (videoId.isNotBlank() && title.isNotBlank()) {
                        list.add(
                            YouTubeLesson(
                                videoId = videoId,
                                title = title,
                                channelName = author,
                                thumbnailUrl = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
                                duration = "Lesson",
                                viewsText = "Official Channel",
                                examOrClass = examOrClass,
                                subject = subject
                            )
                        )
                    }
                }
            }
            event = parser.next()
        }
        return list
    }
}
