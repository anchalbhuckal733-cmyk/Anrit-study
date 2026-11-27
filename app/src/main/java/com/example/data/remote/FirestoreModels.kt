package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FsBookmark(
    @DocumentId val id: String = "",
    val type: String = "AI_ANSWER",
    val title: String = "",
    val subtitle: String = "",
    val content: String = "",
    val sourceUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsPlannerTask(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val examTag: String = "",
    val targetMinutes: Long = 30L,
    val done: Boolean = false,
    val scheduledDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsUserProgress(
    @DocumentId val id: String = "",
    val xp: Long = 0L,
    val streakDays: Long = 1L,
    val questionsSolved: Long = 0L,
    val correctAnswers: Long = 0L,
    val mockTestsCompleted: Long = 0L,
    val lastActiveDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsFeedback(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val category: String = "GENERAL",
    val message: String = "",
    val status: String = "open",
    val adminReply: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsCuratedNews(
    @DocumentId val id: String = "",
    val title: String = "",
    val summary: String = "",
    val category: String = "Breaking News",
    val language: String = "BOTH",
    val sourceName: String = "",
    val sourceUrl: String = "",
    val breaking: Boolean = false,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsStudyMaterial(
    @DocumentId val id: String = "",
    val title: String = "",
    val examOrClass: String = "",
    val subject: String = "",
    val language: String = "BOTH",
    val content: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsPracticeQuestion(
    @DocumentId val id: String = "",
    val exam: String = "",
    val subject: String = "",
    val language: String = "EN",
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val pyqYear: String? = null,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsYouTubeResource(
    @DocumentId val id: String = "",
    val title: String = "",
    val channelName: String = "",
    val videoId: String = "",
    val examOrClass: String = "",
    val subject: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsAppNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val tag: String = "General",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsAppConfig(
    @DocumentId val id: String = "",
    val announcementBanner: String = "",
    val dailyQuote: String = "",
    val creatorMessage: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
