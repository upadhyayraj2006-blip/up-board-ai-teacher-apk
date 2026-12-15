package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CuratedContent
import com.example.data.model.MistakeEntry
import com.example.data.model.MockTestResult
import com.example.data.model.PaperAnalysisRecord
import com.example.data.model.StudentFeedback
import com.example.data.model.StudentProfile
import com.example.data.model.StudyTask
import com.example.data.model.TutorMessage
import com.example.data.model.UiState
import com.example.data.repository.StudentRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "StudentDataVM"
private const val STOP_TIMEOUT_MS = 5_000L

@OptIn(ExperimentalCoroutinesApi::class)
class StudentDataViewModel(
    private val repository: StudentRepository,
    val currentUserId: String,
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading,
            )

    val profileState: StateFlow<UiState<StudentProfile>> = repository.observeProfile(currentUserId)
        .map { it ?: StudentProfile(userId = currentUserId) }
        .toUiState("profile")

    val mistakesState: StateFlow<UiState<List<MistakeEntry>>> =
        repository.observeMistakes(currentUserId).toUiState("mistakes")

    val tasksState: StateFlow<UiState<List<StudyTask>>> =
        repository.observeStudyTasks(currentUserId).toUiState("study tasks")

    val mockTestsState: StateFlow<UiState<List<MockTestResult>>> =
        repository.observeMockTests(currentUserId).toUiState("mock tests")

    val paperAnalysesState: StateFlow<UiState<List<PaperAnalysisRecord>>> =
        repository.observePaperAnalyses(currentUserId).toUiState("paper analyses")

    val chatHistoryState: StateFlow<UiState<List<TutorMessage>>> =
        repository.observeChatHistory(currentUserId).toUiState("chat history")

    val myFeedbackState: StateFlow<UiState<List<StudentFeedback>>> =
        repository.observeMyFeedback(currentUserId).toUiState("feedback")

    val curatedContentState: StateFlow<UiState<List<CuratedContent>>> =
        repository.observePublishedCuratedContent(currentUserId).toUiState("curated content")

    val adminFeedbackState: StateFlow<UiState<List<StudentFeedback>>> = _isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllFeedbackForAdmin(currentUserId) else flowOf(emptyList())
        }
        .toUiState("admin feedback")

    init {
        viewModelScope.launch {
            repository.ensureProfileExists()
            _isAdmin.value = repository.checkIsAdmin()
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun saveProfile(profile: StudentProfile, successMsg: String) {
        viewModelScope.launch {
            repository.updateProfile(profile)
                .onSuccess { _actionMessage.value = successMsg }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to save profile." }
        }
    }

    fun addMistake(entry: MistakeEntry, successMsg: String) {
        viewModelScope.launch {
            repository.addMistake(entry)
                .onSuccess { _actionMessage.value = successMsg }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to save note." }
        }
    }

    fun updateMistake(entry: MistakeEntry, successMsg: String? = null) {
        viewModelScope.launch {
            repository.updateMistake(entry)
                .onSuccess { if (successMsg != null) _actionMessage.value = successMsg }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to update note." }
        }
    }

    fun deleteMistake(mistakeId: String, successMsg: String) {
        viewModelScope.launch {
            repository.deleteMistake(mistakeId)
                .onSuccess { _actionMessage.value = successMsg }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to delete note." }
        }
    }

    fun addStudyTasks(tasks: List<StudyTask>, successMsg: String) {
        viewModelScope.launch {
            repository.addStudyTasks(tasks)
                .onSuccess { _actionMessage.value = successMsg }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to save study tasks." }
        }
    }

    fun toggleTaskCompleted(task: StudyTask, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleStudyTaskCompleted(task, completed)
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to update task." }
        }
    }

    fun deleteStudyTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteStudyTask(taskId)
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to delete task." }
        }
    }

    fun saveMockTestResult(result: MockTestResult) {
        viewModelScope.launch {
            repository.saveMockTestResult(result)
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to save test score." }
        }
    }

    fun savePaperAnalysis(record: PaperAnalysisRecord, successMsg: String) {
        viewModelScope.launch {
            repository.savePaperAnalysis(record)
                .onSuccess { _actionMessage.value = successMsg }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to save analysis." }
        }
    }

    fun deletePaperAnalysis(analysisId: String) {
        viewModelScope.launch {
            repository.deletePaperAnalysis(analysisId)
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to delete report." }
        }
    }

    fun saveTutorExchange(message: TutorMessage) {
        viewModelScope.launch {
            repository.saveTutorMessage(message)
        }
    }

    fun submitFeedback(category: String, message: String, successMsg: String) {
        viewModelScope.launch {
            repository.submitFeedback(category, message)
                .onSuccess { _actionMessage.value = successMsg }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to submit feedback." }
        }
    }

    fun addCuratedContent(item: CuratedContent, successMsg: String) {
        viewModelScope.launch {
            repository.addCuratedContent(item)
                .onSuccess { _actionMessage.value = successMsg }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Admin action failed." }
        }
    }

    fun updateFeedbackStatus(feedbackId: String, status: String) {
        viewModelScope.launch {
            repository.updateFeedbackStatus(feedbackId, status)
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to update status." }
        }
    }

    fun deleteAccount(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteAccountAndData()
                .onSuccess { onComplete() }
                .onFailure {
                    _actionMessage.value = it.localizedMessage
                        ?: "Account deletion requires recent sign-in. Please sign out, sign back in, and retry."
                }
        }
    }
}
