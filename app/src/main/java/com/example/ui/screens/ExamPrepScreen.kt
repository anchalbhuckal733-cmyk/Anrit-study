package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.data.content.ExamPrepRepository
import com.example.data.content.GovExam
import com.example.data.remote.FsPracticeQuestion
import com.example.data.remote.FsStudyMaterial
import com.example.data.services.GeneratedQuizQuestion
import com.example.ui.components.AnritScreenHeader
import com.example.ui.components.GlassCard3D
import com.example.ui.components.GlowingActionButton
import com.example.ui.components.NeonBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.CoralError
import com.example.ui.theme.CosmosSurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VividViolet

private data class ExamCategoryMeta(
    val icon: ImageVector,
    val accent: Color,
    val summaryEn: String,
    val summaryHi: String
)

private fun metaForExam(exam: GovExam): ExamCategoryMeta = when (exam) {
    GovExam.SSC -> ExamCategoryMeta(
        icon = Icons.Default.WorkspacePremium,
        accent = NeonCyan,
        summaryEn = "Quant, Reasoning, English & GS for CGL / CHSL / GD",
        summaryHi = "CGL / CHSL / GD हेतु गणित, रीजनिंग, अंग्रेज़ी व सामान्य अध्ययन"
    )
    GovExam.HSSC_CET -> ExamCategoryMeta(
        icon = Icons.Default.AccountBalance,
        accent = ElectricPurple,
        summaryEn = "25% Haryana GK + Computer, Maths, Hindi & English",
        summaryHi = "25% हरियाणा GK, कंप्यूटर, गणित, हिंदी व अंग्रेज़ी"
    )
    GovExam.BANKING -> ExamCategoryMeta(
        icon = Icons.Default.CurrencyRupee,
        accent = EmeraldSuccess,
        summaryEn = "RBI Awareness, Banking Terms, DI, Puzzles & English",
        summaryHi = "RBI बैंकिंग ज्ञान, पज़ल्स, DI व अंग्रेज़ी अभ्यास"
    )
    GovExam.RAILWAY -> ExamCategoryMeta(
        icon = Icons.Default.Train,
        accent = AmberGold,
        summaryEn = "General Science (Physics/Chem/Bio), Maths & Static GK",
        summaryHi = "सामान्य विज्ञान, गणित व स्टैटिक GK (NTPC / ग्रुप D)"
    )
    GovExam.HARYANA_POLICE -> ExamCategoryMeta(
        icon = Icons.Default.LocalPolice,
        accent = ElectricBlue,
        summaryEn = "Policing, BNS Laws, Agriculture, Animal Husbandry & HR GK",
        summaryHi = "पुलिस प्रशासन, BNS कानून, कृषि, पशुपालन व हरियाणा GK"
    )
    GovExam.UPSC -> ExamCategoryMeta(
        icon = Icons.Default.Gavel,
        accent = VividViolet,
        summaryEn = "Polity, Modern History, Economy, Geography & Current Affairs",
        summaryHi = "राजव्यवस्था, आधुनिक इतिहास, अर्थव्यवस्था व करंट अफेयर्स"
    )
}

