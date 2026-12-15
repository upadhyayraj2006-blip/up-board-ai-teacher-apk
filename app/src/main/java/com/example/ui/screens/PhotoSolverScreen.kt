package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.core.ImageUtils
import com.example.core.LocalAppStrings
import com.example.core.VoiceController
import com.example.core.VoiceState
import com.example.data.model.MistakeEntry
import com.example.ui.theme.SaffronAmber
import com.example.ui.viewmodel.PhotoSolverUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoSolverScreen(
    photoState: PhotoSolverUiState,
    voiceState: VoiceState,
    voiceController: VoiceController,
    isHindi: Boolean,
    isOnline: Boolean,
    onBack: () -> Unit,
    onSolve: (android.graphics.Bitmap, String, String) -> Unit,
    onReset: () -> Unit,
    onSaveToNotebook: (MistakeEntry) -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val langCode = if (isHindi) "hi" else "en"

    val supportedSubjects = remember { listOf("Mathematics", "Physics", "Chemistry", "English", "Hindi") }
    var selectedSubject by remember { mutableStateOf("Mathematics") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var cameraTempUri by remember { mutableStateOf<Uri?>(null) }
    var extraHint by remember { mutableStateOf("") }
    var cropTop by remember { mutableFloatStateOf(0f) }
    var cropBottom by remember { mutableFloatStateOf(1f) }
    var cropLeft by remember { mutableFloatStateOf(0f) }
    var cropRight by remember { mutableFloatStateOf(1f) }
    var localError by remember { mutableStateOf<String?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        if (success && cameraTempUri != null) {
            selectedUri = cameraTempUri
            cropTop = 0f; cropBottom = 1f; cropLeft = 0f; cropRight = 1f
            localError = null
            onReset()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val uri = ImageUtils.createCameraPhotoUri(context)
            cameraTempUri = uri
            takePictureLauncher.launch(uri)
        } else {
            localError = if (isHindi) "फ़ोटो खींचने के लिए कैमरा अनुमति आवश्यक है। आप गैलरी से फ़ोटो चुन सकते हैं।" else "Camera permission was denied. You can still pick a photo from your gallery."
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            cropTop = 0f; cropBottom = 1f; cropLeft = 0f; cropRight = 1f
            localError = null
            onReset()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.photoSolver) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("photo_solver_back")) {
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
                .testTag("photo_solver_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OfflineStatusBanner(isOnline = isOnline)

            SubjectChipsRow(
                subjects = supportedSubjects,
                selectedSubject = selectedSubject,
                onSelect = { selectedSubject = it },
            )

            // Capture / Pick Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                            PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            val uri = ImageUtils.createCameraPhotoUri(context)
                            cameraTempUri = uri
                            takePictureLauncher.launch(uri)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("photo_capture_button"),
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isHindi) "कैमरा फ़ोटो" else "Take Photo")
                }

                OutlinedButton(
                    onClick = {
                        galleryPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("photo_gallery_button"),
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isHindi) "गैलरी चुनें" else "Pick Image")
                }
            }

            if (localError != null) {
                ErrorRetryCard(message = localError!!)
            }

            // Image Preview & Interactive Crop Frame
            if (selectedUri != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Filled.Crop, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(
                                text = if (isHindi) "प्रश्न को क्रॉप और प्रीव्यू करें" else "Crop & Preview Question",
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        ) {
                            AsyncImage(
                                model = selectedUri,
                                contentDescription = "Selected question preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit,
                            )
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val leftPx = size.width * cropLeft
                                val topPx = size.height * cropTop
                                val rightPx = size.width * cropRight
                                val bottomPx = size.height * cropBottom
                                drawRect(
                                    color = Color.Black.copy(alpha = 0.35f),
                                    topLeft = Offset.Zero,
                                    size = Size(size.width, topPx),
                                )
                                drawRect(
                                    color = Color.Black.copy(alpha = 0.35f),
                                    topLeft = Offset(0f, bottomPx),
                                    size = Size(size.width, (size.height - bottomPx).coerceAtLeast(0f)),
                                )
                                drawRect(
                                    color = SaffronAmber,
                                    topLeft = Offset(leftPx, topPx),
                                    size = Size((rightPx - leftPx).coerceAtLeast(4f), (bottomPx - topPx).coerceAtLeast(4f)),
                                    style = Stroke(width = 4f),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isHindi) "ऊपर से क्रॉप: ${(cropTop * 100).toInt()}%  |  नीचे से क्रॉप: ${(cropBottom * 100).toInt()}%" else "Top Crop: ${(cropTop * 100).toInt()}%  |  Bottom Crop: ${(cropBottom * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Slider(
                                value = cropTop,
                                onValueChange = { cropTop = it.coerceAtMost(cropBottom - 0.15f) },
                                valueRange = 0f..0.8f,
                                modifier = Modifier.weight(1f),
                            )
                            Slider(
                                value = cropBottom,
                                onValueChange = { cropBottom = it.coerceAtLeast(cropTop + 0.15f) },
                                valueRange = 0.2f..1f,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Slider(
                                value = cropLeft,
                                onValueChange = { cropLeft = it.coerceAtMost(cropRight - 0.15f) },
                                valueRange = 0f..0.8f,
                                modifier = Modifier.weight(1f),
                            )
                            Slider(
                                value = cropRight,
                                onValueChange = { cropRight = it.coerceAtLeast(cropLeft + 0.15f) },
                                valueRange = 0.2f..1f,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        OutlinedTextField(
                            value = extraHint,
                            onValueChange = { extraHint = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (isHindi) "अतिरिक्त नोट (वैकल्पिक, जैसे केवल भाग (ख) हल करें)" else "Optional note (e.g. solve part (b) only)") },
                            singleLine = true,
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val uri = selectedUri ?: return@Button
                                localError = null
                                scope.launch {
                                    val bitmap = ImageUtils.loadCompressedBitmap(
                                        context = context,
                                        uri = uri,
                                        cropLeftFraction = cropLeft,
                                        cropTopFraction = cropTop,
                                        cropRightFraction = cropRight,
                                        cropBottomFraction = cropBottom,
                                    )
                                    if (bitmap == null) {
                                        localError = if (isHindi) "छवि पढ़ी नहीं जा सकी। कृपया स्पष्ट फ़ोटो चुनें।" else "Unable to decode this image. Please try another sharp photo."
                                    } else {
                                        onSolve(bitmap, selectedSubject, extraHint)
                                    }
                                }
                            },
                            enabled = !photoState.loading && isOnline,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("photo_solve_submit_button"),
                        ) {
                            if (photoState.loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isHindi) "हल तैयार हो रहा है..." else "Solving step by step...")
                            } else {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isHindi) "AI से चरण-दर-चरण हल प्राप्त करें" else "Solve Step by Step with AI")
                            }
                        }
                    }
                }
            } else {
                EmptyStateCard(
                    icon = Icons.Filled.CameraAlt,
                    title = if (isHindi) "किसी भी प्रश्न की फ़ोटो लें या चुनें" else "Snap or Upload Any Question",
                    subtitle = if (isHindi) "स्पष्ट रोशनी में गणित, भौतिकी, रसायन, अंग्रेज़ी या हिन्दी के प्रश्न की फ़ोटो लें। कम डेटा के लिए छवि स्वचालित संपीड़ित होती है।" else "Take a well-lit photo of a Mathematics, Physics, Chemistry, English, or Hindi question. Images are compressed automatically to save mobile data.",
                )
            }

            if (photoState.errorMessage != null) {
                ErrorRetryCard(message = photoState.errorMessage)
            }

            val solutionText = photoState.finalSolution.ifBlank { photoState.streamingSolution }
            if (solutionText.isNotBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("photo_solution_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isHindi) "चरण-दर-चरण समाधान" else "Step-by-Step Solution",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = solutionText,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (photoState.finalSolution.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(
                                    onClick = {
                                        if (voiceState.speaking) voiceController.stopSpeaking()
                                        else voiceController.speak(photoState.finalSolution, langCode)
                                    },
                                ) {
                                    Icon(
                                        imageVector = if (voiceState.speaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = strings.listen,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (voiceState.speaking) strings.stopSpeech else strings.listen)
                                }
                                TextButton(
                                    onClick = {
                                        onSaveToNotebook(
                                            MistakeEntry(
                                                subject = selectedSubject,
                                                chapter = "",
                                                category = "DIFFICULT_QUESTION",
                                                title = extraHint.ifBlank { "$selectedSubject Photo Solution" }.take(120),
                                                questionText = extraHint.ifBlank { "Photographed $selectedSubject question" },
                                                solutionNotes = photoState.finalSolution.take(5500),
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
            }
        }
    }
}
