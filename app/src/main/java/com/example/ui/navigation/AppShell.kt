package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.core.LocalAppStrings
import com.example.core.VoiceController
import com.example.data.ai.FirebaseAiService
import com.example.data.model.StudentProfile
import com.example.data.model.UiState
import com.example.data.repository.StudentRepository
import com.example.ui.screens.AdminConsoleScreen
import com.example.ui.screens.AiTeacherScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HelpSupportScreen
import com.example.ui.screens.MistakeNotebookScreen
import com.example.ui.screens.MockTestScreen
import com.example.ui.screens.OfflineStatusBanner
import com.example.ui.screens.PaperAnalyzerScreen
import com.example.ui.screens.PhotoSolverScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudyPlannerScreen
import com.example.ui.screens.VoiceTeacherScreen
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.StudentDataViewModel
import com.example.ui.viewmodel.StudyToolsViewModel
import com.example.ui.viewmodel.TutorViewModel
import com.google.firebase.firestore.FirebaseFirestore

object AppRoutes {
    const val ROUTE_DASHBOARD = "dashboard"
    const val ROUTE_AI_TEACHER = "ai_teacher"
    const val ROUTE_EXAM_PREP = "exam_prep"
    const val ROUTE_STUDY_PLANNER = "study_planner"
    const val ROUTE_MISTAKE_NOTEBOOK = "mistake_notebook"
    const val ROUTE_PHOTO_SOLVER = "photo_solver"
    const val ROUTE_VOICE_TEACHER = "voice_teacher"
    const val ROUTE_PROFILE = "profile"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_HELP = "help_support"
    const val ROUTE_ADMIN = "admin_console"
}