@Composable
fun ExamPrepScreen(
    language: AppLanguage,
    cloudMaterials: List<FsStudyMaterial>,
    cloudQuestions: List<FsPracticeQuestion>,
    aiQuestions: List<GeneratedQuizQuestion>,
    aiLoading: Boolean,
    aiError: String?,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onGenerateAiMock: (String, String) -> Unit,
    onRecordAttempt: (Boolean) -> Unit,
    onBookmarkNote: (String, String, String) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    var selectedExam by remember { mutableStateOf(GovExam.SSC) }
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Study Notes, 1 = PYQs & Mock, 2 = AI Mock Test
    var mockSection by remember { mutableStateOf("Full Syllabus Mix") }
    val selectedOptions = remember { mutableStateMapOf<String, Int>() }

    val builtInNotes = remember(selectedExam) {
        ExamPrepRepository.freeNotes.filter { it.exam == selectedExam }
    }
    val extraAdminNotes = remember(selectedExam, cloudMaterials) {
        cloudMaterials.filter { it.examOrClass.equals(selectedExam.tag, ignoreCase = true) }
    }
    val builtInQuestions = remember(selectedExam) {
        ExamPrepRepository.practiceQuestions.filter { it.exam == selectedExam }
    }
    val extraAdminQuestions = remember(selectedExam, cloudQuestions) {
        cloudQuestions.filter { it.exam.equals(selectedExam.tag, ignoreCase = true) }
    }

    val totalPyqs = builtInQuestions.size + extraAdminQuestions.size
    val answeredPyqs = builtInQuestions.count { selectedOptions.containsKey(it.id) } +
        extraAdminQuestions.count { selectedOptions.containsKey("fs_${it.id}") }
    val correctPyqs = builtInQuestions.count { selectedOptions[it.id] == it.correctIndex } +
        extraAdminQuestions.count { selectedOptions["fs_${it.id}"] == it.correctIndex.toInt() }

    val aiAnsweredCount = aiQuestions.indices.count { idx ->
        selectedOptions.containsKey("ai_${selectedExam.name}_$idx")
    }
    val aiCorrectCount = aiQuestions.indices.count { idx ->
        selectedOptions["ai_${selectedExam.name}_$idx"] == aiQuestions[idx].correctIndex
    }

    val examMeta = metaForExam(selectedExam)
    val sections = listOf("Full Syllabus Mix", "Maths / Quant", "Reasoning", "General Awareness", "English / Hindi")

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = if (isHi) "सरकारी परीक्षा तैयारी" else "Gov Exam Preparation",
            subtitle = if (isHi) "SSC, HSSC CET, बैंकिंग, रेलवे, पुलिस व UPSC" else "SSC, HSSC CET, Banking, Railway, Police & UPSC",
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        // Categorized Exam Selector Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GovExam.entries.forEach { exam ->
                val meta = metaForExam(exam)
                val selected = selectedExam == exam
                FilterChip(
                    selected = selected,
                    onClick = { selectedExam = exam },
                    leadingIcon = {
                        Icon(
                            imageVector = meta.icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (selected) meta.accent else MistSlate
                        )
                    },
                    label = { Text(exam.tag) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = meta.accent.copy(alpha = 0.22f),
                        selectedLabelColor = StarlightWhite
                    ),
                    modifier = Modifier.testTag("exam_chip_${exam.name.lowercase()}")
                )
            }
        }

        TabRow(
            selectedTabIndex = activeTab,
            containerColor = CosmosSurface.copy(alpha = 0.78f),
            contentColor = NeonCyan
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                icon = { Icon(Icons.Default.MenuBook, null, modifier = Modifier.size(18.dp)) },
                text = { Text(if (isHi) "स्टडी नोट्स" else "Study Notes") }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                icon = { Icon(Icons.Default.Quiz, null, modifier = Modifier.size(18.dp)) },
                text = { Text(if (isHi) "PYQ व क्विज़" else "PYQs & Quiz") }
            )
            Tab(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                icon = { Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(18.dp)) },
                text = { Text(if (isHi) "AI मॉक टेस्ट" else "AI Mock Test") }
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Selected Exam Category Overview Banner
            item {
                GlassCard3D(accentColor = examMeta.accent) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = examMeta.icon,
                                contentDescription = selectedExam.titleEn,
                                tint = examMeta.accent,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = if (isHi) selectedExam.titleHi else selectedExam.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StarlightWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isHi) examMeta.summaryHi else examMeta.summaryEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistSlate
                                )
                            }
                        }
                        NeonBadge(
                            text = "${builtInNotes.size + extraAdminNotes.size}N • ${totalPyqs}Q",
                            color = examMeta.accent
                        )
                    }
                }
            }

            if (activeTab == 0) {
                items(builtInNotes, key = { it.id }) { note ->
                    val title = if (isHi) note.titleHi else note.titleEn
                    val body = if (isHi) note.bodyHi else note.bodyEn
                    GlassCard3D(accentColor = examMeta.accent) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NeonBadge(text = "${note.exam.tag} • ${note.subject}", color = examMeta.accent)
                            IconButton(
                                onClick = { onBookmarkNote(title, "${note.exam.tag} Free Note", body) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.BookmarkAdd, "Bookmark note", tint = ElectricPurple)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(title, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                        Spacer(Modifier.height(8.dp))
                        Text(body, style = MaterialTheme.typography.bodyMedium, color = StarlightWhite.copy(alpha = 0.9f))
                    }
                }
                items(extraAdminNotes, key = { it.id }) { note ->
                    GlassCard3D(accentColor = EmeraldSuccess) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NeonBadge(text = "ADMIN CURATED • ${note.subject}", color = EmeraldSuccess)
                            IconButton(
                                onClick = { onBookmarkNote(note.title, note.examOrClass, note.content) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.BookmarkAdd, "Bookmark note", tint = NeonCyan)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(note.title, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                        Spacer(Modifier.height(8.dp))
                        Text(note.content, style = MaterialTheme.typography.bodyMedium, color = StarlightWhite.copy(alpha = 0.9f))
                    }
                }
            } else if (activeTab == 1) {
                if (totalPyqs > 0) {
                    item {
                        GlassCard3D(accentColor = AuroraTeal) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isHi) "अभ्यास स्कोर: $correctPyqs / $answeredPyqs हल"
                                    else "Practice Score: $correctPyqs / $answeredPyqs answered",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StarlightWhite
                                )
                                if (answeredPyqs > 0) {
                                    OutlinedButton(
                                        onClick = {
                                            builtInQuestions.forEach { selectedOptions.remove(it.id) }
                                            extraAdminQuestions.forEach { selectedOptions.remove("fs_${it.id}") }
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.Refresh, null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (isHi) "रीसेट" else "Reset", color = StarlightWhite)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { answeredPyqs.toFloat() / totalPyqs.coerceAtLeast(1).toFloat() },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = AuroraTeal,
                                trackColor = CosmosSurface
                            )
                        }
                    }
                }
                items(builtInQuestions, key = { it.id }) { q ->
                    val chosen = selectedOptions[q.id]
                    val qText = if (isHi) q.questionHi else q.questionEn
                    val opts = if (isHi) q.optionsHi else q.optionsEn
                    val exp = if (isHi) q.explanationHi else q.explanationEn
                    QuizQuestionCard(
                        badge = q.pyqLabel ?: q.subject,
                        question = qText,
                        options = opts,
                        correctIndex = q.correctIndex,
                        selectedIndex = chosen,
                        explanation = exp,
                        onSelect = { idx ->
                            if (chosen == null) {
                                selectedOptions[q.id] = idx
                                onRecordAttempt(idx == q.correctIndex)
                            }
                        }
                    )
                }
                items(extraAdminQuestions, key = { it.id }) { q ->
                    val chosen = selectedOptions["fs_${q.id}"]
                    QuizQuestionCard(
                        badge = q.pyqYear ?: "Admin Question • ${q.subject}",
                        question = q.question,
                        options = q.options,
                        correctIndex = q.correctIndex.toInt(),
                        selectedIndex = chosen,
                        explanation = q.explanation,
                        onSelect = { idx ->
                            if (chosen == null) {
                                selectedOptions["fs_${q.id}"] = idx
                                onRecordAttempt(idx == q.correctIndex.toInt())
                            }
                        }
                    )
                }
            } else {
                item {
                    GlassCard3D(accentColor = ElectricPurple) {
                        Text(
                            text = if (isHi) "${selectedExam.titleHi} के लिए AI मॉक टेस्ट बनाएँ"
                            else "Generate Fresh AI Mock Test for ${selectedExam.titleEn}",
                            style = MaterialTheme.typography.titleMedium,
                            color = StarlightWhite
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (isHi) "अनुभाग चुनें:" else "Select Section:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MistSlate
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            sections.forEach { sec ->
                                FilterChip(
                                    selected = mockSection == sec,
                                    onClick = { mockSection = sec },
                                    label = { Text(sec) }
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        GlowingActionButton(
                            text = if (aiLoading) (if (isHi) "प्रश्न बन रहे हैं..." else "Generating Mock Test...")
                            else (if (isHi) "5 नए प्रश्न बनाएँ" else "Generate 5 Mock Questions"),
                            icon = Icons.Default.AutoAwesome,
                            enabled = !aiLoading,
                            onClick = {
                                aiQuestions.indices.forEach { idx ->
                                    selectedOptions.remove("ai_${selectedExam.name}_$idx")
                                }
                                onGenerateAiMock(selectedExam.titleEn, mockSection)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generate_exam_mock_btn")
                        )
                        if (aiLoading) {
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(Modifier.size(20.dp), color = NeonCyan, strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(if (isHi) "Gemini AI प्रश्न तैयार कर रहा है..." else "Preparing syllabus-accurate MCQs...", color = MistSlate)
                            }
                        }
                        aiError?.let {
                            Spacer(Modifier.height(8.dp))
                            Text(it, color = CoralError, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                if (aiQuestions.isNotEmpty()) {
                    item {
                        GlassCard3D(accentColor = EmeraldSuccess) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isHi) "मॉक टेस्ट स्कोर: $aiCorrectCount / ${aiQuestions.size}"
                                    else "Mock Test Score: $aiCorrectCount / ${aiQuestions.size}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StarlightWhite
                                )
                                NeonBadge(
                                    text = "$aiAnsweredCount/${aiQuestions.size} ${if (isHi) "हल" else "Done"}",
                                    color = EmeraldSuccess
                                )
                            }
                        }
                    }
                }
                items(aiQuestions.indices.toList()) { idx ->
                    val q = aiQuestions[idx]
                    val key = "ai_${selectedExam.name}_$idx"
                    val chosen = selectedOptions[key]
                    QuizQuestionCard(
                        badge = "${selectedExam.tag} • $mockSection #${idx + 1}",
                        question = q.question,
                        options = q.options,
                        correctIndex = q.correctIndex,
                        selectedIndex = chosen,
                        explanation = q.explanation,
                        onSelect = { optIdx ->
                            if (chosen == null) {
                                selectedOptions[key] = optIdx
                                onRecordAttempt(optIdx == q.correctIndex)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun QuizQuestionCard(
    badge: String,
    question: String,
    options: List<String>,
    correctIndex: Int,
    selectedIndex: Int?,
    explanation: String,
    onSelect: (Int) -> Unit
) {
    GlassCard3D(accentColor = ElectricPurple) {
        NeonBadge(text = badge, color = AmberGold)
        Spacer(Modifier.height(8.dp))
        Text(text = question, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
        Spacer(Modifier.height(10.dp))
        options.forEachIndexed { idx, option ->
            val isSelected = selectedIndex == idx
            val isCorrect = idx == correctIndex
            val borderColor = when {
                selectedIndex == null -> NeonCyan.copy(alpha = 0.25f)
                isCorrect -> EmeraldSuccess
                isSelected -> CoralError
                else -> MistSlate.copy(alpha = 0.2f)
            }
            val bgColor = when {
                selectedIndex != null && isCorrect -> EmeraldSuccess.copy(alpha = 0.16f)
                selectedIndex != null && isSelected -> CoralError.copy(alpha = 0.16f)
                else -> CosmosSurface.copy(alpha = 0.65f)
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .minimumInteractiveComponentSize()
                    .clickable(enabled = selectedIndex == null) { onSelect(idx) },
                shape = RoundedCornerShape(12.dp),
                color = bgColor,
                border = BorderStroke(1.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${('A' + idx)}. $option",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarlightWhite,
                        modifier = Modifier.weight(1f)
                    )
                    if (selectedIndex != null && isCorrect) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        if (selectedIndex != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = NeonCyan
            )
        }
    }
}
