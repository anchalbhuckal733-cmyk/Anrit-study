package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.AppLanguage
import com.example.core.NotificationHelper
import com.example.core.attemptAutoSignIn
import com.example.core.configureAppCheck
import com.example.core.isVerifiedAdmin
import com.example.ui.components.FuturisticBackground
import com.example.ui.screens.AiCodingLabScreen
import com.example.ui.screens.AiInterviewScreen
import com.example.ui.screens.AiMemoryNotesScreen
import com.example.ui.screens.AiPodcastScreen
import com.example.ui.screens.AiQuizBattleScreen
import com.example.ui.screens.AiResumeMakerScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.DailyPracticeScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExamPrepScreen
import com.example.ui.screens.InteractiveMap3DScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.ProfileAdminScreen
import com.example.ui.screens.StudyAssistantScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.screens.YouTubeFinderScreen
import com.example.ui.theme.AnritStudyTheme
import com.example.ui.theme.CosmosNavy
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.MistSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarlightWhite
import com.example.viewmodel.AiLabsViewModel
import com.example.viewmodel.MainViewModel

object AnritRoutes {
    const val WELCOME = "welcome"
    const val DASHBOARD = "dashboard"
    const val STUDY_ASSISTANT = "study_assistant"
    const val EXAM_PREP = "exam_prep"
    const val NEWS = "news"
    const val YOUTUBE = "youtube"
    const val MAPS_3D = "maps_3d"
    const val DAILY_PRACTICE = "daily_practice"
    const val LAB_INTERVIEW = "lab_interview"
    const val LAB_BATTLE = "lab_battle"
    const val LAB_PODCAST = "lab_podcast"
    const val LAB_RESUME = "lab_resume"
    const val LAB_CODING = "lab_coding"
    const val LAB_MEMORY = "lab_memory"
    const val PLANNER = "planner"
    const val BOOKMARKS = "bookmarks"
    const val PROFILE_ADMIN = "profile_admin"
}

private data class BottomNavTab(
    val route: String,
    val labelEn: String,
    val labelHi: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Mandatory: Initialize Firebase App Check before edge-to-edge, setContent, or ViewModels
        configureAppCheck(this, intent)
        NotificationHelper.ensureChannel(this)
        enableEdgeToEdge()

        setContent {
            AnritStudyApp()
        }
    }
}

