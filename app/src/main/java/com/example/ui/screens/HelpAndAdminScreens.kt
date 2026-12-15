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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.LocalAppStrings
import com.example.data.model.CuratedContent
import com.example.data.model.StudentFeedback
import com.example.data.model.UiState
import com.example.data.model.UpBoardCurriculum

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpSupportScreen(
    myFeedbackState: UiState<List<StudentFeedback>>,
    isHindi: Boolean,
    onSubmitFeedback: (category: String, message: String) -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    var category by remember { mutableStateOf("SUPPORT") }
    var message by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val categories = remember { listOf("SUPPORT", "CONTENT_ERROR", "BUG", "FEATURE") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.helpSupport) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("help_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("help_support_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isHindi) "त्वरित उपयोग मार्गदर्शिका व निःशुल्क उपयोग सीमा" else "Quick Guide & Free-Tier Transparency",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = if (isHindi) {
                                "• धीमे इंटरनेट के लिए फ़ोटो स्वचालित रूप से संपीड़ित होती हैं।\n• ऑफ़लाइन होने पर भी आप अपनी मिस्टेक नोटबुक, स्टडी प्लान और सत्यापित मॉक टेस्ट का उपयोग कर सकते हैं।\n• Firebase AI Logic और Firestore निःशुल्क टियर दैनिक कोटा सीमाओं के अधीन हैं; हम असीमित मुफ्त AI उपयोग का वादा नहीं करते।"
                            } else {
                                "• Low-Data Design: Question photos are automatically downscaled and compressed before AI analysis.\n• Offline Access: Your Mistake Notebook, Study Planner, saved reports, and Verified Curated Mock Tests remain usable offline.\n• Fair Usage Notice: Cloud AI (Firebase AI Logic) and Firestore operate within free-tier daily quota limits; we do not promise unlimited free AI usage."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isHindi) "प्रतिक्रिया / त्रुटि रिपोर्ट भेजें" else "Send Feedback or Report a Content Issue",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        SubjectChipsRow(
                            subjects = categories,
                            selectedSubject = category,
                            onSelect = { category = it },
                        )
                        OutlinedTextField(
                            value = message,
                            onValueChange = {
                                message = it
                                validationError = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("help_feedback_input"),
                            label = { Text(if (isHindi) "अपना संदेश लिखें (कम से कम 5 अक्षर)" else "Describe your issue or suggestion (min 5 chars)") },
                            minLines = 3,
                        )
                        if (validationError != null) {
                            Text(
                                text = validationError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        Button(
                            onClick = {
                                if (message.trim().length < 5) {
                                    validationError = if (isHindi) "कृपया कम से कम 5 अक्षर लिखें।" else "Please write at least 5 characters."
                                } else {
                                    onSubmitFeedback(category, message.trim())
                                    message = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("help_submit_feedback_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (isHindi) "रिपोर्ट भेजें" else "Submit Ticket")
                        }
                    }
                }
            }

            val items = (myFeedbackState as? UiState.Success)?.data.orEmpty()
            if (items.isNotEmpty()) {
                item {
                    Text(
                        text = if (isHindi) "आपकी भेजी गई रिपोर्ट्स" else "Your Submitted Reports",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                items(items, key = { it.id.ifBlank { it.message } }) { fb ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(fb.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Text(
                                        text = fb.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(fb.message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminConsoleScreen(
    isAdmin: Boolean,
    curatedState: UiState<List<CuratedContent>>,
    feedbackState: UiState<List<StudentFeedback>>,
    isHindi: Boolean,
    onAddCuratedContent: (CuratedContent) -> Unit,
    onUpdateFeedbackStatus: (feedbackId: String, status: String) -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.adminPortal) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        if (!isAdmin) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                EmptyStateCard(
                    icon = Icons.Filled.Lock,
                    title = if (isHindi) "प्रवेश प्रतिबंधित" else "Admin Access Restricted",
                    subtitle = if (isHindi) "केवल सत्यापित एडमिन खाते ही पाठ्यक्रम और मॉडरेशन कंसोल का उपयोग कर सकते हैं।" else "Only verified administrator accounts listed in the Firestore admins registry may manage curated content and moderation.",
                )
            }
            return@Scaffold
        }

        var contentType by remember { mutableStateOf("CHAPTER") }
        var subject by remember { mutableStateOf("Physics") }
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var yearText by remember { mutableStateOf("2025") }

        val curatedList = (curatedState as? UiState.Success)?.data.orEmpty()
        val feedbackList = (feedbackState as? UiState.Success)?.data.orEmpty()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("admin_console_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                            Text(
                                text = "Content Items: ${curatedList.size}  •  Feedback Queue: ${feedbackList.size}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Publish Verified Content Form
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = if (isHindi) "सत्यापित पाठ्यक्रम / प्रश्न बैंक प्रकाशित करें" else "Publish Curated Syllabus / Verified Paper",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        SubjectChipsRow(
                            subjects = listOf("CHAPTER", "VERIFIED_PAPER", "QUESTION", "SUBJECT"),
                            selectedSubject = contentType,
                            onSelect = { contentType = it },
                        )
                        SubjectChipsRow(
                            subjects = UpBoardCurriculum.allSubjects,
                            selectedSubject = subject,
                            onSelect = { subject = it },
                        )
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Title *") },
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = yearText,
                            onValueChange = { yearText = it.filter { c -> c.isDigit() }.take(4) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Year (optional, 2000-2035)") },
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = body,
                            onValueChange = { body = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Verified Notes / Question / Paper Details *") },
                            minLines = 3,
                        )
                        Button(
                            onClick = {
                                if (title.isNotBlank() && body.isNotBlank()) {
                                    onAddCuratedContent(
                                        CuratedContent(
                                            contentType = contentType,
                                            board = "UP_BOARD",
                                            studentClass = "CLASS_12",
                                            subject = subject,
                                            title = title.trim(),
                                            body = body.trim(),
                                            year = yearText.toLongOrNull(),
                                            published = true,
                                        ),
                                    )
                                    title = ""
                                    body = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_publish_button"),
                        ) {
                            Icon(Icons.Filled.Publish, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Publish Verified Content")
                        }
                    }
                }
            }

            // Student Feedback Moderation Queue
            item {
                Text(
                    text = if (isHindi) "छात्र फ़ीडबैक मॉडरेशन" else "Student Feedback Moderation",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (feedbackList.isEmpty()) {
                item {
                    Text(
                        text = "No feedback tickets yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(feedbackList, key = { it.id.ifBlank { it.message } }) { fb ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "${fb.category} • Status: ${fb.status}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Text(fb.message, style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("OPEN", "REVIEWED", "RESOLVED").forEach { st ->
                                    FilterChip(
                                        selected = fb.status == st,
                                        onClick = { onUpdateFeedbackStatus(fb.id, st) },
                                        label = { Text(st) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
