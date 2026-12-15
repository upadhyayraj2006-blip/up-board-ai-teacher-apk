package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Student",
    val email: String? = null,
    val board: String = "UP_BOARD",
    val studentClass: String = "CLASS_12",
    val stream: String = "SCIENCE_PCM",
    val subjects: List<String> = listOf("Physics", "Chemistry", "Mathematics", "English", "Hindi"),
    val preferredLanguage: String = "en",
    val studyGoal: String = "Score 90%+ in UP Board Class 12",
    val examDate: String? = "2027-02-24",
    val dailyStudyMinutes: Long = 180L,
    val totalStudyMinutes: Long = 0L,
    val testsCompleted: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "displayName" to displayName.trim().ifBlank { "Student" }.take(80),
            "email" to email?.take(160),
            "board" to board.take(40),
            "studentClass" to studentClass.take(30),
            "stream" to stream.take(40),
            "subjects" to subjects.take(10),
            "preferredLanguage" to if (preferredLanguage == "hi") "hi" else "en",
            "studyGoal" to studyGoal.take(300),
            "examDate" to examDate?.take(30),
            "dailyStudyMinutes" to dailyStudyMinutes.coerceIn(15L, 720L),
            "totalStudyMinutes" to totalStudyMinutes.coerceAtLeast(0L),
            "testsCompleted" to testsCompleted.coerceAtLeast(0L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class MistakeEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "Physics",
    val chapter: String = "",
    val category: String = "DIFFICULT_QUESTION",
    val title: String = "",
    val questionText: String = "",
    val solutionNotes: String = "",
    val formula: String = "",
    val mastered: Boolean = false,
    val reviewCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "subject" to subject.trim().ifBlank { "Physics" }.take(50),
        "chapter" to chapter.trim().take(120),
        "category" to if (category in ALLOWED_MISTAKE_CATEGORIES) category else "DIFFICULT_QUESTION",
        "title" to title.trim().ifBlank { "Untitled Note" }.take(200),
        "questionText" to questionText.trim().take(4000),
        "solutionNotes" to solutionNotes.trim().take(6000),
        "formula" to formula.trim().take(1000),
        "mastered" to mastered,
        "reviewCount" to reviewCount.coerceIn(0L, 10000L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    companion object {
        val ALLOWED_MISTAKE_CATEGORIES = setOf(
            "INCORRECT_ANSWER",
            "DIFFICULT_QUESTION",
            "IMPORTANT_FORMULA",
            "WEAK_TOPIC",
            "PERSONAL_NOTE",
        )
    }
}

@Keep
@IgnoreExtraProperties
data class StudyTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val planTitle: String = "",
    val dayLabel: String = "Day 1",
    val subject: String = "Physics",
    val chapter: String = "",
    val taskDescription: String = "",
    val taskType: String = "CONCEPT",
    val durationMinutes: Long = 45L,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "planTitle" to planTitle.trim().ifBlank { "Study Plan" }.take(120),
        "dayLabel" to dayLabel.trim().ifBlank { "Day 1" }.take(40),
        "subject" to subject.trim().ifBlank { "Physics" }.take(50),
        "chapter" to chapter.trim().take(120),
        "taskDescription" to taskDescription.trim().ifBlank { "Revise chapter concepts" }.take(500),
        "taskType" to if (taskType in ALLOWED_TASK_TYPES) taskType else "CONCEPT",
        "durationMinutes" to durationMinutes.coerceIn(5L, 360L),
        "completed" to completed,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    companion object {
        val ALLOWED_TASK_TYPES = setOf("CONCEPT", "REVISION", "PRACTICE", "BREAK")
    }
}

@Keep
@IgnoreExtraProperties
data class MockTestResult(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "Physics",
    val chapter: String = "",
    val testType: String = "SUBJECT_WISE",
    val contentSource: String = "AI_GENERATED",
    val totalQuestions: Long = 5L,
    val correctCount: Long = 0L,
    val scorePercent: Long = 0L,
    val durationSeconds: Long = 0L,
    val summaryNotes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val safeTotal = totalQuestions.coerceIn(1L, 50L)
        val safeCorrect = correctCount.coerceIn(0L, safeTotal)
        val safePercent = scorePercent.coerceIn(0L, 100L)
        return mapOf(
            "userId" to uid,
            "subject" to subject.trim().ifBlank { "Physics" }.take(50),
            "chapter" to chapter.trim().take(120),
            "testType" to if (testType in setOf("SUBJECT_WISE", "CHAPTER_WISE", "MIXED")) testType else "SUBJECT_WISE",
            "contentSource" to if (contentSource in setOf("VERIFIED_CURATED", "AI_GENERATED")) contentSource else "AI_GENERATED",
            "totalQuestions" to safeTotal,
            "correctCount" to safeCorrect,
            "scorePercent" to safePercent,
            "durationSeconds" to durationSeconds.coerceIn(0L, 14400L),
            "summaryNotes" to summaryNotes.trim().take(2000),
            "createdAt" to FieldValue.serverTimestamp(),
        )
    }
}