@Composable
fun AnritStudyApp(
    mainViewModel: MainViewModel = viewModel(),
    aiLabsViewModel: AiLabsViewModel = viewModel()
) {
    val language by mainViewModel.language.collectAsStateWithLifecycle()
    val currentUser by mainViewModel.currentUser.collectAsStateWithLifecycle()
    val studentName by mainViewModel.studentName.collectAsStateWithLifecycle()
    val dailyNotificationsEnabled by mainViewModel.dailyNotificationsEnabled.collectAsStateWithLifecycle()
    val progress by mainViewModel.progress.collectAsStateWithLifecycle()
    val bookmarks by mainViewModel.bookmarks.collectAsStateWithLifecycle()
    val plannerTasks by mainViewModel.plannerTasks.collectAsStateWithLifecycle()
    val localFeedback by mainViewModel.localFeedback.collectAsStateWithLifecycle()

    val studyAnswerState by mainViewModel.studyAnswerState.collectAsStateWithLifecycle()
    val studyMessages by mainViewModel.studyMessages.collectAsStateWithLifecycle()
    val selectedNewsCategory by mainViewModel.selectedNewsCategory.collectAsStateWithLifecycle()
    val newsState by mainViewModel.newsState.collectAsStateWithLifecycle()
    val newsAiState by mainViewModel.newsAiState.collectAsStateWithLifecycle()
    val youTubeState by mainViewModel.youTubeState.collectAsStateWithLifecycle()

    val aiQuizState by mainViewModel.aiQuizState.collectAsStateWithLifecycle()
    val aiQuizLoading by mainViewModel.aiQuizLoading.collectAsStateWithLifecycle()
    val aiQuizError by mainViewModel.aiQuizError.collectAsStateWithLifecycle()

    val cloudMaterials by mainViewModel.cloudMaterials.collectAsStateWithLifecycle()
    val cloudQuestions by mainViewModel.cloudQuestions.collectAsStateWithLifecycle()
    val cloudYouTube by mainViewModel.cloudYouTube.collectAsStateWithLifecycle()
    val cloudNotifications by mainViewModel.cloudNotifications.collectAsStateWithLifecycle()
    val cloudCuratedNews by mainViewModel.cloudCuratedNews.collectAsStateWithLifecycle()
    val cloudConfig by mainViewModel.cloudConfig.collectAsStateWithLifecycle()
    val cloudFeedback by mainViewModel.cloudFeedbackList.collectAsStateWithLifecycle()
    val statusBanner by mainViewModel.statusBanner.collectAsStateWithLifecycle()

    // AI Labs states
    val interviewTurns by aiLabsViewModel.interviewTurns.collectAsStateWithLifecycle()
    val interviewLoading by aiLabsViewModel.interviewLoading.collectAsStateWithLifecycle()
    val interviewError by aiLabsViewModel.interviewError.collectAsStateWithLifecycle()
    val battleState by aiLabsViewModel.battleQuestions.collectAsStateWithLifecycle()
    val podcastState by aiLabsViewModel.podcastState.collectAsStateWithLifecycle()
    val resumeState by aiLabsViewModel.resumeState.collectAsStateWithLifecycle()
    val codingState by aiLabsViewModel.codingState.collectAsStateWithLifecycle()
    val memoryState by aiLabsViewModel.memoryState.collectAsStateWithLifecycle()
    val savedMemoryNotes by aiLabsViewModel.savedMemoryNotes.collectAsStateWithLifecycle()

    val isHi = language == AppLanguage.HINDI
    val isSignedIn = currentUser != null
    val isAdmin = currentUser.isVerifiedAdmin()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    // Silent sign-in only for previously authorized returning users; guest mode stays instant.
    LaunchedEffect(Unit) {
        attemptAutoSignIn(context, credentialManager, scope) { /* optional cloud sync */ }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearStatusBanner()
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AnritRoutes.WELCOME

    val navTabs = remember {
        listOf(
            BottomNavTab(
                route = AnritRoutes.DASHBOARD,
                labelEn = "Home",
                labelHi = "होम",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                tag = "nav_home"
            ),
            BottomNavTab(
                route = AnritRoutes.STUDY_ASSISTANT,
                labelEn = "Study",
                labelHi = "अध्ययन",
                selectedIcon = Icons.Filled.School,
                unselectedIcon = Icons.Outlined.School,
                tag = "nav_study"
            ),
            BottomNavTab(
                route = AnritRoutes.MAPS_3D,
                labelEn = "Maps",
                labelHi = "मानचित्र",
                selectedIcon = Icons.Filled.Map,
                unselectedIcon = Icons.Outlined.Map,
                tag = "nav_maps"
            ),
            BottomNavTab(
                route = AnritRoutes.NEWS,
                labelEn = "News",
                labelHi = "समाचार",
                selectedIcon = Icons.Filled.Newspaper,
                unselectedIcon = Icons.Outlined.Newspaper,
                tag = "nav_news"
            ),
            BottomNavTab(
                route = AnritRoutes.PROFILE_ADMIN,
                labelEn = "Profile",
                labelHi = "प्रोफ़ाइल",
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person,
                tag = "nav_profile"
            )
        )
    }

    fun navigateTo(route: String) {
        val isBottomTab = navTabs.any { it.route == route }
        navController.navigate(route) {
            if (isBottomTab) {
                popUpTo(AnritRoutes.DASHBOARD) { saveState = true }
                launchSingleTop = true
                restoreState = true
            } else {
                launchSingleTop = true
            }
        }
    }

    AnritStudyTheme(isHindi = isHi) {
        FuturisticBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 840.dp
                val showChrome = currentRoute != AnritRoutes.WELCOME

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.padding(bottom = if (showChrome && !useNavigationRail) 84.dp else 12.dp)
                        )
                    },
                    bottomBar = {
                        if (showChrome && !useNavigationRail) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    NeonCyan.copy(alpha = 0.25f),
                                                    ElectricPurple.copy(alpha = 0.65f),
                                                    NeonCyan.copy(alpha = 0.55f),
                                                    ElectricPurple.copy(alpha = 0.25f)
                                                )
                                            )
                                        )
                                )
                                NavigationBar(
                                    containerColor = CosmosNavy.copy(alpha = 0.96f),
                                    contentColor = StarlightWhite,
                                    tonalElevation = 8.dp,
                                    windowInsets = NavigationBarDefaults.windowInsets,
                                    modifier = Modifier.testTag("bottom_navigation_bar")
                                ) {
                                    navTabs.forEach { tab ->
                                        val selected = currentRoute == tab.route
                                        val label = if (isHi) tab.labelHi else tab.labelEn
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTo(tab.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = label,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = NeonCyan,
                                                selectedTextColor = NeonCyan,
                                                indicatorColor = ElectricPurple.copy(alpha = 0.38f),
                                                unselectedIconColor = MistSlate,
                                                unselectedTextColor = MistSlate
                                            ),
                                            modifier = Modifier.testTag(tab.tag)
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { _ ->
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (showChrome && useNavigationRail) {
                            NavigationRail(
                                containerColor = CosmosNavy.copy(alpha = 0.96f),
                                contentColor = StarlightWhite,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .testTag("navigation_rail")
                            ) {
                                navTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    val label = if (isHi) tab.labelHi else tab.labelEn
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTo(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = NeonCyan,
                                            selectedTextColor = NeonCyan,
                                            indicatorColor = ElectricPurple.copy(alpha = 0.38f),
                                            unselectedIconColor = MistSlate,
                                            unselectedTextColor = MistSlate
                                        ),
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }

                        key(currentUser?.uid ?: "guest") {
                            NavHost(
                                navController = navController,
                                startDestination = AnritRoutes.WELCOME,
                                modifier = Modifier.weight(1f).fillMaxSize(),
                                enterTransition = { fadeIn(animationSpec = tween(220)) },
                                exitTransition = { fadeOut(animationSpec = tween(180)) },
                                popEnterTransition = { EnterTransition.None },
                                popExitTransition = { ExitTransition.None }
                            ) {
                                composable(AnritRoutes.WELCOME) {
                                    WelcomeScreen(
                                        language = language,
                                        isSignedIn = isSignedIn,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onEnterApp = {
                                            navController.navigate(AnritRoutes.DASHBOARD) {
                                                popUpTo(AnritRoutes.WELCOME) { inclusive = true }
                                                launchSingleTop = true
                                            }
                                        }
                                    )
                                }

                                composable(AnritRoutes.DASHBOARD) {
                                    DashboardScreen(
                                        language = language,
                                        studentName = studentName,
                                        isSignedIn = isSignedIn,
                                        isAdmin = isAdmin,
                                        progress = progress,
                                        cloudConfig = cloudConfig,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onNavigate = { route -> navigateTo(route) }
                                    )
                                }

                                composable(AnritRoutes.STUDY_ASSISTANT) {
                                    StudyAssistantScreen(
                                        language = language,
                                        answerState = studyAnswerState,
                                        messages = studyMessages,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onAsk = { q, bmp, grade, subj, fastMode, unlimitedOnly ->
                                            mainViewModel.askStudyAssistant(q, bmp, grade, subj, fastMode, unlimitedOnly)
                                        },
                                        onClearChat = { mainViewModel.clearStudyChat() },
                                        onBookmarkAnswer = { title, subtitle, content ->
                                            mainViewModel.toggleBookmark("AI_ANSWER", title, subtitle, content)
                                        }
                                    )
                                }

                                composable(AnritRoutes.EXAM_PREP) {
                                    ExamPrepScreen(
                                        language = language,
                                        cloudMaterials = cloudMaterials,
                                        cloudQuestions = cloudQuestions,
                                        aiQuestions = aiQuizState,
                                        aiLoading = aiQuizLoading,
                                        aiError = aiQuizError,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onGenerateAiMock = { exam, subject ->
                                            mainViewModel.generateAiPracticeQuiz(exam, subject, 5)
                                        },
                                        onRecordAttempt = { correct ->
                                            mainViewModel.recordQuestionAttempt(correct, isMockTestComplete = false)
                                        },
                                        onBookmarkNote = { title, subtitle, content ->
                                            mainViewModel.toggleBookmark("EXAM_NOTE", title, subtitle, content)
                                        }
                                    )
                                }

                                composable(AnritRoutes.NEWS) {
                                    NewsScreen(
                                        language = language,
                                        selectedCategory = selectedNewsCategory,
                                        newsState = newsState,
                                        newsAiState = newsAiState,
                                        cloudCuratedNews = cloudCuratedNews,
                                        dailyNotificationsEnabled = dailyNotificationsEnabled,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onSelectCategory = { mainViewModel.selectNewsCategory(it) },
                                        onRefresh = { mainViewModel.refreshNews() },
                                        onGenerateAiSummary = { articles ->
                                            mainViewModel.generateDailyNewsSummaryAndQuiz(articles)
                                        },
                                        onToggleNotifications = { enabled ->
                                            mainViewModel.setDailyNotifications(enabled)
                                        },
                                        onRecordQuizAttempt = { correct ->
                                            mainViewModel.recordQuestionAttempt(correct, isMockTestComplete = false)
                                        },
                                        onBookmarkNews = { title, subtitle, content, url ->
                                            mainViewModel.toggleBookmark("NEWS", title, subtitle, content, url)
                                        }
                                    )
                                }

                                composable(AnritRoutes.YOUTUBE) {
                                    YouTubeFinderScreen(
                                        language = language,
                                        youTubeState = youTubeState,
                                        cloudYouTube = cloudYouTube,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onSearch = { query, examOrClass, subject ->
                                            mainViewModel.searchYouTube(query, examOrClass, subject)
                                        },
                                        onBookmarkVideo = { title, channel, desc, url ->
                                            mainViewModel.toggleBookmark("YOUTUBE", title, channel, desc, url)
                                        }
                                    )
                                }

                                composable(AnritRoutes.MAPS_3D) {
                                    InteractiveMap3DScreen(
                                        language = language,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onRecordQuizAttempt = { correct ->
                                            mainViewModel.recordQuestionAttempt(correct, isMockTestComplete = false)
                                        }
                                    )
                                }

                                composable(AnritRoutes.DAILY_PRACTICE) {
                                    DailyPracticeScreen(
                                        language = language,
                                        aiQuestions = aiQuizState,
                                        aiLoading = aiQuizLoading,
                                        aiError = aiQuizError,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onGenerateDailySet = { topic, subject ->
                                            mainViewModel.generateAiPracticeQuiz(topic, subject, 5)
                                        },
                                        onRecordAttempt = { correct, isMock ->
                                            mainViewModel.recordQuestionAttempt(correct, isMock)
                                        }
                                    )
                                }

                                composable(AnritRoutes.LAB_INTERVIEW) {
                                    AiInterviewScreen(
                                        language = language,
                                        turns = interviewTurns,
                                        loading = interviewLoading,
                                        error = interviewError,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onStart = { track ->
                                            aiLabsViewModel.startInterview(track, language)
                                        },
                                        onSendReply = { msg ->
                                            aiLabsViewModel.sendInterviewReply(msg)
                                            mainViewModel.recordStudyXp(10)
                                        }
                                    )
                                }

                                composable(AnritRoutes.LAB_BATTLE) {
                                    AiQuizBattleScreen(
                                        language = language,
                                        battleState = battleState,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onStartBattle = { subject ->
                                            aiLabsViewModel.startQuizBattle(subject, language)
                                        },
                                        onRecordXp = { xp -> mainViewModel.recordStudyXp(xp) }
                                    )
                                }

                                composable(AnritRoutes.LAB_PODCAST) {
                                    AiPodcastScreen(
                                        language = language,
                                        podcastState = podcastState,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onGeneratePodcast = { topic ->
                                            aiLabsViewModel.generatePodcast(topic, language)
                                            mainViewModel.recordStudyXp(15)
                                        }
                                    )
                                }

                                composable(AnritRoutes.LAB_RESUME) {
                                    AiResumeMakerScreen(
                                        language = language,
                                        resumeState = resumeState,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onBuildResume = { name, edu, role, skills, ach ->
                                            aiLabsViewModel.buildResume(name, edu, role, skills, ach, language)
                                            mainViewModel.recordStudyXp(15)
                                        }
                                    )
                                }

                                composable(AnritRoutes.LAB_CODING) {
                                    AiCodingLabScreen(
                                        language = language,
                                        codingState = codingState,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onRunLab = { progLang, codeOrPrompt, mode ->
                                            aiLabsViewModel.runCodingLab(progLang, codeOrPrompt, mode, language)
                                            mainViewModel.recordStudyXp(15)
                                        }
                                    )
                                }

                                composable(AnritRoutes.LAB_MEMORY) {
                                    AiMemoryNotesScreen(
                                        language = language,
                                        memoryState = memoryState,
                                        savedNotes = savedMemoryNotes,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onGenerateNotes = { topic ->
                                            aiLabsViewModel.generateMemoryNotes(topic, language)
                                            mainViewModel.recordStudyXp(15)
                                        },
                                        onDeleteNote = { id -> aiLabsViewModel.deleteMemoryNote(id) }
                                    )
                                }

                                composable(AnritRoutes.PLANNER) {
                                    PlannerScreen(
                                        language = language,
                                        tasks = plannerTasks,
                                        progress = progress,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onAddTask = { title, subj, exam, mins ->
                                            mainViewModel.addPlannerTask(title, subj, exam, mins)
                                        },
                                        onToggleTask = { id, done ->
                                            mainViewModel.togglePlannerTask(id, done)
                                        },
                                        onDeleteTask = { id -> mainViewModel.deletePlannerTask(id) }
                                    )
                                }

                                composable(AnritRoutes.BOOKMARKS) {
                                    BookmarksScreen(
                                        language = language,
                                        bookmarks = bookmarks,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onRemoveBookmark = { id -> mainViewModel.removeBookmark(id) }
                                    )
                                }

                                composable(AnritRoutes.PROFILE_ADMIN) {
                                    ProfileAdminScreen(
                                        language = language,
                                        currentUser = currentUser,
                                        isAdmin = isAdmin,
                                        studentName = studentName,
                                        cloudNotifications = cloudNotifications,
                                        cloudFeedback = cloudFeedback,
                                        localFeedback = localFeedback,
                                        onToggleLanguage = { mainViewModel.toggleLanguage() },
                                        onBack = { navController.popBackStack() },
                                        onUpdateStudentName = { mainViewModel.updateStudentName(it) },
                                        onSubmitFeedback = { cat, msg -> mainViewModel.submitFeedback(cat, msg) },
                                        onAdminPublishNews = { t, s, c, l, src, u, b ->
                                            mainViewModel.adminPublishNews(t, s, c, l, src, u, b)
                                        },
                                        onAdminPublishMaterial = { t, e, s, l, c ->
                                            mainViewModel.adminPublishMaterial(t, e, s, l, c)
                                        },
                                        onAdminPublishQuestion = { ex, su, l, q, opts, ci, exp, pyq ->
                                            mainViewModel.adminPublishQuestion(ex, su, l, q, opts, ci, exp, pyq)
                                        },
                                        onAdminPublishYouTube = { t, ch, vid, ex, su ->
                                            mainViewModel.adminPublishYouTube(t, ch, vid, ex, su)
                                        },
                                        onAdminPublishNotification = { t, b, tag ->
                                            mainViewModel.adminPublishNotification(t, b, tag)
                                        },
                                        onAdminUpdateConfig = { banner, quote, msg ->
                                            mainViewModel.adminUpdateConfig(banner, quote, msg)
                                        },
                                        onAdminResolveFeedback = { id, st, reply ->
                                            mainViewModel.adminResolveFeedback(id, st, reply)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
