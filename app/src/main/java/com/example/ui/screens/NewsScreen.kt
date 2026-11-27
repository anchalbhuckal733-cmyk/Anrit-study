package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.NotificationHelper
import com.example.data.local.CachedNewsEntity
import com.example.data.remote.FsCuratedNews
import com.example.data.services.NewsCategory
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
import com.example.viewmodel.NewsAiState
import com.example.viewmodel.NewsLoadState
import kotlinx.coroutines.delay

@Composable
fun NewsScreen(
    language: AppLanguage,
    selectedCategory: NewsCategory,
    newsState: NewsLoadState,
    newsAiState: NewsAiState,
    cloudCuratedNews: List<FsCuratedNews>,
    dailyNotificationsEnabled: Boolean,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onSelectCategory: (NewsCategory) -> Unit,
    onRefresh: () -> Unit,
    onGenerateAiSummary: (List<CachedNewsEntity>) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onRecordQuizAttempt: (Boolean) -> Unit,
    onBookmarkNews: (String, String, String, String) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    val context = LocalContext.current
    val quizChoices = remember { mutableStateMapOf<Int, Int>() }

    // Automatic periodic updates every 5 minutes while active
    LaunchedEffect(selectedCategory, language) {
        while (true) {
            delay(5 * 60 * 1000L)
            onRefresh()
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onToggleNotifications(true)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = if (isHi) "लाइव न्यूज़ व करंट अफेयर्स" else "Live News & Current Affairs",
            subtitle = if (isHi) "सत्यापित स्रोत • तिथि, समय व मूल लिंक" else "Verified Feeds • Real Date, Time & Source Links",
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack,
            trailingAction = {
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("refresh_news_btn")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh news", tint = NeonCyan)
                }
            }
        )

        // 10 Category Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NewsCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(if (isHi) cat.labelHi else cat.labelEn) },
                    modifier = Modifier.testTag("news_cat_${cat.name.lowercase()}")
                )
            }
        }

        val currentArticles = (newsState as? NewsLoadState.Success)?.articles ?: emptyList()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Daily Notification & AI Summary / Quiz Controls
            item {
                GlassCard3D(accentColor = ElectricPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.NotificationsActive, null, tint = AmberGold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isHi) "दैनिक समाचार अलर्ट" else "Daily News Alerts",
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite
                            )
                        }
                        Switch(
                            checked = dailyNotificationsEnabled,
                            onCheckedChange = { wantEnable ->
                                if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !NotificationHelper.hasNotificationPermission(context)) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleNotifications(wantEnable)
                                }
                            }
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    GlowingActionButton(
                        text = if (newsAiState is NewsAiState.Loading) {
                            if (isHi) "दैनिक सारांश व क्विज़ बन रहा है..." else "Building Daily Summary & Quiz..."
                        } else {
                            if (isHi) "AI दैनिक सारांश व करंट अफेयर्स क्विज़" else "AI Daily Summary & Current Affairs Quiz"
                        },
                        icon = Icons.Default.AutoAwesome,
                        enabled = currentArticles.isNotEmpty() && newsAiState !is NewsAiState.Loading,
                        onClick = {
                            quizChoices.clear()
                            onGenerateAiSummary(currentArticles)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("news_ai_summary_btn")
                    )
                }
            }

            // AI Summary & Current Affairs Quiz Section
            when (newsAiState) {
                is NewsAiState.Loading -> {
                    item {
                        GlassCard3D(accentColor = NeonCyan) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(Modifier.size(22.dp), color = NeonCyan, strokeWidth = 2.dp)
                                Spacer(Modifier.width(12.dp))
                                Text(if (isHi) "ताज़ा खबरों का सार तैयार हो रहा है..." else "Summarizing verified headlines...", color = StarlightWhite)
                            }
                        }
                    }
                }
                is NewsAiState.Ready -> {
                    item {
                        GlassCard3D(accentColor = EmeraldSuccess) {
                            NeonBadge(text = if (isHi) "दैनिक समाचार सारांश" else "DAILY NEWS BRIEFING", color = EmeraldSuccess)
                            Spacer(Modifier.height(8.dp))
                            Text(newsAiState.summary, style = MaterialTheme.typography.bodyLarge, color = StarlightWhite)
                        }
                    }
                    items(newsAiState.quiz.indices.toList()) { idx ->
                        val q = newsAiState.quiz[idx]
                        val chosen = quizChoices[idx]
                        QuizQuestionCard(
                            badge = if (isHi) "करंट अफेयर्स क्विज़ #${idx + 1}" else "Current Affairs Quiz #${idx + 1}",
                            question = q.question,
                            options = q.options,
                            correctIndex = q.correctIndex,
                            selectedIndex = chosen,
                            explanation = q.explanation,
                            onSelect = { optIdx ->
                                if (chosen == null) {
                                    quizChoices[idx] = optIdx
                                    onRecordQuizAttempt(optIdx == q.correctIndex)
                                }
                            }
                        )
                    }
                }
                is NewsAiState.Error -> {
                    item {
                        GlassCard3D(accentColor = CoralError) {
                            Text(newsAiState.message, color = CoralError)
                        }
                    }
                }
                NewsAiState.Idle -> Unit
            }

            // Admin Curated Verified Bulletins (when signed in & published)
            val matchingAdminNews = cloudCuratedNews.filter {
                it.category.equals(selectedCategory.key, ignoreCase = true) || selectedCategory == NewsCategory.BREAKING
            }
            items(matchingAdminNews, key = { "admin_${it.id}" }) { item ->
                GlassCard3D(accentColor = if (item.breaking) AmberGold else NeonCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NeonBadge(
                            text = if (item.breaking) "VERIFIED BREAKING • CURATED" else "CURATED BULLETIN",
                            color = if (item.breaking) AmberGold else NeonCyan
                        )
                        Text(item.sourceName, style = MaterialTheme.typography.labelSmall, color = MistSlate)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(item.title, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                    Spacer(Modifier.height(4.dp))
                    Text(item.summary, style = MaterialTheme.typography.bodyMedium, color = MistSlate)
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val uri = Uri.parse(item.sourceUrl)
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isHi) "मूल स्रोत पढ़ें" else "Original Source", color = NeonCyan)
                    }
                }
            }

            // Live Verified RSS Feed Articles
            when (newsState) {
                is NewsLoadState.Loading -> {
                    item {
                        GlassCard3D(accentColor = NeonCyan) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(Modifier.size(22.dp), color = NeonCyan, strokeWidth = 2.dp)
                                Spacer(Modifier.width(12.dp))
                                Text(if (isHi) "लाइव सत्यापित समाचार लोड हो रहे हैं..." else "Fetching live verified news feeds...", color = StarlightWhite)
                            }
                        }
                    }
                }
                is NewsLoadState.Error -> {
                    item {
                        GlassCard3D(accentColor = CoralError) {
                            Text(
                                text = newsState.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = CoralError
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = onRefresh, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Text(if (isHi) "पुनः प्रयास करें" else "Retry Live Fetch", color = StarlightWhite)
                            }
                        }
                    }
                }
                is NewsLoadState.Success -> {
                    items(newsState.articles, key = { it.id }) { article ->
                        GlassCard3D(accentColor = if (article.breaking) AmberGold else NeonCyan) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (article.breaking) {
                                        Icon(Icons.Default.Verified, "Verified Breaking", tint = AmberGold, modifier = Modifier.size(16.dp))
                                        NeonBadge(
                                            text = if (isHi) "सत्यापित ब्रेकिंग" else "VERIFIED BREAKING",
                                            color = AmberGold
                                        )
                                    } else {
                                        NeonBadge(text = article.sourceName, color = NeonCyan)
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        onBookmarkNews(
                                            article.title,
                                            "${article.sourceName} • ${article.pubDateFormatted}",
                                            "${article.title}\nSource: ${article.sourceName}\nPublished: ${article.pubDateFormatted} ${article.pubTimeFormatted}",
                                            article.sourceUrl
                                        )
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Default.BookmarkAdd, "Bookmark news", tint = ElectricPurple)
                                }
                            }

                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = article.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${article.sourceName} • ${article.pubDateFormatted}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistSlate
                                    )
                                    Text(
                                        text = article.pubTimeFormatted,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(article.sourceUrl)))
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isHi) "मूल लिंक" else "Read Source", color = NeonCyan)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
