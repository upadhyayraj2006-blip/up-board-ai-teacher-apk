package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.LocalAppStrings
import com.example.data.model.CuratedContent
import com.example.data.model.MistakeEntry
import com.example.data.model.MockTestResult
import com.example.data.model.StudentProfile
import com.example.data.model.StudyTask
import com.example.data.model.UiState
import com.example.ui.theme.FormulaMonoFontFamily
import com.example.ui.theme.IndigoInk
import com.example.ui.theme.SaffronAmber

@Composable
fun DashboardScreen(
    profileState: UiState<StudentProfile>,
    tasksState: UiState<List<StudyTask>>,
    mistakesState: UiState<List<MistakeEntry>>,
    mockTestsState: UiState<List<MockTestResult>>,
    curatedState: UiState<List<CuratedContent>>,
    isHindi: Boolean,
    onToggleLanguage: (String) -> Unit,
    onOpenTutor: () -> Unit,
    onOpenPhotoSolver: () -> Unit,
    onOpenVoiceTeacher: () -> Unit,
    onOpenPaperAnalyzer: () -> Unit,
    onOpenMockTests: () -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenNotebook: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHelp: () -> Unit,
    onToggleTask: (StudyTask, Boolean) -> Unit,
) {
    val strings = LocalAppStrings.current
    val profile = (profileState as? UiState.Success)?.data
    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val mistakes = (mistakesState as? UiState.Success)?.data.orEmpty()
    val mockTests = (mockTestsState as? UiState.Success)?.data.orEmpty()
    val curated = (curatedState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Top utility bar + Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(IndigoInk),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_study_banner_1796931163462),
                    contentDescription = "UP Board Science study banner",
                    modifier = Modifier
                        .matchParentSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.42f,
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    IndigoInk.copy(alpha = 0.55f),
                                    Color(0xFF0E1835).copy(alpha = 0.92f),
                                ),
                            ),
                        ),
                )
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LanguageTogglePill(isHindi = isHindi, onToggle = onToggleLanguage)
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(
                                onClick = onOpenHelp,
                                modifier = Modifier.testTag("dashboard_help_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                    contentDescription = strings.helpSupport,
                                    tint = Color.White,
                                )
                            }
                            IconButton(
                                onClick = onOpenProfile,
                                modifier = Modifier.testTag("dashboard_profile_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = strings.profile,
                                    tint = Color.White,
                                )
                            }
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("dashboard_settings_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = strings.settings,
                                    tint = Color.White,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val studentName = profile?.displayName?.substringBefore(" ") ?: if (isHindi) "छात्र" else "Student"
                    Text(
                        text = "${strings.greeting}, $studentName",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = profile?.studyGoal?.ifBlank { strings.tagline } ?: strings.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = SaffronAmber.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, SaffronAmber.copy(alpha = 0.7f)),
                        ) {
                            Text(
                                text = "${profile?.board ?: "UP_BOARD"} • ${profile?.studentClass ?: "CLASS_12"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFDEC0),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        if (!profile?.examDate.isNullOrBlank()) {
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = if (isHindi) "परीक्षा: ${profile.examDate}" else "Exam: ${profile.examDate}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Metrics Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricTile(
                    value = "${profile?.dailyStudyMinutes ?: 180}m",
                    label = strings.studyMinutesLabel,
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    value = "${mockTests.size}",
                    label = strings.testsDoneLabel,
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    value = "${mistakes.size}",
                    label = strings.mistakesSavedLabel,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 3. Quick Study Tools Grid (2-column pairs)
        item {
            Text(
                text = strings.quickTools,
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ToolActionCard(
                        icon = Icons.Filled.CameraAlt,
                        title = strings.photoSolver,
                        subtitle = strings.photoSolverSub,
                        accent = MaterialTheme.colorScheme.secondary,
                        testTag = "tool_photo_solver_card",
                        onClick = onOpenPhotoSolver,
                        modifier = Modifier.weight(1f),
                    )
                    ToolActionCard(
                        icon = Icons.Filled.RecordVoiceOver,
                        title = strings.voiceTeacher,
                        subtitle = strings.voiceTeacherSub,
                        accent = MaterialTheme.colorScheme.tertiary,
                        testTag = "tool_voice_teacher_card",
                        onClick = onOpenVoiceTeacher,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ToolActionCard(
                        icon = Icons.Filled.Analytics,
                        title = strings.paperAnalyzer,
                        subtitle = strings.paperAnalyzerSub,
                        accent = MaterialTheme.colorScheme.primary,
                        testTag = "tool_paper_analyzer_card",
                        onClick = onOpenPaperAnalyzer,
                        modifier = Modifier.weight(1f),
                    )
                    ToolActionCard(
                        icon = Icons.Filled.Quiz,
                        title = strings.mockTests,
                        subtitle = strings.mockTestsSub,
                        accent = Color(0xFF8C4A19),
                        testTag = "tool_mock_tests_card",
                        onClick = onOpenMockTests,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ToolActionCard(
                        icon = Icons.Filled.AutoAwesome,
                        title = strings.navTeacher,
                        subtitle = if (isHindi) "चैट द्वारा सवाल पूछें" else "Step-by-step chat tutor",
                        accent = MaterialTheme.colorScheme.primary,
                        testTag = "tool_ai_tutor_card",
                        onClick = onOpenTutor,
                        modifier = Modifier.weight(1f),
                    )
                    ToolActionCard(
                        icon = Icons.Filled.Book,
                        title = strings.navNotebook,
                        subtitle = if (isHindi) "गलतियाँ व सूत्र दोहराएं" else "Revise formulas & notes",
                        accent = MaterialTheme.colorScheme.tertiary,
                        testTag = "tool_notebook_card",
                        onClick = onOpenNotebook,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 4. Today's Study Tasks Preview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.todayTasks,
                    style = MaterialTheme.typography.titleLarge,
                )
                TextButton(onClick = onOpenPlanner) {
                    Text(strings.navPlanner)
                }
            }
            when (tasksState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }
                is UiState.Error -> {
                    ErrorRetryCard(message = tasksState.message)
                }
                is UiState.Success -> {
                    if (tasks.isEmpty()) {
                        EmptyStateCard(
                            icon = Icons.Filled.CalendarMonth,
                            title = strings.todayTasks,
                            subtitle = strings.noTasksYet,
                            actionLabel = strings.createPlan,
                            onAction = onOpenPlanner,
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            tasks.take(3).forEach { task ->
                                Card(
                                    onClick = { onToggleTask(task, !task.completed) },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (task.completed) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                            contentDescription = if (task.completed) "Completed" else "Incomplete",
                                            tint = if (task.completed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${strings.subjectLabel(task.subject)} • ${task.durationMinutes} min",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.secondary,
                                            )
                                            Text(
                                                text = task.taskDescription,
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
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

        // 5. Recent Mock Performance & Verified Curated Updates
        if (mockTests.isNotEmpty()) {
            item {
                val latest = mockTests.first()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "नवीनतम मॉक टेस्ट स्कोर" else "Latest Mock Test Score",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${strings.subjectLabel(latest.subject)} — ${latest.chapter}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "${latest.correctCount}/${latest.totalQuestions} (${latest.scorePercent}%)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = FormulaMonoFontFamily,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        TextButton(onClick = onOpenMockTests) {
                            Text(if (isHindi) "इतिहास" else "History")
                        }
                    }
                }
            }
        }

        if (curated.isNotEmpty()) {
            item {
                Text(
                    text = if (isHindi) "सत्यापित बोर्ड अपडेट्स व नोट्स" else "Verified Curated Board Notes",
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    curated.take(2).forEach { content ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                ContentSourceBadge(isVerified = true, isHindi = isHindi)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = content.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = content.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = FormulaMonoFontFamily,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ToolActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.14f),
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.padding(9.dp),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