private data class TopTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
fun AuthenticatedAppShell(
    currentUserId: String,
    isHindi: Boolean,
    themeMode: ThemeMode,
    voiceAutoSpeak: Boolean,
    isOnline: Boolean,
    onSelectLanguage: (String) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onToggleVoiceAutoSpeak: (Boolean) -> Unit,
    onSignOut: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val voiceController = remember(context) { VoiceController(context) }

    DisposableEffect(voiceController) {
        onDispose { voiceController.release() }
    }

    val sharedAiService = remember { FirebaseAiService() }

    val dataViewModel: StudentDataViewModel = viewModel(
        key = "data_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                StudentDataViewModel(StudentRepository(db), currentUserId)
            }
        },
    )

    val tutorViewModel: TutorViewModel = viewModel(
        key = "tutor_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                TutorViewModel(sharedAiService, StudentRepository(db), currentUserId)
            }
        },
    )

    val toolsViewModel: StudyToolsViewModel = viewModel(
        key = "tools_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                StudyToolsViewModel(sharedAiService, StudentRepository(db), currentUserId)
            }
        },
    )

    val profileState by dataViewModel.profileState.collectAsStateWithLifecycle()
    val mistakesState by dataViewModel.mistakesState.collectAsStateWithLifecycle()
    val tasksState by dataViewModel.tasksState.collectAsStateWithLifecycle()
    val mockTestsState by dataViewModel.mockTestsState.collectAsStateWithLifecycle()
    val paperAnalysesState by dataViewModel.paperAnalysesState.collectAsStateWithLifecycle()
    val chatHistoryState by dataViewModel.chatHistoryState.collectAsStateWithLifecycle()
    val myFeedbackState by dataViewModel.myFeedbackState.collectAsStateWithLifecycle()
    val curatedState by dataViewModel.curatedContentState.collectAsStateWithLifecycle()
    val adminFeedbackState by dataViewModel.adminFeedbackState.collectAsStateWithLifecycle()
    val isAdmin by dataViewModel.isAdmin.collectAsStateWithLifecycle()
    val actionMessage by dataViewModel.actionMessage.collectAsStateWithLifecycle()

    val tutorState by tutorViewModel.uiState.collectAsStateWithLifecycle()
    val voiceState by voiceController.state.collectAsStateWithLifecycle()
    val photoState by toolsViewModel.photoState.collectAsStateWithLifecycle()
    val paperState by toolsViewModel.paperState.collectAsStateWithLifecycle()
    val plannerState by toolsViewModel.plannerState.collectAsStateWithLifecycle()
    val mockSessionState by toolsViewModel.mockState.collectAsStateWithLifecycle()

    var examPrepTabIndex by remember { mutableIntStateOf(0) } // 0 = Paper Analyzer, 1 = Mock Tests
    val langCode = if (isHindi) "hi" else "en"
    val profile = (profileState as? UiState.Success)?.data ?: StudentProfile(userId = currentUserId)

    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            dataViewModel.clearActionMessage()
        }
    }

    val topTabs = listOf(
        TopTabItem(AppRoutes.ROUTE_DASHBOARD, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        TopTabItem(AppRoutes.ROUTE_AI_TEACHER, strings.navTeacher, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_tutor"),
        TopTabItem(AppRoutes.ROUTE_EXAM_PREP, strings.navExamPrep, Icons.Filled.Analytics, Icons.Outlined.Analytics, "nav_exam_prep"),
        TopTabItem(AppRoutes.ROUTE_STUDY_PLANNER, strings.navPlanner, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_planner"),
        TopTabItem(AppRoutes.ROUTE_MISTAKE_NOTEBOOK, strings.navNotebook, Icons.Filled.Book, Icons.Outlined.Book, "nav_notebook"),
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showTopLevelChrome = currentRoute in topTabs.map { it.route }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showTopLevelChrome && !isWideScreen) {
                    NavigationBar {
                        topTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showTopLevelChrome && isWideScreen) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        topTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (showTopLevelChrome) {
                        OfflineStatusBanner(isOnline = isOnline)
                    }

                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = AppRoutes.ROUTE_DASHBOARD,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 920.dp),
                        ) {
                            composable(AppRoutes.ROUTE_DASHBOARD) {
                                DashboardScreen(
                                    profileState = profileState,
                                    tasksState = tasksState,
                                    mistakesState = mistakesState,
                                    mockTestsState = mockTestsState,
                                    curatedState = curatedState,
                                    isHindi = isHindi,
                                    onToggleLanguage = onSelectLanguage,
                                    onOpenTutor = { navigateTopTab(AppRoutes.ROUTE_AI_TEACHER) },
                                    onOpenPhotoSolver = { navController.navigate(AppRoutes.ROUTE_PHOTO_SOLVER) },
                                    onOpenVoiceTeacher = { navController.navigate(AppRoutes.ROUTE_VOICE_TEACHER) },
                                    onOpenPaperAnalyzer = {
                                        examPrepTabIndex = 0
                                        navigateTopTab(AppRoutes.ROUTE_EXAM_PREP)
                                    },
                                    onOpenMockTests = {
                                        examPrepTabIndex = 1
                                        navigateTopTab(AppRoutes.ROUTE_EXAM_PREP)
                                    },
                                    onOpenPlanner = { navigateTopTab(AppRoutes.ROUTE_STUDY_PLANNER) },
                                    onOpenNotebook = { navigateTopTab(AppRoutes.ROUTE_MISTAKE_NOTEBOOK) },
                                    onOpenProfile = { navController.navigate(AppRoutes.ROUTE_PROFILE) },
                                    onOpenSettings = { navController.navigate(AppRoutes.ROUTE_SETTINGS) },
                                    onOpenHelp = { navController.navigate(AppRoutes.ROUTE_HELP) },
                                    onToggleTask = { task, done -> dataViewModel.toggleTaskCompleted(task, done) },
                                )
                            }

                            composable(AppRoutes.ROUTE_AI_TEACHER) {
                                AiTeacherScreen(
                                    tutorState = tutorState,
                                    voiceState = voiceState,
                                    voiceController = voiceController,
                                    profile = profile,
                                    chatHistoryState = chatHistoryState,
                                    isHindi = isHindi,
                                    isOnline = isOnline,
                                    onToggleLanguage = onSelectLanguage,
                                    onSelectSubject = tutorViewModel::selectSubject,
                                    onSendQuestion = { q, bmp ->
                                        tutorViewModel.sendQuestion(
                                            question = q,
                                            languageCode = langCode,
                                            studentClass = profile.studentClass,
                                            board = profile.board,
                                            attachedImage = bmp,
                                        )
                                    },
                                    onClearChat = tutorViewModel::clearSession,
                                    onSaveToNotebook = { entry -> dataViewModel.addMistake(entry, strings.savedToNotebook) },
                                    onOpenPhotoSolver = { navController.navigate(AppRoutes.ROUTE_PHOTO_SOLVER) },
                                    onOpenVoiceTeacher = { navController.navigate(AppRoutes.ROUTE_VOICE_TEACHER) },
                                )
                            }

                            composable(AppRoutes.ROUTE_EXAM_PREP) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    SingleChoiceSegmentedButtonRow(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                    ) {
                                        SegmentedButton(
                                            selected = examPrepTabIndex == 0,
                                            onClick = { examPrepTabIndex = 0 },
                                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                                            modifier = Modifier.testTag("segment_paper_analyzer"),
                                        ) {
                                            Text(strings.paperAnalyzer)
                                        }
                                        SegmentedButton(
                                            selected = examPrepTabIndex == 1,
                                            onClick = { examPrepTabIndex = 1 },
                                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                                            modifier = Modifier.testTag("segment_mock_tests"),
                                        ) {
                                            Text(strings.mockTests)
                                        }
                                    }
                                    if (examPrepTabIndex == 0) {
                                        PaperAnalyzerScreen(
                                            analyzerState = paperState,
                                            savedReportsState = paperAnalysesState,
                                            isHindi = isHindi,
                                            isOnline = isOnline,
                                            onAnalyze = { subj, title, src, text, imgs, count ->
                                                toolsViewModel.analyzePapers(
                                                    subject = subj,
                                                    paperTitle = title,
                                                    sourceType = src,
                                                    pastedText = text,
                                                    images = imgs,
                                                    paperCount = count,
                                                    languageCode = langCode,
                                                )
                                            },
                                            onDeleteReport = { id -> dataViewModel.deletePaperAnalysis(id) },
                                        )
                                    } else {
                                        MockTestScreen(
                                            sessionState = mockSessionState,
                                            historyState = mockTestsState,
                                            isHindi = isHindi,
                                            isOnline = isOnline,
                                            onStartCurated = { subj -> toolsViewModel.startCuratedMockTest(subj, isHindi) },
                                            onStartAiTest = { subj, ch, cnt, shortAns ->
                                                toolsViewModel.startAiMockTest(subj, ch, cnt, shortAns, langCode)
                                            },
                                            onSelectMcq = toolsViewModel::selectMcqOption,
                                            onUpdateShortAnswer = toolsViewModel::updateShortAnswer,
                                            onSubmitTest = toolsViewModel::submitMockTest,
                                            onExitTest = toolsViewModel::exitMockTest,
                                            onSaveMistake = { entry -> dataViewModel.addMistake(entry, strings.savedToNotebook) },
                                        )
                                    }
                                }
                            }

                            composable(AppRoutes.ROUTE_STUDY_PLANNER) {
                                StudyPlannerScreen(
                                    tasksState = tasksState,
                                    plannerState = plannerState,
                                    profile = profile,
                                    isHindi = isHindi,
                                    isOnline = isOnline,
                                    onGeneratePlan = { mins, subjs, weak, date, goal ->
                                        toolsViewModel.generateAndSaveStudyPlan(
                                            dailyMinutes = mins,
                                            subjects = subjs,
                                            weakChapters = weak,
                                            examDate = date,
                                            goal = goal,
                                            languageCode = langCode,
                                            onSaved = {},
                                        )
                                    },
                                    onAddManualTask = { task ->
                                        dataViewModel.addStudyTasks(
                                            listOf(task),
                                            if (isHindi) "स्टडी टास्क जोड़ा गया!" else "Study task added!",
                                        )
                                    },
                                    onToggleTask = dataViewModel::toggleTaskCompleted,
                                    onDeleteTask = dataViewModel::deleteStudyTask,
                                )
                            }

                            composable(AppRoutes.ROUTE_MISTAKE_NOTEBOOK) {
                                MistakeNotebookScreen(
                                    mistakesState = mistakesState,
                                    isHindi = isHindi,
                                    onAddMistake = { entry -> dataViewModel.addMistake(entry, strings.savedToNotebook) },
                                    onUpdateMistake = { entry -> dataViewModel.updateMistake(entry) },
                                    onDeleteMistake = { id ->
                                        dataViewModel.deleteMistake(id, if (isHindi) "नोट हटाया गया।" else "Note deleted.")
                                    },
                                )
                            }

                            composable(AppRoutes.ROUTE_PHOTO_SOLVER) {
                                PhotoSolverScreen(
                                    photoState = photoState,
                                    voiceState = voiceState,
                                    voiceController = voiceController,
                                    isHindi = isHindi,
                                    isOnline = isOnline,
                                    onBack = { navController.popBackStack() },
                                    onSolve = { bmp, subj, hint ->
                                        toolsViewModel.solvePhoto(bmp, subj, langCode, hint)
                                    },
                                    onReset = toolsViewModel::resetPhotoSolver,
                                    onSaveToNotebook = { entry -> dataViewModel.addMistake(entry, strings.savedToNotebook) },
                                )
                            }

                            composable(AppRoutes.ROUTE_VOICE_TEACHER) {
                                VoiceTeacherScreen(
                                    tutorState = tutorState,
                                    voiceState = voiceState,
                                    voiceController = voiceController,
                                    isHindi = isHindi,
                                    isOnline = isOnline,
                                    onToggleLanguage = onSelectLanguage,
                                    onSelectSubject = tutorViewModel::selectSubject,
                                    onAskVoiceQuestion = { spoken ->
                                        tutorViewModel.sendQuestion(
                                            question = spoken,
                                            languageCode = langCode,
                                            studentClass = profile.studentClass,
                                            board = profile.board,
                                            mode = "VOICE_TUTOR",
                                            onCompleteAnswer = { reply ->
                                                if (voiceAutoSpeak) {
                                                    voiceController.speak(reply, langCode)
                                                }
                                            },
                                        )
                                    },
                                    onSaveToNotebook = { entry -> dataViewModel.addMistake(entry, strings.savedToNotebook) },
                                    onBack = { navController.popBackStack() },
                                )
                            }

                            composable(AppRoutes.ROUTE_PROFILE) {
                                ProfileScreen(
                                    profile = profile,
                                    isHindi = isHindi,
                                    onSaveProfile = { updated ->
                                        dataViewModel.saveProfile(
                                            updated,
                                            if (isHindi) "प्रोफ़ाइल सहेजी गई!" else "Profile saved!",
                                        )
                                    },
                                    onLanguageChanged = onSelectLanguage,
                                    onBack = { navController.popBackStack() },
                                )
                            }

                            composable(AppRoutes.ROUTE_SETTINGS) {
                                SettingsScreen(
                                    themeMode = themeMode,
                                    isHindi = isHindi,
                                    voiceAutoSpeak = voiceAutoSpeak,
                                    isAdmin = isAdmin,
                                    onSelectTheme = onSelectTheme,
                                    onSelectLanguage = onSelectLanguage,
                                    onToggleVoiceAutoSpeak = onToggleVoiceAutoSpeak,
                                    onOpenAdmin = { navController.navigate(AppRoutes.ROUTE_ADMIN) },
                                    onOpenHelp = { navController.navigate(AppRoutes.ROUTE_HELP) },
                                    onSignOut = {
                                        voiceController.stopListening()
                                        voiceController.stopSpeaking()
                                        onSignOut()
                                    },
                                    onDeleteAccount = {
                                        dataViewModel.deleteAccount(onComplete = onSignOut)
                                    },
                                    onBack = { navController.popBackStack() },
                                )
                            }

                            composable(AppRoutes.ROUTE_HELP) {
                                HelpSupportScreen(
                                    myFeedbackState = myFeedbackState,
                                    isHindi = isHindi,
                                    onSubmitFeedback = { cat, msg ->
                                        dataViewModel.submitFeedback(
                                            cat,
                                            msg,
                                            if (isHindi) "आपकी रिपोर्ट सफलतापूर्वक भेजी गई!" else "Feedback submitted successfully!",
                                        )
                                    },
                                    onBack = { navController.popBackStack() },
                                )
                            }

                            composable(AppRoutes.ROUTE_ADMIN) {
                                AdminConsoleScreen(
                                    isAdmin = isAdmin,
                                    curatedState = curatedState,
                                    feedbackState = adminFeedbackState,
                                    isHindi = isHindi,
                                    onAddCuratedContent = { content ->
                                        dataViewModel.addCuratedContent(content, "Curated content published!")
                                    },
                                    onUpdateFeedbackStatus = dataViewModel::updateFeedbackStatus,
                                    onBack = { navController.popBackStack() },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
