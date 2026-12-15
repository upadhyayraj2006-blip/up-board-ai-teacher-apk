package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.ImageUtils
import com.example.core.LocalAppStrings
import com.example.data.model.PaperAnalysisRecord
import com.example.data.model.UiState
import com.example.data.model.UpBoardCurriculum
import com.example.ui.viewmodel.PaperAnalyzerUiState
import kotlinx.coroutines.launch

@Composable
fun PaperAnalyzerScreen(
    analyzerState: PaperAnalyzerUiState,
    savedReportsState: UiState<List<PaperAnalysisRecord>>,
    isHindi: Boolean,
    isOnline: Boolean,
    onAnalyze: (
        subject: String,
        title: String,
        sourceType: String,
        pastedText: String,
        images: List<android.graphics.Bitmap>,
        paperCount: Int,
    ) -> Unit,
    onDeleteReport: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedSubject by remember { mutableStateOf("Physics") }
    var paperTitle by remember { mutableStateOf("") }
    var pastedText by remember { mutableStateOf("") }
    var selectedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var paperCount by remember { mutableIntStateOf(1) }
    var localError by remember { mutableStateOf<String?>(null) }
    var renderingFiles by remember { mutableStateOf(false) }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            selectedPdfUri = uri
            localError = null
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 6),
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedImageUris = uris
            localError = null
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("paper_analyzer_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = strings.paperAnalyzer,
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isHindi) {
                    "पिछले वर्षों के प्रश्न पत्र (PDF, फ़ोटो या टेक्स्ट) अपलोड करें और अध्याय-वार पैटर्न व पुनरावृत्ति प्राथमिकता समझें।"
                } else {
                    "Upload past question papers (PDF, images, or pasted text) to map chapter distribution, question types, and revision priorities."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Integrity Disclosure Banner
        item {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (isHindi) {
                            "पारदर्शिता नीति: ऐप कभी भी झूठे ऐतिहासिक आँकड़े नहीं बनाता और भविष्य के सटीक प्रश्नों की भविष्यवाणी का दावा नहीं करता। सत्यापित डेटा और AI अनुमान अलग दिखाए जाते हैं।"
                        } else {
                            "Integrity Policy: Historical repetition stats are only computed when 3+ verified papers are supplied. Verified observations, AI estimates, and study recommendations are clearly labeled — never predicting exact future exam questions."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
        }

        item {
            SubjectChipsRow(
                subjects = UpBoardCurriculum.allSubjects,
                selectedSubject = selectedSubject,
                onSelect = { selectedSubject = it },
            )
        }

        // Upload & Input Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = paperTitle,
                        onValueChange = { paperTitle = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (isHindi) "पेपर शीर्षक (उदा. UP Board 2024 Physics Set 1)" else "Paper title (e.g., UP Board 2024 Physics Set 1)") },
                        singleLine = true,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("paper_pick_pdf_button"),
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (selectedPdfUri != null) "PDF ✓" else "Upload PDF")
                        }
                        OutlinedButton(
                            onClick = {
                                imagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("paper_pick_images_button"),
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (selectedImageUris.isNotEmpty()) "${selectedImageUris.size} Img ✓"
                                else if (isHindi) "स्कैन फ़ोटो" else "Paper Images",
                            )
                        }
                    }

                    // Number of distinct paper years/sets included
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isHindi) "शामिल प्रश्न पत्रों की संख्या:" else "Number of distinct papers included:",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (paperCount > 1) paperCount-- },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease count")
                            }
                            Text(
                                text = "$paperCount",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = 8.dp),
                            )
                            IconButton(
                                onClick = { if (paperCount < 10) paperCount++ },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase count")
                            }
                        }
                    }

                    OutlinedTextField(
                        value = pastedText,
                        onValueChange = { pastedText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .testTag("paper_text_input"),
                        label = {
                            Text(
                                if (isHindi) "या प्रश्न पत्र का टेक्स्ट यहाँ पेस्ट करें..." else "Or paste question paper text here...",
                            )
                        },
                        maxLines = 6,
                    )

                    if (localError != null) {
                        ErrorRetryCard(message = localError!!)
                    }

                    Button(
                        onClick = {
                            if (selectedPdfUri == null && selectedImageUris.isEmpty() && pastedText.isBlank()) {
                                localError = if (isHindi) "कृपया PDF, छवियाँ चुनें या प्रश्न टेक्स्ट पेस्ट करें।" else "Please upload a PDF, select scanned images, or paste question text."
                                return@Button
                            }
                            localError = null
                            renderingFiles = true
                            scope.launch {
                                val bitmaps = mutableListOf<android.graphics.Bitmap>()
                                selectedPdfUri?.let { uri ->
                                    bitmaps.addAll(ImageUtils.renderPdfPagesToBitmaps(context, uri, maxPages = 4))
                                }
                                selectedImageUris.take(6).forEach { uri ->
                                    ImageUtils.loadCompressedBitmap(context, uri)?.let { bitmaps.add(it) }
                                }
                                renderingFiles = false
                                val sourceType = when {
                                    selectedPdfUri != null -> "PDF"
                                    selectedImageUris.isNotEmpty() -> "IMAGE"
                                    else -> "TEXT"
                                }
                                if (bitmaps.isEmpty() && pastedText.isBlank()) {
                                    localError = if (isHindi) "चयनित फ़ाइल पढ़ी नहीं जा सकी। कृपया स्पष्ट PDF/छवि चुनें या टेक्स्ट पेस्ट करें।" else "Could not read selected file(s). Please try a clearer image/PDF or paste text."
                                } else {
                                    onAnalyze(
                                        selectedSubject,
                                        paperTitle.ifBlank { "$selectedSubject Past Paper Analysis" },
                                        sourceType,
                                        pastedText,
                                        bitmaps,
                                        paperCount,
                                    )
                                }
                            }
                        },
                        enabled = !analyzerState.loading && !renderingFiles && isOnline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("paper_analyze_submit_button"),
                    ) {
                        if (analyzerState.loading || renderingFiles) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(if (isHindi) "विश्लेषण जारी है..." else "Analyzing paper...")
                        } else {
                            Icon(Icons.Filled.Analytics, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isHindi) "प्रश्न पत्र विश्लेषण रिपोर्ट बनाएं" else "Generate Paper Analysis Report")
                        }
                    }
                }
            }
        }

        if (analyzerState.errorMessage != null) {
            item { ErrorRetryCard(message = analyzerState.errorMessage) }
        }

        // Structured Report Output
        analyzerState.report?.let { report ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("paper_report_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ContentSourceBadge(isVerified = report.verifiedStatsAvailable, isHindi = isHindi)
                        Text(
                            text = if (isHindi) "विश्लेषण सारांश" else "Analysis Summary",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(text = report.summary, style = MaterialTheme.typography.bodyMedium)

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = "${report.verifiedDataNote}\n${report.disclaimer}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp),
                            )
                        }

                        if (report.chapters.isNotEmpty()) {
                            Text(
                                text = if (isHindi) "अध्याय-वार वितरण" else "Chapter-wise Distribution",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            val maxCount = (report.chapters.maxOfOrNull { it.questionCount } ?: 1).coerceAtLeast(1)
                            report.chapters.forEach { ch ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(ch.chapter, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                        Text(
                                            text = "${ch.questionCount} Q • ${ch.marksEstimate}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (ch.questionCount.toFloat() / maxCount.toFloat()).coerceIn(0.1f, 1f) },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    if (ch.keyTopics.isNotEmpty()) {
                                        Text(
                                            text = ch.keyTopics.joinToString(" • "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        if (report.repeatedOrSimilarQuestions.isNotEmpty()) {
                            Text(
                                text = if (isHindi) "समान / दोहराए गए प्रश्न" else "Repeated / Similar Questions Observed",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            report.repeatedOrSimilarQuestions.forEach { q ->
                                Text(text = "• $q", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        if (report.questionTypeBreakdown.isNotEmpty()) {
                            Text(
                                text = if (isHindi) "प्रश्न प्रकार वितरण" else "Question Type Breakdown",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            report.questionTypeBreakdown.forEach { t ->
                                Text(text = "• $t", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        if (report.revisionPriorities.isNotEmpty()) {
                            Text(
                                text = if (isHindi) "अनुशंसित पुनरावृत्ति प्राथमिकताएं (AI सुझाव)" else "Recommended Revision Priorities (Study Recommendations)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                            report.revisionPriorities.forEach { p ->
                                Text(text = "✓ $p", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        // Saved Reports History
        item {
            Text(
                text = if (isHindi) "सहेजी गई पेपर रिपोर्ट्स" else "Saved Paper Reports",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        when (savedReportsState) {
            is UiState.Loading -> item { CircularProgressIndicator(modifier = Modifier.size(24.dp)) }
            is UiState.Error -> item { ErrorRetryCard(message = savedReportsState.message) }
            is UiState.Success -> {
                if (savedReportsState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Analytics,
                            title = if (isHindi) "कोई सहेजी गई रिपोर्ट नहीं" else "No saved paper reports yet",
                            subtitle = if (isHindi) "पहला प्रश्न पत्र विश्लेषण करने पर वह यहाँ सुरक्षित रहेगा।" else "Your generated paper analyses are saved here for offline revision.",
                        )
                    }
                } else {
                    items(savedReportsState.data, key = { it.id.ifBlank { it.paperTitle } }) { rec ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rec.paperTitle, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${strings.subjectLabel(rec.subject)} • ${rec.sourceType} • ${rec.paperCount} paper(s)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteReport(rec.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = strings.delete)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = rec.reportSummary,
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
