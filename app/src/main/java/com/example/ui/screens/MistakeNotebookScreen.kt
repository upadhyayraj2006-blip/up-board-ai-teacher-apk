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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.model.UiState
import com.example.data.model.UpBoardCurriculum
import com.example.ui.theme.FormulaMonoFontFamily

@Composable
fun MistakeNotebookScreen(
    mistakesState: UiState<List<MistakeEntry>>,
    isHindi: Boolean,
    onAddMistake: (MistakeEntry) -> Unit,
    onUpdateMistake: (MistakeEntry) -> Unit,
    onDeleteMistake: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("All") }
    var revisionMode by remember { mutableStateOf(false) }
    val revealedMap = remember { mutableStateMapOf<String, Boolean>() }

    var editingEntry by remember { mutableStateOf<MistakeEntry?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }

    val filterSubjects = remember { listOf("All") + UpBoardCurriculum.allSubjects }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingEntry = null
                    showEditorDialog = true
                },
                modifier = Modifier.testTag("notebook_add_fab"),
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
            ) {
                Icon(Icons.Filled.Add, contentDescription = if (isHindi) "नया नोट जोड़ें" else "Add mistake note")
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("mistake_notebook_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = strings.navNotebook, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = if (isHindi) "गलतियाँ, कठिन प्रश्न, सूत्र व निजी नोट्स (क्लाउड सिंक्ड)" else "Incorrect answers, formulas, weak topics & notes (cloud synced)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FilterChip(
                        selected = revisionMode,
                        onClick = {
                            revisionMode = !revisionMode
                            revealedMap.clear()
                        },
                        modifier = Modifier.testTag("notebook_revision_mode_toggle"),
                        label = { Text(if (isHindi) "रिवीज़न मोड" else "Revision Mode") },
                        leadingIcon = { Icon(Icons.Filled.Psychology, null, Modifier.size(16.dp)) },
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notebook_search_input"),
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    placeholder = { Text(if (isHindi) "शीर्षक, अध्याय या सूत्र खोजें..." else "Search notes, chapters, formulas...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
            }

            item {
                SubjectChipsRow(
                    subjects = filterSubjects,
                    selectedSubject = selectedSubject,
                    onSelect = { selectedSubject = it },
                )
            }

            when (mistakesState) {
                is UiState.Loading -> item { CircularProgressIndicator(modifier = Modifier.size(28.dp)) }
                is UiState.Error -> item { ErrorRetryCard(message = mistakesState.message) }
                is UiState.Success -> {
                    val filtered = mistakesState.data.filter { item ->
                        val matchesSubject = selectedSubject == "All" || item.subject.equals(selectedSubject, ignoreCase = true)
                        val q = searchQuery.trim().lowercase()
                        val matchesSearch = q.isBlank() ||
                            item.title.lowercase().contains(q) ||
                            item.chapter.lowercase().contains(q) ||
                            item.questionText.lowercase().contains(q) ||
                            item.formula.lowercase().contains(q) ||
                            item.solutionNotes.lowercase().contains(q)
                        val matchesRevision = !revisionMode || !item.mastered
                        matchesSubject && matchesSearch && matchesRevision
                    }

                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.Book,
                                title = if (revisionMode) {
                                    if (isHindi) "रिवीज़न के लिए सभी नोट्स पूर्ण!" else "All filtered notes mastered!"
                                } else {
                                    if (isHindi) "मिस्टेक नोटबुक खाली है" else "Your Mistake Notebook is empty"
                                },
                                subtitle = if (isHindi) "AI टीचर, मॉक टेस्ट से गलतियाँ सहेजें या '+' बटन से नया सूत्र जोड़ें।" else "Save difficult questions from AI Tutor/Mock Tests or tap '+' to add formulas and notes.",
                                actionLabel = if (isHindi) "नया नोट जोड़ें" else "Add Note",
                                onAction = {
                                    editingEntry = null
                                    showEditorDialog = true
                                },
                            )
                        }
                    } else {
                        items(filtered, key = { it.id.ifBlank { it.title } }) { entry ->
                            val isRevealed = !revisionMode || revealedMap[entry.id] == true
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(
                                    1.dp,
                                    if (entry.mastered) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                ),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(6.dp),
                                            ) {
                                                Text(
                                                    text = strings.subjectLabel(entry.subject),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                            Text(
                                                text = entry.category.replace("_", " "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary,
                                            )
                                        }
                                        Row {
                                            IconButton(
                                                onClick = {
                                                    editingEntry = entry
                                                    showEditorDialog = true
                                                },
                                                modifier = Modifier.size(36.dp),
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(
                                                onClick = { onDeleteMistake(entry.id) },
                                                modifier = Modifier.size(36.dp),
                                            ) {
                                                Icon(Icons.Filled.Delete, contentDescription = strings.delete, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }

                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    if (entry.chapter.isNotBlank()) {
                                        Text(
                                            text = entry.chapter,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (entry.questionText.isNotBlank()) {
                                        Text(text = entry.questionText, style = MaterialTheme.typography.bodyMedium)
                                    }

                                    if (!isRevealed) {
                                        OutlinedButton(
                                            onClick = {
                                                revealedMap[entry.id] = true
                                                onUpdateMistake(entry.copy(reviewCount = entry.reviewCount + 1))
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Icon(Icons.Filled.Visibility, null, Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (isHindi) "उत्तर व सूत्र दिखाएं" else "Reveal Solution & Formula")
                                        }
                                    } else {
                                        if (entry.formula.isNotBlank()) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Text(
                                                    text = entry.formula,
                                                    fontFamily = FormulaMonoFontFamily,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(10.dp),
                                                )
                                            }
                                        }
                                        if (entry.solutionNotes.isNotBlank()) {
                                            Text(
                                                text = entry.solutionNotes,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = if (isHindi) "दोहराया गया: ${entry.reviewCount} बार" else "Reviewed: ${entry.reviewCount}x",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        TextButton(
                                            onClick = {
                                                onUpdateMistake(
                                                    entry.copy(
                                                        mastered = !entry.mastered,
                                                        reviewCount = entry.reviewCount + 1,
                                                    ),
                                                )
                                            },
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = if (entry.mastered) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                if (entry.mastered) {
                                                    if (isHindi) "तैयार है ✓" else "Mastered ✓"
                                                } else {
                                                    if (isHindi) "तैयार चिह्नित करें" else "Mark Mastered"
                                                },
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
    }

    if (showEditorDialog) {
        MistakeEditorDialog(
            initial = editingEntry,
            isHindi = isHindi,
            onDismiss = { showEditorDialog = false },
            onSave = { entry ->
                if (editingEntry == null) onAddMistake(entry) else onUpdateMistake(entry)
                showEditorDialog = false
            },
        )
    }
}

@Composable
private fun MistakeEditorDialog(
    initial: MistakeEntry?,
    isHindi: Boolean,
    onDismiss: () -> Unit,
    onSave: (MistakeEntry) -> Unit,
) {
    val strings = LocalAppStrings.current
    var subject by remember { mutableStateOf(initial?.subject ?: "Physics") }
    var chapter by remember { mutableStateOf(initial?.chapter ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "IMPORTANT_FORMULA") }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var question by remember { mutableStateOf(initial?.questionText ?: "") }
    var formula by remember { mutableStateOf(initial?.formula ?: "") }
    var notes by remember { mutableStateOf(initial?.solutionNotes ?: "") }

    val categories = remember { MistakeEntry.ALLOWED_MISTAKE_CATEGORIES.toList() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) {
                    if (isHindi) "नया मिस्टेक / सूत्र नोट" else "New Notebook Entry"
                } else {
                    if (isHindi) "नोट संपादित करें" else "Edit Notebook Entry"
                },
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SubjectChipsRow(
                    subjects = UpBoardCurriculum.allSubjects,
                    selectedSubject = subject,
                    onSelect = { subject = it },
                )
                SubjectChipsRow(
                    subjects = categories,
                    selectedSubject = category,
                    onSelect = { category = it },
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isHindi) "शीर्षक *" else "Title *") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = chapter,
                    onValueChange = { chapter = it },
                    label = { Text(if (isHindi) "अध्याय" else "Chapter") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text(if (isHindi) "प्रश्न / कठिन विषय" else "Question / Difficult concept") },
                    maxLines = 3,
                )
                OutlinedTextField(
                    value = formula,
                    onValueChange = { formula = it },
                    label = { Text(if (isHindi) "मुख्य सूत्र (Formula)" else "Key Formula") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(if (isHindi) "समाधान व निजी नोट्स" else "Solution & Personal Notes") },
                    maxLines = 4,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            (initial ?: MistakeEntry()).copy(
                                subject = subject,
                                chapter = chapter,
                                category = category,
                                title = title,
                                questionText = question,
                                formula = formula,
                                solutionNotes = notes,
                            ),
                        )
                    }
                },
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}
