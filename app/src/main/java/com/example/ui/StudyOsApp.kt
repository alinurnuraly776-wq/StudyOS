package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.curriculum.SubjectsCatalog
import com.example.data.local.LocalAuthService
import com.example.data.local.LocalStudyRepository
import com.example.data.local.StudyLocalDatabase
import com.example.data.model.QuizDifficulty
import com.example.data.model.UserProfile
import com.example.data.repository.AiTutorRepository
import com.example.data.repository.StudyRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOutStudyOs
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AlgebraSpotlightScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.QuizCenterScreen
import com.example.ui.screens.StudyScreen
import com.example.ui.screens.ToolDestination
import com.example.ui.screens.ToolsRouterScreen
import com.example.ui.theme.CoralRed
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.StudyOsTheme
import com.example.ui.theme.SunnyAmber
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

sealed interface StudySession {
    val uid: String
    val displayName: String

    data class GoogleCloudSession(
        override val uid: String,
        override val displayName: String
    ) : StudySession

    data class LocalDeviceSession(
        override val uid: String,
        val username: String,
        override val displayName: String
    ) : StudySession
}

enum class MainTab(
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    HOME("Главная", Icons.Filled.Home, "nav_home"),
    STUDY("Учёба", Icons.AutoMirrored.Filled.MenuBook, "nav_study"),
    QUIZZES("Тесты", Icons.Filled.Quiz, "nav_quizzes"),
    TOOLS("Сервисы", Icons.Filled.Build, "nav_tools"),
    AI_TUTOR("ИИ-Чат", Icons.Filled.AutoAwesome, "nav_ai")
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val localDb = remember(appContext) { StudyLocalDatabase.getInstance(appContext) }
    val localAuthService = remember(appContext, localDb) {
        LocalAuthService(appContext, localDb.studyLocalDao())
    }

    val firebaseAuthFlow = remember { Firebase.auth.authStateFlow() }
    val firebaseUser by firebaseAuthFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
    val localUser by localAuthService.activeSessionFlow.collectAsStateWithLifecycle(initialValue = null)

    val activeSession: StudySession? = when {
        firebaseUser != null -> StudySession.GoogleCloudSession(
            uid = firebaseUser!!.uid,
            displayName = firebaseUser!!.displayName ?: "Ученик"
        )
        localUser != null -> StudySession.LocalDeviceSession(
            uid = localUser!!.userId,
            username = localUser!!.username,
            displayName = localUser!!.displayName
        )
        else -> null
    }

    if (activeSession == null) {
        StudyOsTheme(darkTheme = false) {
            AuthScreen(
                localAuthService = localAuthService,
                onAuthSuccess = {}
            )
        }
    } else {
        key(activeSession.uid) {
            StudyOsAuthenticatedShell(
                session = activeSession,
                localAuthService = localAuthService
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudyOsAuthenticatedShell(
    session: StudySession,
    localAuthService: LocalAuthService
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val viewModel: StudyOsViewModel = viewModel(
        key = session.uid,
        factory = viewModelFactory {
            initializer {
                val repo = when (session) {
                    is StudySession.GoogleCloudSession -> StudyRepository(appContext)
                    is StudySession.LocalDeviceSession -> LocalStudyRepository(
                        StudyLocalDatabase.getInstance(appContext).studyLocalDao()
                    )
                }
                StudyOsViewModel(
                    repository = repo,
                    aiRepository = AiTutorRepository(),
                    currentUserId = session.uid,
                    defaultDisplayName = session.displayName
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val lessonProgressState by viewModel.lessonProgressState.collectAsStateWithLifecycle()
    val quizResultsState by viewModel.quizResultsState.collectAsStateWithLifecycle()
    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val homeworkState by viewModel.homeworkState.collectAsStateWithLifecycle()
    val calcHistoryState by viewModel.calcHistoryState.collectAsStateWithLifecycle()
    val activeQuiz by viewModel.activeQuiz.collectAsStateWithLifecycle()
    val calcExpression by viewModel.calcExpression.collectAsStateWithLifecycle()
    val calcPreview by viewModel.calcResultPreview.collectAsStateWithLifecycle()
    val calcError by viewModel.calcError.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val aiStreamingText by viewModel.aiStreamingText.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val aiConnectionState by viewModel.aiConnectionState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val lessonProgress = (lessonProgressState as? UiState.Success)?.data.orEmpty()
    val quizResults = (quizResultsState as? UiState.Success)?.data.orEmpty()
    val notes = (notesState as? UiState.Success)?.data.orEmpty()
    val homework = (homeworkState as? UiState.Success)?.data.orEmpty()
    val calcHistory = (calcHistoryState as? UiState.Success)?.data.orEmpty()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var activeLessonId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAlgebraSpotlight by rememberSaveable { mutableStateOf(false) }
    var activeTool by rememberSaveable { mutableStateOf(ToolDestination.HUB) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val openLesson: (String, String) -> Unit = { subjectId, lessonId ->
        viewModel.openLesson(subjectId, lessonId)
        activeLessonId = lessonId
    }

    val openTool: (String) -> Unit = { toolKey ->
        activeLessonId = null
        showAlgebraSpotlight = false
        currentTab = MainTab.TOOLS
        activeTool = when (toolKey) {
            "calculator" -> ToolDestination.CALCULATOR
            "notes" -> ToolDestination.NOTES
            else -> ToolDestination.HUB
        }
    }

    StudyOsTheme(darkTheme = profile?.darkModeEnabled == true) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_studyos_logo),
                                    contentDescription = "Логотип StudyOS",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Text(
                                    text = "StudyOS",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        },
                        actions = {
                            Surface(
                                color = SunnyAmber.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = SunnyAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${profile?.totalPoints ?: 0}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showSettingsDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("open_settings_button")
                            ) {
                                Icon(Icons.Filled.Settings, contentDescription = "Профиль и настройки")
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            MainTab.entries.forEach { tab ->
                                val isSelected = currentTab == tab && activeLessonId == null && !showAlgebraSpotlight
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = {
                                        activeLessonId = null
                                        showAlgebraSpotlight = false
                                        if (tab != MainTab.TOOLS) activeTool = ToolDestination.HUB
                                        currentTab = tab
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            MainTab.entries.forEach { tab ->
                                val isSelected = currentTab == tab && activeLessonId == null && !showAlgebraSpotlight
                                NavigationRailItem(
                                    selected = isSelected,
                                    onClick = {
                                        activeLessonId = null
                                        showAlgebraSpotlight = false
                                        if (tab != MainTab.TOOLS) activeTool = ToolDestination.HUB
                                        currentTab = tab
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 920.dp)
                        ) {
                            val selectedLesson = activeLessonId?.let { SubjectsCatalog.findLesson(it) }
                            when {
                                selectedLesson != null -> {
                                    val isDone = lessonProgress.any { it.lessonId == selectedLesson.id && it.completed }
                                    LessonDetailScreen(
                                        lesson = selectedLesson,
                                        isCompleted = isDone,
                                        onBack = { activeLessonId = null },
                                        onMarkCompleted = { score ->
                                            viewModel.completeLesson(selectedLesson.id, selectedLesson.subjectId, score)
                                        },
                                        onStartLessonQuiz = {
                                            val lessonTitle = selectedLesson.title
                                            val subjectId = selectedLesson.subjectId
                                            val lessonId = selectedLesson.id
                                            val grade = selectedLesson.grade
                                            activeLessonId = null
                                            showAlgebraSpotlight = false
                                            currentTab = MainTab.QUIZZES
                                            viewModel.startQuiz(
                                                subjectId = subjectId,
                                                lessonId = lessonId,
                                                topicTitle = lessonTitle,
                                                difficulty = QuizDifficulty.MEDIUM,
                                                grade = grade,
                                                questionCount = 10
                                            )
                                        }
                                    )
                                }

                                showAlgebraSpotlight -> {
                                    AlgebraSpotlightScreen(
                                        lessonProgress = lessonProgress,
                                        onBack = { showAlgebraSpotlight = false },
                                        onOpenLesson = openLesson,
                                        onStartAlgebraMarathon = { topic, count ->
                                            showAlgebraSpotlight = false
                                            currentTab = MainTab.QUIZZES
                                            viewModel.startAlgebraMarathon(topic, count)
                                        }
                                    )
                                }

                                else -> when (currentTab) {
                                    MainTab.HOME -> HomeScreen(
                                        profile = profile,
                                        lessonProgress = lessonProgress,
                                        quizResults = quizResults,
                                        homework = homework,
                                        onSelectGrade = viewModel::setSelectedGrade,
                                        onOpenStudy = { currentTab = MainTab.STUDY },
                                        onOpenAlgebra = { showAlgebraSpotlight = true },
                                        onOpenQuizCenter = { currentTab = MainTab.QUIZZES },
                                        onOpenLesson = openLesson,
                                        onOpenTool = openTool,
                                        onOpenAiTutor = { currentTab = MainTab.AI_TUTOR }
                                    )

                                    MainTab.STUDY -> StudyScreen(
                                        selectedGrade = profile?.selectedGrade ?: 8,
                                        lastLessonId = profile?.lastLessonId,
                                        lessonProgress = lessonProgress,
                                        onOpenAlgebraSpotlight = { showAlgebraSpotlight = true },
                                        onOpenLesson = openLesson,
                                        onStartSubjectQuiz = { subjectId, lessonId, title ->
                                            currentTab = MainTab.QUIZZES
                                            viewModel.startQuiz(
                                                subjectId = subjectId,
                                                lessonId = lessonId,
                                                topicTitle = title,
                                                difficulty = QuizDifficulty.MEDIUM,
                                                grade = profile?.selectedGrade ?: 8,
                                                questionCount = 10
                                            )
                                        }
                                    )

                                    MainTab.QUIZZES -> QuizCenterScreen(
                                        selectedGrade = profile?.selectedGrade ?: 8,
                                        activeSession = activeQuiz,
                                        quizResults = quizResults,
                                        onStartQuiz = viewModel::startQuiz,
                                        onStartAlgebraTopic = viewModel::startAlgebraMarathon,
                                        onSelectOption = viewModel::selectQuizOption,
                                        onCheckAnswer = viewModel::checkCurrentQuizAnswer,
                                        onNextQuestion = viewModel::nextQuizQuestion,
                                        onRestartQuiz = viewModel::restartCurrentQuiz,
                                        onCloseQuiz = viewModel::closeQuiz
                                    )

                                    MainTab.TOOLS -> ToolsRouterScreen(
                                        activeTool = activeTool,
                                        onSelectTool = { activeTool = it },
                                        profile = profile,
                                        lessonProgress = lessonProgress,
                                        quizResults = quizResults,
                                        notes = notes,
                                        homework = homework,
                                        calcExpression = calcExpression,
                                        calcPreview = calcPreview,
                                        calcError = calcError,
                                        calcHistory = calcHistory,
                                        timerState = timerState,
                                        onCalcInput = viewModel::onCalcInput,
                                        onSelectCalcHistory = viewModel::setCalcFromHistory,
                                        onClearCalcHistory = viewModel::clearCalculatorHistory,
                                        onSaveNote = viewModel::saveNote,
                                        onToggleNotePin = viewModel::toggleNotePin,
                                        onDeleteNote = viewModel::deleteNote,
                                        onSetTimerPreset = viewModel::setTimerPreset,
                                        onToggleTimer = viewModel::toggleTimerRunning,
                                        onResetTimer = viewModel::resetTimer,
                                        onAddHomework = viewModel::addHomework,
                                        onToggleHomework = viewModel::toggleHomework,
                                        onDeleteHomework = viewModel::deleteHomework
                                    )

                                    MainTab.AI_TUTOR -> AiTutorScreen(
                                        messages = aiMessages,
                                        streamingText = aiStreamingText,
                                        aiError = aiError,
                                        connectionState = aiConnectionState,
                                        onCheckHealth = viewModel::checkAiHealth,
                                        onSendMessage = viewModel::sendAiMessage,
                                        onClearChat = viewModel::clearAiChat
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showSettingsDialog) {
            ProfileSettingsDialog(
                session = session,
                profile = profile,
                localAuthService = localAuthService,
                onSelectGrade = viewModel::setSelectedGrade,
                onToggleDarkMode = viewModel::toggleDarkMode,
                onDismiss = { showSettingsDialog = false }
            )
        }
    }
}

@Composable
private fun ProfileSettingsDialog(
    session: StudySession,
    profile: UserProfile?,
    localAuthService: LocalAuthService,
    onSelectGrade: (Int) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val currentGrade = profile?.selectedGrade ?: 8
    val darkEnabled = profile?.darkModeEnabled == true
    val accountSubtitle = when (session) {
        is StudySession.GoogleCloudSession -> "Облачный профиль (Google)"
        is StudySession.LocalDeviceSession -> "Профиль ученика (без Gmail)"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Профиль и настройки") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SkyBluePrimary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (profile?.displayName ?: session.displayName).take(1).uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = SkyBluePrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text(profile?.displayName ?: session.displayName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            accountSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = SkyBluePrimary
                        )
                        Text(
                            "Набрано баллов: ${profile?.totalPoints ?: 0}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text("Класс обучения", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items((1..11).toList()) { grade ->
                        FilterChip(
                            selected = grade == currentGrade,
                            onClick = { onSelectGrade(grade) },
                            label = { Text("$grade") }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.DarkMode, contentDescription = null, tint = SkyBluePrimary)
                        Text("Вечерняя тема", style = MaterialTheme.typography.bodyLarge)
                    }
                    Switch(
                        checked = darkEnabled,
                        onCheckedChange = onToggleDarkMode,
                        modifier = Modifier.testTag("dark_mode_switch")
                    )
                }

                Button(
                    onClick = {
                        onDismiss()
                        when (session) {
                            is StudySession.GoogleCloudSession -> signOutStudyOs(credentialManager, scope)
                            is StudySession.LocalDeviceSession -> scope.launch {
                                localAuthService.signOutLocal()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralRed, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Выйти из аккаунта")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть")
            }
        }
    )
}
