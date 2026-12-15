package com.example

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.core.AppStrings
import com.example.core.LocalAppStrings
import com.example.data.model.MistakeEntry
import com.example.data.model.StudentProfile
import com.example.data.model.StudyTask
import com.example.data.model.UiState
import com.example.data.model.UpBoardCurriculum
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MistakeNotebookScreen
import com.example.ui.screens.MockTestScreen
import com.example.ui.screens.OfflineStatusBanner
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.UpBoardAiTeacherTheme
import com.example.ui.viewmodel.MockTestSessionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appNameStringResource_matchesUpBoardAiTeacher() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("UP Board AI Teacher", appName)
    }

    @Test
    fun dashboardScreen_rendersStudentSummaryAndTriggersLanguageToggle() {
        var toggledLang: String? = null
        val sampleProfile = StudentProfile(
            displayName = "Riya Sharma",
            board = "UP_BOARD",
            studentClass = "CLASS_12",
            stream = "SCIENCE_PCM",
            dailyStudyMinutes = 180L,
            testsCompleted = 4L,
        )
        val sampleTasks = listOf(
            StudyTask(
                id = "t1",
                dayLabel = "Day 1",
                subject = "Physics",
                chapter = "Electrostatics",
                taskDescription = "Revise Gauss Law derivations",
                durationMinutes = 45L,
                completed = false,
            ),
        )

        composeTestRule.setContent {
            UpBoardAiTeacherTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalAppStrings provides AppStrings(isHindi = false)) {
                    DashboardScreen(
                        profileState = UiState.Success(sampleProfile),
                        tasksState = UiState.Success(sampleTasks),
                        mistakesState = UiState.Success(emptyList()),
                        mockTestsState = UiState.Success(emptyList()),
                        curatedState = UiState.Success(emptyList()),
                        isHindi = false,
                        onToggleLanguage = { toggledLang = it },
                        onOpenTutor = {},
                        onOpenPhotoSolver = {},
                        onOpenVoiceTeacher = {},
                        onOpenPaperAnalyzer = {},
                        onOpenMockTests = {},
                        onOpenPlanner = {},
                        onOpenNotebook = {},
                        onOpenProfile = {},
                        onOpenSettings = {},
                        onOpenHelp = {},
                        onToggleTask = { _, _ -> },
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dashboard_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Namaste, Riya").assertIsDisplayed()
        composeTestRule.onNodeWithTag("language_toggle_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("hi", toggledLang)
    }

    @Test
    fun mistakeNotebookScreen_filtersBySearchAndTogglesRevisionMode() {
        val entries = listOf(
            MistakeEntry(
                id = "m1",
                subject = "Physics",
                chapter = "Current Electricity",
                title = "Kirchhoff Loop Rule Sign Convention",
                questionText = "How to choose sign for EMF across a cell?",
                solutionNotes = "Going from - to + gives +E.",
                formula = "ΣV = 0",
            ),
            MistakeEntry(
                id = "m2",
                subject = "Chemistry",
                chapter = "Solutions",
                title = "Raoult Law Positive Deviation",
                questionText = "Give an example of positive deviation.",
                solutionNotes = "Ethanol + Acetone mixture.",
            ),
        )

        composeTestRule.setContent {
            UpBoardAiTeacherTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalAppStrings provides AppStrings(isHindi = false)) {
                    MistakeNotebookScreen(
                        mistakesState = UiState.Success(entries),
                        isHindi = false,
                        onAddMistake = {},
                        onUpdateMistake = {},
                        onDeleteMistake = {},
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Kirchhoff Loop Rule Sign Convention").assertIsDisplayed()
        composeTestRule.onNodeWithTag("notebook_search_input").performTextInput("Raoult")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Raoult Law Positive Deviation").assertIsDisplayed()
        composeTestRule.onNodeWithTag("notebook_revision_mode_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Reveal", substring = true).assertIsDisplayed()
    }

    @Test
    fun mockTestScreen_displaysCuratedActiveQuestionsWithVerifiedBadge() {
        val curatedQuestions = UpBoardCurriculum.getVerifiedCuratedQuestions("Physics", isHindi = false)
        var submitted = false

        composeTestRule.setContent {
            UpBoardAiTeacherTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalAppStrings provides AppStrings(isHindi = false)) {
                    MockTestScreen(
                        sessionState = MockTestSessionState(
                            active = true,
                            subject = "Physics",
                            contentSource = "VERIFIED_CURATED",
                            questions = curatedQuestions,
                            remainingSeconds = 240,
                        ),
                        historyState = UiState.Success(emptyList()),
                        isHindi = false,
                        isOnline = false,
                        onStartCurated = {},
                        onStartAiTest = { _, _, _, _ -> },
                        onSelectMcq = { _, _ -> },
                        onUpdateShortAnswer = { _, _ -> },
                        onSubmitTest = { submitted = true },
                        onExitTest = {},
                        onSaveMistake = {},
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mock_test_active_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Verified Curated Content").assertIsDisplayed()
        composeTestRule.onNodeWithText("04:00").assertIsDisplayed()
        assertTrue(curatedQuestions.isNotEmpty())
        assertEquals(false, submitted)
    }

    @Test
    fun offlineStatusBanner_rendersOnlyWhenOffline() {
        composeTestRule.setContent {
            UpBoardAiTeacherTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalAppStrings provides AppStrings(isHindi = true)) {
                    OfflineStatusBanner(isOnline = false)
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("offline_banner").assertIsDisplayed()
    }

    @Test
    fun onboardingScreen_nextBackDotsAndGetStartedNavigateAllPages() {
        var completed = false

        composeTestRule.setContent {
            UpBoardAiTeacherTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalAppStrings provides AppStrings(isHindi = false)) {
                    OnboardingScreen(
                        isHindi = false,
                        onToggleLanguage = {},
                        onComplete = { completed = true },
                    )
                }
            }
        }

        // Slide 0
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_page_0").assertIsDisplayed()
        composeTestRule.onNodeWithText("Personal AI Tutor for UP Board").assertIsDisplayed()
        composeTestRule.onNodeWithText("Next").assertIsDisplayed()
        assertFalse(completed)

        // Tap Next -> Slide 1
        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_page_1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Previous Paper Analyzer & Smart Planner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_back_button").assertIsDisplayed()

        // Tap Back -> Slide 0
        composeTestRule.onNodeWithTag("onboarding_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_page_0").assertIsDisplayed()

        // Tap Dot 2 -> Slide 2 ("Get Started")
        composeTestRule.onNodeWithTag("onboarding_dot_2").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_page_2").assertIsDisplayed()
        composeTestRule.onNodeWithText("Mock Tests & Synced Mistake Notebook").assertIsDisplayed()
        composeTestRule.onNodeWithText("Get Started").assertIsDisplayed()
        assertFalse(completed)

        // Tap Get Started -> completes onboarding
        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue("Expected onboarding onComplete to fire after Get Started", completed)
    }

    @Test
    fun onboardingScreen_skipAndLanguageToggleWorkImmediately() {
        var completed = false

        composeTestRule.setContent {
            var isHindi by remember { mutableStateOf(false) }
            UpBoardAiTeacherTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalAppStrings provides AppStrings(isHindi = isHindi)) {
                    OnboardingScreen(
                        isHindi = isHindi,
                        onToggleLanguage = { code -> isHindi = (code == "hi") },
                        onComplete = { completed = true },
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Personal AI Tutor for UP Board").assertIsDisplayed()

        // Toggle language to Hindi
        composeTestRule.onNodeWithTag("language_toggle_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("यूपी बोर्ड का पर्सनल AI टीचर").assertIsDisplayed()

        // Tap Skip -> immediately calls onComplete
        composeTestRule.onNodeWithTag("onboarding_skip_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue("Expected Skip button to immediately complete onboarding", completed)
    }

    @Test
    fun onboardingScreen_fullNextNextGetStartedCompletesFlow() {
        var stepCountCompleted = 0

        composeTestRule.setContent {
            var onboardingDone by remember { mutableStateOf(false) }
            UpBoardAiTeacherTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalAppStrings provides AppStrings(isHindi = false)) {
                    if (!onboardingDone) {
                        OnboardingScreen(
                            isHindi = false,
                            onToggleLanguage = {},
                            onComplete = {
                                stepCountCompleted += 1
                                onboardingDone = true
                            },
                        )
                    } else {
                        OfflineStatusBanner(isOnline = false)
                    }
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_page_1").assertIsDisplayed()

        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_page_2").assertIsDisplayed()

        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, stepCountCompleted)
        composeTestRule.onNodeWithTag("offline_banner").assertIsDisplayed()
    }
}
