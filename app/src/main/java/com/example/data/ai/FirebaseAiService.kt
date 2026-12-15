package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.GeneratedStudyPlan
import com.example.data.model.GeneratedStudyPlanItem
import com.example.data.model.MockQuestion
import com.example.data.model.PaperChapterBreakdown
import com.example.data.model.StructuredPaperReport
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "FirebaseAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class FirebaseAiService {

    private val tutorSystemInstruction = content {
        text(
            """
            You are UP Board AI Teacher, an expert, patient, encouraging Indian academic tutor specializing in UP Board (UPMSP) Class 12 Science (Physics, Chemistry, Mathematics, Biology, English, Hindi) and scalable Indian board/competitive curricula.
            Rules:
            1. Explain concepts step-by-step in simple, clear language matching the student's chosen language (Hindi in clean Devanagari or simple Indian English).
            2. Always show formulas clearly, give concrete relatable examples, and break mathematical derivations into numbered steps.
            3. NEVER invent textbook facts, page numbers, exam dates, or historical exam statistics. If you are uncertain about a specific fact or syllabus detail, explicitly state your uncertainty and advise verifying with the official UPMSP textbook.
            4. When asked to check understanding, ask 1-2 short diagnostic questions and wait for the student's reply.
            """.trimIndent(),
        )
    }

    private fun createGeneralModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = tutorSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private val primaryTutorModel by lazy { createGeneralModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackTutorModel by lazy { createGeneralModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    // --- STRUCTURED SCHEMAS ---

    private val paperReportSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string("Overall paper analysis summary in the requested language."),
            "verifiedDataNote" to Schema.string("Clear explanation distinguishing verified uploaded content from AI-generated estimates."),
            "disclaimer" to Schema.string("Explicit notice that this tool does not predict exact future examination questions."),
            "chapters" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "chapter" to Schema.string("Chapter name"),
                        "questionCount" to Schema.integer("Count of questions observed in the uploaded material"),
                        "marksEstimate" to Schema.string("Observed marks or AI-estimated weightage"),
                        "keyTopics" to Schema.array(Schema.string(), "Key topics seen in this chapter"),
                    ),
                ),
                description = "Chapter-wise distribution observed in the uploaded question paper(s).",
            ),
            "repeatedOrSimilarQuestions" to Schema.array(
                Schema.string(),
                "Repeated or closely related questions across uploaded papers (or state clearly if only 1 paper was provided).",
            ),
            "questionTypeBreakdown" to Schema.array(
                Schema.string(),
                "Breakdown of question types (MCQ, Very Short, Short, Long, Numericals).",
            ),
            "revisionPriorities" to Schema.array(
                Schema.string(),
                "Recommended revision priorities labeled as study recommendations.",
            ),
        ),
    )

    private fun paperConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = paperReportSchema
        maxOutputTokens = 6144
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryPaperModel by lazy {
        Firebase.ai.generativeModel(PRIMARY_MODEL, generationConfig = paperConfig(ThinkingLevel.LOW))
    }
    private val fallbackPaperModel by lazy {
        Firebase.ai.generativeModel(FALLBACK_MODEL, generationConfig = paperConfig(ThinkingLevel.MINIMAL))
    }

    private val studyPlanSchema = Schema.obj(
        properties = mapOf(
            "planTitle" to Schema.string("Short title for the personalized study plan."),
            "weeklyOverview" to Schema.string("Clear weekly strategy summary in the requested language."),
            "breakStrategy" to Schema.string("Healthy break reminder & Pomodoro cadence."),
            "tasks" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "dayLabel" to Schema.string("e.g., Day 1 - Mon"),
                        "subject" to Schema.string("Subject name in English key: Physics, Chemistry, Mathematics, Biology, English, or Hindi"),
                        "chapter" to Schema.string("Chapter or topic name"),
                        "taskDescription" to Schema.string("Actionable study or practice target"),
                        "taskType" to Schema.enumeration(listOf("CONCEPT", "REVISION", "PRACTICE", "BREAK")),
                        "durationMinutes" to Schema.integer("Duration in minutes between 10 and 120"),
                    ),
                ),
                description = "8 to 14 concrete daily/weekly study tasks including break reminders.",
            ),
        ),
    )

    private fun studyPlanConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = studyPlanSchema
        maxOutputTokens = 6144
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryPlannerModel by lazy {
        Firebase.ai.generativeModel(PRIMARY_MODEL, generationConfig = studyPlanConfig(ThinkingLevel.LOW))
    }
    private val fallbackPlannerModel by lazy {
        Firebase.ai.generativeModel(FALLBACK_MODEL, generationConfig = studyPlanConfig(ThinkingLevel.MINIMAL))
    }

    private val mockTestSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "questionType" to Schema.enumeration(listOf("MCQ", "SHORT_ANSWER")),
                        "questionText" to Schema.string("Clear exam question in requested language."),
                        "options" to Schema.array(Schema.string(), "Exactly 4 options for MCQ, or empty array for SHORT_ANSWER"),
                        "correctOptionIndex" to Schema.integer("0-3 for MCQ, or -1 for SHORT_ANSWER"),
                        "expectedKeywords" to Schema.array(Schema.string(), "3-5 scoring keywords for SHORT_ANSWER, or empty for MCQ"),
                        "modelAnswer" to Schema.string("Concise ideal UP Board answer."),
                        "explanation" to Schema.string("Step-by-step explanation of why the answer is correct."),
                        "chapter" to Schema.string("Chapter name."),
                    ),
                ),
            ),
        ),
    )

    private fun mockTestConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = mockTestSchema
        maxOutputTokens = 6144
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryMockModel by lazy {
        Firebase.ai.generativeModel(PRIMARY_MODEL, generationConfig = mockTestConfig(ThinkingLevel.LOW))
    }
    private val fallbackMockModel by lazy {
        Firebase.ai.generativeModel(FALLBACK_MODEL, generationConfig = mockTestConfig(ThinkingLevel.MINIMAL))
    }

    // --- FAILOVER ENGINE ---

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryTutorModel,
        fallback: GenerativeModel = fallbackTutorModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    // --- 1. STREAMING MULTI-TURN AI TEACHER ---

    suspend fun streamTutorReply(
        history: List<Content>,
        userPrompt: String,
        subject: String,
        languageCode: String,
        studentClass: String,
        board: String,
        attachedImage: Bitmap? = null,
        onChunk: (String) -> Unit,
    ): String {
        val langDirective = if (languageCode == "hi") {
            "Respond clearly in simple Hindi (Devanagari script) with standard English scientific terms/symbols in brackets where helpful."
        } else {
            "Respond clearly in simple Indian English suitable for UP Board students."
        }
        val contextualMessage = content("user") {
            if (attachedImage != null) {
                image(attachedImage)
            }
            text(
                "Context: Board=$board, Class=$studentClass, Subject=$subject. $langDirective\n\nStudent Question:\n$userPrompt",
            )
        }

        return runWithFallback(primaryTutorModel, fallbackTutorModel) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(contextualMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }

    // --- 2. PHOTO QUESTION SOLVER ---

    suspend fun solvePhotoQuestion(
        bitmap: Bitmap,
        subject: String,
        languageCode: String,
        extraHint: String,
        onChunk: (String) -> Unit,
    ): String {
        val langDirective = if (languageCode == "hi") {
            "Write the complete solution in simple Hindi (Devanagari) with clear mathematical symbols."
        } else {
            "Write the complete solution in simple English."
        }
        val prompt = content {
            image(bitmap)
            text(
                """
                You are solving a student's photographed UP Board Class 12 ($subject) question.
                $langDirective
                First check image legibility: if the photo is too blurry, dark, cropped, or unreadable to determine the exact question, clearly tell the student what cannot be read and ask them to retake a sharper photo — do NOT guess numbers or invent a question.
                Otherwise provide:
                1. **Recognized Question** (transcribed accurately)
                2. **Given & Key Formula(s)**
                3. **Step-by-Step Solution**
                4. **Final Answer**
                5. **Exam Tip** (one short tip for UP Board full marks)
                Additional student note: ${extraHint.ifBlank { "None" }}
                """.trimIndent(),
            )
        }

        return runWithFallback(primaryTutorModel, fallbackTutorModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }

    // --- 3. PREVIOUS QUESTION PAPER ANALYZER ---

    suspend fun analyzeQuestionPapers(
        subject: String,
        languageCode: String,
        pastedText: String,
        images: List<Bitmap>,
        paperCount: Int,
    ): StructuredPaperReport {
        val verifiedStatsAllowed = paperCount >= 3
        val langInstruction = if (languageCode == "hi") "Write all text fields in simple Hindi (Devanagari)." else "Write all text fields in clear English."

        val prompt = content {
            images.take(6).forEach { bmp -> image(bmp) }
            text(
                """
                Analyze the uploaded UP Board Class 12 ($subject) previous question paper material.
                Number of uploaded paper sets/sources: $paperCount.
                $langInstruction
                CRITICAL ACADEMIC INTEGRITY RULES:
                - NEVER fabricate historical repetition percentages, fake years, or made-up statistics.
                - ${if (verifiedStatsAllowed) "Multiple papers ($paperCount) were provided; report observed frequency strictly from the provided papers and distinguish verified counts from AI study estimates." else "Only $paperCount paper(s) were provided (fewer than 3 verified papers). Explicitly state that historical repetition percentages CANNOT be calculated reliably from fewer than 3 verified papers, and label any importance remarks strictly as AI-Generated Estimates / Study Recommendations."}
                - NEVER claim to predict exact future exam questions.
                - Clearly identify chapter-wise distribution, question types, marks distribution visible in the uploaded content, similar/repeated patterns across uploaded items, and recommended revision priorities.
                ${if (pastedText.isNotBlank()) "\nUploaded/Pasted Paper Text:\n${pastedText.take(10000)}" else ""}
                """.trimIndent(),
            )
        }

        val jsonStr = runWithFallback(primaryPaperModel, fallbackPaperModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString().trim()
        }
        if (jsonStr.isBlank()) throw IllegalStateException("AI returned an empty paper analysis.")

        val obj = JSONObject(jsonStr)
        val chaptersJson = obj.optJSONArray("chapters")
        val chapters = buildList {
            if (chaptersJson != null) {
                for (i in 0 until chaptersJson.length()) {
                    val item = chaptersJson.getJSONObject(i)
                    val topicsArr = item.optJSONArray("keyTopics")
                    val topics = buildList {
                        if (topicsArr != null) {
                            for (t in 0 until topicsArr.length()) add(topicsArr.getString(t))
                        }
                    }
                    add(
                        PaperChapterBreakdown(
                            chapter = item.optString("chapter", "General"),
                            questionCount = item.optInt("questionCount", 1),
                            marksEstimate = item.optString("marksEstimate", "Observed"),
                            keyTopics = topics,
                        ),
                    )
                }
            }
        }

        fun extractList(key: String): List<String> {
            val arr = obj.optJSONArray(key) ?: return emptyList()
            return (0 until arr.length()).map { arr.getString(it) }
        }

        return StructuredPaperReport(
            summary = obj.optString("summary", ""),
            verifiedDataNote = obj.optString("verifiedDataNote", ""),
            verifiedStatsAvailable = verifiedStatsAllowed,
            disclaimer = obj.optString(
                "disclaimer",
                if (languageCode == "hi") {
                    "यह विश्लेषण केवल शैक्षिक तैयारी के लिए है; यह भविष्य के सटीक प्रश्नों की भविष्यवाणी नहीं करता।"
                } else {
                    "This analysis supports revision planning and never predicts exact future exam questions."
                },
            ),
            chapters = chapters,
            repeatedOrSimilarQuestions = extractList("repeatedOrSimilarQuestions"),
            questionTypeBreakdown = extractList("questionTypeBreakdown"),
            revisionPriorities = extractList("revisionPriorities"),
        )
    }

    // --- 4. PERSONALIZED STUDY PLANNER ---

    suspend fun generateStudyPlan(
        dailyMinutes: Int,
        subjects: List<String>,
        weakChapters: String,
        examDate: String,
        goal: String,
        languageCode: String,
    ): GeneratedStudyPlan {
        val langInstruction = if (languageCode == "hi") {
            "Write planTitle, weeklyOverview, breakStrategy, and taskDescription in simple Hindi (Devanagari). Keep subject names in standard English (Physics, Chemistry, Mathematics, Biology, English, Hindi)."
        } else {
            "Write all text fields in clear English."
        }
        val prompt = """
            Create a realistic, balanced 7-day UP Board Class 12 personalized study plan.
            Available daily study time: $dailyMinutes minutes/day.
            Subjects: ${subjects.joinToString(", ")}.
            Weak chapters to prioritize: ${weakChapters.ifBlank { "General board fundamentals" }}.
            Target exam date: ${examDate.ifBlank { "Upcoming Board Exam" }}.
            Student goal: ${goal.ifBlank { "Score high in UP Board exams" }}.
            $langInstruction
            Include a mix of CONCEPT, REVISION, PRACTICE, and at least 2 short BREAK reminder tasks (10-15 min) to prevent burnout.
            Generate 10 tasks spanning Day 1 to Day 7.
        """.trimIndent()

        val jsonStr = runWithFallback(primaryPlannerModel, fallbackPlannerModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString().trim()
        }
        if (jsonStr.isBlank()) throw IllegalStateException("AI returned an empty study plan.")

        val obj = JSONObject(jsonStr)
        val tasksArr = obj.optJSONArray("tasks")
        val tasks = buildList {
            if (tasksArr != null) {
                for (i in 0 until tasksArr.length()) {
                    val t = tasksArr.getJSONObject(i)
                    add(
                        GeneratedStudyPlanItem(
                            dayLabel = t.optString("dayLabel", "Day ${i + 1}"),
                            subject = t.optString("subject", subjects.firstOrNull() ?: "Physics"),
                            chapter = t.optString("chapter", ""),
                            taskDescription = t.optString("taskDescription", "Revise core concepts"),
                            taskType = t.optString("taskType", "CONCEPT"),
                            durationMinutes = t.optInt("durationMinutes", 30).coerceIn(10, 120),
                        ),
                    )
                }
            }
        }
        return GeneratedStudyPlan(
            planTitle = obj.optString("planTitle", "UP Board Study Plan"),
            weeklyOverview = obj.optString("weeklyOverview", ""),
            breakStrategy = obj.optString("breakStrategy", ""),
            tasks = tasks,
        )
    }

    // --- 5. MOCK TEST GENERATOR ---

    suspend fun generateMockTest(
        subject: String,
        chapter: String,
        questionCount: Int,
        includeShortAnswer: Boolean,
        languageCode: String,
    ): List<MockQuestion> {
        val safeCount = questionCount.coerceIn(3, 10)
        val langInstruction = if (languageCode == "hi") {
            "Write all questions, options, model answers, and explanations in clear Hindi (Devanagari)."
        } else {
            "Write all questions, options, model answers, and explanations in clear English."
        }
        val mixRule = if (includeShortAnswer) {
            "Include ${safeCount - 1} MCQ questions (each with 4 options and correctOptionIndex 0..3) and 1 SHORT_ANSWER question (options=[], correctOptionIndex=-1, with 3-5 expectedKeywords)."
        } else {
            "All $safeCount questions must be MCQ with exactly 4 distinct options and correctOptionIndex 0..3."
        }
        val prompt = """
            Generate a UP Board Class 12 Science practice mock test.
            Subject: $subject.
            Chapter focus: ${chapter.ifBlank { "Full Syllabus Mixed" }}.
            $mixRule
            $langInstruction
            Ensure scientific accuracy aligned to UPMSP/NCERT Class 12 syllabus. Never invent bogus facts.
        """.trimIndent()

        val jsonStr = runWithFallback(primaryMockModel, fallbackMockModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buf.append(chunk.text.orEmpty()) }
            buf.toString().trim()
        }
        if (jsonStr.isBlank()) throw IllegalStateException("AI returned an empty mock test.")

        val obj = JSONObject(jsonStr)
        val arr = obj.optJSONArray("questions") ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val q = arr.getJSONObject(i)
                val optsArr = q.optJSONArray("options")
                val opts = buildList {
                    if (optsArr != null) {
                        for (j in 0 until optsArr.length()) add(optsArr.getString(j))
                    }
                }
                val kwArr = q.optJSONArray("expectedKeywords")
                val keywords = buildList {
                    if (kwArr != null) {
                        for (j in 0 until kwArr.length()) add(kwArr.getString(j))
                    }
                }
                val type = q.optString("questionType", "MCQ")
                val idx = if (type == "MCQ" && opts.isNotEmpty()) {
                    q.optInt("correctOptionIndex", 0).coerceIn(0, opts.lastIndex)
                } else {
                    -1
                }
                add(
                    MockQuestion(
                        id = i + 1,
                        questionType = if (type == "SHORT_ANSWER" || opts.size < 2) "SHORT_ANSWER" else "MCQ",
                        questionText = q.optString("questionText", ""),
                        options = if (type == "MCQ") opts else emptyList(),
                        correctOptionIndex = idx,
                        expectedKeywords = keywords,
                        modelAnswer = q.optString("modelAnswer", ""),
                        explanation = q.optString("explanation", ""),
                        chapter = q.optString("chapter", chapter),
                        contentSource = "AI_GENERATED",
                    ),
                )
            }
        }
    }
}
