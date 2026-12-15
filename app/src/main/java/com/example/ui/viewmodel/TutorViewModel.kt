package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.FirebaseAiService
import com.example.data.model.TutorMessage
import com.example.data.repository.StudentRepository
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TUTOR_TAG = "TutorViewModel"

data class ChatBubble(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val subject: String,
    val hasImage: Boolean = false,
)

data class TutorUiState(
    val selectedSubject: String = "Physics",
    val messages: List<ChatBubble> = emptyList(),
    val streamingText: String = "",
    val loading: Boolean = false,
    val errorMessage: String? = null,
    val lastQuestion: String = "",
    val lastAnswer: String = "",
)

class TutorViewModel(
    private val aiService: FirebaseAiService,
    private val repository: StudentRepository,
    private val currentUserId: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TutorUiState())
    val uiState: StateFlow<TutorUiState> = _uiState.asStateFlow()

    private val conversationHistory = mutableListOf<Content>()

    fun selectSubject(subject: String) {
        _uiState.value = _uiState.value.copy(selectedSubject = subject)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun clearSession() {
        conversationHistory.clear()
        _uiState.value = TutorUiState(selectedSubject = _uiState.value.selectedSubject)
    }

    fun sendQuestion(
        question: String,
        languageCode: String,
        studentClass: String,
        board: String,
        mode: String = "TEXT_TUTOR",
        attachedImage: Bitmap? = null,
        onCompleteAnswer: ((String) -> Unit)? = null,
    ) {
        val trimmed = question.trim()
        if (trimmed.isBlank() && attachedImage == null) return
        val promptText = trimmed.ifBlank {
            if (languageCode == "hi") "कृपया इस छवि के प्रश्न को चरण-दर-चरण हल करें।" else "Please solve the question in this image step by step."
        }
        val subject = _uiState.value.selectedSubject

        val userBubble = ChatBubble(
            id = "u_${System.currentTimeMillis()}",
            fromUser = true,
            text = promptText,
            subject = subject,
            hasImage = attachedImage != null,
        )
        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + userBubble,
            loading = true,
            streamingText = "",
            errorMessage = null,
            lastQuestion = promptText,
        )

        viewModelScope.launch {
            try {
                val reply = aiService.streamTutorReply(
                    history = conversationHistory.toList(),
                    userPrompt = promptText,
                    subject = subject,
                    languageCode = languageCode,
                    studentClass = studentClass,
                    board = board,
                    attachedImage = attachedImage,
                    onChunk = { partial ->
                        _uiState.value = _uiState.value.copy(streamingText = partial)
                    },
                )
                if (reply.isNotBlank()) {
                    conversationHistory.add(content("user") { text(promptText) })
                    conversationHistory.add(content("model") { text(reply) })
                    if (conversationHistory.size > 16) {
                        conversationHistory.subList(0, conversationHistory.size - 16).clear()
                    }
                    val aiBubble = ChatBubble(
                        id = "a_${System.currentTimeMillis()}",
                        fromUser = false,
                        text = reply,
                        subject = subject,
                    )
                    _uiState.value = _uiState.value.copy(
                        messages = _uiState.value.messages + aiBubble,
                        streamingText = "",
                        loading = false,
                        lastAnswer = reply,
                    )
                    repository.saveTutorMessage(
                        TutorMessage(
                            userId = currentUserId,
                            subject = subject,
                            mode = mode,
                            language = languageCode,
                            question = promptText,
                            answer = reply,
                        ),
                    )
                    onCompleteAnswer?.invoke(reply)
                } else {
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        streamingText = "",
                        errorMessage = if (languageCode == "hi") "AI से कोई उत्तर नहीं मिला। कृपया पुनः प्रयास करें।" else "AI returned an empty response. Please try again.",
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TUTOR_TAG, "AI tutor timed out", e)
                _uiState.value = _uiState.value.copy(
                    loading = false,
                    streamingText = "",
                    errorMessage = if (languageCode == "hi") "कनेक्शन धीमा है और समय समाप्त हो गया। कृपया पुनः प्रयास करें।" else "Request timed out on slow connection. Please retry.",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TUTOR_TAG, "AI tutor failed", e)
                _uiState.value = _uiState.value.copy(
                    loading = false,
                    streamingText = "",
                    errorMessage = e.localizedMessage ?: "Failed to reach AI Teacher.",
                )
            }
        }
    }
}
