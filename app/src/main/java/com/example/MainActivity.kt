package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AppStrings
import com.example.core.ConnectivityObserver
import com.example.core.LocalAppStrings
import com.example.core.LocalAppPrefs
import com.example.core.PreferencesStore
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.core.signOutUser
import com.example.ui.navigation.AuthenticatedAppShell
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.UpBoardAiTeacherTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            UpBoardAiTeacherRoot()
        }
    }
}

@Composable
fun UpBoardAiTeacherRoot() {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val scope = rememberCoroutineScope()
    val prefsStore = remember(appContext) { PreferencesStore(appContext) }
    val connectivityObserver = remember(appContext) { ConnectivityObserver(appContext) }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val localPrefs by prefsStore.prefsFlow.collectAsStateWithLifecycle(initialValue = LocalAppPrefs())
    val isOnline by connectivityObserver.observeIsOnline().collectAsStateWithLifecycle(initialValue = true)
    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    var splashCompleted by rememberSaveable { mutableStateOf(false) }
    var onboardingDismissedLocally by rememberSaveable { mutableStateOf(false) }
    var optimisticLanguageCode by rememberSaveable { mutableStateOf<String?>(null) }

    val effectiveLanguageCode = optimisticLanguageCode ?: localPrefs.languageCode
    val isHindi = effectiveLanguageCode == "hi"
    val appStrings = remember(isHindi) { AppStrings(isHindi = isHindi) }
    val onboardingDone = onboardingDismissedLocally || localPrefs.onboardingCompleted

    val handleLanguageSelect: (String) -> Unit = { code ->
        val safeCode = if (code == "hi") "hi" else "en"
        optimisticLanguageCode = safeCode
        scope.launch { prefsStore.setLanguage(safeCode) }
    }

    val handleOnboardingComplete: () -> Unit = {
        onboardingDismissedLocally = true
        scope.launch { prefsStore.setOnboardingCompleted(true) }
    }

    UpBoardAiTeacherTheme(themeMode = localPrefs.themeMode) {
        CompositionLocalProvider(LocalAppStrings provides appStrings) {
            when {
                !splashCompleted -> {
                    SplashScreen(onFinished = { splashCompleted = true })
                }
                !onboardingDone && currentUser == null -> {
                    OnboardingScreen(
                        isHindi = isHindi,
                        onToggleLanguage = handleLanguageSelect,
                        onComplete = handleOnboardingComplete,
                    )
                }
                currentUser == null -> {
                    AuthScreen(
                        isHindi = isHindi,
                        onToggleLanguage = handleLanguageSelect,
                        onAuthSuccess = handleOnboardingComplete,
                    )
                }
                else -> {
                    val uid = currentUser!!.uid
                    key(uid) {
                        AuthenticatedAppShell(
                            currentUserId = uid,
                            isHindi = isHindi,
                            themeMode = localPrefs.themeMode,
                            voiceAutoSpeak = localPrefs.voiceAutoSpeak,
                            isOnline = isOnline,
                            onSelectLanguage = handleLanguageSelect,
                            onSelectTheme = { mode -> scope.launch { prefsStore.setThemeMode(mode) } },
                            onToggleVoiceAutoSpeak = { enabled -> scope.launch { prefsStore.setVoiceAutoSpeak(enabled) } },
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}
