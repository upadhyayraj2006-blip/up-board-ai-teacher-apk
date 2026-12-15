package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.FirebaseAiService
import com.example.data.model.GeneratedStudyPlan
import com.example.data.model.MockQuestion
import com.example.data.model.MockTestResult
import com.example.data.model.PaperAnalysisRecord
import com.example.data.model.StructuredPaperReport
import com.example.data.model.StudyTask
import com.example.data.model.TutorMessage
import com.example.data.model.UpBoardCurriculum
import com.example.data.repository.StudentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TOOLS_TAG = "StudyToolsVM"

data class PhotoSolverUiState(
    val loading: Boolean = false,
    val streamingSolution: String = "",
    val finalSolution: String = "",
    val errorMessage: String? = null,
)

data class PaperAnalyzerUiState(
    val loading: Boolean = false,
    val report: StructuredPaperReport? = null,
    val errorMessage: String? = null,
    val savedToCloud: Boolean = false,
)

data class PlannerGeneratorUiState(
    val loading: Boolean = false,
    val generatedPlan: GeneratedStudyPlan? = null,
    val errorMessage: String? = null,
)

data class MockTestSessionState(
    val loading: Boolean = false,
    val active: Boolean = false,
    val submitted: Boolean = false,
    val subject: String = "Physics",
    val chapter: String = "",
    val testType: String = "SUBJECT_WISE",
    val contentSource: String = "VERIFIED_CURATED",
    val questions: List<MockQuestion> = emptyList(),
    val selectedOptions: Map<Int, Int> = emptyMap(),
    val shortAnswers: Map<Int, String> = emptyMap(),
    val remainingSeconds: Int = 300,
    val totalDurationSeconds: Int = 300,
    val correctCount: Int = 0,
    val scorePercent: Int = 0,
    val questionPassMap: Map<Int, Boolean> = emptyMap(),
    val errorMessage: String? = null,
)

