package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.LocalAppStrings
import com.example.core.VoiceController
import com.example.core.VoiceState
import com.example.data.model.MistakeEntry
import com.example.data.model.UpBoardCurriculum
import com.example.ui.viewmodel.TutorUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceTeacherScreen(
    tutorState: TutorUiState,
    voiceState: VoiceState,
    voiceController: VoiceController,
    isHindi: Boolean,
    isOnline: Boolean,
    onToggleLanguage: (String) -> Unit,
    onSelectSubject: (String) -> Unit,
    onAskVoiceQuestion: (String) -> Unit,
    onSaveToNotebook: (MistakeEntry) -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val langCode = if (isHindi) "hi" else "en"
    var permissionDeniedMsg by remember { mutableStateOf<String?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            permissionDeniedMsg = null
            voiceController.startListening(langCode) { spoken ->
                onAskVoiceQuestion(spoken)
            }
        } else {
            permissionDeniedMsg = if (isHindi) {
                "वॉइस टीचर के लिए माइक्रोफ़ोन अनुमति आवश्यक है।"
            } else {
                "Microphone permission is required to speak questions to AI Voice Teacher."
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (voiceState.listening) 1.15f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseScale",
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.voiceTeacher) },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            voiceController.stopListening()
                            voiceController.stopSpeaking()
                            onBack()
                        },
                        modifier = Modifier.testTag("voice_teacher_back"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("voice_teacher_screen"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OfflineStatusBanner(isOnline = isOnline)

            // Voice Language Selector
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterChip(
                    selected = isHindi,
                    onClick = {
                        onToggleLanguage("hi")
                        voiceController.setLanguage("hi")
                    },
                    label = { Text("हिन्दी आवाज़ (hi-IN)") },
                    modifier = Modifier.testTag("voice_lang_hi"),
                )
                FilterChip(
                    selected = !isHindi,
                    onClick = {
                        onToggleLanguage("en")
                        voiceController.setLanguage("en")
                    },
                    label = { Text("English Voice (en-IN)") },
                    modifier = Modifier.testTag("voice_lang_en"),
                )
            }

            SubjectChipsRow(
                subjects = UpBoardCurriculum.allSubjects,
                selectedSubject = tutorState.selectedSubject,
                onSelect = onSelectSubject,
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Large Interactive Voice Orb
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    shape = CircleShape,
                    color = if (voiceState.listening) {
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    },
                    modifier = Modifier
                        .size(144.dp)
                        .scale(pulseScale),
                ) {}
                Button(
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
                                    onAskVoiceQuestion(spoken)
                                }
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    enabled = isOnline && !tutorState.loading,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(104.dp)
                        .testTag("voice_mic_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (voiceState.listening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    Icon(
                        imageVector = if (voiceState.listening) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = if (voiceState.listening) "Stop listening" else "Tap to speak",
                        modifier = Modifier.size(40.dp),
                    )
                }
            }

            Text(
                text = when {
                    voiceState.listening -> if (isHindi) "सुन रहा हूँ... अपना प्रश्न बोलें" else "Listening... speak your question"
                    tutorState.loading -> if (isHindi) "AI टीचर उत्तर तैयार कर रहे हैं..." else "AI Teacher is preparing your answer..."
                    voiceState.speaking -> if (isHindi) "AI टीचर बोल रहे हैं..." else "AI Teacher is speaking..."
                    else -> if (isHindi) "बोलकर प्रश्न पूछने के लिए माइक दबाएं" else "Tap the microphone and ask any doubt"
                },
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )

            if (voiceState.partialTranscript.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "\"${voiceState.partialTranscript}\"",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(14.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Playback Controls: Replay & Stop Speech
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { voiceController.replayLast(langCode) },
                    enabled = voiceState.lastSpokenText.isNotBlank() || tutorState.lastAnswer.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("voice_replay_button"),
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isHindi) "फिर से सुनें" else "Replay Answer")
                }

                Button(
                    onClick = { voiceController.stopSpeaking() },
                    enabled = voiceState.speaking,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("voice_stop_speech_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                    ),
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.stopSpeech)
                }
            }

            val err = permissionDeniedMsg ?: voiceState.errorMessage ?: tutorState.errorMessage
            if (err != null) {
                ErrorRetryCard(message = err)
            }

            if (tutorState.loading) {
                CircularProgressIndicator()
            }

            val answerToShow = tutorState.streamingText.ifBlank { tutorState.lastAnswer }
            if (answerToShow.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (tutorState.lastQuestion.isNotBlank()) {
                            Text(
                                text = "Q: ${tutorState.lastQuestion}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Text(
                            text = answerToShow,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (tutorState.lastAnswer.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = {
                                    onSaveToNotebook(
                                        MistakeEntry(
                                            subject = tutorState.selectedSubject,
                                            chapter = "",
                                            category = "DIFFICULT_QUESTION",
                                            title = tutorState.lastQuestion.take(120),
                                            questionText = tutorState.lastQuestion.take(3500),
                                            solutionNotes = tutorState.lastAnswer.take(5500),
                                        ),
                                    )
                                },
                            ) {
                                Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.saveToNotebook)
                            }
                        }
                    }
                }
            }

            Text(
                text = if (isHindi) {
                    "Android SpeechRecognizer और Text-to-Speech द्वारा संचालित (कोई वॉइस क्लोनिंग नहीं)।"
                } else {
                    "Powered by native Android Speech Recognition & Text-to-Speech APIs (standard system voices, no voice cloning)."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
