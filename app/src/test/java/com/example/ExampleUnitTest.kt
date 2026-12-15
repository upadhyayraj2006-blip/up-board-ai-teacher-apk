package com.example

import com.example.core.AppStrings
import com.example.data.model.CuratedContent
import com.example.data.model.MistakeEntry
import com.example.data.model.MockTestResult
import com.example.data.model.PaperAnalysisRecord
import com.example.data.model.StudentFeedback
import com.example.data.model.StudentProfile
import com.example.data.model.StudyTask
import com.example.data.model.TutorMessage
import com.example.data.model.UpBoardCurriculum
import com.google.firebase.firestore.FieldValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun bilingualStrings_switchBetweenEnglishAndHindi() {
        val en = AppStrings(isHindi = false)
        val hi = AppStrings(isHindi = true)

        assertEquals("UP Board AI Teacher", en.appTitle)
        assertEquals("यूपी बोर्ड AI टीचर", hi.appTitle)
        assertEquals("Physics", en.subjectLabel("Physics"))
        assertTrue(hi.subjectLabel("Physics").contains("भौतिक विज्ञान"))
        assertTrue(hi.subjectLabel("Chemistry").contains("रसायन विज्ञान"))
        assertTrue(hi.subjectLabel("Mathematics").contains("गणित"))
    }

    @Test
    fun upBoardCurriculum_providesVerifiedCuratedQuestionsInBothLanguages() {
        val expectedSubjects = listOf("Physics", "Chemistry", "Mathematics", "Biology", "English", "Hindi")
        assertEquals(expectedSubjects, UpBoardCurriculum.allSubjects)

        listOf("Physics", "Chemistry", "Mathematics").forEach { subject ->
            val chapters = UpBoardCurriculum.chaptersBySubject[subject].orEmpty()
            assertTrue("Expected chapters for $subject", chapters.size >= 8)

            val enQuestions = UpBoardCurriculum.getVerifiedCuratedQuestions(subject, isHindi = false)
            val hiQuestions = UpBoardCurriculum.getVerifiedCuratedQuestions(subject, isHindi = true)
            assertTrue("Expected verified questions for $subject", enQuestions.size >= 3)
            assertEquals(enQuestions.size, hiQuestions.size)
            assertTrue(enQuestions.all { it.contentSource == "VERIFIED_CURATED" })
            assertTrue(hiQuestions.all { it.contentSource == "VERIFIED_CURATED" })
        }
    }

    @Test
    fun studentProfile_toCreateMap_matchesFirestoreRulesAndStripsNulls() {
        val profile = StudentProfile(
            id = "should-not-serialize",
            displayName = "  Aarav Verma  ",
            email = null,
            preferredLanguage = "invalid-lang",
            dailyStudyMinutes = 9999L,
            totalStudyMinutes = -50L,
            testsCompleted = -3L,
        )

        val map = profile.toCreateMap("uid_123")
        assertFalse(map.containsKey("id"))
        assertFalse(map.containsKey("email"))
        assertEquals("uid_123", map["userId"])
        assertEquals("Aarav Verma", map["displayName"])
        assertEquals("en", map["preferredLanguage"])
        assertEquals(720L, map["dailyStudyMinutes"])
        assertEquals(0L, map["totalStudyMinutes"])
        assertEquals(0L, map["testsCompleted"])
        assertEquals(FieldValue.serverTimestamp(), map["createdAt"])
        assertEquals(FieldValue.serverTimestamp(), map["updatedAt"])
    }

    @Test
    fun mistakeEntry_toCreateMap_enforcesAllowedCategoryAndNoIsPrefix() {
        val entry = MistakeEntry(
            id = "doc_1",
            subject = "Physics",
            category = "UNKNOWN_CATEGORY",
            title = "",
            formula = "F = qE",
            mastered = true,
            reviewCount = 20000L,
        )

        val map = entry.toCreateMap("uid_abc")
        assertFalse(map.containsKey("id"))
        assertFalse(map.containsKey("isMastered"))
        assertEquals(true, map["mastered"])
        assertEquals("DIFFICULT_QUESTION", map["category"])
        assertEquals("Untitled Note", map["title"])
        assertEquals(10000L, map["reviewCount"])
        assertEquals(FieldValue.serverTimestamp(), map["createdAt"])
    }

    @Test
    fun studyTaskAndMockResult_toCreateMap_clampNumericBounds() {
        val taskMap = StudyTask(
            id = "task_1",
            taskType = "BAD_TYPE",
            durationMinutes = 1L,
            completed = false,
        ).toCreateMap("uid_1")

        assertFalse(taskMap.containsKey("id"))
        assertFalse(taskMap.containsKey("isCompleted"))
        assertEquals("CONCEPT", taskMap["taskType"])
        assertEquals(5L, taskMap["durationMinutes"])
        assertEquals(false, taskMap["completed"])

        val testMap = MockTestResult(
            id = "res_1",
            totalQuestions = 10L,
            correctCount = 99L,
            scorePercent = 150L,
            testType = "INVALID",
            contentSource = "INVALID",
        ).toCreateMap("uid_1")

        assertEquals(10L, testMap["totalQuestions"])
        assertEquals(10L, testMap["correctCount"])
        assertEquals(100L, testMap["scorePercent"])
        assertEquals("SUBJECT_WISE", testMap["testType"])
        assertEquals("AI_GENERATED", testMap["contentSource"])
    }

    @Test
    fun paperAnalysisTutorFeedbackAndCurated_toCreateMap_stripIdsAndValidateEnums() {
        val paperMap = PaperAnalysisRecord(
            id = "p1",
            sourceType = "DOCX",
            paperCount = 0L,
            verifiedStatsAvailable = false,
        ).toCreateMap("uid_1")
        assertFalse(paperMap.containsKey("id"))
        assertEquals("TEXT", paperMap["sourceType"])
        assertEquals(1L, paperMap["paperCount"])
        assertEquals(false, paperMap["verifiedStatsAvailable"])

        val tutorMap = TutorMessage(
            id = "t1",
            mode = "INVALID",
            language = "hi",
        ).toCreateMap("uid_1")
        assertEquals("TEXT_TUTOR", tutorMap["mode"])
        assertEquals("hi", tutorMap["language"])

        val feedbackMap = StudentFeedback(
            id = "f1",
            category = "OTHER",
            message = "Need dark mode formula zoom",
            status = "RESOLVED",
        ).toCreateMap("uid_1")
        assertEquals("SUPPORT", feedbackMap["category"])
        assertEquals("OPEN", feedbackMap["status"])

        val curatedMap = CuratedContent(
            id = "c1",
            contentType = "VERIFIED_PAPER",
            year = 2024L,
            published = true,
        ).toCreateMap("admin_1")
        assertFalse(curatedMap.containsKey("id"))
        assertFalse(curatedMap.containsKey("isPublished"))
        assertEquals(true, curatedMap["published"])
        assertEquals(2024L, curatedMap["year"])
        assertEquals("admin_1", curatedMap["createdBy"])
    }
}