@Keep
@IgnoreExtraProperties
data class PaperAnalysisRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "Physics",
    val paperTitle: String = "",
    val sourceType: String = "TEXT",
    val paperCount: Long = 1L,
    val verifiedStatsAvailable: Boolean = false,
    val reportSummary: String = "",
    val topChapters: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "subject" to subject.trim().ifBlank { "Physics" }.take(50),
        "paperTitle" to paperTitle.trim().ifBlank { "Question Paper Analysis" }.take(200),
        "sourceType" to if (sourceType in setOf("PDF", "IMAGE", "TEXT")) sourceType else "TEXT",
        "paperCount" to paperCount.coerceIn(1L, 30L),
        "verifiedStatsAvailable" to verifiedStatsAvailable,
        "reportSummary" to reportSummary.trim().ifBlank { "Analysis completed." }.take(12000),
        "topChapters" to topChapters.take(15),
        "createdAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class TutorMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "Physics",
    val mode: String = "TEXT_TUTOR",
    val language: String = "en",
    val question: String = "",
    val answer: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "subject" to subject.trim().ifBlank { "Physics" }.take(50),
        "mode" to if (mode in setOf("TEXT_TUTOR", "PHOTO_SOLVER", "VOICE_TUTOR")) mode else "TEXT_TUTOR",
        "language" to if (language == "hi") "hi" else "en",
        "question" to question.trim().ifBlank { "Question" }.take(4000),
        "answer" to answer.trim().ifBlank { "Response" }.take(12000),
        "createdAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class StudentFeedback(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "SUPPORT",
    val message: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "category" to if (category in setOf("BUG", "CONTENT_ERROR", "FEATURE", "SUPPORT")) category else "SUPPORT",
        "message" to message.trim().take(2000),
        "status" to "OPEN",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class CuratedContent(
    @DocumentId val id: String = "",
    val contentType: String = "CHAPTER",
    val board: String = "UP_BOARD",
    val studentClass: String = "CLASS_12",
    val subject: String = "Physics",
    val title: String = "",
    val body: String = "",
    val year: Long? = null,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(adminUid: String): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "contentType" to if (contentType in setOf("SUBJECT", "CHAPTER", "VERIFIED_PAPER", "QUESTION")) contentType else "CHAPTER",
            "board" to board.trim().ifBlank { "UP_BOARD" }.take(40),
            "studentClass" to studentClass.trim().ifBlank { "CLASS_12" }.take(30),
            "subject" to subject.trim().ifBlank { "Physics" }.take(50),
            "title" to title.trim().ifBlank { "Untitled Content" }.take(200),
            "body" to body.trim().ifBlank { "Content" }.take(12000),
            "year" to year?.coerceIn(2000L, 2035L),
            "published" to published,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

// --- STRUCTURED AI DOMAIN MODELS (IN-MEMORY / UI) ---

data class PaperChapterBreakdown(
    val chapter: String,
    val questionCount: Int,
    val marksEstimate: String,
    val keyTopics: List<String>,
)

data class StructuredPaperReport(
    val summary: String,
    val verifiedDataNote: String,
    val verifiedStatsAvailable: Boolean,
    val disclaimer: String,
    val chapters: List<PaperChapterBreakdown>,
    val repeatedOrSimilarQuestions: List<String>,
    val questionTypeBreakdown: List<String>,
    val revisionPriorities: List<String>,
)

data class GeneratedStudyPlanItem(
    val dayLabel: String,
    val subject: String,
    val chapter: String,
    val taskDescription: String,
    val taskType: String,
    val durationMinutes: Int,
)

data class GeneratedStudyPlan(
    val planTitle: String,
    val weeklyOverview: String,
    val breakStrategy: String,
    val tasks: List<GeneratedStudyPlanItem>,
)

data class MockQuestion(
    val id: Int,
    val questionType: String, // "MCQ" or "SHORT_ANSWER"
    val questionText: String,
    val options: List<String>, // empty for SHORT_ANSWER
    val correctOptionIndex: Int, // -1 for SHORT_ANSWER
    val expectedKeywords: List<String>, // for SHORT_ANSWER auto-evaluation
    val modelAnswer: String,
    val explanation: String,
    val chapter: String,
    val contentSource: String, // "VERIFIED_CURATED" or "AI_GENERATED"
)
