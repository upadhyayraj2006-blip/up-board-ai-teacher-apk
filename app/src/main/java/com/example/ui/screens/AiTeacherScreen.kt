package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.core.ImageUtils
import com.example.core.LocalAppStrings
import com.example.core.VoiceController
import com.example.core.VoiceState
import com.example.data.model.MistakeEntry
import com.example.data.model.StudentProfile
import com.example.data.model.TutorMessage
import com.example.data.model.UiState
import com.example.data.model.UpBoardCurriculum
import com.example.ui.viewmodel.ChatBubble
import com.example.ui.viewmodel.TutorUiState
import kotlinx.coroutines.launch

@Composable
fun AiTeacherScreen(
    tutorState: TutorUiState,
    voiceState: VoiceState,
    voiceController: VoiceController,
    profile: StudentProfile?,
    chatHistoryState: UiState<List<TutorMessage>>,
    isHindi: Boolean,
    isOnline: Boolean,
    onToggleLanguage: (String) -> Unit,
    onSelectSubject: (String) -> Unit,
    onSendQuestion: (String, android.graphics.Bitmap?) -> Unit,
    onClearChat: () -> Unit,
    onSaveToNotebook: (MistakeEntry) -> Unit,
    onOpenPhotoSolver: () -> Unit,
    onOpenVoiceTeacher: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var pendingImageUri by remember { mutableStateOf<Uri?>(null) }
    var showHistory by remember { mutableStateOf(false) }

    val langCode = if (isHindi) "hi" else "en"
    val subjects = profile?.subjects?.ifEmpty { UpBoardCurriculum.allSubjects } ?: UpBoardCurriculum.allSubjects

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) pendingImageUri = uri
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            voiceController.startListening(langCode) { spoken ->
                inputText = spoken
            }
        }
    }

    LaunchedEffect(tutorState.messages.size, tutorState.streamingText.length) {
        val count = tutorState.messages.size + if (tutorState.streamingText.isNotEmpty()) 1 else 0
        if (count > 0) {
            listState.animateScrollToItem(count - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_teacher_screen"),
    ) {
        // Header Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.navTeacher,
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = if (isHindi) "चरण-दर-चरण UP Board AI ट्यूटर" else "Step-by-step UP Board Tutor",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        LanguageTogglePill(isHindi = isHindi, onToggle = onToggleLanguage)
                        IconButton(
                            onClick = { showHistory = !showHistory },
                            modifier = Modifier.testTag("tutor_history_toggle"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = "Toggle saved history",
                                tint = if (showHistory) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        if (tutorState.messages.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    voiceController.stopSpeaking()
                                    onClearChat()
                                },
                                modifier = Modifier.testTag("tutor_clear_chat"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteSweep,
                                    contentDescription = "New chat",
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                SubjectChipsRow(
                    subjects = subjects,
                    selectedSubject = tutorState.selectedSubject,
                    onSelect = onSelectSubject,
                )
            }
        }

        if (showHistory) {
            // Saved Q&A History (works offline from Firestore cache)
            val savedItems = (chatHistoryState as? UiState.Success)?.data.orEmpty()
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Text(
                        text = if (isHindi) "सहेजे गए प्रश्न-उत्तर (ऑफ़लाइन उपलब्ध)" else "Saved Q&A History (Available Offline)",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                if (savedItems.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.History,
                            title = if (isHindi) "अभी कोई इतिहास नहीं" else "No saved sessions yet",
                            subtitle = if (isHindi) "AI टीचर से प्रश्न पूछने पर उत्तर यहाँ सहेजे जाएंगे।" else "Questions you ask the AI Teacher will appear here for offline review.",
                        )
                    }
                } else {
                    items(savedItems, key = { it.id.ifBlank { "${it.question.hashCode()}_${it.answer.hashCode()}" } }) { msg ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${strings.subjectLabel(msg.subject)} • ${msg.mode}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = msg.question, style = MaterialTheme.typography.titleSmall)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = msg.answer,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Active Streaming Chat
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (tutorState.messages.isEmpty() && tutorState.streamingText.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.AutoAwesome,
                            title = if (isHindi) "UP Board AI टीचर से कुछ भी पूछें" else "Ask Your UP Board AI Teacher",
                            subtitle = strings.aiHonestyBanner,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        // Starter prompts
                        val starters = if (isHindi) {
                            listOf(
                                "किरचॉफ के दोनों नियम उदाहरण सहित समझाएं",
                                "राउल्ट का नियम और आदर्श विलयन क्या है?",
                                "∫ x·e^x dx को चरण-दर-चरण हल करें",
                            )
                        } else {
                            listOf(
                                "Explain Gauss's Law with derivation and SI units",
                                "Explain Nernst equation with a numerical example",
                                "Solve ∫ x·e^x dx step by step",
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            starters.forEach { sample ->
                                Card(
                                    onClick = { onSendQuestion(sample, null) },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                ) {
                                    Text(
                                        text = sample,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(14.dp),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AssistChip(
                                onClick = onOpenPhotoSolver,
                                label = { Text(strings.photoSolver) },
                                leadingIcon = { Icon(Icons.Filled.AddPhotoAlternate, null, Modifier.size(16.dp)) },
                            )
                            AssistChip(
                                onClick = onOpenVoiceTeacher,
                                label = { Text(strings.voiceTeacher) },
                                leadingIcon = { Icon(Icons.Filled.Mic, null, Modifier.size(16.dp)) },
                            )
                        }
                    }
                }

                items(tutorState.messages, key = { it.id }) { bubble ->
                    TutorChatBubbleCard(
                        bubble = bubble,
                        isHindi = isHindi,
                        speaking = voiceState.speaking,
                        onSpeak = { voiceController.speak(bubble.text, langCode) },
                        onStopSpeak = { voiceController.stopSpeaking() },
                        onSaveToNotebook = {
                            onSaveToNotebook(
                                MistakeEntry(
                                    subject = bubble.subject,
                                    chapter = "",
                                    category = "DIFFICULT_QUESTION",
                                    title = tutorState.lastQuestion.ifBlank { "${bubble.subject} Doubt" }.take(120),
                                    questionText = tutorState.lastQuestion.take(3500),
                                    solutionNotes = bubble.text.take(5500),
                                    formula = "",
                                ),
                            )
                        },
                    )
                }

                if (tutorState.loading) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isHindi) "AI टीचर समझा रहे हैं..." else "AI Teacher is explaining...",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                if (tutorState.streamingText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = tutorState.streamingText,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }
                        }
                    }
                }

                if (tutorState.errorMessage != null) {
                    item {
                        ErrorRetryCard(
                            message = tutorState.errorMessage,
                            onRetry = {
                                if (tutorState.lastQuestion.isNotBlank()) {
                                    onSendQuestion(tutorState.lastQuestion, null)
                                }
                            },
                        )
                    }
                }
            }

            // Follow-up Pedagogical Action Chips
            if (tutorState.lastAnswer.isNotBlank() && !tutorState.loading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AssistChip(
                        onClick = {
                            onSendQuestion(
                                if (isHindi) "कृपया पिछले उत्तर को और अधिक सरल भाषा और एक दैनिक उदाहरण से समझाएं।" else "Please explain your previous answer in much simpler words with a real-life example.",
                                null,
                            )
                        },
                        label = { Text(strings.explainSimpler) },
                        modifier = Modifier.testTag("chip_explain_simpler"),
                    )
                    AssistChip(
                        onClick = {
                            onSendQuestion(
                                if (isHindi) "इसी विषय पर 3 UP Board अभ्यास प्रश्न और उनके संकेत दें।" else "Generate 3 UP Board practice questions on this topic with brief hints.",
                                null,
                            )
                        },
                        label = { Text(strings.practiceQuestions) },
                        modifier = Modifier.testTag("chip_practice_questions"),
                    )
                    AssistChip(
                        onClick = {
                            onSendQuestion(
                                if (isHindi) "मेरी समझ जांचने के लिए मुझसे 2 छोटे प्रश्न पूछें।" else "Ask me 2 short diagnostic questions to check my understanding.",
                                null,
                            )
                        },
                        label = { Text(strings.checkUnderstanding) },
                        modifier = Modifier.testTag("chip_check_understanding"),
                    )
                    AssistChip(
                        onClick = {
                            onSendQuestion(
                                if (isHindi) "इस अध्याय के सभी मुख्य सूत्र और SI मात्रक सूचीबद्ध करें।" else "List all key formulas and SI units for this topic.",
                                null,
                            )
                        },
                        label = { Text(strings.showFormulas) },
                        modifier = Modifier.testTag("chip_show_formulas"),
                    )
                }
            }

            // Attached image preview strip
            if (pendingImageUri != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AsyncImage(
                            model = pendingImageUri,
                            contentDescription = "Attached question photo",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isHindi) "प्रश्न की फ़ोटो संलग्न है" else "Question image attached",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { pendingImageUri = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "Remove image")
                        }
                    }
                }
            }

            // Bottom Composer
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    IconButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        modifier = Modifier.testTag("tutor_attach_image_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = "Attach question image",
                        )
                    }
                    IconButton(
                        onClick = {
                            if (voiceState.listening) {
                                voiceController.stopListening()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO,
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    voiceController.startListening(langCode) { spoken ->
                                        inputText = spoken
                                    }
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        modifier = Modifier.testTag("tutor_voice_input_button"),
                    ) {
                        Icon(
                            imageVector = if (voiceState.listening) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = if (voiceState.listening) "Stop listening" else "Speak question",
                            tint = if (voiceState.listening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    OutlinedTextField(
                        value = if (voiceState.listening && voiceState.partialTranscript.isNotBlank()) voiceState.partialTranscript else inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tutor_question_input"),
                        placeholder = { Text(strings.askAnythingHint, maxLines = 1) },
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                    )
                    FilledIconButton(
                        onClick = {
                            val currentUri = pendingImageUri
                            val q = inputText
                            inputText = ""
                            pendingImageUri = null
                            if (currentUri != null) {
                                scope.launch {
                                    val bmp = ImageUtils.loadCompressedBitmap(context, currentUri)
                                    onSendQuestion(q, bmp)
                                }
                            } else {
                                onSendQuestion(q, null)
                            }
                        },
                        enabled = !tutorState.loading && isOnline && (inputText.isNotBlank() || pendingImageUri != null),
                        modifier = Modifier.testTag("tutor_send_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send question",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorChatBubbleCard(
    bubble: ChatBubble,
    isHindi: Boolean,
    speaking: Boolean,
    onSpeak: () -> Unit,
    onStopSpeak: () -> Unit,
    onSaveToNotebook: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val container = if (bubble.fromUser) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }
    val textColor = if (bubble.fromUser) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (bubble.fromUser) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(if (bubble.fromUser) 0.88f else 0.96f),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = container, contentColor = textColor),
            border = if (!bubble.fromUser) BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)) else null,
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (!bubble.fromUser) {
                    Text(
                        text = "${strings.appTitle} • ${strings.subjectLabel(bubble.subject)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                } else if (bubble.hasImage) {
                    Text(
                        text = if (isHindi) "[फ़ोटो संलग्न]" else "[Photo Attached]",
                        style = MaterialTheme.typography.labelSmall,
                        color = textColor.copy(alpha = 0.8f),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Text(
                    text = bubble.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                )

                if (!bubble.fromUser) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = { if (speaking) onStopSpeak() else onSpeak() },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = if (speaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = strings.listen,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (speaking) strings.stopSpeech else strings.listen)
                        }
                        TextButton(
                            onClick = onSaveToNotebook,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BookmarkAdd,
                                contentDescription = strings.saveToNotebook,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.saveToNotebook)
                        }
                    }
                }
            }
        }
    }
}
