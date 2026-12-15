package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.LocalAppStrings
import com.example.data.model.StudentProfile
import com.example.data.model.StudyTask
import com.example.data.model.UiState
import com.example.data.model.UpBoardCurriculum
import com.example.ui.theme.FormulaMonoFontFamily
import com.example.ui.viewmodel.PlannerGeneratorUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyPlannerScreen(
    tasksState: UiState<List<StudyTask>>,
    plannerState: PlannerGeneratorUiState,
    profile: StudentProfile?,
    isHindi: Boolean,
    isOnline: Boolean,
    onGeneratePlan: (
        dailyMinutes: Int,
        subjects: List<String>,
        weakChapters: String,
        examDate: String,
        goal: String,
    ) -> Unit,
    onAddManualTask: (StudyTask) -> Unit,
    onToggleTask: (StudyTask, Boolean) -> Unit,
    onDeleteTask: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    var showWizard by remember { mutableStateOf(false) }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    var dailyMinutes by remember(profile) { mutableFloatStateOf((profile?.dailyStudyMinutes ?: 180L).toFloat()) }
    var selectedSubjects by remember(profile) {
        mutableStateOf(profile?.subjects?.toSet()?.ifEmpty { setOf("Physics", "Chemistry", "Mathematics") } ?: setOf("Physics", "Chemistry", "Mathematics"))
    }
    var weakChapters by remember { mutableStateOf("") }
    var examDate by remember(profile) { mutableStateOf(profile?.examDate ?: "2027-02-24") }
    var goal by remember(profile) { mutableStateOf(profile?.studyGoal ?: "Score 90%+ in UP Board Class 12") }

    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val completedCount = tasks.count { it.completed }
    val progress = if (tasks.isEmpty()) 0f else completedCount.toFloat() / tasks.size.toFloat()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("study_planner_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.navPlanner,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = if (isHindi) "व्यक्तिगत दैनिक व साप्ताहिक अध्ययन योजना" else "Personalized daily & weekly study schedule",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = { showAddTaskDialog = true },
                    modifier = Modifier.testTag("planner_add_manual_button"),
                ) {
                    Icon(Icons.Filled.Add, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isHindi) "टास्क" else "Task")
                }
            }
        }

        // Progress Overview Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isHindi) "अध्ययन प्रगति रिपोर्ट" else "Study Progress Report",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "$completedCount / ${tasks.size} (${(progress * 100).toInt()}%)",
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = FormulaMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showWizard = !showWizard },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("planner_toggle_wizard_button"),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (showWizard) {
                                if (isHindi) "प्लानर फ़ॉर्म छिपाएं" else "Hide AI Plan Generator"
                            } else {
                                if (isHindi) "नया AI स्टडी प्लान बनाएं" else "Generate Personalized AI Plan"
                            },
                        )
                    }
                }
            }
        }

        // AI Plan Generator Wizard
        if (showWizard || tasks.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = if (isHindi) "अपनी पढ़ाई की जानकारी दें" else "Tell AI About Your Schedule",
                            style = MaterialTheme.typography.titleMedium,
                        )

                        Text(
                            text = if (isHindi) "दैनिक उपलब्ध समय: ${dailyMinutes.toInt()} मिनट (${dailyMinutes.toInt() / 60} घंटे ${dailyMinutes.toInt() % 60} मि.)" else "Available Daily Study Time: ${dailyMinutes.toInt()} min",
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Slider(
                            value = dailyMinutes,
                            onValueChange = { dailyMinutes = it },
                            valueRange = 60f..420f,
                            steps = 11,
                        )

                        Text(
                            text = if (isHindi) "विषय चुनें:" else "Select Subjects:",
                            style = MaterialTheme.typography.labelMedium,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            UpBoardCurriculum.allSubjects.forEach { subj ->
                                val selected = subj in selectedSubjects
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        selectedSubjects = if (selected && selectedSubjects.size > 1) {
                                            selectedSubjects - subj
                                        } else {
                                            selectedSubjects + subj
                                        }
                                    },
                                    label = { Text(strings.subjectLabel(subj)) },
                                )
                            }
                        }

                        OutlinedTextField(
                            value = weakChapters,
                            onValueChange = { weakChapters = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("planner_weak_chapters_input"),
                            label = { Text(if (isHindi) "कमज़ोर अध्याय (उदा. Ray Optics, Integrals)" else "Weak chapters (e.g., Ray Optics, Integrals)") },
                        )

                        OutlinedTextField(
                            value = examDate,
                            onValueChange = { examDate = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (isHindi) "परीक्षा तिथि" else "Target Exam Date") },
                            singleLine = true,
                        )

                        OutlinedTextField(
                            value = goal,
                            onValueChange = { goal = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (isHindi) "अध्ययन लक्ष्य" else "Learning Goal") },
                            singleLine = true,
                        )

                        Button(
                            onClick = {
                                onGeneratePlan(
                                    dailyMinutes.toInt(),
                                    selectedSubjects.toList(),
                                    weakChapters,
                                    examDate,
                                    goal,
                                )
                                showWizard = false
                            },
                            enabled = !plannerState.loading && isOnline,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("planner_generate_submit_button"),
                        ) {
                            if (plannerState.loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(if (isHindi) "प्लान तैयार हो रहा है..." else "Generating study plan...")
                            } else {
                                Icon(Icons.Filled.AutoAwesome, null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (isHindi) "7-दिवसीय स्टडी प्लान बनाएं" else "Generate 7-Day Study Plan")
                            }
                        }
                    }
                }
            }
        }

        if (plannerState.errorMessage != null) {
            item { ErrorRetryCard(message = plannerState.errorMessage) }
        }

        plannerState.generatedPlan?.let { gen ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(gen.planTitle, style = MaterialTheme.typography.titleMedium)
                        Text(gen.weeklyOverview, style = MaterialTheme.typography.bodySmall)
                        if (gen.breakStrategy.isNotBlank()) {
                            Text(
                                text = "Break Strategy: ${gen.breakStrategy}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                    }
                }
            }
        }

        // Tasks List
        when (tasksState) {
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { ErrorRetryCard(message = tasksState.message) }
            is UiState.Success -> {
                if (tasks.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.CalendarMonth,
                            title = strings.todayTasks,
                            subtitle = strings.noTasksYet,
                        )
                    }
                } else {
                    items(tasks, key = { it.id.ifBlank { "${it.dayLabel}_${it.taskDescription}" } }) { task ->
                        val isBreak = task.taskType == "BREAK"
                        Card(
                            onClick = { onToggleTask(task, !task.completed) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isBreak) {
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = when {
                                        task.completed -> Icons.Filled.CheckCircle
                                        isBreak -> Icons.Filled.Coffee
                                        else -> Icons.Outlined.RadioButtonUnchecked
                                    },
                                    contentDescription = if (task.completed) "Completed" else "Pending",
                                    tint = when {
                                        task.completed -> MaterialTheme.colorScheme.tertiary
                                        isBreak -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                        ) {
                                            Text(
                                                text = task.dayLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                        Text(
                                            text = "${strings.subjectLabel(task.subject)} • ${task.taskType} • ${task.durationMinutes}m",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = task.taskDescription,
                                        style = MaterialTheme.typography.bodyMedium,
                                        textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                                    )
                                    if (task.chapter.isNotBlank()) {
                                        Text(
                                            text = task.chapter,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteTask(task.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = strings.delete, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddTaskDialog) {
        var subject by remember { mutableStateOf("Physics") }
        var chapter by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var dayLabel by remember { mutableStateOf("Today") }
        var duration by remember { mutableStateOf("45") }

        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text(if (isHindi) "नया स्टडी टास्क जोड़ें" else "Add Custom Study Task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SubjectChipsRow(
                        subjects = UpBoardCurriculum.allSubjects,
                        selectedSubject = subject,
                        onSelect = { subject = it },
                    )
                    OutlinedTextField(
                        value = dayLabel,
                        onValueChange = { dayLabel = it },
                        label = { Text(if (isHindi) "दिन" else "Day label") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = chapter,
                        onValueChange = { chapter = it },
                        label = { Text(if (isHindi) "अध्याय" else "Chapter") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text(if (isHindi) "लक्ष्य विवरण" else "Task description") },
                    )
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it.filter { ch -> ch.isDigit() } },
                        label = { Text(if (isHindi) "अवधि (मिनट)" else "Duration (minutes)") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (desc.isNotBlank()) {
                            onAddManualTask(
                                StudyTask(
                                    planTitle = "Custom Plan",
                                    dayLabel = dayLabel.ifBlank { "Today" },
                                    subject = subject,
                                    chapter = chapter,
                                    taskDescription = desc,
                                    taskType = "REVISION",
                                    durationMinutes = (duration.toLongOrNull() ?: 30L).coerceIn(5L, 360L),
                                    completed = false,
                                ),
                            )
                            showAddTaskDialog = false
                        }
                    },
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) { Text(strings.cancel) }
            },
        )
    }
}
