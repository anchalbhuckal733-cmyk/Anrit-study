package com.example.ui.screens

import android.speech.tts.TextToSpeech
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.data.services.GeneratedQuizQuestion
import com.example.data.services.PodcastSegment
import com.example.ui.components.AnritScreenHeader
import com.example.ui.components.GlassCard3D
import com.example.ui.components.GlowingActionButton
import com.example.ui.components.NeonBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.CoralError
import com.example.ui.theme.CosmosSurface
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarlightWhite
import com.example.viewmodel.ChatTurn
import com.example.viewmodel.LabUiState
import java.util.Locale

@Composable
fun AiInterviewScreen(
    language: AppLanguage,
    turns: List<ChatTurn>,
    loading: Boolean,
    error: String?,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onStart: (String) -> Unit,
    onSendReply: (String) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    val tracks = listOf("UPSC Civil Services", "Haryana Police SI", "SSC CGL", "Banking IBPS PO", "Software / Tech Fresher")
    var selectedTrack by remember { mutableStateOf(tracks.first()) }
    var replyText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (turns.isEmpty()) onStart(selectedTrack)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = if (isHi) "AI साक्षात्कार अभ्यास" else "AI Interview Practice",
            subtitle = if (isHi) "लाइव पैनल प्रश्न व स्कोर फीडबैक" else "Live Mock Board & Answer Scoring",
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tracks.forEach { t ->
                FilterChip(
                    selected = selectedTrack == t,
                    onClick = {
                        selectedTrack = t
                        onStart(t)
                    },
                    label = { Text(t) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(turns) { turn ->
                GlassCard3D(
                    accentColor = if (turn.isUser) ElectricPurple else NeonCyan
                ) {
                    NeonBadge(
                        text = if (turn.isUser) (if (isHi) "आपका उत्तर" else "YOU") else (if (isHi) "इंटरव्यू पैनल" else "AI PANEL"),
                        color = if (turn.isUser) ElectricPurple else NeonCyan
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(turn.text, style = MaterialTheme.typography.bodyLarge, color = StarlightWhite)
                }
            }
            if (loading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = NeonCyan, strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(if (isHi) "पैनल मूल्यांकन कर रहा है..." else "Panel reviewing your answer...", color = MistSlate)
                    }
                }
            }
            error?.let { err ->
                item { Text(err, color = CoralError) }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 92.dp, top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = replyText,
                onValueChange = { replyText = it },
                placeholder = { Text(if (isHi) "अपना उत्तर लिखें..." else "Type your interview answer...") },
                modifier = Modifier.weight(1f),
                maxLines = 3
            )
            IconButton(
                onClick = {
                    val msg = replyText.trim()
                    if (msg.isNotEmpty()) {
                        replyText = ""
                        onSendReply(msg)
                    }
                },
                enabled = !loading && replyText.isNotBlank(),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("send_interview_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send answer", tint = NeonCyan)
            }
        }
    }
}

