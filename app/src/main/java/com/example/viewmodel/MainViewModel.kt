package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppLanguage
import com.example.core.AppPreferences
import com.example.core.NotificationHelper
import com.example.core.authStateFlow
import com.example.core.isVerifiedAdmin
import com.example.data.local.AnritDatabase
import com.example.data.local.BookmarkEntity
import com.example.data.local.CachedNewsEntity
import com.example.data.local.LocalFeedbackEntity
import com.example.data.local.PlannerTaskEntity
import com.example.data.local.StudyCacheEntity
import com.example.data.local.UserProgressEntity
import com.example.data.remote.FirestoreRepository
import com.example.data.remote.FsAppConfig
import com.example.data.remote.FsAppNotification
import com.example.data.remote.FsCuratedNews
import com.example.data.remote.FsFeedback
import com.example.data.remote.FsPracticeQuestion
import com.example.data.remote.FsStudyMaterial
import com.example.data.remote.FsYouTubeResource
import com.example.data.services.AnritAiService
import com.example.data.services.FreeStudySearchService
import com.example.data.services.GeneratedQuizQuestion
import com.example.data.services.NewsCategory
import com.example.data.services.NewsRssService
import com.example.data.services.YouTubeFinderService
import com.example.data.services.YouTubeLesson
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface AiAnswerState {
    data object Idle : AiAnswerState
    data object Loading : AiAnswerState
    data class Streaming(val text: String) : AiAnswerState
    data class Success(val text: String) : AiAnswerState
    data class Error(val message: String) : AiAnswerState
}

data class StudyChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val hasImage: Boolean = false,
    val gradeSubject: String = "",
    val isError: Boolean = false
)

sealed interface NewsLoadState {
    data object Loading : NewsLoadState
    data class Success(val articles: List<CachedNewsEntity>) : NewsLoadState
    data class Error(val message: String, val cached: List<CachedNewsEntity>) : NewsLoadState
}

sealed interface NewsAiState {
    data object Idle : NewsAiState
    data object Loading : NewsAiState
    data class Ready(val summary: String, val quiz: List<GeneratedQuizQuestion>) : NewsAiState
    data class Error(val message: String) : NewsAiState
}

sealed interface YouTubeState {
    data object Idle : YouTubeState
    data object Loading : YouTubeState
    data class Success(val lessons: List<YouTubeLesson>) : YouTubeState
    data class Error(val message: String) : YouTubeState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = AppPreferences(application)
    private val dao = AnritDatabase.getInstance(application).anritDao()
    private val aiService = AnritAiService()
    private val freeSearchService = FreeStudySearchService()
    private val newsRssService = NewsRssService()
    private val youTubeService = YouTubeFinderService()
    private val firestoreRepo = FirestoreRepository(application)