class StudyToolsViewModel(
    private val aiService: FirebaseAiService,
    private val repository: StudentRepository,
    private val currentUserId: String,
) : ViewModel() {

    private val _photoState = MutableStateFlow(PhotoSolverUiState())
    val photoState: StateFlow<PhotoSolverUiState> = _photoState.asStateFlow()

    private val _paperState = MutableStateFlow(PaperAnalyzerUiState())
    val paperState: StateFlow<PaperAnalyzerUiState> = _paperState.asStateFlow()

    private val _plannerState = MutableStateFlow(PlannerGeneratorUiState())
    val plannerState: StateFlow<PlannerGeneratorUiState> = _plannerState.asStateFlow()

    private val _mockState = MutableStateFlow(MockTestSessionState())
    val mockState: StateFlow<MockTestSessionState> = _mockState.asStateFlow()

    private var timerJob: Job? = null

    // --- PHOTO SOLVER ---

    fun solvePhoto(
        bitmap: Bitmap,
        subject: String,
        languageCode: String,
        extraHint: String,
    ) {
        _photoState.value = PhotoSolverUiState(loading = true)
        viewModelScope.launch {
            try {
                val solution = aiService.solvePhotoQuestion(
                    bitmap = bitmap,
                    subject = subject,
                    languageCode = languageCode,
                    extraHint = extraHint,
                    onChunk = { partial ->
                        _photoState.value = _photoState.value.copy(streamingSolution = partial)
                    },
                )
                if (solution.isNotBlank()) {
                    _photoState.value = PhotoSolverUiState(
                        loading = false,
                        finalSolution = solution,
                    )
                    repository.saveTutorMessage(
                        TutorMessage(
                            userId = currentUserId,
                            subject = subject,
                            mode = "PHOTO_SOLVER",
                            language = languageCode,
                            question = extraHint.ifBlank { "Photo Question ($subject)" },
                            answer = solution,
                        ),
                    )
                } else {
                    _photoState.value = PhotoSolverUiState(errorMessage = "Could not extract a solution. Please try a clearer image.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TOOLS_TAG, "Photo solver timeout", e)
                _photoState.value = PhotoSolverUiState(errorMessage = "Photo solving timed out. Please retry on a stable connection.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TOOLS_TAG, "Photo solver failed", e)
                _photoState.value = PhotoSolverUiState(errorMessage = e.localizedMessage ?: "Failed to solve photo question.")
            }
        }
    }

    fun resetPhotoSolver() {
        _photoState.value = PhotoSolverUiState()
    }

    // --- PREVIOUS QUESTION PAPER ANALYZER ---

    fun analyzePapers(
        subject: String,
        paperTitle: String,
        sourceType: String,
        pastedText: String,
        images: List<Bitmap>,
        paperCount: Int,
        languageCode: String,
    ) {
        if (pastedText.isBlank() && images.isEmpty()) {
            _paperState.value = PaperAnalyzerUiState(errorMessage = "Please upload a PDF/image or paste question paper text.")
            return
        }
        _paperState.value = PaperAnalyzerUiState(loading = true)
        viewModelScope.launch {
            try {
                val report = aiService.analyzeQuestionPapers(
                    subject = subject,
                    languageCode = languageCode,
                    pastedText = pastedText,
                    images = images,
                    paperCount = paperCount.coerceAtLeast(1),
                )
                val formattedSummary = buildString {
                    appendLine(report.summary)
                    appendLine()
                    appendLine("Data Integrity Note: ${report.verifiedDataNote}")
                    if (report.revisionPriorities.isNotEmpty()) {
                        appendLine()
                        appendLine("Revision Priorities:")
                        report.revisionPriorities.forEach { appendLine("• $it") }
                    }
                }.trim()
                val saveRes = repository.savePaperAnalysis(
                    PaperAnalysisRecord(
                        userId = currentUserId,
                        subject = subject,
                        paperTitle = paperTitle.ifBlank { "$subject Paper Analysis" },
                        sourceType = sourceType,
                        paperCount = paperCount.toLong().coerceAtLeast(1L),
                        verifiedStatsAvailable = report.verifiedStatsAvailable,
                        reportSummary = formattedSummary,
                        topChapters = report.chapters.map { it.chapter }.take(10),
                    ),
                )
                _paperState.value = PaperAnalyzerUiState(
                    loading = false,
                    report = report,
                    savedToCloud = saveRes.isSuccess,
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TOOLS_TAG, "Paper analysis timeout", e)
                _paperState.value = PaperAnalyzerUiState(errorMessage = "Paper analysis timed out. Try fewer pages or retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TOOLS_TAG, "Paper analysis failed", e)
                _paperState.value = PaperAnalyzerUiState(errorMessage = e.localizedMessage ?: "Failed to analyze question paper.")
            }
        }
    }

    // --- PERSONALIZED STUDY PLANNER ---

    fun generateAndSaveStudyPlan(
        dailyMinutes: Int,
        subjects: List<String>,
        weakChapters: String,
        examDate: String,
        goal: String,
        languageCode: String,
        onSaved: (String) -> Unit,
    ) {
        _plannerState.value = PlannerGeneratorUiState(loading = true)
        viewModelScope.launch {
            try {
                val plan = aiService.generateStudyPlan(
                    dailyMinutes = dailyMinutes.coerceIn(30, 600),
                    subjects = subjects.ifEmpty { listOf("Physics", "Chemistry", "Mathematics") },
                    weakChapters = weakChapters,
                    examDate = examDate,
                    goal = goal,
                    languageCode = languageCode,
                )
                val firestoreTasks = plan.tasks.map { item ->
                    StudyTask(
                        userId = currentUserId,
                        planTitle = plan.planTitle,
                        dayLabel = item.dayLabel,
                        subject = item.subject,
                        chapter = item.chapter,
                        taskDescription = item.taskDescription,
                        taskType = item.taskType,
                        durationMinutes = item.durationMinutes.toLong(),
                        completed = false,
                    )
                }
                repository.addStudyTasks(firestoreTasks)
                _plannerState.value = PlannerGeneratorUiState(loading = false, generatedPlan = plan)
                onSaved(plan.planTitle)
            } catch (e: TimeoutCancellationException) {
                Log.e(TOOLS_TAG, "Planner generation timeout", e)
                _plannerState.value = PlannerGeneratorUiState(errorMessage = "Plan generation timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TOOLS_TAG, "Planner generation failed", e)
                _plannerState.value = PlannerGeneratorUiState(errorMessage = e.localizedMessage ?: "Failed to generate study plan.")
            }
        }
    }

    // --- MOCK TEST SYSTEM ---

    fun startCuratedMockTest(subject: String, isHindi: Boolean) {
        timerJob?.cancel()
        val questions = UpBoardCurriculum.getVerifiedCuratedQuestions(subject, isHindi)
        val duration = questions.size * 90
        _mockState.value = MockTestSessionState(
            active = true,
            submitted = false,
            subject = subject,
            chapter = "Verified Fundamentals",
            testType = "SUBJECT_WISE",
            contentSource = "VERIFIED_CURATED",
            questions = questions,
            remainingSeconds = duration,
            totalDurationSeconds = duration,
        )
        startCountdownTimer()
    }

    fun startAiMockTest(
        subject: String,
        chapter: String,
        questionCount: Int,
        includeShortAnswer: Boolean,
        languageCode: String,
    ) {
        timerJob?.cancel()
        _mockState.value = MockTestSessionState(
            loading = true,
            subject = subject,
            chapter = chapter,
            testType = if (chapter.isBlank()) "SUBJECT_WISE" else "CHAPTER_WISE",
            contentSource = "AI_GENERATED",
        )
        viewModelScope.launch {
            try {
                val questions = aiService.generateMockTest(
                    subject = subject,
                    chapter = chapter,
                    questionCount = questionCount,
                    includeShortAnswer = includeShortAnswer,
                    languageCode = languageCode,
                )
                if (questions.isEmpty()) {
                    _mockState.value = _mockState.value.copy(
                        loading = false,
                        errorMessage = "Could not generate questions. Try Verified Offline Test or retry.",
                    )
                    return@launch
                }
                val duration = questions.size * 90
                _mockState.value = MockTestSessionState(
                    loading = false,
                    active = true,
                    submitted = false,
                    subject = subject,
                    chapter = chapter.ifBlank { "Full Syllabus" },
                    testType = if (chapter.isBlank()) "SUBJECT_WISE" else "CHAPTER_WISE",
                    contentSource = "AI_GENERATED",
                    questions = questions,
                    remainingSeconds = duration,
                    totalDurationSeconds = duration,
                )
                startCountdownTimer()
            } catch (e: TimeoutCancellationException) {
                Log.e(TOOLS_TAG, "Mock test generation timeout", e)
                _mockState.value = _mockState.value.copy(
                    loading = false,
                    errorMessage = "Mock test generation timed out. You can also take Verified Curated Tests offline.",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TOOLS_TAG, "Mock test generation failed", e)
                _mockState.value = _mockState.value.copy(
                    loading = false,
                    errorMessage = e.localizedMessage ?: "Failed to generate mock test.",
                )
            }
        }
    }

    private fun startCountdownTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_mockState.value.active && !_mockState.value.submitted && _mockState.value.remainingSeconds > 0) {
                delay(1_000L)
                val next = _mockState.value.remainingSeconds - 1
                _mockState.value = _mockState.value.copy(remainingSeconds = next)
                if (next <= 0) {
                    submitMockTest()
                }
            }
        }
    }

    fun selectMcqOption(questionId: Int, optionIndex: Int) {
        val current = _mockState.value
        if (current.submitted) return
        _mockState.value = current.copy(
            selectedOptions = current.selectedOptions + (questionId to optionIndex),
        )
    }

    fun updateShortAnswer(questionId: Int, text: String) {
        val current = _mockState.value
        if (current.submitted) return
        _mockState.value = current.copy(
            shortAnswers = current.shortAnswers + (questionId to text),
        )
    }

    fun submitMockTest() {
        val current = _mockState.value
        if (!current.active || current.submitted || current.questions.isEmpty()) return
        timerJob?.cancel()

        val passMap = mutableMapOf<Int, Boolean>()
        var correct = 0
        current.questions.forEach { q ->
            val passed = if (q.questionType == "MCQ") {
                current.selectedOptions[q.id] == q.correctOptionIndex
            } else {
                val ans = current.shortAnswers[q.id].orEmpty().lowercase()
                if (ans.length < 8) {
                    false
                } else if (q.expectedKeywords.isEmpty()) {
                    true
                } else {
                    val matched = q.expectedKeywords.count { kw -> ans.contains(kw.lowercase()) }
                    matched >= 2 || (q.expectedKeywords.size == 1 && matched == 1)
                }
            }
            passMap[q.id] = passed
            if (passed) correct++
        }

        val total = current.questions.size
        val percent = ((correct * 100.0) / total).toInt().coerceIn(0, 100)
        val elapsed = (current.totalDurationSeconds - current.remainingSeconds).coerceAtLeast(1)

        _mockState.value = current.copy(
            submitted = true,
            correctCount = correct,
            scorePercent = percent,
            questionPassMap = passMap,
        )

        val missedChapters = current.questions
            .filter { passMap[it.id] != true }
            .map { it.chapter }
            .distinct()
            .joinToString(", ")
        val summary = if (missedChapters.isBlank()) {
            "Excellent mastery! Scored $correct/$total ($percent%)."
        } else {
            "Scored $correct/$total ($percent%). Review chapters: $missedChapters."
        }

        viewModelScope.launch {
            repository.saveMockTestResult(
                MockTestResult(
                    userId = currentUserId,
                    subject = current.subject,
                    chapter = current.chapter,
                    testType = current.testType,
                    contentSource = current.contentSource,
                    totalQuestions = total.toLong(),
                    correctCount = correct.toLong(),
                    scorePercent = percent.toLong(),
                    durationSeconds = elapsed.toLong(),
                    summaryNotes = summary,
                ),
            )
        }
    }

    fun exitMockTest() {
        timerJob?.cancel()
        _mockState.value = MockTestSessionState()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
