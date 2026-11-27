package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppLanguage
import com.example.data.local.UserProgressEntity
import com.example.data.remote.FsAppConfig
import com.example.ui.components.AnritScreenHeader
import com.example.ui.components.GlassCard3D
import com.example.ui.components.NeonBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MistSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VividViolet

private data class FeatureCardSpec(
    val route: String,
    val titleEn: String,
    val titleHi: String,
    val descEn: String,
    val descHi: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String
)

@Composable
fun DashboardScreen(
    language: AppLanguage,
    studentName: String,
    isSignedIn: Boolean,
    isAdmin: Boolean,
    progress: UserProgressEntity?,
    cloudConfig: FsAppConfig?,
    onToggleLanguage: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val isHi = language == AppLanguage.HINDI

    val primaryModules = listOf(
        FeatureCardSpec("study_assistant", "Free Study AI", "निःशुल्क AI ट्यूटर", "Text & Photo step-by-step Class 1–Grad", "कक्षा 1 से ग्रेजुएशन तक प्रश्न और फोटो हल", Icons.Default.AutoAwesome, NeonCyan, "card_study_ai"),
        FeatureCardSpec("exam_prep", "Gov Exam Prep", "सरकारी परीक्षा", "SSC, HSSC CET, HR Police, Railway, Bank, UPSC", "SSC, HSSC CET, पुलिस, रेलवे, बैंकिंग, UPSC", Icons.Default.AccountBalance, ElectricPurple, "card_exam_prep"),
        FeatureCardSpec("news", "Live News & CA", "लाइव न्यूज़ व CA", "10 verified categories + AI summary & quiz", "10 श्रेणियाँ, ताज़ा खबरें व करंट अफेयर्स क्विज़", Icons.Default.Newspaper, AuroraTeal, "card_news"),
        FeatureCardSpec("youtube", "YouTube Finder", "YouTube पाठशाला", "Search lectures by class, subject & exam", "कक्षा, विषय व परीक्षा के अनुसार वीडियो खोजें", Icons.Default.PlayCircle, CoralRedToken, "card_youtube"),
        FeatureCardSpec("maps_3d", "3D India & HR Maps", "3D भारत व हरियाणा", "Clickable 3D states, 22 districts & quizzes", "3D राज्य, हरियाणा के 22 जिले व मानचित्र क्विज़", Icons.Default.Map, EmeraldSuccess, "card_maps_3d"),
        FeatureCardSpec("daily_practice", "Daily Practice", "दैनिक अभ्यास", "Daily MCQs, Mock Tests, PYQs & Revision", "दैनिक प्रश्न, मॉक टेस्ट, PYQ व साप्ताहिक दोहराव", Icons.Default.FlashOn, AmberGold, "card_daily_practice")
    )

    val aiLabModules = listOf(
        FeatureCardSpec("lab_interview", "AI Interview", "AI इंटरव्यू", "Mock panel practice & score", "मॉक साक्षात्कार अभ्यास", Icons.Default.RecordVoiceOver, NeonCyan, "lab_interview"),
        FeatureCardSpec("lab_battle", "AI Quiz Battle", "AI क्विज़ बैटल", "Beat Chanakya AI Bot", "AI बॉट से क्विज़ मुकाबला", Icons.Default.SportsEsports, VividViolet, "lab_battle"),
        FeatureCardSpec("lab_podcast", "AI Podcast", "AI पॉडकास्ट", "2-host audio study show", "2-होस्ट ऑडियो पाठ", Icons.Default.Mic, AuroraTeal, "lab_podcast"),
        FeatureCardSpec("lab_resume", "AI Resume", "AI रिज़्यूमे", "ATS-ready resume maker", "आधुनिक रिज़्यूमे निर्माता", Icons.Default.Description, ElectricBlue, "lab_resume"),
        FeatureCardSpec("lab_coding", "AI Coding Lab", "AI कोडिंग लैब", "Python, Kotlin, Java, SQL", "कोड सीखें और डीबग करें", Icons.Default.Code, EmeraldSuccess, "lab_coding"),
        FeatureCardSpec("lab_memory", "AI Memory Notes", "AI मेमोरी नोट्स", "Mnemonics & 3D flashcards", "ट्रिक्स और फ्लैशकार्ड", Icons.Default.Psychology, AmberGold, "lab_memory")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = "ANRIT STUDY",
            subtitle = if (isHi) "निर्माता: आंचल दातोली • ${if (isSignedIn) "सिंक सक्रिय" else "अतिथि मोड"}"
            else "By Anchal Datoli • ${if (isSignedIn) "Cloud Synced" else "Free Guest Mode"}",
            language = language,
            onToggleLanguage = onToggleLanguage
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Banner
            item {
                GlassCard3D(
                    accentColor = ElectricPurple,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_study_cosmos_1795799122063),
                            contentDescription = "Futuristic study cosmos",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NeonBadge(
                                    text = if (isHi) "नमस्ते, $studentName" else "Welcome, $studentName",
                                    color = NeonCyan
                                )
                                NeonBadge(
                                    text = "${progress?.xp ?: 50} XP",
                                    color = AmberGold
                                )
                            }
                            Column {
                                Text(
                                    text = if (isHi) "सबके लिए निःशुल्क शिक्षा" else "Education For Everyone",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = StarlightWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = cloudConfig?.announcementBanner?.takeIf { it.isNotBlank() }
                                        ?: if (isHi) "दैनिक स्ट्रीक: ${progress?.streakDays ?: 1} दिन • सटीकता: ${accuracyPercent(progress)}%"
                                        else "Daily Streak: ${progress?.streakDays ?: 1}d • Solved: ${progress?.questionsSolved ?: 0} • Accuracy: ${accuracyPercent(progress)}%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = StarlightWhite.copy(alpha = 0.9f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Streak & Quick Tools Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassCard3D(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_planner_card"),
                        accentColor = NeonCyan,
                        onClick = { onNavigate("planner") }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, null, tint = NeonCyan, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(if (isHi) "स्टडी प्लानर" else "Planner", style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                                Text(if (isHi) "लक्ष्य व स्ट्रीक" else "${progress?.streakDays ?: 1}d streak", style = MaterialTheme.typography.labelSmall, color = MistSlate)
                            }
                        }
                    }
                    GlassCard3D(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_bookmarks_card"),
                        accentColor = ElectricPurple,
                        onClick = { onNavigate("bookmarks") }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Bookmark, null, tint = VividViolet, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(if (isHi) "बुकमार्क" else "Bookmarks", style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                                Text(if (isHi) "सहेजे गए नोट्स" else "Saved library", style = MaterialTheme.typography.labelSmall, color = MistSlate)
                            }
                        }
                    }
                }
            }

            // Core Study Modules 2-column grid
            item {
                Text(
                    text = if (isHi) "मुख्य अध्ययन केंद्र" else "Core Study Command",
                    style = MaterialTheme.typography.titleLarge,
                    color = StarlightWhite
                )
            }
            items(primaryModules.chunked(2).size) { rowIdx ->
                val pair = primaryModules.chunked(2)[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { card ->
                        GlassCard3D(
                            modifier = Modifier
                                .weight(1f)
                                .testTag(card.tag),
                            accentColor = card.accent,
                            onClick = { onNavigate(card.route) }
                        ) {
                            Icon(
                                imageVector = card.icon,
                                contentDescription = card.titleEn,
                                tint = card.accent,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (isHi) card.titleHi else card.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isHi) card.descHi else card.descEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistSlate,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // AI Super Labs 2-column grid
            item {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHi) "फ्यूचरिस्टिक AI लैब्स" else "Futuristic AI Super Labs",
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightWhite
                    )
                    NeonBadge(text = "GEMINI AI", color = VividViolet)
                }
            }
            items(aiLabModules.chunked(2).size) { rowIdx ->
                val pair = aiLabModules.chunked(2)[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { card ->
                        GlassCard3D(
                            modifier = Modifier
                                .weight(1f)
                                .testTag(card.tag),
                            accentColor = card.accent,
                            onClick = { onNavigate(card.route) }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(card.icon, card.titleEn, tint = card.accent, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isHi) card.titleHi else card.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StarlightWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (isHi) card.descHi else card.descEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistSlate,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Admin & Creator Footer Card
            item {
                GlassCard3D(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_profile_admin"),
                    accentColor = if (isAdmin) EmeraldSuccess else ElectricPurple,
                    onClick = { onNavigate("profile_admin") }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = if (isAdmin) EmeraldSuccess else NeonCyan,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isAdmin) {
                                        if (isHi) "एडमिन डैशबोर्ड (आंचल दातोली)" else "Anchal Datoli Admin Dashboard"
                                    } else {
                                        if (isHi) "प्रोफ़ाइल, फ़ीडबैक व एडमिन पैनल" else "Profile, Cloud Sync, Feedback & Admin"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StarlightWhite
                                )
                                Text(
                                    text = if (isHi) "निःशुल्क उपयोग घोषणा और फीडबैक भेजें"
                                    else "Free usage transparency, optional sync & feedback",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MistSlate
                                )
                            }
                        }
                        NeonBadge(
                            text = if (isAdmin) "ADMIN" else "OPEN",
                            color = if (isAdmin) EmeraldSuccess else NeonCyan
                        )
                    }
                }
            }
        }
    }
}

private val CoralRedToken = Color(0xFFF43F5E)

private fun accuracyPercent(p: UserProgressEntity?): Int {
    if (p == null || p.questionsSolved <= 0) return 0
    return ((p.correctAnswers.toFloat() / p.questionsSolved.toFloat()) * 100f).toInt()
}
