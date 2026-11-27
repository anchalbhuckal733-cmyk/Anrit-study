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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.AppLanguage
import com.example.data.remote.FsYouTubeResource
import com.example.ui.components.AnritScreenHeader
import com.example.ui.components.GlassCard3D
import com.example.ui.components.GlowingActionButton
import com.example.ui.components.NeonBadge
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarlightWhite
import com.example.viewmodel.YouTubeState
import java.net.URLEncoder

@Composable
fun YouTubeFinderScreen(
    language: AppLanguage,
    youTubeState: YouTubeState,
    cloudYouTube: List<FsYouTubeResource>,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onSearch: (String, String, String) -> Unit,
    onBookmarkVideo: (String, String, String, String) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    val context = LocalContext.current

    val examOrClassOptions = listOf("All", "Class 10", "Class 12", "Graduation", "SSC", "HSSC CET", "Haryana Police", "Railway", "Banking", "UPSC")
    val subjects = listOf("All", "Maths", "Science", "Haryana GK", "Polity", "History", "Geography", "Reasoning", "English")

    var topicQuery by remember { mutableStateOf("NCERT Science & Haryana GK") }
    var selectedLevel by remember { mutableStateOf("All") }
    var selectedSubject by remember { mutableStateOf("All") }

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = if (isHi) "YouTube अध्ययन खोजक" else "YouTube Study Finder",
            subtitle = if (isHi) "कक्षा, विषय व परीक्षा के अनुसार निःशुल्क वीडियो" else "Search Organized Video Lessons on YouTube",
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
                GlassCard3D(accentColor = NeonCyan) {
                    OutlinedTextField(
                        value = topicQuery,
                        onValueChange = { topicQuery = it },
                        label = { Text(if (isHi) "विषय या अध्याय खोजें..." else "Search topic, chapter or exam...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("youtube_search_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(if (isHi) "कक्षा / परीक्षा" else "Class / Exam", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        examOrClassOptions.forEach { lvl ->
                            FilterChip(selected = selectedLevel == lvl, onClick = { selectedLevel = lvl }, label = { Text(lvl) })
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(if (isHi) "विषय" else "Subject", style = MaterialTheme.typography.labelLarge, color = ElectricPurple)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        subjects.forEach { sub ->
                            FilterChip(selected = selectedSubject == sub, onClick = { selectedSubject = sub }, label = { Text(sub) })
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    GlowingActionButton(
                        text = if (isHi) "शैक्षिक वीडियो खोजें" else "Find Study Videos",
                        icon = Icons.Default.Search,
                        onClick = { onSearch(topicQuery, selectedLevel, selectedSubject) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("youtube_search_btn")
                    )
                }
            }

            // Admin Curated YouTube Lessons
            val curated = cloudYouTube.filter {
                (selectedLevel == "All" || it.examOrClass.equals(selectedLevel, true)) &&
                    (selectedSubject == "All" || it.subject.equals(selectedSubject, true))
            }
            items(curated, key = { "cur_${it.id}" }) { res ->
                val watchUrl = "https://www.youtube.com/watch?v=${res.videoId}"
                GlassCard3D(accentColor = EmeraldSuccess) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        NeonBadge(text = "CURATED • ${res.examOrClass}", color = EmeraldSuccess)
                        IconButton(
                            onClick = { onBookmarkVideo(res.title, res.channelName, "YouTube Lesson: ${res.subject}", watchUrl) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.BookmarkAdd, "Bookmark video", tint = NeonCyan)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(res.title, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                    Text("${res.channelName} • ${res.subject}", style = MaterialTheme.typography.bodyMedium, color = MistSlate)
                    Spacer(Modifier.height(8.dp))
                    GlowingActionButton(
                        text = if (isHi) "YouTube पर चलाएँ" else "Play on YouTube",
                        icon = Icons.Default.PlayArrow,
                        onClick = {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(watchUrl))) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            when (youTubeState) {
                is YouTubeState.Idle -> Unit
                is YouTubeState.Loading -> {
                    item {
                        GlassCard3D(accentColor = NeonCyan) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(Modifier.size(22.dp), color = NeonCyan, strokeWidth = 2.dp)
                                Spacer(Modifier.width(12.dp))
                                Text(if (isHi) "YouTube पाठ खोजे जा रहे हैं..." else "Searching educational YouTube lectures...", color = StarlightWhite)
                            }
                        }
                    }
                }
                is YouTubeState.Error -> {
                    item {
                        GlassCard3D(accentColor = CoralError) {
                            Text(youTubeState.message, color = CoralError)
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    val q = URLEncoder.encode("$topicQuery $selectedLevel $selectedSubject", "UTF-8")
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$q")))
                                    }
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(if (isHi) "सीधे YouTube ऐप में खोजें" else "Open Search on YouTube", color = NeonCyan)
                            }
                        }
                    }
                }
                is YouTubeState.Success -> {
                    items(youTubeState.lessons, key = { it.videoId }) { lesson ->
                        GlassCard3D(accentColor = ElectricPurple) {
                            AsyncImage(
                                model = lesson.thumbnailUrl,
                                contentDescription = lesson.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NeonBadge(text = "${lesson.duration} • ${lesson.channelName}", color = NeonCyan)
                                IconButton(
                                    onClick = {
                                        onBookmarkVideo(lesson.title, lesson.channelName, "YouTube Study Video (${lesson.examOrClass})", lesson.watchUrl)
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.BookmarkAdd, "Bookmark video", tint = ElectricPurple)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(lesson.title, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                            if (lesson.viewsText.isNotBlank()) {
                                Text(lesson.viewsText, style = MaterialTheme.typography.labelSmall, color = MistSlate)
                            }
                            Spacer(Modifier.height(10.dp))
                            GlowingActionButton(
                                text = if (isHi) "YouTube पर देखें" else "Watch on YouTube",
                                icon = Icons.Default.PlayArrow,
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(lesson.watchUrl)))
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
