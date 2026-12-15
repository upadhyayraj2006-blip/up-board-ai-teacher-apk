package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.LocalAppStrings
import com.example.data.model.StudentProfile
import com.example.data.model.UpBoardCurriculum
import com.example.ui.theme.ThemeMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: StudentProfile,
    isHindi: Boolean,
    onSaveProfile: (StudentProfile) -> Unit,
    onLanguageChanged: (String) -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    var displayName by remember(profile.userId) { mutableStateOf(profile.displayName) }
    var board by remember(profile.userId) { mutableStateOf(profile.board) }
    var studentClass by remember(profile.userId) { mutableStateOf(profile.studentClass) }
    var stream by remember(profile.userId) { mutableStateOf(profile.stream) }
    var subjects by remember(profile.userId) { mutableStateOf(profile.subjects.toSet()) }
    var preferredLanguage by remember(profile.userId) { mutableStateOf(profile.preferredLanguage) }
    var studyGoal by remember(profile.userId) { mutableStateOf(profile.studyGoal) }
    var examDate by remember(profile.userId) { mutableStateOf(profile.examDate.orEmpty()) }
    var dailyMinutes by remember(profile.userId) { mutableFloatStateOf(profile.dailyStudyMinutes.toFloat()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.profile) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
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
                .testTag("profile_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                label = { Text(if (isHindi) "छात्र का नाम" else "Student Name") },
                singleLine = true,
            )

            if (!profile.email.isNullOrBlank()) {
                Text(
                    text = if (isHindi) "खाता ईमेल: ${profile.email}" else "Account Email: ${profile.email}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(text = if (isHindi) "शिक्षा बोर्ड चुनें" else "Education Board", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                UpBoardCurriculum.boards.forEach { (key, label) ->
                    FilterChip(
                        selected = board == key,
                        onClick = { board = key },
                        label = { Text(label) },
                    )
                }
            }

            Text(text = if (isHindi) "कक्षा / परीक्षा लक्ष्य" else "Class / Exam Target", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                UpBoardCurriculum.classes.forEach { (key, label) ->
                    FilterChip(
                        selected = studentClass == key,
                        onClick = { studentClass = key },
                        label = { Text(label) },
                    )
                }
            }

            Text(text = if (isHindi) "संकाय (Stream)" else "Stream", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                UpBoardCurriculum.streams.forEach { (key, label) ->
                    FilterChip(
                        selected = stream == key,
                        onClick = { stream = key },
                        label = { Text(label) },
                    )
                }
            }

            Text(text = if (isHindi) "विषय चुनें" else "Selected Subjects", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                UpBoardCurriculum.allSubjects.forEach { subj ->
                    val selected = subj in subjects
                    FilterChip(
                        selected = selected,
                        onClick = {
                            subjects = if (selected && subjects.size > 1) subjects - subj else subjects + subj
                        },
                        label = { Text(strings.subjectLabel(subj)) },
                    )
                }
            }

            Text(text = strings.languageLabel, style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = preferredLanguage == "hi",
                    onClick = { preferredLanguage = "hi" },
                    label = { Text("हिन्दी (Hindi)") },
                )
                FilterChip(
                    selected = preferredLanguage == "en",
                    onClick = { preferredLanguage = "en" },
                    label = { Text("English") },
                )
            }

            OutlinedTextField(
                value = studyGoal,
                onValueChange = { studyGoal = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(if (isHindi) "आपका अध्ययन लक्ष्य" else "Study Goal") },
                maxLines = 2,
            )

            OutlinedTextField(
                value = examDate,
                onValueChange = { examDate = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(if (isHindi) "परीक्षा तिथि (YYYY-MM-DD)" else "Target Exam Date (YYYY-MM-DD)") },
                singleLine = true,
            )

            Text(
                text = if (isHindi) "दैनिक अध्ययन समय: ${dailyMinutes.toInt()} मिनट" else "Daily Study Time: ${dailyMinutes.toInt()} minutes",
                style = MaterialTheme.typography.labelMedium,
            )
            Slider(
                value = dailyMinutes,
                onValueChange = { dailyMinutes = it },
                valueRange = 30f..480f,
                steps = 14,
            )

            Button(
                onClick = {
                    onLanguageChanged(preferredLanguage)
                    onSaveProfile(
                        profile.copy(
                            displayName = displayName.trim().ifBlank { "Student" },
                            board = board,
                            studentClass = studentClass,
                            stream = stream,
                            subjects = subjects.toList(),
                            preferredLanguage = preferredLanguage,
                            studyGoal = studyGoal.trim(),
                            examDate = examDate.trim().ifBlank { null },
                            dailyStudyMinutes = dailyMinutes.toLong(),
                        ),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("profile_save_button"),
            ) {
                Icon(Icons.Filled.Save, null)
                Spacer(Modifier.width(8.dp))
                Text(strings.save)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    isHindi: Boolean,
    voiceAutoSpeak: Boolean,
    isAdmin: Boolean,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleVoiceAutoSpeak: (Boolean) -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenHelp: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.settings) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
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
                .testTag("settings_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Theme Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = strings.themeLabel, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = themeMode == mode,
                                onClick = { onSelectTheme(mode) },
                                modifier = Modifier.testTag("theme_chip_${mode.name.lowercase()}"),
                                label = {
                                    Text(
                                        when (mode) {
                                            ThemeMode.SYSTEM -> if (isHindi) "सिस्टम" else "System"
                                            ThemeMode.LIGHT -> if (isHindi) "लाइट" else "Light"
                                            ThemeMode.DARK -> if (isHindi) "डार्क" else "Dark"
                                        },
                                    )
                                },
                            )
                        }
                    }
                }
            }

            // Language & Voice Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = strings.languageLabel, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = isHindi,
                            onClick = { onSelectLanguage("hi") },
                            label = { Text("हिन्दी (Hindi)") },
                        )
                        FilterChip(
                            selected = !isHindi,
                            onClick = { onSelectLanguage("en") },
                            label = { Text("English") },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isHindi) "AI वॉइस टीचर उत्तर स्वतः बोलें" else "Auto-speak AI Voice Teacher answers",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(checked = voiceAutoSpeak, onCheckedChange = onToggleVoiceAutoSpeak)
                    }
                }
            }

            // Admin Console Entry (ONLY visible to verified admins)
            if (isAdmin) {
                Card(
                    onClick = onOpenAdmin,
                    modifier = Modifier.testTag("settings_admin_button"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.adminPortal, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (isHindi) "पाठ्यक्रम सामग्री, सत्यापित पेपर व फ़ीडबैक प्रबंधन" else "Manage curated chapters, verified papers & student feedback",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }

            // Privacy, Help & Account Actions
            OutlinedButton(
                onClick = { showPrivacyDialog = true },
                modifier = Modifier.fillMaxWidth().testTag("settings_privacy_button"),
            ) {
                Icon(Icons.Filled.PrivacyTip, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isHindi) "गोपनीयता नीति व डेटा सुरक्षा" else "Privacy Policy & Data Isolation")
            }

            OutlinedButton(
                onClick = onOpenHelp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(strings.helpSupport)
            }

            Button(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_sign_out_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.signOut)
            }

            OutlinedButton(
                onClick = { showDeleteConfirm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_delete_account_button"),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
            ) {
                Icon(Icons.Filled.DeleteForever, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isHindi) "खाता और सभी डेटा स्थायी रूप से हटाएं" else "Delete Account & All Personal Data")
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(if (isHindi) "गोपनीयता नीति (संक्षिप्त)" else "Privacy Policy (Foundation)") },
            text = {
                Text(
                    text = if (isHindi) {
                        "• हम केवल आवश्यक शैक्षिक प्रोफ़ाइल जानकारी (नाम, कक्षा, विषय, स्टडी नोट्स) संग्रहीत करते हैं।\n• प्रत्येक छात्र का डेटा Firestore सुरक्षा नियमों द्वारा अलग रखा जाता है—कोई अन्य छात्र आपका डेटा नहीं देख सकता।\n• AI प्रश्न उत्तर सुरक्षित Firebase AI Logic व App Check के माध्यम से संसाधित होते हैं।\n• आप सेटिंग्स से कभी भी अपना खाता और सभी डेटा स्थायी रूप से हटा सकते हैं।"
                    } else {
                        "• Data Minimization: We collect only essential study profile info (name, class, board, subjects, notes, test history).\n• Strict User Isolation: Every student record is protected under per-user Firestore Security Rules — no student can read or modify another student's private data.\n• Secure AI Pipeline: AI requests are authenticated via Firebase AI Logic & App Check without embedding private API keys in the app.\n• Full Control: You may permanently delete your account and all cloud records anytime from Settings."
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("OK") }
            },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(if (isHindi) "खाता हटाने की पुष्टि करें" else "Confirm Permanent Account Deletion") },
            text = {
                Text(
                    text = if (isHindi) {
                        "यह आपकी प्रोफ़ाइल, मिस्टेक नोटबुक, स्टडी प्लान, मॉक टेस्ट और सभी सहेजे गए चैट स्थायी रूप से हटा देगा। क्या आप जारी रखना चाहते हैं?"
                    } else {
                        "This permanently deletes your student profile, mistake notebook, study tasks, mock tests, paper analyses, and Firebase account. This cannot be undone."
                    },
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(strings.cancel) }
            },
        )
    }
}
