package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.LocalAppStrings
import com.example.data.model.MistakeEntry
import com.example.data.model.MockTestResult
import com.example.data.model.UiState
import com.example.data.model.UpBoardCurriculum
import com.example.ui.theme.FormulaMonoFontFamily
import com.example.ui.viewmodel.MockTestSessionState

@Composable
fun MockTestScreen(
    sessionState: MockTestSessionState,
    historyState: UiState<List<MockTestResult>>,
    isHindi: Boolean,
    isOnline: Boolean,
    onStartCurated: (String) -> Unit,
    onStartAiTest: (subject: String, chapter: String, count: Int, includeShortAnswer: Boolean) -> Unit,
    onSelectMcq: (Int, Int) -> Unit,
    onUpdateShortAnswer: (Int, String) -> Unit,
    onSubmitTest: () -> Unit,
    onExitTest: () -> Unit,
    onSaveMistake: (MistakeEntry) -> Unit,
) {
    val strings = LocalAppStrings.current
    var selectedSubject by remember { mutableStateOf("Physics") }
    var selectedChapter by remember { mutableStateOf("") }
    var questionCount by remember { mutableIntStateOf(5) }
    var includeShortAnswer by remember { mutableStateOf(true) }

    val chapters = UpBoardCurriculum.chaptersBySubject[selectedSubject].orEmpty()

    if (sessionState.active) {
        // Active / Submitted Timed Test Screen
        val mins = sessionState.remainingSeconds / 60
        val secs = sessionState.remainingSeconds % 60
        val timerText = "%02d:%02d".format(mins, secs)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("mock_test_active_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                ContentSourceBadge(
                                    isVerified = sessionState.contentSource == "VERIFIED_CURATED",
                                    isHindi = isHindi,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${strings.subjectLabel(sessionState.subject)} • ${sessionState.chapter}",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Filled.Timer, contentDescription = "Time remaining", modifier = Modifier.size(16.dp))
                                    Text(
                                        text = timerText,
                                        fontFamily = FormulaMonoFontFamily,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }

                        if (sessionState.submitted) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (isHindi) "आपका परिणाम: ${sessionState.correctCount}/${sessionState.questions.size}" else "Your Score: ${sessionState.correctCount}/${sessionState.questions.size}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "${sessionState.scorePercent}%",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontFamily = FormulaMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.tertiary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            items(sessionState.questions, key = { it.id }) { q ->
                val passed = sessionState.questionPassMap[q.id]
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = 1.dp,
                        color = when {
                            !sessionState.submitted -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            passed == true -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.error
                        },
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Q${q.id} • ${q.questionType} • ${q.chapter}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            if (sessionState.submitted && passed != null) {
                                Icon(
                                    imageVector = if (passed) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                    contentDescription = if (passed) "Correct" else "Needs review",
                                    tint = if (passed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                        Text(text = q.questionText, style = MaterialTheme.typography.titleSmall)

                        if (q.questionType == "MCQ") {
                            q.options.forEachIndexed { idx, opt ->
                                val selected = sessionState.selectedOptions[q.id] == idx
                                Surface(
                                    onClick = { onSelectMcq(q.id, idx) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        sessionState.submitted && idx == q.correctOptionIndex -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                                        selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                    },
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { onSelectMcq(q.id, idx) },
                                            enabled = !sessionState.submitted,
                                        )
                                        Text(text = opt, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = sessionState.shortAnswers[q.id].orEmpty(),
                                onValueChange = { onUpdateShortAnswer(q.id, it) },
                                enabled = !sessionState.submitted,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text(if (isHindi) "अपना संक्षिप्त उत्तर लिखें..." else "Write your short answer...") },
                                minLines = 2,
                            )
                        }

                        if (sessionState.submitted) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (isHindi) "आदर्श उत्तर: ${q.modelAnswer}" else "Model Answer: ${q.modelAnswer}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = q.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                            if (passed != true) {
                                TextButton(
                                    onClick = {
                                        onSaveMistake(
                                            MistakeEntry(
                                                subject = sessionState.subject,
                                                chapter = q.chapter,
                                                category = "INCORRECT_ANSWER",
                                                title = q.questionText.take(120),
                                                questionText = q.questionText,
                                                solutionNotes = "${q.modelAnswer}\n\n${q.explanation}",
                                            ),
                                        )
                                    },
                                ) {
                                    Icon(Icons.Filled.BookmarkAdd, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.saveToNotebook)
                                }
                            }
                        }
                    }
                }
            }

            item {
                if (!sessionState.submitted) {
                    Button(
                        onClick = onSubmitTest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("mock_submit_button"),
                    ) {
                        Text(if (isHindi) "टेस्ट सबमिट करें और स्कोर देखें" else "Submit Test & View Analysis")
                    }
                } else {
                    Button(
                        onClick = onExitTest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("mock_finish_button"),
                    ) {
                        Text(if (isHindi) "मॉक टेस्ट होम पर लौटें" else "Back to Mock Tests")
                    }
                }
            }
        }
        return
    }

    // Mock Test Setup & History Screen
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mock_test_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(text = strings.mockTests, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = if (isHindi) "सत्यापित ऑफ़लाइन प्रश्न या AI-जनित अध्याय-वार समयबद्ध मॉक टेस्ट दें।" else "Take Verified offline fundamentals tests or AI-generated chapter-wise timed mock tests.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            SubjectChipsRow(
                subjects = UpBoardCurriculum.allSubjects,
                selectedSubject = selectedSubject,
                onSelect = {
                    selectedSubject = it
                    selectedChapter = ""
                },
            )
        }

        // Test Builder Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = if (isHindi) "1. सत्यापित ऑफ़लाइन मॉक टेस्ट (Verified Curated)" else "1. Verified Curated Test (Works Offline)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    OutlinedButton(
                        onClick = { onStartCurated(selectedSubject) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mock_start_curated_button"),
                    ) {
                        Icon(Icons.Filled.Verified, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isHindi) "${strings.subjectLabel(selectedSubject)} सत्यापित टेस्ट शुरू करें" else "Start Verified ${selectedSubject} Test")
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (isHindi) "2. कस्टम AI-जनित मॉक टेस्ट (AI-Generated)" else "2. Custom AI-Generated Mock Test",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )

                    if (chapters.isNotEmpty()) {
                        Text(
                            text = if (isHindi) "अध्याय चुनें (वैकल्पिक — खाली छोड़ने पर संपूर्ण विषय):" else "Chapter Focus (optional — leave unselected for full subject):",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            chapters.take(3).forEach { ch ->
                                FilterChip(
                                    selected = selectedChapter == ch,
                                    onClick = { selectedChapter = if (selectedChapter == ch) "" else ch },
                                    label = { Text(ch.take(18)) },
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isHindi) "प्रश्नों की संख्या:" else "Question count:",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5, 8).forEach { cnt ->
                                FilterChip(
                                    selected = questionCount == cnt,
                                    onClick = { questionCount = cnt },
                                    label = { Text("$cnt Q") },
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isHindi) "लघु उत्तरीय प्रश्न (Short Answer) शामिल करें" else "Include Short-Answer question",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Switch(checked = includeShortAnswer, onCheckedChange = { includeShortAnswer = it })
                    }

                    Button(
                        onClick = {
                            onStartAiTest(selectedSubject, selectedChapter, questionCount, includeShortAnswer)
                        },
                        enabled = !sessionState.loading && isOnline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("mock_start_ai_button"),
                    ) {
                        if (sessionState.loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(if (isHindi) "टेस्ट तैयार हो रहा है..." else "Generating test...")
                        } else {
                            Icon(Icons.Filled.AutoAwesome, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isHindi) "AI मॉक टेस्ट शुरू करें" else "Start AI Mock Test")
                        }
                    }
                }
            }
        }

        if (sessionState.errorMessage != null) {
            item { ErrorRetryCard(message = sessionState.errorMessage) }
        }

        // Performance History
        item {
            Text(
                text = if (isHindi) "टेस्ट इतिहास और प्रदर्शन विश्लेषण" else "Test History & Performance Analysis",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        when (historyState) {
            is UiState.Loading -> item { CircularProgressIndicator(modifier = Modifier.size(24.dp)) }
            is UiState.Error -> item { ErrorRetryCard(message = historyState.message) }
            is UiState.Success -> {
                if (historyState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Quiz,
                            title = if (isHindi) "अभी कोई मॉक टेस्ट नहीं दिया" else "No completed mock tests yet",
                            subtitle = if (isHindi) "अपनी तैयारी जांचने के लिए ऊपर से पहला टेस्ट शुरू करें।" else "Take your first verified or AI mock test above to track progress.",
                        )
                    }
                } else {
                    val avgScore = historyState.data.map { it.scorePercent }.average().toInt()
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (isHindi) "कुल टेस्ट: ${historyState.data.size}" else "Total Tests: ${historyState.data.size}",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = if (isHindi) "औसत स्कोर: $avgScore%" else "Average Score: $avgScore%",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = FormulaMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }
                    }
                    items(historyState.data, key = { it.id.ifBlank { "${it.subject}_${it.durationSeconds}_${it.scorePercent}" } }) { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${strings.subjectLabel(item.subject)} • ${item.chapter}",
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = "${item.scorePercent}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = FormulaMonoFontFamily,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                ContentSourceBadge(isVerified = item.contentSource == "VERIFIED_CURATED", isHindi = isHindi)
                                Text(
                                    text = item.summaryNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
