package com.example.core

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

private const val VOICE_TAG = "VoiceController"

data class VoiceState(
    val listening: Boolean = false,
    val speaking: Boolean = false,
    val ttsReady: Boolean = false,
    val speechAvailable: Boolean = true,
    val partialTranscript: String = "",
    val lastSpokenText: String = "",
    val errorMessage: String? = null,
)

class VoiceController(private val context: Context) {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(
        VoiceState(speechAvailable = SpeechRecognizer.isRecognitionAvailable(appContext)),
    )
    val state: StateFlow<VoiceState> = _state.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var currentLanguageCode: String = "en"

    init {
        initTts()
    }

    private fun initTts() {
        try {
            textToSpeech = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    applyTtsLocale(currentLanguageCode)
                    textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _state.value = _state.value.copy(speaking = true)
                        }

                        override fun onDone(utteranceId: String?) {
                            _state.value = _state.value.copy(speaking = false)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _state.value = _state.value.copy(speaking = false)
                        }
                    })
                    _state.value = _state.value.copy(ttsReady = true)
                } else {
                    Log.w(VOICE_TAG, "TTS initialization failed with status=$status")
                    _state.value = _state.value.copy(ttsReady = false)
                }
            }
        } catch (e: Exception) {
            Log.e(VOICE_TAG, "Failed to create TextToSpeech", e)
        }
    }

    private fun applyTtsLocale(languageCode: String) {
        val locale = if (languageCode == "hi") Locale.forLanguageTag("hi-IN") else Locale.forLanguageTag("en-IN")
        val result = textToSpeech?.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            textToSpeech?.setLanguage(if (languageCode == "hi") Locale.forLanguageTag("hi") else Locale.US)
        }
        textToSpeech?.setSpeechRate(0.95f)
    }

    fun setLanguage(languageCode: String) {
        currentLanguageCode = if (languageCode == "hi") "hi" else "en"
        if (_state.value.ttsReady) {
            applyTtsLocale(currentLanguageCode)
        }
    }

    fun startListening(
        languageCode: String,
        onFinalResult: (String) -> Unit,
    ) {
        setLanguage(languageCode)
        stopSpeaking()
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            _state.value = _state.value.copy(
                speechAvailable = false,
                errorMessage = if (languageCode == "hi") {
                    "इस डिवाइस पर स्पीच रिकग्निशन उपलब्ध नहीं है।"
                } else {
                    "Speech recognition service is unavailable on this device."
                },
            )
            return
        }

        try {
            speechRecognizer?.destroy()
            val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
            speechRecognizer = recognizer

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _state.value = _state.value.copy(listening = true, errorMessage = null, partialTranscript = "")
                }

                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    _state.value = _state.value.copy(listening = false)
                }

                override fun onError(error: Int) {
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH ->
                            if (languageCode == "hi") "आवाज़ स्पष्ट नहीं थी, कृपया फिर से बोलें।" else "Could not catch that. Please speak clearly and try again."
                        SpeechRecognizer.ERROR_AUDIO ->
                            if (languageCode == "hi") "माइक्रोफ़ोन त्रुटि हुई।" else "Microphone audio error."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                            if (languageCode == "hi") "माइक्रोफ़ोन अनुमति आवश्यक है।" else "Microphone permission is required."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            if (languageCode == "hi") "वॉइस पहचान के लिए इंटरनेट कनेक्शन जांचें।" else "Network error during speech recognition."
                        else ->
                            if (languageCode == "hi") "वॉइस इनपुट रुका, कृपया पुनः प्रयास करें।" else "Voice input stopped (code $error). Try again."
                    }
                    _state.value = _state.value.copy(listening = false, errorMessage = msg)
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val transcript = matches?.firstOrNull().orEmpty().trim()
                    _state.value = _state.value.copy(listening = false, partialTranscript = transcript, errorMessage = null)
                    if (transcript.isNotBlank()) {
                        onFinalResult(transcript)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    if (partial.isNotBlank()) {
                        _state.value = _state.value.copy(partialTranscript = partial)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            val localeTag = if (languageCode == "hi") "hi-IN" else "en-IN"
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer.startListening(intent)
        } catch (e: Exception) {
            Log.e(VOICE_TAG, "Failed to start speech recognizer", e)
            _state.value = _state.value.copy(
                listening = false,
                errorMessage = e.localizedMessage ?: "Failed to start voice input.",
            )
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (_: Exception) {
        }
        _state.value = _state.value.copy(listening = false)
    }

    fun speak(text: String, languageCode: String) {
        val cleaned = text
            .replace("**", "")
            .replace("###", "")
            .replace("##", "")
            .replace("#", "")
            .replace("`", "")
            .trim()
        if (cleaned.isBlank()) return

        setLanguage(languageCode)
        _state.value = _state.value.copy(lastSpokenText = cleaned, speaking = true, errorMessage = null)

        val tts = textToSpeech ?: run {
            _state.value = _state.value.copy(speaking = false)
            return
        }
        // Chunk long responses safely under Android TTS max length (~3800 chars)
        val chunks = cleaned.chunked(3200)
        chunks.forEachIndexed { idx, chunk ->
            val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts.speak(chunk, mode, null, "utterance_${UUID.randomUUID()}")
        }
    }

    fun replayLast(languageCode: String) {
        val text = _state.value.lastSpokenText
        if (text.isNotBlank()) {
            speak(text, languageCode)
        }
    }

    fun stopSpeaking() {
        try {
            textToSpeech?.stop()
        } catch (_: Exception) {
        }
        _state.value = _state.value.copy(speaking = false)
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun release() {
        try {
            speechRecognizer?.destroy()
            speechRecognizer = null
        } catch (_: Exception) {
        }
        try {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
            textToSpeech = null
        } catch (_: Exception) {
        }
    }
}
