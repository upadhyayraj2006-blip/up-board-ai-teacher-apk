package com.example.core

import androidx.compose.runtime.staticCompositionLocalOf

data class AppStrings(
    val isHindi: Boolean,
) {
    val appTitle: String get() = if (isHindi) "यूपी बोर्ड AI टीचर" else "UP Board AI Teacher"
    val tagline: String get() = if (isHindi) "कक्षा 12 विज्ञान के लिए आपका स्मार्ट AI गुरु" else "Your Smart AI Tutor for Class 12 Science"

    // Navigation
    val navHome: String get() = if (isHindi) "होम" else "Home"
    val navTeacher: String get() = if (isHindi) "AI टीचर" else "AI Tutor"
    val navExamPrep: String get() = if (isHindi) "पेपर व टेस्ट" else "Papers & Tests"
    val navPlanner: String get() = if (isHindi) "स्टडी प्लान" else "Planner"
    val navNotebook: String get() = if (isHindi) "मिस्टेक बुक" else "Notebook"

    // Connectivity
    val offlineBanner: String get() = if (isHindi) "ऑफ़लाइन मोड: सहेजा गया डेटा उपलब्ध है। AI सुविधाओं के लिए इंटरनेट चाहिए।" else "Offline Mode: Saved data is available locally. Internet is needed for AI features."
    val onlineLabel: String get() = if (isHindi) "ऑनलाइन" else "Online"

    // Onboarding & Auth
    val skip: String get() = if (isHindi) "छोड़ें" else "Skip"
    val next: String get() = if (isHindi) "आगे" else "Next"
    val getStarted: String get() = if (isHindi) "शुरू करें" else "Get Started"
    val signInWithGoogle: String get() = if (isHindi) "Google से साइन इन करें" else "Sign in with Google"
    val authTitle: String get() = if (isHindi) "अपनी पढ़ाई सिंक करें" else "Sync Your Study Journey"
    val authSubtitle: String get() = if (isHindi) "अपने नोट्स, स्टडी प्लान और मॉक टेस्ट इतिहास को सुरक्षित रखने के लिए Google से साइन इन करें।" else "Sign in securely with Google to protect and sync your profile, study plan, mock tests, and mistake notebook."
    val authProviderNotice: String get() = if (isHindi) "इस बिल्ड में Google Sign-In सक्षम है। ईमेल/पासवर्ड लॉगिन के लिए Firebase Console में Email/Password प्रदाता सक्षम किया जा सकता है।" else "Google Sign-In is pre-configured for secure authentication. Email/Password auth can additionally be enabled in your Firebase Console."

    // Dashboard
    val greeting: String get() = if (isHindi) "नमस्ते" else "Namaste"
    val quickTools: String get() = if (isHindi) "अध्ययन उपकरण" else "Study Tools"
    val photoSolver: String get() = if (isHindi) "फ़ोटो सॉल्वर" else "Photo Solver"
    val photoSolverSub: String get() = if (isHindi) "प्रश्न की फ़ोटो लें" else "Snap & solve step-by-step"
    val voiceTeacher: String get() = if (isHindi) "AI वॉइस टीचर" else "Voice Teacher"
    val voiceTeacherSub: String get() = if (isHindi) "बोलकर सवाल पूछें" else "Speak & listen in Hindi/EN"
    val paperAnalyzer: String get() = if (isHindi) "पेपर एनालाइज़र" else "Paper Analyzer"
    val paperAnalyzerSub: String get() = if (isHindi) "पिछले प्रश्न पत्र विश्लेषण" else "Analyze past exam papers"
    val mockTests: String get() = if (isHindi) "मॉक टेस्ट" else "Mock Tests"
    val mockTestsSub: String get() = if (isHindi) "समयबद्ध अभ्यास परीक्षा" else "Timed chapter & subject tests"
    val todayTasks: String get() = if (isHindi) "आज के स्टडी टास्क" else "Today's Study Tasks"
    val noTasksYet: String get() = if (isHindi) "अभी कोई स्टडी टास्क नहीं है। अपना पर्सनल प्लान बनाएं!" else "No study tasks yet. Generate your personalized plan!"
    val createPlan: String get() = if (isHindi) "स्टडी प्लान बनाएं" else "Create Study Plan"
    val studyMinutesLabel: String get() = if (isHindi) "दैनिक लक्ष्य" else "Daily Target"
    val testsDoneLabel: String get() = if (isHindi) "मॉक टेस्ट" else "Mock Tests"
    val mistakesSavedLabel: String get() = if (isHindi) "मिस्टेक नोट्स" else "Notebook Notes"

    // AI Teacher
    val askAnythingHint: String get() = if (isHindi) "अपना प्रश्न यहाँ लिखें (भौतिकी, रसायन, गणित)..." else "Ask any Class 12 Science question..."
    val explainSimpler: String get() = if (isHindi) "सरल भाषा में समझाएं" else "Explain Simpler"
    val practiceQuestions: String get() = if (isHindi) "अभ्यास प्रश्न बनाएं" else "Practice Questions"
    val checkUnderstanding: String get() = if (isHindi) "मेरी समझ जांचें" else "Check Understanding"
    val showFormulas: String get() = if (isHindi) "मुख्य सूत्र दिखाएं" else "Key Formulas"
    val saveToNotebook: String get() = if (isHindi) "नोटबुक में सहेजें" else "Save to Notebook"
    val savedToNotebook: String get() = if (isHindi) "मिस्टेक नोटबुक में सहेजा गया!" else "Saved to Mistake Notebook!"
    val listen: String get() = if (isHindi) "सुनें" else "Listen"
    val stopSpeech: String get() = if (isHindi) "रोकें" else "Stop"

    // Common actions
    val save: String get() = if (isHindi) "सहेजें" else "Save"
    val cancel: String get() = if (isHindi) "रद्द करें" else "Cancel"
    val delete: String get() = if (isHindi) "हटाएं" else "Delete"
    val retry: String get() = if (isHindi) "पुनः प्रयास करें" else "Retry"
    val loading: String get() = if (isHindi) "लोड हो रहा है..." else "Loading..."
    val profile: String get() = if (isHindi) "प्रोफ़ाइल" else "Profile"
    val settings: String get() = if (isHindi) "सेटिंग्स" else "Settings"
    val helpSupport: String get() = if (isHindi) "सहायता व समर्थन" else "Help & Support"
    val adminPortal: String get() = if (isHindi) "एडमिन कंसोल" else "Admin Console"
    val signOut: String get() = if (isHindi) "साइन आउट" else "Sign Out"
    val languageLabel: String get() = if (isHindi) "भाषा (Language)" else "Language (भाषा)"
    val themeLabel: String get() = if (isHindi) "थीम (Theme)" else "Theme"
    val aiHonestyBanner: String get() = if (isHindi) "AI उत्तर शैक्षिक सहायता के लिए हैं। अनिश्चित होने पर AI स्पष्ट बताएगा।" else "AI explanations support study and will state uncertainty rather than guessing textbook facts."

    fun subjectLabel(subject: String): String = when (subject) {
        "Physics" -> if (isHindi) "भौतिक विज्ञान (Physics)" else "Physics"
        "Chemistry" -> if (isHindi) "रसायन विज्ञान (Chemistry)" else "Chemistry"
        "Mathematics" -> if (isHindi) "गणित (Maths)" else "Mathematics"
        "Biology" -> if (isHindi) "जीव विज्ञान (Biology)" else "Biology"
        "English" -> if (isHindi) "अंग्रेज़ी (English)" else "English"
        "Hindi" -> if (isHindi) "हिन्दी (Hindi)" else "Hindi"
        else -> subject
    }
}

val LocalAppStrings = staticCompositionLocalOf { AppStrings(isHindi = false) }