@Composable
fun AiQuizBattleScreen(
    language: AppLanguage,
    battleState: LabUiState<List<GeneratedQuizQuestion>>,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onStartBattle: (String) -> Unit,
    onRecordXp: (Int) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    val subjects = listOf("Indian Polity", "Haryana GK", "General Science", "Modern History", "Quantitative Maths")
    var selectedSubject by remember { mutableStateOf(subjects.first()) }
    var currentRound by remember { mutableIntStateOf(0) }
    var playerScore by remember { mutableIntStateOf(0) }
    var botScore by remember { mutableIntStateOf(0) }
    var chosenOpt by remember { mutableStateOf<Int?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = if (isHi) "AI क्विज़ बैटल" else "AI Quiz Battle",
            subtitle = if (isHi) "आप बनाम चाणक्य AI बॉट" else "You vs Chanakya AI Bot",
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
                GlassCard3D(accentColor = ElectricPurple) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        subjects.forEach { s ->
                            FilterChip(selected = selectedSubject == s, onClick = { selectedSubject = s }, label = { Text(s) })
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    GlowingActionButton(
                        text = if (isHi) "नया 5-राउंड बैटल शुरू करें" else "Start 5-Round Quiz Battle",
                        icon = Icons.Default.SportsEsports,
                        enabled = battleState !is LabUiState.Loading,
                        onClick = {
                            currentRound = 0
                            playerScore = 0
                            botScore = 0
                            chosenOpt = null
                            onStartBattle(selectedSubject)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                GlassCard3D(accentColor = NeonCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (isHi) "आप (YOU)" else "YOU", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                            Text("$playerScore", style = MaterialTheme.typography.headlineLarge, color = StarlightWhite)
                        }
                        Text("VS", style = MaterialTheme.typography.headlineMedium, color = AmberGold)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("CHANAKYA BOT", style = MaterialTheme.typography.labelLarge, color = ElectricPurple)
                            Text("$botScore", style = MaterialTheme.typography.headlineLarge, color = StarlightWhite)
                        }
                    }
                }
            }

            when (battleState) {
                is LabUiState.Idle -> Unit
                is LabUiState.Loading -> {
                    item {
                        GlassCard3D(accentColor = NeonCyan) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(Modifier.size(20.dp), color = NeonCyan, strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(if (isHi) "बैटल एरीना तैयार हो रहा है..." else "Preparing 5-round battle arena...", color = StarlightWhite)
                            }
                        }
                    }
                }
                is LabUiState.Error -> {
                    item { GlassCard3D(accentColor = CoralError) { Text(battleState.message, color = CoralError) } }
                }
                is LabUiState.Success -> {
                    val list = battleState.data
                    if (currentRound < list.size) {
                        val q = list[currentRound]
                        item {
                            QuizQuestionCard(
                                badge = "ROUND ${currentRound + 1} / ${list.size}",
                                question = q.question,
                                options = q.options,
                                correctIndex = q.correctIndex,
                                selectedIndex = chosenOpt,
                                explanation = q.explanation,
                                onSelect = { opt ->
                                    if (chosenOpt == null) {
                                        chosenOpt = opt
                                        if (opt == q.correctIndex) {
                                            playerScore += 20
                                            onRecordXp(20)
                                        }
                                        // Chanakya AI Bot has ~70% deterministic accuracy per round
                                        if ((currentRound + selectedSubject.length) % 3 != 0) {
                                            botScore += 20
                                        }
                                    }
                                }
                            )
                        }
                        if (chosenOpt != null) {
                            item {
                                GlowingActionButton(
                                    text = if (currentRound + 1 < list.size) {
                                        if (isHi) "अगला राउंड" else "Next Round"
                                    } else {
                                        if (isHi) "परिणाम देखें" else "Finish Battle"
                                    },
                                    onClick = {
                                        currentRound++
                                        chosenOpt = null
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else {
                        item {
                            val won = playerScore >= botScore
                            GlassCard3D(accentColor = if (won) EmeraldSuccess else AmberGold) {
                                Text(
                                    text = if (won) {
                                        if (isHi) "बधाई हो! आपने चाणक्य AI बॉट को हराया!" else "Victory! You defeated Chanakya AI Bot!"
                                    } else {
                                        if (isHi) "अच्छा प्रयास! फिर से मुकाबला करें।" else "Close Match! Rematch to claim victory."
                                    },
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (won) EmeraldSuccess else AmberGold
                                )
                                Spacer(Modifier.height(6.dp))
                                Text("Final Score: You $playerScore — $botScore Bot", color = StarlightWhite)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiPodcastScreen(
    language: AppLanguage,
    podcastState: LabUiState<List<PodcastSegment>>,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onGeneratePodcast: (String) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    val context = LocalContext.current
    var topic by remember { mutableStateOf("Indian Constitution & Fundamental Duties") }
    var ttsReady by remember { mutableStateOf(false) }
    var playingIndex by remember { mutableIntStateOf(-1) }

    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
        engine
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = if (isHi) "AI अध्ययन पॉडकास्ट" else "AI Study Podcast",
            subtitle = if (isHi) "2-होस्ट ऑडियो चर्चा (सुनकर याद करें)" else "2-Host Audio Lessons with Voice Playback",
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
                GlassCard3D(accentColor = AuroraTeal) {
                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text(if (isHi) "पॉडकास्ट का विषय लिखें" else "Podcast Topic") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    GlowingActionButton(
                        text = if (isHi) "ऑडियो पॉडकास्ट बनाएँ" else "Generate AI Podcast",
                        icon = Icons.Default.Mic,
                        enabled = topic.isNotBlank() && podcastState !is LabUiState.Loading,
                        onClick = {
                            tts.stop()
                            playingIndex = -1
                            onGeneratePodcast(topic)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            when (podcastState) {
                is LabUiState.Idle -> Unit
                is LabUiState.Loading -> {
                    item {
                        GlassCard3D(accentColor = NeonCyan) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(Modifier.size(20.dp), color = NeonCyan, strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(if (isHi) "आरव और दीया का स्क्रिप्ट तैयार हो रहा है..." else "Writing Aarav & Diya's episode...", color = StarlightWhite)
                            }
                        }
                    }
                }
                is LabUiState.Error -> {
                    item { GlassCard3D(accentColor = CoralError) { Text(podcastState.message, color = CoralError) } }
                }
                is LabUiState.Success -> {
                    val segments = podcastState.data
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            GlowingActionButton(
                                text = if (isHi) "पूरा एपिसोड सुनें" else "Play Full Episode",
                                icon = Icons.Default.PlayArrow,
                                onClick = {
                                    if (ttsReady) {
                                        tts.language = if (isHi) Locale("hi", "IN") else Locale("en", "IN")
                                        tts.stop()
                                        segments.forEachIndexed { idx, seg ->
                                            val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                                            tts.speak("${seg.speaker} says: ${seg.line}", mode, null, "pod_$idx")
                                        }
                                        playingIndex = 0
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        tts.stop()
                                        playingIndex = -1
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = CosmosSurface,
                                border = BorderStroke(1.dp, CoralError)
                            ) {
                                Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Stop, "Stop audio", tint = CoralError)
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isHi) "रोकें" else "Stop", color = StarlightWhite)
                                }
                            }
                        }
                    }
                    items(segments.indices.toList()) { idx ->
                        val seg = segments[idx]
                        val isAarav = seg.speaker.contains("Aarav", true)
                        GlassCard3D(
                            accentColor = if (isAarav) NeonCyan else ElectricPurple,
                            onClick = {
                                if (ttsReady) {
                                    tts.language = if (isHi) Locale("hi", "IN") else Locale("en", "IN")
                                    tts.speak(seg.line, TextToSpeech.QUEUE_FLUSH, null, "seg_$idx")
                                    playingIndex = idx
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NeonBadge(text = seg.speaker, color = if (isAarav) NeonCyan else ElectricPurple)
                                if (playingIndex == idx) {
                                    NeonBadge(text = "AUDIO", color = EmeraldSuccess)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(seg.line, style = MaterialTheme.typography.bodyLarge, color = StarlightWhite)
                        }
                    }
                }
            }
        }
    }
}
