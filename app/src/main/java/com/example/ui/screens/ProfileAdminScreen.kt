package com.example.ui.screens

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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.core.ADMIN_EMAIL
import com.example.core.AppLanguage
import com.example.core.onGoogleSignInClicked
import com.example.core.signOutUser
import com.example.data.local.LocalFeedbackEntity
import com.example.data.remote.FsAppNotification
import com.example.data.remote.FsFeedback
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
import com.google.firebase.auth.FirebaseUser

@Composable
fun ProfileAdminScreen(
    language: AppLanguage,
    currentUser: FirebaseUser?,
    isAdmin: Boolean,
    studentName: String,
    cloudNotifications: List<FsAppNotification>,
    cloudFeedback: List<FsFeedback>,
    localFeedback: List<LocalFeedbackEntity>,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onUpdateStudentName: (String) -> Unit,
    onSubmitFeedback: (String, String) -> Unit,
    onAdminPublishNews: (String, String, String, String, String, String, Boolean) -> Unit,
    onAdminPublishMaterial: (String, String, String, String, String) -> Unit,
    onAdminPublishQuestion: (String, String, String, String, List<String>, Int, String, String) -> Unit,
    onAdminPublishYouTube: (String, String, String, String, String) -> Unit,
    onAdminPublishNotification: (String, String, String) -> Unit,
    onAdminUpdateConfig: (String, String, String) -> Unit,
    onAdminResolveFeedback: (String, String, String) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var signInBusy by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var nameDraft by remember(studentName) { mutableStateOf(studentName) }

    var fbCategory by remember { mutableStateOf("GENERAL") }
    var fbMessage by remember { mutableStateOf("") }

    var adminSection by remember { mutableStateOf("News") }

    Column(modifier = Modifier.fillMaxSize()) {
        AnritScreenHeader(
            title = if (isHi) "प्रोफ़ाइल, सिंक व एडमिन" else "Profile, Sync & Admin",
            subtitle = if (isAdmin) "Verified Admin: Anchal Datoli" else if (currentUser != null) "Signed in: ${currentUser.email}" else "Free Guest Access (No Login Required)",
            language = language,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Optional Account & Cloud Sync Card
            item {
                GlassCard3D(accentColor = if (currentUser != null) EmeraldSuccess else NeonCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NeonBadge(
                            text = if (currentUser != null) "GOOGLE CLOUD SYNC ON" else "GUEST MODE (ALL FEATURES FREE)",
                            color = if (currentUser != null) EmeraldSuccess else NeonCyan
                        )
                        if (isAdmin) {
                            NeonBadge(text = "ANCHAL DATOLI ADMIN", color = AmberGold)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (currentUser == null) {
                        OutlinedTextField(
                            value = nameDraft,
                            onValueChange = { nameDraft = it },
                            label = { Text(if (isHi) "छात्र का नाम (स्थानीय)" else "Student Display Name (Local)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onUpdateStudentName(nameDraft) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(if (isHi) "नाम सहेजें" else "Save Name", color = StarlightWhite)
                            }
                            GlowingActionButton(
                                text = if (signInBusy) (if (isHi) "साइन इन..." else "Signing in...")
                                else (if (isHi) "Google से साइन इन" else "Sign in with Google"),
                                icon = Icons.Default.Login,
                                enabled = !signInBusy,
                                onClick = {
                                    signInBusy = true
                                    authError = null
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onAuthSuccess = { signInBusy = false },
                                        onAuthError = { msg -> signInBusy = false; authError = msg },
                                        onAuthCancelled = { signInBusy = false }
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_google_signin_btn")
                            )
                        }
                    } else {
                        Text(
                            text = "${currentUser.displayName ?: "Student"} (${currentUser.email ?: ""})",
                            style = MaterialTheme.typography.titleMedium,
                            color = StarlightWhite
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                signOutUser(credentialManager, scope)
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("sign_out_btn")
                        ) {
                            Icon(Icons.Default.Logout, null, tint = CoralError)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isHi) "साइन आउट (अतिथि मोड)" else "Sign Out to Guest Mode", color = CoralError)
                        }
                    }
                    authError?.let { Text(it, color = CoralError, modifier = Modifier.padding(top = 6.dp)) }
                }
            }

            // Free Usage & Infrastructure Disclosure (Requirement 13)
            item {
                GlassCard3D(accentColor = ElectricPurple) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, tint = NeonCyan)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isHi) "100% निःशुल्क उपयोग व पारदर्शिता" else "100% Free Education & Cost Transparency",
                            style = MaterialTheme.typography.titleMedium,
                            color = StarlightWhite
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isHi) {
                            "ANRIT STUDY (निर्माता: आंचल दातोली) छात्रों के लिए पूर्णतः निःशुल्क है — कोई सब्सक्रिप्शन या पेड कोर्स नहीं। AI, क्लाउड सिंक और लाइव RSS/YouTube के लिए निःशुल्क/ओपन सर्विसेस व Firebase Spark/AI Logic का उपयोग होता है; यदि भविष्य में ट्रैफ़िक मुफ्त सीमा (quota) से अधिक हो तो केवल इंफ्रास्ट्रक्चर होस्टिंग लागत लागू हो सकती है।"
                        } else {
                            "ANRIT STUDY (Created by Anchal Datoli) has zero paid courses, zero subscriptions, and zero locked student features. Core storage runs locally on-device via Room; live news & YouTube search use open public feeds; AI & optional sync use Firebase AI Logic & Firestore free-tier quotas (external cloud infrastructure fees only apply to the project owner if usage exceeds free-tier limits)."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistSlate
                    )
                }
            }

            // Admin Announcements / Notifications Feed
            if (cloudNotifications.isNotEmpty()) {
                item {
                    Text(if (isHi) "सूचनाएँ व अलर्ट" else "Official Announcements", style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                }
                items(cloudNotifications, key = { it.id }) { n ->
                    GlassCard3D(accentColor = AmberGold) {
                        NeonBadge(text = n.tag, color = AmberGold)
                        Spacer(Modifier.height(4.dp))
                        Text(n.title, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                        Text(n.body, style = MaterialTheme.typography.bodyMedium, color = MistSlate)
                    }
                }
            }

            // User Feedback Submission
            item {
                GlassCard3D(accentColor = NeonCyan) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Feedback, null, tint = NeonCyan)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isHi) "आंचल दातोली को फ़ीडबैक भेजें" else "Send Feedback to Anchal Datoli", style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("GENERAL", "CONTENT", "FEATURE", "BUG").forEach { cat ->
                            FilterChip(selected = fbCategory == cat, onClick = { fbCategory = cat }, label = { Text(cat) })
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = fbMessage,
                        onValueChange = { fbMessage = it },
                        label = { Text(if (isHi) "अपना सुझाव या समस्या लिखें..." else "Write your suggestion or issue...") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    GlowingActionButton(
                        text = if (isHi) "फ़ीडबैक सबमिट करें" else "Submit Feedback",
                        enabled = fbMessage.isNotBlank(),
                        onClick = {
                            onSubmitFeedback(fbCategory, fbMessage)
                            fbMessage = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (localFeedback.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Recent: ${localFeedback.first().message} (${localFeedback.first().status})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistSlate
                        )
                    }
                }
            }

            // Secure Admin Dashboard for Anchal Datoli
            item {
                GlassCard3D(accentColor = AmberGold) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, null, tint = AmberGold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isHi) "सुरक्षित एडमिन डैशबोर्ड (Anchal Datoli)" else "Secure Admin Dashboard (Anchal Datoli)",
                            style = MaterialTheme.typography.titleLarge,
                            color = StarlightWhite
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    if (!isAdmin) {
                        Text(
                            text = if (isHi) "एडमिन नियंत्रण अनलॉक करने के लिए सत्यापित एडमिन Google खाते ($ADMIN_EMAIL) से साइन इन करें।"
                            else "Protected by Firebase Auth & Firestore Security Rules. Sign in with the verified admin account ($ADMIN_EMAIL) to publish news, notes, MCQs, YouTube resources, notifications, and review feedback.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSlate
                        )
                    } else {
                        val tabs = listOf("News", "Materials", "Questions", "YouTube", "Alerts", "Feedback", "App Content")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tabs.forEach { t ->
                                FilterChip(selected = adminSection == t, onClick = { adminSection = t }, label = { Text(t) })
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        AdminEditorPanel(
                            section = adminSection,
                            cloudFeedback = cloudFeedback,
                            onPublishNews = onAdminPublishNews,
                            onPublishMaterial = onAdminPublishMaterial,
                            onPublishQuestion = onAdminPublishQuestion,
                            onPublishYouTube = onAdminPublishYouTube,
                            onPublishNotification = onAdminPublishNotification,
                            onUpdateConfig = onAdminUpdateConfig,
                            onResolveFeedback = onAdminResolveFeedback
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminEditorPanel(
    section: String,
    cloudFeedback: List<FsFeedback>,
    onPublishNews: (String, String, String, String, String, String, Boolean) -> Unit,
    onPublishMaterial: (String, String, String, String, String) -> Unit,
    onPublishQuestion: (String, String, String, String, List<String>, Int, String, String) -> Unit,
    onPublishYouTube: (String, String, String, String, String) -> Unit,
    onPublishNotification: (String, String, String) -> Unit,
    onUpdateConfig: (String, String, String) -> Unit,
    onResolveFeedback: (String, String, String) -> Unit
) {
    when (section) {
        "News" -> {
            var title by remember { mutableStateOf("") }
            var summary by remember { mutableStateOf("") }
            var category by remember { mutableStateOf("Breaking News") }
            var source by remember { mutableStateOf("PIB India") }
            var url by remember { mutableStateOf("https://pib.gov.in") }
            var breaking by remember { mutableStateOf(true) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Headline") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("Verified Source Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Original Source URL") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Mark Breaking", color = StarlightWhite, modifier = Modifier.weight(1f))
                    Switch(checked = breaking, onCheckedChange = { breaking = it })
                }
                GlowingActionButton(
                    text = "Publish Verified News",
                    icon = Icons.Default.Publish,
                    enabled = title.isNotBlank() && summary.isNotBlank(),
                    onClick = {
                        onPublishNews(title, summary, category, "BOTH", source, url, breaking)
                        title = ""; summary = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        "Materials" -> {
            var title by remember { mutableStateOf("") }
            var examOrClass by remember { mutableStateOf("HSSC CET") }
            var subject by remember { mutableStateOf("Haryana GK") }
            var content by remember { mutableStateOf("") }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Note Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = examOrClass, onValueChange = { examOrClass = it }, label = { Text("Exam / Class") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Study Content") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                GlowingActionButton(
                    text = "Publish Study Material",
                    icon = Icons.Default.Publish,
                    enabled = title.isNotBlank() && content.isNotBlank(),
                    onClick = {
                        onPublishMaterial(title, examOrClass, subject, "BOTH", content)
                        title = ""; content = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        "Questions" -> {
            var exam by remember { mutableStateOf("HSSC CET") }
            var subject by remember { mutableStateOf("Haryana GK") }
            var q by remember { mutableStateOf("") }
            var optA by remember { mutableStateOf("") }
            var optB by remember { mutableStateOf("") }
            var optC by remember { mutableStateOf("") }
            var optD by remember { mutableStateOf("") }
            var correctIdx by remember { mutableStateOf("0") }
            var exp by remember { mutableStateOf("") }
            var pyq by remember { mutableStateOf("") }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = exam, onValueChange = { exam = it }, label = { Text("Exam") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = q, onValueChange = { q = it }, label = { Text("Question") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = correctIdx, onValueChange = { correctIdx = it.filter { c -> c.isDigit() } }, label = { Text("Correct Index (0-3)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = exp, onValueChange = { exp = it }, label = { Text("Explanation") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = pyq, onValueChange = { pyq = it }, label = { Text("PYQ Tag (optional)") }, modifier = Modifier.fillMaxWidth())
                GlowingActionButton(
                    text = "Publish Practice Question",
                    icon = Icons.Default.Publish,
                    enabled = q.isNotBlank() && optA.isNotBlank() && optB.isNotBlank() && exp.isNotBlank(),
                    onClick = {
                        onPublishQuestion(exam, subject, "EN", q, listOf(optA, optB, optC.ifBlank { "None" }, optD.ifBlank { "All" }), correctIdx.toIntOrNull() ?: 0, exp, pyq)
                        q = ""; optA = ""; optB = ""; optC = ""; optD = ""; exp = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        "YouTube" -> {
            var title by remember { mutableStateOf("") }
            var channel by remember { mutableStateOf("") }
            var videoId by remember { mutableStateOf("") }
            var examOrClass by remember { mutableStateOf("SSC") }
            var subject by remember { mutableStateOf("Maths") }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Lesson Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = channel, onValueChange = { channel = it }, label = { Text("Channel Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = videoId, onValueChange = { videoId = it }, label = { Text("YouTube Video ID (e.g. dQw4w9WgXcQ)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = examOrClass, onValueChange = { examOrClass = it }, label = { Text("Class / Exam") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
                GlowingActionButton(
                    text = "Publish YouTube Resource",
                    icon = Icons.Default.Publish,
                    enabled = title.isNotBlank() && videoId.isNotBlank(),
                    onClick = {
                        onPublishYouTube(title, channel.ifBlank { "ANRIT Curated" }, videoId.trim(), examOrClass, subject)
                        title = ""; videoId = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        "Alerts" -> {
            var title by remember { mutableStateOf("") }
            var body by remember { mutableStateOf("") }
            var tag by remember { mutableStateOf("Exam Alert") }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Notification Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = tag, onValueChange = { tag = it }, label = { Text("Tag") }, modifier = Modifier.fillMaxWidth())
                GlowingActionButton(
                    text = "Publish & Notify",
                    icon = Icons.Default.Publish,
                    enabled = title.isNotBlank() && body.isNotBlank(),
                    onClick = {
                        onPublishNotification(title, body, tag)
                        title = ""; body = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        "Feedback" -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (cloudFeedback.isEmpty()) {
                    Text("No cloud feedback submissions yet.", color = MistSlate)
                }
                cloudFeedback.forEach { fb ->
                    var reply by remember(fb.id) { mutableStateOf(fb.adminReply.orEmpty()) }
                    GlassCard3D(accentColor = NeonCyan) {
                        NeonBadge(text = "${fb.category} • ${fb.status.uppercase()}", color = AmberGold)
                        Spacer(Modifier.height(4.dp))
                        Text("${fb.authorName}: ${fb.message}", color = StarlightWhite)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = reply, onValueChange = { reply = it }, label = { Text("Admin Reply") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        GlowingActionButton(
                            text = "Mark Resolved",
                            onClick = { onResolveFeedback(fb.id, "resolved", reply) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        else -> {
            var banner by remember { mutableStateOf("ANRIT STUDY — 100% Free Education by Anchal Datoli") }
            var quote by remember { mutableStateOf("Knowledge grows when shared freely.") }
            var msg by remember { mutableStateOf("Keep practicing daily!") }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = banner, onValueChange = { banner = it }, label = { Text("Dashboard Banner Text") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = quote, onValueChange = { quote = it }, label = { Text("Daily Quote") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = msg, onValueChange = { msg = it }, label = { Text("Creator Message") }, modifier = Modifier.fillMaxWidth())
                GlowingActionButton(
                    text = "Update App Content",
                    icon = Icons.Default.Publish,
                    onClick = { onUpdateConfig(banner, quote, msg) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
