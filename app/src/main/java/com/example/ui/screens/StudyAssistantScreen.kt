package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.ui.components.AnritScreenHeader
import com.example.ui.components.GlassCard3D
import com.example.ui.components.NeonBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.CoralError
import com.example.ui.theme.CosmosNavy
import com.example.ui.theme.CosmosSurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarlightWhite
import com.example.viewmodel.AiAnswerState
import com.example.viewmodel.StudyChatMessage
import java.util.Locale

@Composable
fun StudyAssistantScreen(
    language: AppLanguage,
    answerState: AiAnswerState,
    messages: List<StudyChatMessage>,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onAsk: (String, Bitmap?, String, String, Boolean, Boolean) -> Unit,
    onClearChat: () -> Unit,
    onBookmarkAnswer: (String, String, String) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val grades = listOf(
        "Class 1–5", "Class 6–8", "Class 9–10", "Class 11–12", "Graduation", "Competitive"
    )
    val subjects = listOf(
        "Maths", "Science", "English", "Hindi", "History", "Geography", "Polity", "Economics", "Computer"
    )

    val starterPrompts = remember(isHi) {
        if (isHi) {
            listOf(
                "x² - 5x + 6 = 0 को जल्दी हल करें" to "Maths",
                "प्रकाश संश्लेषण का समीकरण समझाएँ" to "Science",
                "1857 की क्रांति के 4 मुख्य कारण" to "History",
                "मौलिक अधिकार (अनु. 12–35) शॉर्ट नोट्स" to "Polity"
            )
        } else {
            listOf(
                "Solve x² - 5x + 6 = 0 quickly" to "Maths",
                "Explain Newton's 3 Laws briefly" to "Science",
                "Fundamental Rights Articles 12–35 summary" to "Polity",
                "Active vs Passive Voice quick rules" to "English"
            )
        }
    }

    var selectedGrade by remember { mutableStateOf("Class 9–10") }
    var selectedSubject by remember { mutableStateOf("Maths") }
    var fastMode by remember { mutableStateOf(true) }
    var unlimitedSearchOnly by remember { mutableStateOf(false) }
    var questionText by remember { mutableStateOf("") }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var lastSubmittedQuery by remember { mutableStateOf("") }
    var ttsReady by remember { mutableStateOf(false) }
    var speakingId by remember { mutableStateOf<String?>(null) }
    var copiedId by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()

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

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedBitmap = decodeScaledBitmap(context, uri)
        }
    }

    val isBusy = answerState is AiAnswerState.Loading || answerState is AiAnswerState.Streaming

    // Auto-scroll to newest chat bubble or streaming reply immediately
    LaunchedEffect(messages.size, answerState) {
        val totalItems = messages.size + if (isBusy) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    fun submitQuestion(customText: String? = null, customSubject: String? = null) {
        val q = (customText ?: questionText).trim()
        val bmp = selectedBitmap
        if (q.isBlank() && bmp == null) return
        val subj = customSubject ?: selectedSubject
        lastSubmittedQuery = q
        if (customText == null) {
            questionText = ""
        }
        selectedBitmap = null
        copiedId = null
        speakingId = null
        tts.stop()
        keyboardController?.hide()
        onAsk(q, bmp, selectedGrade, subj, fastMode, unlimitedSearchOnly)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        AnritScreenHeader(
            title = if (isHi) "तेज़ AI अध्ययन चैट" else "Fast AI Study Chat",
            subtitle = if (isHi) "त्वरित उत्तर व चरण-दर-चरण हल (टेक्स्ट + फ़ोटो)" else "Quick Answers & Step-by-Step Solver (Text + Photo)",
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        // Compact Top Controls: Speed Mode + Class + Subject + Clear
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = unlimitedSearchOnly,
                    onClick = { unlimitedSearchOnly = !unlimitedSearchOnly },
                    label = {
                        Text(
                            if (unlimitedSearchOnly) {
                                if (isHi) "असीमित खोज (No Limit)" else "Unlimited Search"
                            } else {
                                if (isHi) "AI + असीमित बैकअप" else "AI + Free Fallback"
                            }
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldSuccess.copy(alpha = 0.25f),
                        selectedLabelColor = StarlightWhite
                    ),
                    modifier = Modifier.testTag("toggle_unlimited_search_chip")
                )
                FilterChip(
                    selected = fastMode,
                    onClick = { fastMode = !fastMode },
                    leadingIcon = {
                        Icon(
                            imageVector = if (fastMode) Icons.Default.Bolt else Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (fastMode) AmberGold else NeonCyan
                        )
                    },
                    label = {
                        Text(
                            if (fastMode) {
                                if (isHi) "तेज़ उत्तर (Fast)" else "Quick Answer"
                            } else {
                                if (isHi) "विस्तृत हल" else "Detailed Steps"
                            }
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmberGold.copy(alpha = 0.22f),
                        selectedLabelColor = StarlightWhite
                    ),
                    modifier = Modifier.testTag("toggle_fast_mode_chip")
                )
                grades.forEach { g ->
                    FilterChip(
                        selected = selectedGrade == g,
                        onClick = { selectedGrade = g },
                        label = { Text(g) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyan.copy(alpha = 0.22f),
                            selectedLabelColor = StarlightWhite
                        )
                    )
                }
                if (messages.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            tts.stop()
                            speakingId = null
                            onClearChat()
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clear chat", tint = MistSlate)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                subjects.forEach { s ->
                    FilterChip(
                        selected = selectedSubject == s,
                        onClick = { selectedSubject = s },
                        label = { Text(s) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricPurple.copy(alpha = 0.28f),
                            selectedLabelColor = StarlightWhite
                        )
                    )
                }
            }
        }

        // Scrollable AI Chat Conversation Box
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty() && !isBusy) {
                item {
                    GlassCard3D(accentColor = NeonCyan) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Bolt, null, tint = AmberGold, modifier = Modifier.size(20.dp))
                            Text(
                                text = if (isHi) "तुरंत प्रश्न पूछें — सेकंडों में स्पष्ट उत्तर पाएं!"
                                else "Ask any question — get a fast, clear answer in seconds!",
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isHi) "कक्षा 1 से ग्रेजुएशन व सभी सरकारी परीक्षाओं के लिए नीचे कोई उदाहरण चुनें या अपना प्रश्न लिखें।"
                            else "Pick a quick example below or type/upload any Class 1–Graduation or exam question.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSlate
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            starterPrompts.forEach { (prompt, subj) ->
                                SuggestionChip(
                                    onClick = {
                                        selectedSubject = subj
                                        submitQuestion(customText = prompt, customSubject = subj)
                                    },
                                    label = { Text(prompt, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                if (msg.isUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp),
                            color = ElectricBlue.copy(alpha = 0.28f),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                            modifier = Modifier.widthIn(max = 310.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (msg.hasImage) "${msg.gradeSubject} • 📷" else msg.gradeSubject,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = StarlightWhite
                                )
                            }
                        }
                    }
                } else if (msg.isError) {
                    GlassCard3D(accentColor = CoralError) {
                        Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = CoralError)
                        if (lastSubmittedQuery.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { submitQuestion(customText = lastSubmittedQuery) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Refresh, null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isHi) "पुनः प्रयास करें" else "Retry", color = StarlightWhite)
                            }
                        }
                    }
                } else {
                    GlassCard3D(
                        accentColor = EmeraldSuccess,
                        modifier = Modifier.testTag("study_answer_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NeonBadge(
                                text = msg.gradeSubject.ifBlank { "AI Tutor" },
                                color = EmeraldSuccess
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(msg.text))
                                        copiedId = msg.id
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.ContentCopy, "Copy answer", tint = AuroraTeal)
                                }
                                IconButton(
                                    onClick = {
                                        if (speakingId == msg.id) {
                                            tts.stop()
                                            speakingId = null
                                        } else if (ttsReady) {
                                            tts.language = if (isHi) Locale("hi", "IN") else Locale("en", "IN")
                                            tts.speak(msg.text.take(3500), TextToSpeech.QUEUE_FLUSH, null, msg.id)
                                            speakingId = msg.id
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = if (speakingId == msg.id) Icons.Default.Stop else Icons.Default.VolumeUp,
                                        contentDescription = "Speak answer",
                                        tint = NeonCyan
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onBookmarkAnswer(
                                            lastSubmittedQuery.ifBlank { "$selectedSubject Answer" }.take(80),
                                            msg.gradeSubject,
                                            msg.text
                                        )
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.BookmarkAdd, "Bookmark answer", tint = ElectricPurple)
                                }
                            }
                        }
                        if (copiedId == msg.id) {
                            Text(
                                text = if (isHi) "कॉपी हो गया!" else "Copied to clipboard!",
                                style = MaterialTheme.typography.labelSmall,
                                color = AuroraTeal
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = StarlightWhite
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val followUps = if (isHi) {
                                listOf(
                                    "इसे और सरल उदाहरण से समझाएँ" to "सरल समझाएँ",
                                    "इस पर 2 अभ्यास प्रश्न दें" to "2 अभ्यास प्रश्न"
                                )
                            } else {
                                listOf(
                                    "Explain even more simply in 3 lines" to "Explain Simpler",
                                    "Give 2 quick practice questions with answers" to "2 Practice Qs"
                                )
                            }
                            followUps.forEach { (followPrompt, label) ->
                                SuggestionChip(
                                    onClick = {
                                        submitQuestion(
                                            customText = "Regarding (${msg.text.take(180)}...): $followPrompt"
                                        )
                                    },
                                    enabled = !isBusy,
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }
            }

            // Live Streaming / Loading Bubble right inside the chat view
            if (answerState is AiAnswerState.Loading) {
                item(key = "ai_loading_bubble") {
                    GlassCard3D(accentColor = NeonCyan) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = NeonCyan,
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = if (isHi) "AI तेज़ी से उत्तर तैयार कर रहा है..." else "Thinking & generating fast answer...",
                                color = StarlightWhite
                            )
                        }
                    }
                }
            } else if (answerState is AiAnswerState.Streaming) {
                item(key = "ai_streaming_bubble") {
                    GlassCard3D(accentColor = NeonCyan, modifier = Modifier.testTag("study_streaming_card")) {
                        NeonBadge(
                            text = if (isHi) "लाइव उत्तर..." else "LIVE STREAMING...",
                            color = NeonCyan
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = answerState.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = StarlightWhite
                        )
                    }
                }
            }
        }

        val isImeOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0

        // Pinned Chat Input Bar above Bottom Navigation Bar (or flush above IME when typing)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(CosmosSurface.copy(alpha = 0.0f), CosmosNavy.copy(alpha = 0.96f))
                    )
                )
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    top = 6.dp,
                    bottom = if (isImeOpen) 8.dp else 88.dp
                )
        ) {
            selectedBitmap?.let { bmp ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CosmosSurface,
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Selected question photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Text(
                                text = if (isHi) "फ़ोटो संलग्न (${bmp.width}×${bmp.height})" else "Photo attached (${bmp.width}×${bmp.height})",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan
                            )
                        }
                        IconButton(
                            onClick = { selectedBitmap = null },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Remove photo", tint = CoralError)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isBusy,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("pick_photo_button")
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Upload photo", tint = NeonCyan)
                }

                OutlinedTextField(
                    value = questionText,
                    onValueChange = { questionText = it },
                    placeholder = {
                        Text(
                            if (isHi) "प्रश्न लिखें (तेज़ AI उत्तर)..."
                            else "Ask a question (fast AI answer)..."
                        )
                    },
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (!isBusy && (questionText.isNotBlank() || selectedBitmap != null)) {
                                submitQuestion()
                            }
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CosmosSurface.copy(alpha = 0.85f),
                        unfocusedContainerColor = CosmosSurface.copy(alpha = 0.72f),
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = ElectricPurple.copy(alpha = 0.45f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("study_question_input")
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (!isBusy && (questionText.isNotBlank() || selectedBitmap != null)) {
                        NeonCyan
                    } else {
                        CosmosSurface
                    }
                ) {
                    IconButton(
                        onClick = { submitQuestion() },
                        enabled = !isBusy && (questionText.isNotBlank() || selectedBitmap != null),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ask_ai_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send question",
                            tint = if (!isBusy && (questionText.isNotBlank() || selectedBitmap != null)) {
                                CosmosNavy
                            } else {
                                MistSlate
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun decodeScaledBitmap(context: android.content.Context, uri: Uri): Bitmap? {
    return try {
        val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.isMutableRequired = true
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
        val maxDim = 1024f
        val scale = minOf(maxDim / raw.width, maxDim / raw.height, 1f)
        if (scale < 1f) {
            Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt(), (raw.height * scale).toInt(), true)
        } else {
            raw
        }
    } catch (_: Exception) {
        null
    }
}
