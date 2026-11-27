package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppLanguage
import com.example.data.local.AnritDatabase
import com.example.data.local.MemoryNoteEntity
import com.example.data.services.AnritAiService
import com.example.data.services.FreeStudySearchService
import com.example.data.services.GeneratedQuizQuestion
import com.example.data.services.MemoryNotesBundle
import com.example.data.services.PodcastSegment
import com.google.firebase.ai.Chat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ChatTurn(val isUser: Boolean, val text: String)

sealed interface LabUiState<out T> {
    data object Idle : LabUiState<Nothing>
    data object Loading : LabUiState<Nothing>
    data class Success<T>(val data: T) : LabUiState<T>
    data class Error(val message: String) : LabUiState<Nothing>
}

class AiLabsViewModel(application: Application) : AndroidViewModel(application) {
    private val aiService = AnritAiService()
    private val freeSearchService = FreeStudySearchService()
    private val dao = AnritDatabase.getInstance(application).anritDao()

    val savedMemoryNotes: StateFlow<List<MemoryNoteEntity>> = dao.observeMemoryNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 1. AI Interview Practice
    private var interviewChat: Chat? = null
    private val _interviewTurns = MutableStateFlow<List<ChatTurn>>(emptyList())
    val interviewTurns: StateFlow<List<ChatTurn>> = _interviewTurns.asStateFlow()
    private val _interviewLoading = MutableStateFlow(false)
    val interviewLoading: StateFlow<Boolean> = _interviewLoading.asStateFlow()
    private val _interviewError = MutableStateFlow<String?>(null)
    val interviewError: StateFlow<String?> = _interviewError.asStateFlow()

    fun startInterview(examOrRole: String, language: AppLanguage) {
        _interviewError.value = null
        interviewChat = aiService.startInterviewChat(examOrRole, language)
        val greeting = if (language == AppLanguage.HINDI) {
            "नमस्ते! मैं ANRIT STUDY साक्षात्कार पैनल हूँ ($examOrRole)। कृपया अपना संक्षिप्त परिचय और अपनी तैयारी की प्रेरणा बताएँ।"
        } else {
            "Welcome to the ANRIT STUDY Mock Interview Panel ($examOrRole). Please introduce yourself and share what motivates you for this goal."
        }
        _interviewTurns.value = listOf(ChatTurn(isUser = false, text = greeting))
    }

    fun sendInterviewReply(answer: String) {
        val chat = interviewChat ?: return
        if (answer.isBlank()) return
        _interviewTurns.value = _interviewTurns.value + ChatTurn(isUser = true, text = answer)
        viewModelScope.launch {
            _interviewLoading.value = true
            _interviewError.value = null
            try {
                val resp = withTimeout(60_000L) { chat.sendMessage(answer) }
                val reply = resp.text?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("Empty panel response.")
                _interviewTurns.value = _interviewTurns.value + ChatTurn(isUser = false, text = reply)
            } catch (e: TimeoutCancellationException) {
                _interviewError.value = "Interview panel timed out. Please resend."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AiLabsVM", "Interview error", e)
                _interviewError.value = e.localizedMessage ?: "Interview error occurred."
            } finally {
                _interviewLoading.value = false
            }
        }
    }

    // 2. AI Quiz Battle
    private val _battleQuestions = MutableStateFlow<LabUiState<List<GeneratedQuizQuestion>>>(LabUiState.Idle)
    val battleQuestions: StateFlow<LabUiState<List<GeneratedQuizQuestion>>> = _battleQuestions.asStateFlow()

    fun startQuizBattle(subject: String, language: AppLanguage) {
        viewModelScope.launch {
            _battleQuestions.value = LabUiState.Loading
            try {
                val qs = aiService.generateStructuredQuiz("Competitive Quiz Battle", subject, language, 5)
                _battleQuestions.value = LabUiState.Success(qs)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AiLabsVM", "AI Quiz battle busy, using Unlimited Free Quiz Bank", e)
                val fallback = freeSearchService.fetchUnlimitedQuizQuestions(subject, language, 5)
                if (fallback.isNotEmpty()) {
                    _battleQuestions.value = LabUiState.Success(fallback)
                } else {
                    _battleQuestions.value = LabUiState.Error("Unable to load quiz questions. Please check your internet connection.")
                }
            }
        }
    }

