package com.example.data.services

import android.util.Xml
import com.example.core.AppLanguage
import com.example.data.local.CachedNewsEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

enum class NewsCategory(val key: String, val labelEn: String, val labelHi: String) {
    BREAKING("Breaking News", "Breaking News", "ताज़ा खबरें"),
    INDIA("India News", "India", "भारत"),
    HARYANA("Haryana News", "Haryana", "हरियाणा"),
    WORLD("World News", "World", "विश्व"),
    EDUCATION("Education News", "Education", "शिक्षा"),
    TECH("Technology News", "Technology", "तकनीक"),
    SCIENCE("Science News", "Science", "विज्ञान"),
    SPORTS("Sports News", "Sports", "खेल"),
    SCHEMES("Government Schemes", "Gov Schemes", "सरकारी योजनाएँ"),
    CURRENT_AFFAIRS("Daily Current Affairs", "Current Affairs", "दैनिक समसामयिकी")
}

class NewsRssService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val verifiedOutlets = setOf(
        "press information bureau", "pib", "dd news", "all india radio", "newsonair",
        "the hindu", "indian express", "the indian express", "hindustan times",
        "times of india", "the times of india", "ndtv", "pti", "ani", "bbc", "reuters",
        "tribune", "the tribune", "amar ujala", "dainik jagran", "dainik bhaskar",
        "aaj tak", "abp", "zee news", "livehindustan", "navbharat times", "mint",
        "business standard", "economic times"
    )

    private fun feedUrlFor(category: NewsCategory, language: AppLanguage): String {
        val isHi = language == AppLanguage.HINDI
        val suffix = if (isHi) "hl=hi&gl=IN&ceid=IN:hi" else "hl=en-IN&gl=IN&ceid=IN:en"
        return when (category) {
            NewsCategory.BREAKING -> "https://news.google.com/rss?$suffix"
            NewsCategory.INDIA -> "https://news.google.com/rss/headlines/section/topic/NATION?$suffix"
            NewsCategory.HARYANA -> if (isHi) {
                "https://news.google.com/rss/search?q=%E0%A4%B9%E0%A4%B0%E0%A4%BF%E0%A4%AF%E0%A4%BE%E0%A4%A3%E0%A4%BE+%E0%A4%B8%E0%A4%AE%E0%A4%BE%E0%A4%9A%E0%A4%BE%E0%A4%B0&$suffix"
            } else {
                "https://news.google.com/rss/search?q=Haryana+news&$suffix"
            }
            NewsCategory.WORLD -> "https://news.google.com/rss/headlines/section/topic/WORLD?$suffix"
            NewsCategory.EDUCATION -> if (isHi) {
                "https://news.google.com/rss/search?q=%E0%A4%B6%E0%A4%BF%E0%A4%95%E0%A5%8D%E0%A4%B7%E0%A4%BE+%E0%A4%AA%E0%A4%B0%E0%A5%80%E0%A4%95%E0%A5%8D%E0%A4%B7%E0%A4%BE+UPSC+SSC&$suffix"
            } else {
                "https://news.google.com/rss/search?q=India+education+exams+UPSC+SSC&$suffix"
            }
            NewsCategory.TECH -> "https://news.google.com/rss/headlines/section/topic/TECHNOLOGY?$suffix"
            NewsCategory.SCIENCE -> "https://news.google.com/rss/headlines/section/topic/SCIENCE?$suffix"
            NewsCategory.SPORTS -> "https://news.google.com/rss/headlines/section/topic/SPORTS?$suffix"
            NewsCategory.SCHEMES -> if (isHi) {
                "https://news.google.com/rss/search?q=%E0%A4%B8%E0%A4%B0%E0%A4%95%E0%A4%BE%E0%A4%B0%E0%A5%80+%E0%A4%AF%E0%A5%8B%E0%A4%9C%E0%A4%A8%E0%A4%BE+%E0%A4%AD%E0%A4%BE%E0%A4%B0%E0%A4%A4&$suffix"
            } else {
                "https://news.google.com/rss/search?q=Government+of+India+scheme+yojana+PIB&$suffix"
            }
            NewsCategory.CURRENT_AFFAIRS -> if (isHi) {
                "https://news.google.com/rss/search?q=%E0%A4%A6%E0%A5%88%E0%A4%A8%E0%A4%BF%E0%A4%95+%E0%A4%B8%E0%A4%AE%E0%A4%B8%E0%A4%BE%E0%A4%AE%E0%A4%AF%E0%A4%BF%E0%A4%95%E0%A5%80+India&$suffix"
            } else {
                "https://news.google.com/rss/search?q=India+current+affairs+PIB+policy&$suffix"
            }
        }
    }

    suspend fun fetchLiveNews(
        category: NewsCategory,
        language: AppLanguage
    ): List<CachedNewsEntity> = withContext(Dispatchers.IO) {
        val url = feedUrlFor(category, language)
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) ANRIT-STUDY/1.0")
            .build()

        val xmlText = client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("News feed HTTP ${response.code}")
            }
            response.body?.string() ?: throw IllegalStateException("Empty news feed body")
        }

        parseRssXml(xmlText, category, language)
    }

    private fun parseRssXml(
        xmlText: String,
        category: NewsCategory,
        language: AppLanguage
    ): List<CachedNewsEntity> {
        val items = mutableListOf<CachedNewsEntity>()
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xmlText))

        var insideItem = false
        var title = ""
        var link = ""
        var pubDateRaw = ""
        var sourceName = ""

        val rfcFmt = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.ENGLISH)
        val istZone = TimeZone.getTimeZone("Asia/Kolkata")
        val dateOut = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).apply { timeZone = istZone }
        val timeOut = SimpleDateFormat("hh:mm a 'IST'", Locale.ENGLISH).apply { timeZone = istZone }

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && items.size < 25) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (parser.name.lowercase(Locale.ROOT)) {
                        "item" -> {
                            insideItem = true
                            title = ""
                            link = ""
                            pubDateRaw = ""
                            sourceName = ""
                        }
                        "title" -> if (insideItem) title = parser.nextText().trim()
                        "link" -> if (insideItem) link = parser.nextText().trim()
                        "pubdate" -> if (insideItem) pubDateRaw = parser.nextText().trim()
                        "source" -> if (insideItem) sourceName = parser.nextText().trim()
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.equals("item", ignoreCase = true) && insideItem) {
                        insideItem = false
                        if (title.isNotBlank() && link.isNotBlank()) {
                            val cleanSource = sourceName.ifBlank {
                                title.substringAfterLast(" - ", "").take(60).ifBlank { "Verified News Source" }
                            }
                            val cleanTitle = if (title.endsWith(" - $cleanSource")) {
                                title.removeSuffix(" - $cleanSource").trim()
                            } else {
                                title
                            }
                            val epoch = try {
                                rfcFmt.parse(pubDateRaw)?.time ?: System.currentTimeMillis()
                            } catch (_: Exception) {
                                System.currentTimeMillis()
                            }
                            val dateObj = Date(epoch)
                            val isRecent = (System.currentTimeMillis() - epoch) <= 6 * 3600 * 1000L
                            val lowerSrc = cleanSource.lowercase(Locale.ROOT)
                            val isTrusted = verifiedOutlets.any { lowerSrc.contains(it) }
                            val isBreaking = (category == NewsCategory.BREAKING && isRecent) || (isRecent && isTrusted)

                            items.add(
                                CachedNewsEntity(
                                    id = "${category.key}_${language.code}_${link.hashCode()}",
                                    category = category.key,
                                    language = language.code,
                                    title = cleanTitle,
                                    sourceName = cleanSource,
                                    sourceUrl = link,
                                    pubDateFormatted = dateOut.format(dateObj),
                                    pubTimeFormatted = timeOut.format(dateObj),
                                    publishedEpoch = epoch,
                                    breaking = isBreaking,
                                    summary = ""
                                )
                            )
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return items
    }
}
