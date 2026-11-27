package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.data.local.BookmarkEntity
import com.example.data.local.PlannerTaskEntity
import com.example.data.local.UserProgressEntity
import com.example.ui.components.AnritScreenHeader
import com.example.ui.components.GlassCard3D
import com.example.ui.components.GlowingActionButton
import com.example.ui.components.NeonBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarlightWhite

@Composable
fun PlannerScreen(
    language: AppLanguage,
    tasks: List<PlannerTaskEntity>,
    progress: UserProgressEntity?,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onAddTask: (String, String, String, Int) -> Unit,
    onToggleTask: (String, Boolean) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Haryana GK") }
    var examTag by remember { mutableStateOf("HSSC CET") }
    var minutesText by remember { mutableStateOf("45") }

    val doneCount = tasks.count { it.done }
    val completionFraction = if (tasks.isEmpty()) 0f else doneCount.toFloat() / tasks.size.toFloat()

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = if (isHi) "अध्ययन योजना व प्रगति" else "Study Planner & Progress",
            subtitle = if (isHi) "दैनिक लक्ष्य, स्ट्रीक और सटीकता ट्रैकिंग" else "Daily Goals, Study Streak & XP",
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Streak & Progress Analytics Card
            item {
                GlassCard3D(accentColor = EmeraldSuccess) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(if (isHi) "अध्ययन स्ट्रीक" else "Study Streak", style = MaterialTheme.typography.labelLarge, color = MistSlate)
                            Text("${progress?.streakDays ?: 1} ${if (isHi) "दिन" else "Days"}", style = MaterialTheme.typography.headlineMedium, color = AmberGold)
                        }
                        Column {
                            Text(if (isHi) "हल प्रश्न" else "Solved", style = MaterialTheme.typography.labelLarge, color = MistSlate)
                            Text("${progress?.questionsSolved ?: 0}", style = MaterialTheme.typography.headlineMedium, color = NeonCyan)
                        }
                        Column {
                            Text(if (isHi) "कुल XP" else "Total XP", style = MaterialTheme.typography.labelLarge, color = MistSlate)
                            Text("${progress?.xp ?: 50}", style = MaterialTheme.typography.headlineMedium, color = EmeraldSuccess)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isHi) "दैनिक कार्य पूर्णता: $doneCount / ${tasks.size}" else "Planner Completion: $doneCount / ${tasks.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarlightWhite
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { completionFraction },
                        modifier = Modifier.fillMaxWidth(),
                        color = NeonCyan
                    )
                }
            }

            // Add Study Goal Card
            item {
                GlassCard3D(accentColor = NeonCyan) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (isHi) "नया अध्ययन लक्ष्य" else "New study goal") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("planner_title_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it },
                            label = { Text(if (isHi) "विषय" else "Subject") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = examTag,
                            onValueChange = { examTag = it },
                            label = { Text(if (isHi) "परीक्षा" else "Exam") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = minutesText,
                            onValueChange = { minutesText = it.filter { c -> c.isDigit() } },
                            label = { Text(if (isHi) "मिनट" else "Min") },
                            modifier = Modifier.width(84.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    GlowingActionButton(
                        text = if (isHi) "लक्ष्य जोड़ें" else "Add Study Goal",
                        icon = Icons.Default.AddTask,
                        enabled = title.isNotBlank(),
                        onClick = {
                            onAddTask(title, subject, examTag, minutesText.toIntOrNull() ?: 45)
                            title = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("planner_add_btn")
                    )
                }
            }

            items(tasks, key = { it.id }) { task ->
                GlassCard3D(accentColor = if (task.done) EmeraldSuccess else ElectricPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = task.done,
                            onCheckedChange = { onToggleTask(task.id, it) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = StarlightWhite
                            )
                            Text(
                                text = "${task.subject} • ${task.examTag} • ${task.targetMinutes} min",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistSlate
                            )
                        }
                        IconButton(
                            onClick = { onDeleteTask(task.id) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Delete, "Delete goal", tint = CoralError)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookmarksScreen(
    language: AppLanguage,
    bookmarks: List<BookmarkEntity>,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onRemoveBookmark: (String) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    val context = LocalContext.current
    val filters = listOf("ALL", "AI_ANSWER", "NEWS", "EXAM_NOTE", "YOUTUBE")
    var selectedFilter by remember { mutableStateOf("ALL") }

    val filtered = remember(bookmarks, selectedFilter) {
        if (selectedFilter == "ALL") bookmarks else bookmarks.filter { it.type == selectedFilter }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = if (isHi) "मेरे बुकमार्क" else "Saved Bookmarks",
            subtitle = if (isHi) "आपके सहेजे गए AI उत्तर, न्यूज़ और नोट्स" else "Saved AI Answers, News, Exam Notes & Videos",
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
            filters.forEach { f ->
                FilterChip(selected = selectedFilter == f, onClick = { selectedFilter = f }, label = { Text(f) })
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    GlassCard3D(accentColor = MistSlate) {
                        Text(
                            text = if (isHi) "अभी कोई बुकमार्क नहीं है। AI ट्यूटर, परीक्षा नोट्स, न्यूज़ या YouTube से आइटम सेव करें!"
                            else "No bookmarks saved yet. Tap the bookmark icon on any AI answer, Exam Note, News article, or YouTube lesson!",
                            color = MistSlate,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
            items(filtered, key = { it.id }) { bm ->
                GlassCard3D(accentColor = NeonCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NeonBadge(text = bm.type, color = NeonCyan)
                        IconButton(
                            onClick = { onRemoveBookmark(bm.id) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Delete, "Remove bookmark", tint = CoralError)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(bm.title, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                    Text(bm.subtitle, style = MaterialTheme.typography.labelSmall, color = ElectricPurple)
                    Spacer(Modifier.height(6.dp))
                    Text(bm.content, style = MaterialTheme.typography.bodyMedium, color = MistSlate)
                    bm.sourceUrl?.takeIf { it.isNotBlank() }?.let { url ->
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, null, tint = NeonCyan)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isHi) "स्रोत खोलें" else "Open Link", color = NeonCyan)
                        }
                    }
                }
            }
        }
    }
}