    // 3. AI Podcast
    private val _podcastState = MutableStateFlow<LabUiState<List<PodcastSegment>>>(LabUiState.Idle)
    val podcastState: StateFlow<LabUiState<List<PodcastSegment>>> = _podcastState.asStateFlow()

    fun generatePodcast(topic: String, language: AppLanguage) {
        if (topic.isBlank()) return
        viewModelScope.launch {
            _podcastState.value = LabUiState.Loading
            try {
                val segments = aiService.generatePodcastScript(topic, language)
                _podcastState.value = LabUiState.Success(segments)
            } catch (e: TimeoutCancellationException) {
                _podcastState.value = LabUiState.Error("Podcast generation timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AiLabsVM", "Podcast error", e)
                _podcastState.value = LabUiState.Error(e.localizedMessage ?: "Failed to generate podcast.")
            }
        }
    }

    // 4. AI Resume Maker
    private val _resumeState = MutableStateFlow<LabUiState<String>>(LabUiState.Idle)
    val resumeState: StateFlow<LabUiState<String>> = _resumeState.asStateFlow()

    fun buildResume(
        name: String,
        education: String,
        targetRole: String,
        skills: String,
        achievements: String,
        language: AppLanguage
    ) {
        viewModelScope.launch {
            _resumeState.value = LabUiState.Loading
            try {
                val out = aiService.generateResume(name, education, targetRole, skills, achievements, language)
                _resumeState.value = LabUiState.Success(out)
            } catch (e: TimeoutCancellationException) {
                _resumeState.value = LabUiState.Error("Resume generation timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AiLabsVM", "Resume error", e)
                _resumeState.value = LabUiState.Error(e.localizedMessage ?: "Failed to build resume.")
            }
        }
    }

    // 5. AI Coding Lab
    private val _codingState = MutableStateFlow<LabUiState<String>>(LabUiState.Idle)
    val codingState: StateFlow<LabUiState<String>> = _codingState.asStateFlow()

    fun runCodingLab(progLang: String, codeOrPrompt: String, mode: String, language: AppLanguage) {
        if (codeOrPrompt.isBlank()) return
        viewModelScope.launch {
            _codingState.value = LabUiState.Loading
            try {
                val out = aiService.runCodingLab(progLang, codeOrPrompt, mode, language)
                _codingState.value = LabUiState.Success(out)
            } catch (e: TimeoutCancellationException) {
                _codingState.value = LabUiState.Error("Coding Lab timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AiLabsVM", "Coding Lab error", e)
                _codingState.value = LabUiState.Error(e.localizedMessage ?: "Coding Lab failed.")
            }
        }
    }

    // 6. AI Memory Notes
    private val _memoryState = MutableStateFlow<LabUiState<MemoryNotesBundle>>(LabUiState.Idle)
    val memoryState: StateFlow<LabUiState<MemoryNotesBundle>> = _memoryState.asStateFlow()

    fun generateMemoryNotes(topic: String, language: AppLanguage) {
        if (topic.isBlank()) return
        viewModelScope.launch {
            _memoryState.value = LabUiState.Loading
            try {
                val bundle = aiService.generateMemoryNotes(topic, language)
                _memoryState.value = LabUiState.Success(bundle)
                val fcJson = JSONArray().apply {
                    bundle.flashcards.forEach { (f, b) ->
                        put(JSONObject().apply { put("f", f); put("b", b) })
                    }
                }.toString()
                dao.insertMemoryNote(
                    MemoryNoteEntity(
                        id = UUID.randomUUID().toString().take(16),
                        topic = topic.take(120),
                        language = language.code,
                        mnemonics = bundle.mnemonics,
                        flashcardsJson = fcJson,
                        mindMap = bundle.mindMap,
                        revisionTable = bundle.revisionTable
                    )
                )
            } catch (e: TimeoutCancellationException) {
                _memoryState.value = LabUiState.Error("Memory Notes timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AiLabsVM", "Memory notes error", e)
                _memoryState.value = LabUiState.Error(e.localizedMessage ?: "Failed to generate memory notes.")
            }
        }
    }

    fun deleteMemoryNote(id: String) {
        viewModelScope.launch { dao.deleteMemoryNote(id) }
    }
}
