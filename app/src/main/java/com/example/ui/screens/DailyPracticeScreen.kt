package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.data.content.ExamPrepRepository
import com.example.data.services.GeneratedQuizQuestion
import com.example.ui.components.AnritScreenHeader
import com.example.ui.components.GlassCard3D
import com.example.ui.components.GlowingActionButton
import com.example.ui.components.NeonBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralError
import com.example.ui.theme.CosmosSurface
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarlightWhite
import kotlinx.coroutines.delay

@Composable
fun DailyPracticeScreen(
    language: AppLanguage,
    aiQuestions: List<GeneratedQuizQuestion>,
    aiLoading: Boolean,
    aiError: String?,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onGenerateDailySet: (String, String) -> Unit,
    onRecordAttempt: (Boolean, Boolean) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    var activeTab by remember { mutableIntStateOf(0) } // 0=Daily New, 1=Timed Mock Test, 2=PYQs, 3=Weekly & Monthly Revision
    val selectedMap = remember { mutableStateMapOf<String, Int>() }

    // Timed mock test countdown
    var mockRunning by remember { mutableStateOf(false) }
    var secondsRemaining by remember { mutableIntStateOf(180) }
    var mockSubmitted by remember { mutableStateOf(false) }

    LaunchedEffect(mockRunning) {
        while (mockRunning && secondsRemaining > 0) {
            delay(1000L)
            secondsRemaining--
            if (secondsRemaining == 0) {
                mockRunning = false
                mockSubmitted = true
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = if (isHi) "दैनिक अभ्यास व पुनरावृत्ति" else "Daily Practice & Revision",
            subtitle = if (isHi) "नए प्रश्न, मॉक टेस्ट, PYQ और साप्ताहिक/मासिक दोहराव" else "Daily Questions, Mock Tests, PYQs & Revision",
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        TabRow(
            selectedTabIndex = activeTab,
            containerColor = CosmosSurface.copy(alpha = 0.7f),
            contentColor = NeonCyan
        ) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text(if (isHi) "दैनिक प्रश्न" else "Daily") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text(if (isHi) "मॉक टेस्ट" else "Mock") })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("PYQs") })
            Tab(selected = activeTab == 3, onClick = { activeTab = 3 }, text = { Text(if (isHi) "दोहराव" else "Revision") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                0 -> {
                    item {
                        GlassCard3D(accentColor = NeonCyan) {
                            Text(
                                text = if (isHi) "आज के नए AI अभ्यास प्रश्न बनाएँ" else "Generate Today's Fresh Daily Questions",
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite
                            )
                            Spacer(Modifier.height(8.dp))
                            GlowingActionButton(
                                text = if (aiLoading) (if (isHi) "प्रश्न तैयार हो रहे हैं..." else "Generating Daily Set...")
                                else (if (isHi) "दैनिक 5 प्रश्न लाएँ" else "Get 5 Daily Questions"),
                                icon = Icons.Default.AutoAwesome,
                                enabled = !aiLoading,
                                onClick = { onGenerateDailySet("Daily Current Affairs & General Studies", "Mixed Competitive") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("daily_generate_btn")
                            )
                            if (aiLoading) {
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(Modifier.size(18.dp), color = NeonCyan, strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (isHi) "प्रतीक्षा करें..." else "Preparing daily set...", color = MistSlate)
                                }
                            }
                            aiError?.let { Text(it, color = CoralError, modifier = Modifier.padding(top = 6.dp)) }
                        }
                    }
                    items(aiQuestions.indices.toList()) { idx ->
                        val q = aiQuestions[idx]
                        val key = "daily_$idx"
                        val chosen = selectedMap[key]
                        QuizQuestionCard(
                            badge = if (isHi) "दैनिक प्रश्न #${idx + 1}" else "Daily Question #${idx + 1}",
                            question = q.question,
                            options = q.options,
                            correctIndex = q.correctIndex,
                            selectedIndex = chosen,
                            explanation = q.explanation,
                            onSelect = { opt ->
                                if (chosen == null) {
                                    selectedMap[key] = opt
                                    onRecordAttempt(opt == q.correctIndex, false)
                                }
                            }
                        )
                    }
                    if (aiQuestions.isEmpty()) {
                        items(ExamPrepRepository.practiceQuestions.take(4), key = { "fallback_${it.id}" }) { q ->
                            val chosen = selectedMap["df_${q.id}"]
                            QuizQuestionCard(
                                badge = "${q.exam.tag} • Daily Starter",
                                question = if (isHi) q.questionHi else q.questionEn,
                                options = if (isHi) q.optionsHi else q.optionsEn,
                                correctIndex = q.correctIndex,
                                selectedIndex = chosen,
                                explanation = if (isHi) q.explanationHi else q.explanationEn,
                                onSelect = { opt ->
                                    if (chosen == null) {
                                        selectedMap["df_${q.id}"] = opt
                                        onRecordAttempt(opt == q.correctIndex, false)
                                    }
                                }
                            )
                        }
                    }
                }
                1 -> {
                    val mockSet = ExamPrepRepository.practiceQuestions.take(6)
                    item {
                        GlassCard3D(accentColor = AmberGold) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Timer, null, tint = AmberGold)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "${secondsRemaining / 60}:${(secondsRemaining % 60).toString().padStart(2, '0')}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = AmberGold
                                    )
                                }
                                NeonBadge(
                                    text = if (mockSubmitted) (if (isHi) "पूर्ण" else "SUBMITTED") else (if (isHi) "6 प्रश्न • 3 मिनट" else "6 Qs • 3 MIN"),
                                    color = if (mockSubmitted) EmeraldSuccess else NeonCyan
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            GlowingActionButton(
                                text = when {
                                    !mockRunning && !mockSubmitted -> if (isHi) "मॉक टेस्ट शुरू करें" else "Start Timed Mock Test"
                                    mockRunning -> if (isHi) "टेस्ट सबमिट करें" else "Submit Mock Test"
                                    else -> if (isHi) "नया टेस्ट रीसेट करें" else "Reset Mock Test"
                                },
                                onClick = {
                                    when {
                                        !mockRunning && !mockSubmitted -> {
                                            secondsRemaining = 180
                                            mockRunning = true
                                        }
                                        mockRunning -> {
                                            mockRunning = false
                                            mockSubmitted = true
                                            onRecordAttempt(true, true)
                                        }
                                        else -> {
                                            mockSubmitted = false
                                            secondsRemaining = 180
                                            mockSet.forEach { selectedMap.remove("mock_${it.id}") }
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (mockSubmitted) {
                                val score = mockSet.count { selectedMap["mock_${it.id}"] == it.correctIndex }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (isHi) "आपका स्कोर: $score / ${mockSet.size} (+40 XP)" else "Your Mock Score: $score / ${mockSet.size} (+40 XP)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EmeraldSuccess
                                )
                            }
                        }
                    }
                    items(mockSet, key = { "mock_${it.id}" }) { q ->
                        val chosen = selectedMap["mock_${q.id}"]
                        QuizQuestionCard(
                            badge = "${q.exam.tag} Mock",
                            question = if (isHi) q.questionHi else q.questionEn,
                            options = if (isHi) q.optionsHi else q.optionsEn,
                            correctIndex = q.correctIndex,
                            selectedIndex = chosen,
                            explanation = if (isHi) q.explanationHi else q.explanationEn,
                            onSelect = { opt ->
                                if (chosen == null) {
                                    selectedMap["mock_${q.id}"] = opt
                                    onRecordAttempt(opt == q.correctIndex, false)
                                }
                            }
                        )
                    }
                }
                2 -> {
                    items(ExamPrepRepository.practiceQuestions, key = { "pyq_${it.id}" }) { q ->
                        val chosen = selectedMap["pyq_${q.id}"]
                        QuizQuestionCard(
                            badge = q.pyqLabel ?: q.exam.tag,
                            question = if (isHi) q.questionHi else q.questionEn,
                            options = if (isHi) q.optionsHi else q.optionsEn,
                            correctIndex = q.correctIndex,
                            selectedIndex = chosen,
                            explanation = if (isHi) q.explanationHi else q.explanationEn,
                            onSelect = { opt ->
                                if (chosen == null) {
                                    selectedMap["pyq_${q.id}"] = opt
                                    onRecordAttempt(opt == q.correctIndex, false)
                                }
                            }
                        )
                    }
                }
                else -> {
                    item {
                        GlassCard3D(accentColor = NeonCyan) {
                            NeonBadge(text = if (isHi) "साप्ताहिक पुनरावृत्ति (WEEKLY)" else "WEEKLY REVISION CAPSULE", color = NeonCyan)
                            Spacer(Modifier.height(8.dp))
                            val weekly = if (isHi) ExamPrepRepository.weeklyRevisionSummaryHi else ExamPrepRepository.weeklyRevisionSummaryEn
                            weekly.forEach { bullet ->
                                Text("• $bullet", style = MaterialTheme.typography.bodyMedium, color = StarlightWhite, modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                    item {
                        GlassCard3D(accentColor = ElectricPurple) {
                            NeonBadge(text = if (isHi) "मासिक पुनरावृत्ति (MONTHLY)" else "MONTHLY REVISION MASTER", color = ElectricPurple)
                            Spacer(Modifier.height(8.dp))
                            val monthly = if (isHi) ExamPrepRepository.monthlyRevisionSummaryHi else ExamPrepRepository.monthlyRevisionSummaryEn
                            monthly.forEach { bullet ->
                                Text("• $bullet", style = MaterialTheme.typography.bodyMedium, color = StarlightWhite, modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
