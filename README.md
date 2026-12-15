# UP Board AI Teacher

Native Android EdTech application built with **Kotlin**, **Jetpack Compose (Material 3)**, **MVVM**, **Firebase Authentication**, **Cloud Firestore**, **Firebase App Check**, and **Firebase AI Logic (Gemini)** — designed for **UP Board Class 12 Science** students in India with full **Hindi & English** support and a scalable architecture for future boards and courses (Class 10/11, CBSE, NEET, JEE, UPSC, B.Com).

## Implemented Features

1. **Splash, Onboarding & Secure Auth**
   - Branded launch experience with custom adaptive icon and bilingual language switcher (`EN` / `हिन्दी`).
   - Interactive onboarding highlighting AI Tutor, Photo Solver, Paper Analyzer, and Voice Teacher.
   - Secure Google Sign-In via Android Jetpack Credential Manager (`GetSignInWithGoogleOption`) + Firebase Auth.
2. **Student Dashboard & Profile**
   - Personalized greeting, daily study target, mock test counter, mistake notebook count, quick-access study tools, today's tasks, and verified curated announcements.
   - Editable student profile: board, class, stream (PCM/PCB/PCMB), subjects, preferred language, study goal, exam date, and daily target minutes.
3. **AI Teacher (Streaming Bilingual Tutor)**
   - Multi-turn streaming tutor tuned for UP Board Class 12 Science (Physics, Chemistry, Mathematics, Biology, English, Hindi).
   - Supports text, voice input, and photo attachments.
   - Quick pedagogy actions: *Explain Simpler*, *Key Formulas*, *Practice Questions*, *Check Understanding*, *Listen (TTS)*, and one-tap *Save to Mistake Notebook*.
   - Academic honesty guardrails: states uncertainty instead of inventing textbook facts.
4. **Photo Question Solver**
   - Camera capture (`FileProvider`) and zero-permission Android Photo Picker (`PickVisualMedia`).
   - Interactive crop-frame selector & preview with automatic image downscaling/compression before AI submission.
   - Gracefully detects unreadable or blurry images and requests a clearer retake.
5. **Previous Question Paper Analyzer**
   - Upload PDFs (rendered locally via `PdfRenderer`), scanned question paper images, or pasted paper text.
   - Generates structured chapter-wise distribution, question-type breakdown, similar/repeated questions observed, and revision priorities.
   - **Strict Academic Integrity**: never fabricates repetition percentages when fewer than 3 verified papers are provided, never claims to predict future exam questions, and clearly separates Verified Data vs. AI Estimates vs. Study Recommendations.
6. **Personalized Study Planner**
   - Generates a structured 7-day study plan tailored to board, class, subjects, exam date, daily study hours, and weak chapters — including mandatory break reminders.
   - Supports manual task creation, completion toggles, deletion, and cloud sync.
7. **Mock Test System**
   - **Verified Curated Tests** (available offline) + **AI-Generated Timed Tests** (MCQ + Short Answer) with countdown timer, auto-grading, keyword scoring for short answers, detailed explanations, test history, and one-tap save to Mistake Notebook.
8. **Mistake Notebook**
   - Full CRUD with subject filters, search, category tags, formula highlighting, mastery tracking, and an active-recall **Revision Mode** (hide/reveal answers).
9. **AI Voice Teacher**
   - Uses Android `SpeechRecognizer` and `TextToSpeech` with Hindi (`hi-IN`) and English (`en-IN`) voices, Replay, and Stop Speech controls.
10. **Settings, Help & Support, Privacy & Admin Foundation**
    - Light/Dark/System theme toggle, Hindi/English switch, offline status banner, FAQs, privacy summary, in-app support/feedback submission, full account & data deletion flow.
    - Role-based **Admin Console** protected by Firestore Security Rules (bootstrapped admin email with verified-email claim check; zero hardcoded passwords; ordinary students cannot self-escalate).

## Architecture & Security

- **UI**: Jetpack Compose + Material 3, adaptive navigation (`NavigationBar` on compact screens, `NavigationRail` on expanded screens), edge-to-edge insets, bundled local fonts (`Plus Jakarta Sans`, `Noto Sans Devanagari`, `JetBrains Mono`).
- **State & Data**: MVVM (`StudentDataViewModel`, `TutorViewModel`, `StudyToolsViewModel`), `StateFlow`, `StudentRepository` with real-time Firestore snapshot listeners (`callbackFlow`), offline persistence cache, and DataStore local preferences.
- **Database & Rules**:
  - Schema blueprint: `firebase-blueprint.json`
  - Zero-trust per-user isolation rules: `firestore.rules` (verified against the local Firestore emulator via `firestore.test.js`)
  - Named Firestore database configured via `res/values/firebase_applet_config.xml`
- **AI**: `FirebaseAiService` using Firebase AI Logic (`Firebase.ai`) with streaming output, split-timeout failover, and Firebase App Check initialized in `MainActivity.onCreate()`.

## Important Platform Notes & Optional Next Steps

- **Email/Password Authentication**: This environment automatically provisions Google Sign-In via Firebase Auth & Credential Manager. To additionally support Email/Password sign-up and password recovery, enable the **Email/Password** sign-in provider in your Firebase Console (`Authentication → Sign-in method`) and add an email/password form calling `FirebaseAuth`.
- **Firebase Storage**: Photo Question Solver and Paper Analyzer currently process compressed images and rendered PDF pages directly via multimodal AI without requiring Firebase Storage (keeping free-tier usage minimal). If you later wish to archive raw PDF/image files in the cloud, enable **Firebase Storage** in your Firebase Console with owner-only storage rules.
- **GitHub Repository Push**: Use the **Export / Push to GitHub** option in AI Studio's project settings menu to push this complete Android project directly to `https://github.com/upadhyayraj2006-blip/up-board-ai-teacher`.

## Running Tests

```bash
# Unit & Robolectric Compose UI tests
./gradlew :app:testDebugUnitTest

# Firestore Security Rules emulator tests
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```