    val language: StateFlow<AppLanguage> = prefs.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.ENGLISH)

    val dailyNotificationsEnabled: StateFlow<Boolean> = prefs.dailyNotificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val studentName: StateFlow<String> = prefs.studentNameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Student")

    val currentUser: StateFlow<FirebaseUser?> = Firebase.auth.authStateFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Firebase.auth.currentUser)

    val bookmarks: StateFlow<List<BookmarkEntity>> = dao.observeBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val plannerTasks: StateFlow<List<PlannerTaskEntity>> = dao.observePlannerTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val progress: StateFlow<UserProgressEntity?> = dao.observeProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val localFeedback: StateFlow<List<LocalFeedbackEntity>> = dao.observeLocalFeedback()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Study Assistant
    private val _studyAnswerState = MutableStateFlow<AiAnswerState>(AiAnswerState.Idle)
    val studyAnswerState: StateFlow<AiAnswerState> = _studyAnswerState.asStateFlow()

    private val _studyMessages = MutableStateFlow<List<StudyChatMessage>>(emptyList())
    val studyMessages: StateFlow<List<StudyChatMessage>> = _studyMessages.asStateFlow()

    // Live News
    private val _selectedNewsCategory = MutableStateFlow(NewsCategory.BREAKING)
    val selectedNewsCategory: StateFlow<NewsCategory> = _selectedNewsCategory.asStateFlow()

    private val _newsState = MutableStateFlow<NewsLoadState>(NewsLoadState.Loading)
    val newsState: StateFlow<NewsLoadState> = _newsState.asStateFlow()

    private val _newsAiState = MutableStateFlow<NewsAiState>(NewsAiState.Idle)
    val newsAiState: StateFlow<NewsAiState> = _newsAiState.asStateFlow()

    // YouTube Finder
    private val _youTubeState = MutableStateFlow<YouTubeState>(YouTubeState.Idle)
    val youTubeState: StateFlow<YouTubeState> = _youTubeState.asStateFlow()

    // AI Exam Quiz Generator
    private val _aiQuizState = MutableStateFlow<List<GeneratedQuizQuestion>>(emptyList())
    val aiQuizState: StateFlow<List<GeneratedQuizQuestion>> = _aiQuizState.asStateFlow()
    private val _aiQuizLoading = MutableStateFlow(false)
    val aiQuizLoading: StateFlow<Boolean> = _aiQuizLoading.asStateFlow()
    private val _aiQuizError = MutableStateFlow<String?>(null)
    val aiQuizError: StateFlow<String?> = _aiQuizError.asStateFlow()

    // Cloud synced collections (ONLY populated when currentUser != null)
    private val _cloudMaterials = MutableStateFlow<List<FsStudyMaterial>>(emptyList())
    val cloudMaterials: StateFlow<List<FsStudyMaterial>> = _cloudMaterials.asStateFlow()

    private val _cloudQuestions = MutableStateFlow<List<FsPracticeQuestion>>(emptyList())
    val cloudQuestions: StateFlow<List<FsPracticeQuestion>> = _cloudQuestions.asStateFlow()

    private val _cloudYouTube = MutableStateFlow<List<FsYouTubeResource>>(emptyList())
    val cloudYouTube: StateFlow<List<FsYouTubeResource>> = _cloudYouTube.asStateFlow()

    private val _cloudNotifications = MutableStateFlow<List<FsAppNotification>>(emptyList())
    val cloudNotifications: StateFlow<List<FsAppNotification>> = _cloudNotifications.asStateFlow()

    private val _cloudCuratedNews = MutableStateFlow<List<FsCuratedNews>>(emptyList())
    val cloudCuratedNews: StateFlow<List<FsCuratedNews>> = _cloudCuratedNews.asStateFlow()

    private val _cloudConfig = MutableStateFlow<FsAppConfig?>(null)
    val cloudConfig: StateFlow<FsAppConfig?> = _cloudConfig.asStateFlow()

    private val _cloudFeedbackList = MutableStateFlow<List<FsFeedback>>(emptyList())
    val cloudFeedbackList: StateFlow<List<FsFeedback>> = _cloudFeedbackList.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private var cloudSyncJobs: List<Job> = emptyList()
    private var lastObservedUid: String? = null

    init {
        ensureInitialProgress()
        observeAuthForCloudSync()
        refreshNews(NewsCategory.BREAKING)
        searchYouTube("HSSC CET SSC NCERT", "All", "All")
    }

    private fun todayString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())

    private fun ensureInitialProgress() {
        viewModelScope.launch {
            val current = dao.getProgressOnce()
            val today = todayString()
            if (current == null) {
                dao.upsertProgress(
                    UserProgressEntity(
                        id = 1,
                        xp = 50,
                        streakDays = 1,
                        questionsSolved = 0,
                        correctAnswers = 0,
                        mockTestsCompleted = 0,
                        lastActiveDate = today
                    )
                )
            } else if (current.lastActiveDate != today) {
                val updated = current.copy(
                    streakDays = current.streakDays + 1,
                    lastActiveDate = today
                )
                dao.upsertProgress(updated)
            }
        }
    }

    private fun observeAuthForCloudSync() {
        viewModelScope.launch {
            currentUser.collect { user ->
                val uid = user?.uid
                if (uid == lastObservedUid) return@collect
                lastObservedUid = uid
                cloudSyncJobs.forEach { it.cancel() }
                cloudSyncJobs = emptyList()

                if (uid.isNullOrBlank()) {
                    _cloudMaterials.value = emptyList()
                    _cloudQuestions.value = emptyList()
                    _cloudYouTube.value = emptyList()
                    _cloudNotifications.value = emptyList()
                    _cloudCuratedNews.value = emptyList()
                    _cloudConfig.value = null
                    _cloudFeedbackList.value = emptyList()
                } else {
                    val isAdmin = user.isVerifiedAdmin()
                    val jobs = mutableListOf<Job>()
                    jobs += launch {
                        firestoreRepo.observePublishedMaterials(uid)
                            .catch { e -> if (e is CancellationException) throw e }
                            .collect { _cloudMaterials.value = it }
                    }
                    jobs += launch {
                        firestoreRepo.observePublishedQuestions(uid)
                            .catch { e -> if (e is CancellationException) throw e }
                            .collect { _cloudQuestions.value = it }
                    }
                    jobs += launch {
                        firestoreRepo.observePublishedYouTube(uid)
                            .catch { e -> if (e is CancellationException) throw e }
                            .collect { _cloudYouTube.value = it }
                    }
                    jobs += launch {
                        firestoreRepo.observePublishedNotifications(uid)
                            .catch { e -> if (e is CancellationException) throw e }
                            .collect { _cloudNotifications.value = it }
                    }
                    jobs += launch {
                        firestoreRepo.observePublishedCuratedNews(uid)
                            .catch { e -> if (e is CancellationException) throw e }
                            .collect { _cloudCuratedNews.value = it }
                    }
                    jobs += launch {
                        firestoreRepo.observeAppConfig(uid)
                            .catch { e -> if (e is CancellationException) throw e }
                            .collect { _cloudConfig.value = it.firstOrNull() }
                    }
                    jobs += launch {
                        val fbFlow = if (isAdmin) {
                            firestoreRepo.observeAllFeedbackAdmin()
                        } else {
                            firestoreRepo.observeMyFeedback(uid)
                        }
                        fbFlow
                            .catch { e -> if (e is CancellationException) throw e }
                            .collect { _cloudFeedbackList.value = it }
                    }
                    // Pull cloud bookmarks into local Room cache so signed-in user gets seamless access
                    jobs += launch {
                        firestoreRepo.observeUserBookmarks(uid)
                            .catch { e -> if (e is CancellationException) throw e }
                            .collect { cloudBms ->
                                cloudBms.forEach { bm ->
                                    dao.insertBookmark(
                                        BookmarkEntity(
                                            id = bm.id,
                                            type = bm.type,
                                            title = bm.title,
                                            subtitle = bm.subtitle,
                                            content = bm.content,
                                            sourceUrl = bm.sourceUrl,
                                            createdAtMillis = bm.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                                        )
                                    )
                                }
                            }
                    }
                    cloudSyncJobs = jobs
                }
            }
        }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (language.value == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
            prefs.setLanguage(next)
            refreshNews(_selectedNewsCategory.value)
        }
    }

    fun setDailyNotifications(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setDailyNotifications(enabled)
            if (enabled) {
                NotificationHelper.postStudyNotification(
                    getApplication(),
                    "ANRIT STUDY Daily Alerts Active",
                    "You will receive daily verified current affairs and study streak reminders."
                )
            }
        }
    }

    fun updateStudentName(name: String) {
        viewModelScope.launch { prefs.setStudentName(name) }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    private var studyJob: Job? = null

    fun clearStudyChat() {
        studyJob?.cancel()
        _studyMessages.value = emptyList()
        _studyAnswerState.value = AiAnswerState.Idle
    }

    // --- Free Study Assistant (AI + Local Cache + Unlimited Open Knowledge Fallback) ---
    fun askStudyAssistant(
        question: String,
        imageBitmap: Bitmap?,
        gradeLevel: String,
        subject: String,
        fastMode: Boolean = true,
        unlimitedSearchOnly: Boolean = false
    ) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isBlank() && imageBitmap == null) return

        val userBubble = StudyChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = cleanQuestion.ifBlank { if (language.value == AppLanguage.HINDI) "फ़ोटो प्रश्न हल करें" else "Solve attached image" },
            hasImage = imageBitmap != null,
            gradeSubject = "$gradeLevel • $subject"
        )
        _studyMessages.value = _studyMessages.value + userBubble

        studyJob?.cancel()
        studyJob = viewModelScope.launch {
            _studyAnswerState.value = AiAnswerState.Loading
            val lang = language.value
            val cacheKey = "${lang.code}|$gradeLevel|$subject|${cleanQuestion.lowercase()}".take(220)

            // 1. Direct Unlimited Open Knowledge mode (0 AI quota used, completely unlimited!)
            if (unlimitedSearchOnly && imageBitmap == null) {
                val cached = dao.getCachedStudyAnswer("wiki|$cacheKey")
                val answer = cached?.answerText ?: freeSearchService.searchUnlimitedKnowledge(cleanQuestion, subject, lang).also {
                    dao.upsertCachedStudyAnswer(StudyCacheEntity("wiki|$cacheKey", it))
                }
                _studyAnswerState.value = AiAnswerState.Success(answer)
                _studyMessages.value = _studyMessages.value + StudyChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = answer,
                    gradeSubject = if (lang == AppLanguage.HINDI) "निःशुल्क असीमित ज्ञान" else "Unlimited Free Search"
                )
                recordStudyXp(10)
                return@launch
            }

            // 2. Instant zero-quota Room cache check for repeated text questions
            if (imageBitmap == null && !cleanQuestion.startsWith("Regarding (")) {
                val cached = dao.getCachedStudyAnswer(cacheKey)
                if (cached != null) {
                    _studyAnswerState.value = AiAnswerState.Success(cached.answerText)
                    _studyMessages.value = _studyMessages.value + StudyChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = cached.answerText,
                        gradeSubject = "$gradeLevel • $subject (Cached)"
                    )
                    return@launch
                }
            }

            var finalOutput = ""
            try {
                aiService.askStudyAssistantStream(
                    question = cleanQuestion,
                    imageBitmap = imageBitmap,
                    gradeLevel = gradeLevel,
                    subject = subject,
                    language = lang,
                    fastMode = fastMode
                ).collect { text ->
                    finalOutput = text
                    _studyAnswerState.value = AiAnswerState.Streaming(text)
                }
                if (finalOutput.isBlank()) {
                    throw IllegalStateException("Empty AI response.")
                }
                if (imageBitmap == null && !cleanQuestion.startsWith("Regarding (")) {
                    dao.upsertCachedStudyAnswer(StudyCacheEntity(cacheKey, finalOutput))
                }
                _studyAnswerState.value = AiAnswerState.Success(finalOutput)
                _studyMessages.value = _studyMessages.value + StudyChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = finalOutput,
                    gradeSubject = "$gradeLevel • $subject"
                )
                recordStudyXp(15)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainVM", "Cloud AI unavailable, falling back to Unlimited Free Search", e)
                if (imageBitmap == null) {
                    val openResult = freeSearchService.searchUnlimitedKnowledge(cleanQuestion, subject, lang)
                    val notice = if (lang == AppLanguage.HINDI) {
                        "ℹ️ Google Cloud AI फ्री-टियर की दैनिक सीमा अभी पूरी हो गई है (Google द्वारा निर्धारित सीमा)। नीचे निःशुल्क व असीमित Wikipedia + ANRIT पुस्तकालय का उत्तर दिया गया है:\n\n$openResult"
                    } else {
                        "ℹ️ Google Cloud AI Free-Tier limit/demand reached (enforced by Google). Showing Unlimited Free Search from Wikipedia & ANRIT Library:\n\n$openResult"
                    }
                    _studyAnswerState.value = AiAnswerState.Success(notice)
                    _studyMessages.value = _studyMessages.value + StudyChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = notice,
                        gradeSubject = if (lang == AppLanguage.HINDI) "निःशुल्क असीमित खोज" else "Unlimited Free Search"
                    )
                    recordStudyXp(10)
                } else {
                    val msg = if (lang == AppLanguage.HINDI) {
                        "Google Cloud AI फ्री-टियर सीमा या नेटवर्क व्यस्तता के कारण फ़ोटो विश्लेषण अभी उपलब्ध नहीं है। टेक्स्ट प्रश्न लिखकर Unlimited Free Search का उपयोग करें।"
                    } else {
                        "Image AI is temporarily limited by Google's Free-Tier quota or high demand. Type your question text to use Unlimited Free Search anytime."
                    }
                    _studyAnswerState.value = AiAnswerState.Error(msg)
                    _studyMessages.value = _studyMessages.value + StudyChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = msg,
                        isError = true
                    )
                }
            }
        }
    }

    // --- Live News ---
    fun selectNewsCategory(category: NewsCategory) {
        _selectedNewsCategory.value = category
        _newsAiState.value = NewsAiState.Idle
        refreshNews(category)
    }

    fun refreshNews(category: NewsCategory = _selectedNewsCategory.value) {
        viewModelScope.launch {
            _newsState.value = NewsLoadState.Loading
            val lang = language.value
            val cachedJob = launch {
                dao.observeCachedNews(category.key, lang.code).collect { cached ->
                    if (_newsState.value is NewsLoadState.Loading && cached.isNotEmpty()) {
                        _newsState.value = NewsLoadState.Success(cached)
                    }
                }
            }
            try {
                val fresh = newsRssService.fetchLiveNews(category, lang)
                cachedJob.cancel()
                if (fresh.isNotEmpty()) {
                    dao.clearNewsForCategory(category.key, lang.code)
                    dao.insertNewsBatch(fresh)
                    _newsState.value = NewsLoadState.Success(fresh)
                } else {
                    _newsState.value = NewsLoadState.Error("No live articles returned for this category.", emptyList())
                }
            } catch (e: CancellationException) {
                cachedJob.cancel()
                throw e
            } catch (e: Exception) {
                cachedJob.cancel()
                Log.e("MainVM", "News RSS fetch failed", e)
                _newsState.value = NewsLoadState.Error(
                    e.localizedMessage ?: "Unable to fetch live news. Check internet connection.",
                    emptyList()
                )
            }
        }
    }

    fun generateDailyNewsSummaryAndQuiz(articles: List<CachedNewsEntity>) {
        if (articles.isEmpty()) return
        viewModelScope.launch {
            _newsAiState.value = NewsAiState.Loading
            try {
                val lines = articles.take(12).map { "${it.title} (Source: ${it.sourceName}, ${it.pubDateFormatted})" }
                val (summary, quiz) = aiService.summarizeNewsAndBuildQuiz(lines, language.value)
                _newsAiState.value = NewsAiState.Ready(summary, quiz)
                recordStudyXp(20)
            } catch (e: TimeoutCancellationException) {
                _newsAiState.value = NewsAiState.Error("News summary timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainVM", "News AI error", e)
                _newsAiState.value = NewsAiState.Error(e.localizedMessage ?: "Failed to generate AI news summary.")
            }
        }
    }

    // --- YouTube Finder ---
    fun searchYouTube(query: String, examOrClass: String, subject: String) {
        viewModelScope.launch {
            _youTubeState.value = YouTubeState.Loading
            try {
                val results = youTubeService.searchEducationalVideos(query, examOrClass, subject)
                _youTubeState.value = YouTubeState.Success(results)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainVM", "YouTube search failed", e)
                _youTubeState.value = YouTubeState.Error(e.localizedMessage ?: "Unable to fetch YouTube lessons.")
            }
        }
    }

    // --- AI Quiz Generator for Exam Prep & Daily Practice (with Unlimited Free Quiz Fallback) ---
    fun generateAiPracticeQuiz(examOrTopic: String, subject: String, count: Int = 5) {
        viewModelScope.launch {
            _aiQuizLoading.value = true
            _aiQuizError.value = null
            try {
                val list = aiService.generateStructuredQuiz(examOrTopic, subject, language.value, count)
                _aiQuizState.value = list
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainVM", "AI Quiz unavailable, loading Free Unlimited Quiz Bank", e)
                val fallback = freeSearchService.fetchUnlimitedQuizQuestions("$examOrTopic $subject", language.value, count)
                if (fallback.isNotEmpty()) {
                    _aiQuizState.value = fallback
                    _statusBanner.value = if (language.value == AppLanguage.HINDI) {
                        "निःशुल्क असीमित क्विज़ बैंक लोड किया गया।"
                    } else {
                        "Loaded from Free Unlimited Quiz Bank (Google AI Free-Tier busy)."
                    }
                } else {
                    _aiQuizError.value = "Unable to generate quiz right now. Check connection and retry."
                }
            } finally {
                _aiQuizLoading.value = false
            }
        }
    }

    // --- Progress & Streak ---
    fun recordQuestionAttempt(isCorrect: Boolean, isMockTestComplete: Boolean = false) {
        viewModelScope.launch {
            val current = dao.getProgressOnce() ?: UserProgressEntity(lastActiveDate = todayString())
            val updated = current.copy(
                xp = current.xp + (if (isCorrect) 15 else 5) + (if (isMockTestComplete) 40 else 0),
                questionsSolved = current.questionsSolved + 1,
                correctAnswers = current.correctAnswers + (if (isCorrect) 1 else 0),
                mockTestsCompleted = current.mockTestsCompleted + (if (isMockTestComplete) 1 else 0),
                lastActiveDate = todayString()
            )
            dao.upsertProgress(updated)
            syncProgressIfSignedIn(updated)
        }
    }

    fun recordStudyXp(deltaXp: Int) {
        viewModelScope.launch {
            val current = dao.getProgressOnce() ?: UserProgressEntity(lastActiveDate = todayString())
            val updated = current.copy(xp = current.xp + deltaXp, lastActiveDate = todayString())
            dao.upsertProgress(updated)
            syncProgressIfSignedIn(updated)
        }
    }

    private suspend fun syncProgressIfSignedIn(p: UserProgressEntity) {
        if (Firebase.auth.currentUser != null) {
            firestoreRepo.syncProgress(
                xp = p.xp,
                streakDays = p.streakDays,
                questionsSolved = p.questionsSolved,
                correctAnswers = p.correctAnswers,
                mockTestsCompleted = p.mockTestsCompleted,
                lastActiveDate = p.lastActiveDate
            )
        }
    }

    // --- Bookmarks ---
    fun toggleBookmark(type: String, title: String, subtitle: String, content: String, sourceUrl: String? = null) {
        viewModelScope.launch {
            val id = "${type}_${title.hashCode().toUInt()}"
            val exists = bookmarks.value.any { it.id == id }
            if (exists) {
                dao.deleteBookmark(id)
                if (Firebase.auth.currentUser != null) firestoreRepo.deleteBookmark(id)
                _statusBanner.value = "Removed from Bookmarks"
            } else {
                val bm = BookmarkEntity(id = id, type = type, title = title, subtitle = subtitle, content = content, sourceUrl = sourceUrl)
                dao.insertBookmark(bm)
                if (Firebase.auth.currentUser != null) {
                    firestoreRepo.upsertBookmark(id, type, title, subtitle, content, sourceUrl)
                }
                _statusBanner.value = "Saved to Bookmarks"
            }
        }
    }

    fun removeBookmark(id: String) {
        viewModelScope.launch {
            dao.deleteBookmark(id)
            if (Firebase.auth.currentUser != null) firestoreRepo.deleteBookmark(id)
        }
    }

    // --- Planner ---
    fun addPlannerTask(title: String, subject: String, examTag: String, minutes: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val task = PlannerTaskEntity(
                id = UUID.randomUUID().toString().replace("-", "").take(16),
                title = title.trim(),
                subject = subject.ifBlank { "General" },
                examTag = examTag.ifBlank { "Daily Goal" },
                targetMinutes = minutes.coerceIn(5, 360),
                done = false,
                scheduledDate = todayString()
            )
            dao.insertPlannerTask(task)
        }
    }

    fun togglePlannerTask(id: String, done: Boolean) {
        viewModelScope.launch {
            dao.updatePlannerDone(id, done)
            if (done) recordStudyXp(10)
        }
    }

    fun deletePlannerTask(id: String) {
        viewModelScope.launch { dao.deletePlannerTask(id) }
    }

    // --- Feedback ---
    fun submitFeedback(category: String, message: String) {
        if (message.isBlank()) return
        viewModelScope.launch {
            val localId = UUID.randomUUID().toString().replace("-", "").take(16)
            val user = Firebase.auth.currentUser
            if (user != null) {
                val res = firestoreRepo.submitFeedback(user.displayName ?: studentName.value, category, message)
                if (res.isSuccess) {
                    dao.insertLocalFeedback(LocalFeedbackEntity(localId, category, message, "synced_to_admin"))
                    _statusBanner.value = "Feedback sent to Anchal Datoli Admin Panel!"
                } else {
                    dao.insertLocalFeedback(LocalFeedbackEntity(localId, category, message, "saved_locally"))
                    _statusBanner.value = "Saved locally (${res.exceptionOrNull()?.localizedMessage ?: "cloud error"})"
                }
            } else {
                dao.insertLocalFeedback(LocalFeedbackEntity(localId, category, message, "saved_locally"))
                _statusBanner.value = "Feedback saved locally. Sign in with Google anytime to sync to Admin."
            }
        }
    }

    // --- Admin Actions ---
    fun adminPublishNews(title: String, summary: String, category: String, lang: String, source: String, url: String, breaking: Boolean) {
        viewModelScope.launch {
            val res = firestoreRepo.publishCuratedNews(title, summary, category, lang, source, url, breaking)
            _statusBanner.value = if (res.isSuccess) "Curated news published!" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun adminPublishMaterial(title: String, examOrClass: String, subject: String, lang: String, content: String) {
        viewModelScope.launch {
            val res = firestoreRepo.publishStudyMaterial(title, examOrClass, subject, lang, content)
            _statusBanner.value = if (res.isSuccess) "Study material published!" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun adminPublishQuestion(exam: String, subject: String, lang: String, question: String, options: List<String>, correctIdx: Int, explanation: String, pyqYear: String) {
        viewModelScope.launch {
            val res = firestoreRepo.publishPracticeQuestion(exam, subject, lang, question, options, correctIdx, explanation, pyqYear.ifBlank { null })
            _statusBanner.value = if (res.isSuccess) "Practice question published!" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun adminPublishYouTube(title: String, channel: String, videoId: String, examOrClass: String, subject: String) {
        viewModelScope.launch {
            val res = firestoreRepo.publishYouTubeResource(title, channel, videoId, examOrClass, subject)
            _statusBanner.value = if (res.isSuccess) "YouTube resource published!" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun adminPublishNotification(title: String, body: String, tag: String) {
        viewModelScope.launch {
            val res = firestoreRepo.publishNotification(title, body, tag)
            if (res.isSuccess) {
                NotificationHelper.postStudyNotification(getApplication(), title, body, 2002)
            }
            _statusBanner.value = if (res.isSuccess) "Notification published!" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun adminUpdateConfig(banner: String, quote: String, creatorMsg: String) {
        viewModelScope.launch {
            val res = firestoreRepo.updateAppConfig(banner, quote, creatorMsg)
            _statusBanner.value = if (res.isSuccess) "App content updated!" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun adminResolveFeedback(id: String, status: String, reply: String) {
        viewModelScope.launch {
            val res = firestoreRepo.resolveFeedbackAdmin(id, status, reply)
            _statusBanner.value = if (res.isSuccess) "Feedback updated!" else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun adminDeleteDoc(collection: String, docId: String) {
        viewModelScope.launch {
            val res = firestoreRepo.deleteDocument(collection, docId)
            _statusBanner.value = if (res.isSuccess) "Deleted item." else "Error: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }
}
