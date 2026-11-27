package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppLanguage
import com.example.data.local.MemoryNoteEntity
import com.example.data.services.MemoryNotesBundle
import com.example.ui.components.AnritScreenHeader
import com.example.ui.components.GlassCard3D
import com.example.ui.components.GlowingActionButton
import com.example.ui.components.NeonBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MistSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarlightWhite
import com.example.viewmodel.LabUiState

@Composable
fun AiResumeMakerScreen(
    language: AppLanguage,
    resumeState: LabUiState<String>,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onBuildResume: (String, String, String, String, String) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    val context = LocalContext.current

    var fullName by remember { mutableStateOf("") }
    var education by remember { mutableStateOf("") }
    var targetRole by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }
    var achievements by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = if (isHi) "AI रिज़्यूमे निर्माता" else "AI Resume Maker",
            subtitle = if (isHi) "प्रोफेशनल व ATS-अनुकूल रिज़्यूमे बनाएँ" else "Instant ATS-Ready Student Resume",
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard3D(accentColor = ElectricBlue) {
                    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text(if (isHi) "पूरा नाम" else "Full Name") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = targetRole, onValueChange = { targetRole = it }, label = { Text(if (isHi) "लक्ष्य पद / परीक्षा" else "Target Role / Internship") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = education, onValueChange = { education = it }, label = { Text(if (isHi) "शिक्षा (जैसे B.Tech / B.A. / 12वीं)" else "Education (Degree, College, Year)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text(if (isHi) "कौशल (Skills)" else "Skills (Kotlin, Excel, Communication...)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = achievements, onValueChange = { achievements = it }, label = { Text(if (isHi) "प्रोजेक्ट्स व उपलब्धियाँ" else "Projects & Achievements") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    GlowingActionButton(
                        text = if (isHi) "AI रिज़्यूमे बनाएँ" else "Generate Resume",
                        icon = Icons.Default.Description,
                        enabled = fullName.isNotBlank() && resumeState !is LabUiState.Loading,
                        onClick = { onBuildResume(fullName, education, targetRole, skills, achievements) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            when (resumeState) {
                is LabUiState.Idle -> Unit
                is LabUiState.Loading -> item {
                    GlassCard3D(accentColor = NeonCyan) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = NeonCyan, strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(if (isHi) "रिज़्यूमे तैयार हो रहा है..." else "Formatting ATS resume...", color = StarlightWhite)
                        }
                    }
                }
                is LabUiState.Error -> item { GlassCard3D(accentColor = CoralError) { Text(resumeState.message, color = CoralError) } }
                is LabUiState.Success -> item {
                    GlassCard3D(accentColor = EmeraldSuccess) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NeonBadge(text = "ATS RESUME READY", color = EmeraldSuccess)
                            IconButton(
                                onClick = {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, resumeState.data)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share Resume"))
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Share, "Share resume", tint = NeonCyan)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(resumeState.data, style = MaterialTheme.typography.bodyMedium, color = StarlightWhite)
                    }
                }
            }
        }
    }
}

@Composable
fun AiCodingLabScreen(
    language: AppLanguage,
    codingState: LabUiState<String>,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onRunLab: (String, String, String) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    val langs = listOf("Python", "Kotlin", "Java", "C++", "SQL", "HTML/JS")
    val modes = listOf("Solve & Write Code", "Explain Line-by-Line", "Find & Fix Bugs", "Practice Challenge")
    var selectedLang by remember { mutableStateOf("Python") }
    var selectedMode by remember { mutableStateOf(modes.first()) }
    var codeInput by remember { mutableStateOf("def binary_search(arr, target):\n    # explain and optimize") }

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = if (isHi) "AI कोडिंग लैब" else "AI Coding Lab",
            subtitle = if (isHi) "प्रोग्रामिंग सीखें, डीबग करें और अभ्यास करें" else "Write, Debug & Master Coding Step-by-Step",
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard3D(accentColor = EmeraldSuccess) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        langs.forEach { l ->
                            FilterChip(selected = selectedLang == l, onClick = { selectedLang = l }, label = { Text(l) })
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        modes.forEach { m ->
                            FilterChip(selected = selectedMode == m, onClick = { selectedMode = m }, label = { Text(m) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = { codeInput = it },
                        label = { Text(if (isHi) "कोड या प्रोग्रामिंग प्रश्न लिखें" else "Code snippet or problem prompt") },
                        minLines = 5,
                        textStyle = TextStyle(fontFamily = JetBrainsMonoFont, fontSize = 13.sp, color = StarlightWhite),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    GlowingActionButton(
                        text = if (isHi) "AI कोडिंग लैब चलाएँ" else "Run AI Coding Mentor",
                        icon = Icons.Default.Code,
                        enabled = codeInput.isNotBlank() && codingState !is LabUiState.Loading,
                        onClick = { onRunLab(selectedLang, codeInput, selectedMode) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            when (codingState) {
                is LabUiState.Idle -> Unit
                is LabUiState.Loading -> item {
                    GlassCard3D(accentColor = NeonCyan) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = NeonCyan, strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(if (isHi) "कोड का विश्लेषण हो रहा है..." else "Analyzing code & complexity...", color = StarlightWhite)
                        }
                    }
                }
                is LabUiState.Error -> item { GlassCard3D(accentColor = CoralError) { Text(codingState.message, color = CoralError) } }
                is LabUiState.Success -> item {
                    GlassCard3D(accentColor = NeonCyan) {
                        NeonBadge(text = "$selectedLang • $selectedMode", color = NeonCyan)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = codingState.data,
                            style = TextStyle(fontFamily = JetBrainsMonoFont, fontSize = 12.5.sp, lineHeight = 19.sp),
                            color = StarlightWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AiMemoryNotesScreen(
    language: AppLanguage,
    memoryState: LabUiState<MemoryNotesBundle>,
    savedNotes: List<MemoryNoteEntity>,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onGenerateNotes: (String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    var topicInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = if (isHi) "AI मेमोरी नोट्स" else "AI Memory Notes",
            subtitle = if (isHi) "ट्रिक्स, 3D फ्लैशकार्ड और माइंड मैप" else "Mnemonics, Flip Flashcards & Mind Maps",
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard3D(accentColor = AmberGold) {
                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = { topicInput = it },
                        label = { Text(if (isHi) "अध्याय या विषय लिखें (जैसे Mughal Emperors, Vitamins)" else "Enter topic or paste notes to memorize") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    GlowingActionButton(
                        text = if (isHi) "मेमोरी नोट्स और फ्लैशकार्ड बनाएँ" else "Create Mnemonics & Flashcards",
                        icon = Icons.Default.Psychology,
                        enabled = topicInput.isNotBlank() && memoryState !is LabUiState.Loading,
                        onClick = { onGenerateNotes(topicInput) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            when (memoryState) {
                is LabUiState.Idle -> Unit
                is LabUiState.Loading -> item {
                    GlassCard3D(accentColor = NeonCyan) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = NeonCyan, strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(if (isHi) "मेमोरी ट्रिक्स बन रही हैं..." else "Building mnemonics & flashcards...", color = StarlightWhite)
                        }
                    }
                }
                is LabUiState.Error -> item { GlassCard3D(accentColor = CoralError) { Text(memoryState.message, color = CoralError) } }
                is LabUiState.Success -> {
                    val bundle = memoryState.data
                    item {
                        GlassCard3D(accentColor = EmeraldSuccess) {
                            NeonBadge(text = if (isHi) "मेमोरी ट्रिक (MNEMONICS)" else "MNEMONICS", color = EmeraldSuccess)
                            Spacer(Modifier.height(6.dp))
                            Text(bundle.mnemonics, color = StarlightWhite, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    items(bundle.flashcards) { (front, back) ->
                        FlippableFlashcard(front = front, back = back, isHi = isHi)
                    }
                    item {
                        GlassCard3D(accentColor = ElectricPurple) {
                            NeonBadge(text = if (isHi) "माइंड मैप व त्वरित चार्ट" else "MIND MAP & REVISION TABLE", color = ElectricPurple)
                            Spacer(Modifier.height(6.dp))
                            Text(bundle.mindMap, color = StarlightWhite, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(8.dp))
                            Text(bundle.revisionTable, color = NeonCyan, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            if (savedNotes.isNotEmpty()) {
                item {
                    Text(
                        text = if (isHi) "सहेजे गए मेमोरी नोट्स" else "Saved Memory Vault (${savedNotes.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightWhite
                    )
                }
                items(savedNotes, key = { it.id }) { note ->
                    GlassCard3D(accentColor = NeonCyan) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(note.topic, style = MaterialTheme.typography.titleMedium, color = StarlightWhite, modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = { onDeleteNote(note.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Delete, "Delete memory note", tint = CoralError)
                            }
                        }
                        Text(note.mnemonics, style = MaterialTheme.typography.bodyMedium, color = MistSlate)
                    }
                }
            }
        }
    }
}

@Composable
private fun FlippableFlashcard(front: String, back: String, isHi: Boolean) {
    var flipped by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f),
        label = "flashcard_flip"
    )

    GlassCard3D(
        accentColor = if (flipped) EmeraldSuccess else NeonCyan,
        onClick = { flipped = !flipped },
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
    ) {
        val showBack = rotation > 90f
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    if (showBack) rotationY = 180f
                }
        ) {
            NeonBadge(
                text = if (showBack) (if (isHi) "उत्तर (पलटने के लिए टैप)" else "ANSWER (TAP TO FLIP)")
                else (if (isHi) "फ़्लैशकार्ड प्रश्न (टैप करें)" else "FLASHCARD (TAP TO FLIP)"),
                color = if (showBack) EmeraldSuccess else NeonCyan
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (showBack) back else front,
                style = MaterialTheme.typography.titleMedium,
                color = StarlightWhite
            )
        }
    }
}
