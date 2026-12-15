package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.CuratedContent
import com.example.data.model.MistakeEntry
import com.example.data.model.MockTestResult
import com.example.data.model.PaperAnalysisRecord
import com.example.data.model.StudentFeedback
import com.example.data.model.StudentProfile
import com.example.data.model.StudyTask
import com.example.data.model.TutorMessage
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val BOOTSTRAPPED_ADMIN_EMAIL = "upadhyayraj2006@gmail.com"

class StudentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, uid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    // --- STUDENT PROFILE ---

    fun observeProfile(userId: String): Flow<StudentProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .logFirestoreErrors(OperationType.GET, path, userId),
        )
    }

    suspend fun ensureProfileExists(): Result<Unit> {
        var path = "users/unknown"
        return try {
            val user = auth.currentUser ?: error("User not signed in")
            val uid = user.uid
            path = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val initial = StudentProfile(
                    userId = uid,
                    displayName = user.displayName?.take(80)?.ifBlank { "Student" } ?: "Student",
                    email = user.email?.take(160),
                )
                docRef.set(initial.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(profile: StudentProfile): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(profile.toCreateMap(uid)).await()
            } else {
                val updates = mutableMapOf<String, Any?>(
                    "displayName" to profile.displayName.trim().ifBlank { "Student" }.take(80),
                    "email" to profile.email?.take(160),
                    "board" to profile.board.take(40),
                    "studentClass" to profile.studentClass.take(30),
                    "stream" to profile.stream.take(40),
                    "subjects" to profile.subjects.take(10),
                    "preferredLanguage" to if (profile.preferredLanguage == "hi") "hi" else "en",
                    "studyGoal" to profile.studyGoal.trim().take(300),
                    "examDate" to profile.examDate?.trim()?.take(30),
                    "dailyStudyMinutes" to profile.dailyStudyMinutes.coerceIn(15L, 720L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                @Suppress("UNCHECKED_CAST")
                docRef.update(updates as Map<String, Any>).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- MISTAKE NOTEBOOK ---

    fun observeMistakes(userId: String): Flow<List<MistakeEntry>> = flow {
        val path = "users/$userId/mistakes"
        emitAll(
            db.collection("users").document(userId).collection("mistakes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MistakeEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId),
        )
    }

    suspend fun addMistake(entry: MistakeEntry): Result<Unit> {
        var path = "users/unknown/mistakes"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("mistakes").document()
            path = docRef.path
            docRef.set(entry.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMistake(entry: MistakeEntry): Result<Unit> {
        var path = "users/unknown/mistakes/${entry.id}"
        return try {
            val uid = requireUserId()
            require(entry.id.isNotBlank()) { "Mistake ID must not be blank." }
            val docRef = db.collection("users").document(uid).collection("mistakes").document(entry.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "subject" to entry.subject.trim().ifBlank { "Physics" }.take(50),
                    "chapter" to entry.chapter.trim().take(120),
                    "category" to if (entry.category in MistakeEntry.ALLOWED_MISTAKE_CATEGORIES) entry.category else "DIFFICULT_QUESTION",
                    "title" to entry.title.trim().ifBlank { "Untitled Note" }.take(200),
                    "questionText" to entry.questionText.trim().take(4000),
                    "solutionNotes" to entry.solutionNotes.trim().take(6000),
                    "formula" to entry.formula.trim().take(1000),
                    "mastered" to entry.mastered,
                    "reviewCount" to entry.reviewCount.coerceIn(0L, 10000L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMistake(mistakeId: String): Result<Unit> {
        var path = "users/unknown/mistakes/$mistakeId"
        return try {
            val uid = requireUserId()
            require(mistakeId.isNotBlank()) { "Mistake ID must not be blank." }
            val docRef = db.collection("users").document(uid).collection("mistakes").document(mistakeId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- STUDY PLANNER TASKS ---

    fun observeStudyTasks(userId: String): Flow<List<StudyTask>> = flow {
        val path = "users/$userId/studyTasks"
        emitAll(
            db.collection("users").document(userId).collection("studyTasks")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudyTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId),
        )
    }

    suspend fun addStudyTasks(tasks: List<StudyTask>): Result<Unit> {
        var path = "users/unknown/studyTasks"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("studyTasks")
            path = colRef.path
            val batch = db.batch()
            tasks.take(25).forEach { task ->
                val docRef = colRef.document()
                batch.set(docRef, task.toCreateMap(uid))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleStudyTaskCompleted(task: StudyTask, completed: Boolean): Result<Unit> {
        var path = "users/unknown/studyTasks/${task.id}"
        return try {
            val uid = requireUserId()
            require(task.id.isNotBlank()) { "Task ID must not be blank." }
            val docRef = db.collection("users").document(uid).collection("studyTasks").document(task.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            if (completed && !task.completed) {
                runCatching {
                    db.collection("users").document(uid).update(
                        mapOf(
                            "totalStudyMinutes" to FieldValue.increment(task.durationMinutes.coerceIn(5L, 360L)),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyTask(taskId: String): Result<Unit> {
        var path = "users/unknown/studyTasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("studyTasks").document(taskId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- MOCK TESTS ---

    fun observeMockTests(userId: String): Flow<List<MockTestResult>> = flow {
        val path = "users/$userId/mockTests"
        emitAll(
            db.collection("users").document(userId).collection("mockTests")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MockTestResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId),
        )
    }

    suspend fun saveMockTestResult(result: MockTestResult): Result<Unit> {
        var path = "users/unknown/mockTests"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("mockTests").document()
            path = docRef.path
            docRef.set(result.toCreateMap(uid)).await()
            runCatching {
                db.collection("users").document(uid).update(
                    mapOf(
                        "testsCompleted" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- PAPER ANALYSES ---

    fun observePaperAnalyses(userId: String): Flow<List<PaperAnalysisRecord>> = flow {
        val path = "users/$userId/paperAnalyses"
        emitAll(
            db.collection("users").document(userId).collection("paperAnalyses")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaperAnalysisRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId),
        )
    }

    suspend fun savePaperAnalysis(record: PaperAnalysisRecord): Result<Unit> {
        var path = "users/unknown/paperAnalyses"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("paperAnalyses").document()
            path = docRef.path
            docRef.set(record.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePaperAnalysis(analysisId: String): Result<Unit> {
        var path = "users/unknown/paperAnalyses/$analysisId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("paperAnalyses").document(analysisId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- SAVED TUTOR EXCHANGES ---

    fun observeChatHistory(userId: String): Flow<List<TutorMessage>> = flow {
        val path = "users/$userId/chatSessions"
        emitAll(
            db.collection("users").document(userId).collection("chatSessions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TutorMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId),
        )
    }

    suspend fun saveTutorMessage(message: TutorMessage): Result<Unit> {
        var path = "users/unknown/chatSessions"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("chatSessions").document()
            path = docRef.path
            docRef.set(message.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- FEEDBACK & SUPPORT ---

    suspend fun submitFeedback(category: String, message: String): Result<Unit> {
        var path = "feedback"
        return try {
            val uid = requireUserId()
            val trimmed = message.trim()
            require(trimmed.length >= 5) { "Feedback message must be at least 5 characters." }
            val docRef = db.collection("feedback").document()
            path = docRef.path
            val feedback = StudentFeedback(userId = uid, category = category, message = trimmed, status = "OPEN")
            docRef.set(feedback.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeMyFeedback(userId: String): Flow<List<StudentFeedback>> = flow {
        val path = "feedback"
        emitAll(
            db.collection("feedback")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudentFeedback::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId),
        )
    }

    // --- ADMIN FOUNDATION & CURATED CONTENT ---

    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email == BOOTSTRAPPED_ADMIN_EMAIL && user.isEmailVerified) {
            return true
        }
        return try {
            db.collection("admins").document(user.uid).get().await().exists()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/${user.uid}")
            false
        }
    }

    fun observePublishedCuratedContent(userId: String): Flow<List<CuratedContent>> = flow {
        val path = "curatedContent"
        emitAll(
            db.collection("curatedContent")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CuratedContent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId),
        )
    }

    fun observeAllFeedbackForAdmin(userId: String): Flow<List<StudentFeedback>> = flow {
        val path = "feedback"
        emitAll(
            db.collection("feedback")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudentFeedback::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId),
        )
    }

    suspend fun addCuratedContent(item: CuratedContent): Result<Unit> {
        var path = "curatedContent"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("curatedContent").document()
            path = docRef.path
            docRef.set(item.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateFeedbackStatus(feedbackId: String, status: String): Result<Unit> {
        var path = "feedback/$feedbackId"
        return try {
            requireUserId()
            require(status in setOf("OPEN", "REVIEWED", "RESOLVED"))
            db.collection("feedback").document(feedbackId).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- ACCOUNT DELETION FLOW ---

    suspend fun deleteAccountAndData(): Result<Unit> {
        var path = "users/unknown"
        return try {
            val user = auth.currentUser ?: error("User must be signed in.")
            val uid = user.uid
            path = "users/$uid"
            val subcollections = listOf("mistakes", "studyTasks", "mockTests", "paperAnalyses", "chatSessions")
            for (sub in subcollections) {
                val docs = db.collection("users").document(uid).collection(sub).get().await()
                if (!docs.isEmpty) {
                    val batch = db.batch()
                    docs.documents.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            db.collection("users").document(uid).delete().await()
            user.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
