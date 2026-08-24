package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class VoiceManager(private val context: Context) {

    private var textToSpeech: TextToSpeech? = null
    private var isTtsReady = false

    private var speechRecognizer: SpeechRecognizer? = null
    private var onSpeechResultCallback: ((String) -> Unit)? = null

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _spokenText = MutableStateFlow("")
    val spokenText: StateFlow<String> = _spokenText.asStateFlow()

    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel.asStateFlow()

    private val _voiceStatus = MutableStateFlow<String?>("Voice Engine Ready")
    val voiceStatus: StateFlow<String?> = _voiceStatus.asStateFlow()

    init {
        initTts()
    }

    private fun initTts() {
        try {
            textToSpeech = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isTtsReady = true
                    // Configure natural assistant voice characteristics
                    val result = textToSpeech?.setLanguage(Locale.US)
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        textToSpeech?.setLanguage(Locale.getDefault())
                    }
                    textToSpeech?.setPitch(1.02f)
                    textToSpeech?.setSpeechRate(1.0f)

                    textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                            _voiceStatus.value = "Virtual Ananta is speaking..."
                        }

                        override fun onDone(utteranceId: String?) {
                            _isSpeaking.value = false
                            _voiceStatus.value = "Idle"
                        }

                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                            _voiceStatus.value = "Speech synthesis error"
                        }
                    })
                } else {
                    Log.e("VoiceManager", "TTS initialization failed with status $status")
                }
            }
        } catch (e: Exception) {
            Log.e("VoiceManager", "Error setting up TTS", e)
        }
    }

    fun speak(text: String, onDoneCallback: (() -> Unit)? = null) {
        if (text.isBlank()) return
        if (!isTtsReady) {
            // Re-attempt init if needed
            initTts()
        }

        stopListening()
        val cleanText = text
            .replace("https?://\\S+".toRegex(), "link")
            .replace("[#*_`~]".toRegex(), "")
            .trim()

        val utteranceId = "utterance_${System.currentTimeMillis()}"

        textToSpeech?.speak(
            cleanText,
            TextToSpeech.QUEUE_FLUSH,
            null,
            utteranceId
        )
        _isSpeaking.value = true
        _voiceStatus.value = "Speaking response..."
    }

    fun stopSpeaking() {
        textToSpeech?.stop()
        _isSpeaking.value = false
        _voiceStatus.value = "Idle"
    }

    fun startListening(onResult: (String) -> Unit) {
        stopSpeaking()
        this.onSpeechResultCallback = onResult

        CoroutineScope(Dispatchers.Main).launch {
            try {
                if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                    _voiceStatus.value = "Speech recognition unavailable on device"
                    return@launch
                }

                speechRecognizer?.destroy()
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            _isListening.value = true
                            _voiceStatus.value = "Listening to your voice..."
                            _spokenText.value = ""
                        }

                        override fun onBeginningOfSpeech() {
                            _voiceStatus.value = "Hearing speech..."
                        }

                        override fun onRmsChanged(rmsdB: Float) {
                            // Normalize RMS dB (typical range -2dB to 10dB) into 0f..1f for visualizer
                            val normalized = ((rmsdB + 2f) / 12f).coerceIn(0.05f, 1.0f)
                            _audioLevel.value = normalized
                        }

                        override fun onBufferReceived(buffer: ByteArray?) {}

                        override fun onEndOfSpeech() {
                            _voiceStatus.value = "Processing your speech..."
                        }

                        override fun onError(error: Int) {
                            _isListening.value = false
                            _audioLevel.value = 0f
                            val errorMsg = when (error) {
                                SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                                SpeechRecognizer.ERROR_CLIENT -> "Client speech error"
                                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required"
                                SpeechRecognizer.ERROR_NETWORK -> "Network connection error"
                                SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Speech timeout"
                                SpeechRecognizer.ERROR_NO_MATCH -> "No speech detected"
                                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
                                SpeechRecognizer.ERROR_SERVER -> "Server error"
                                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech heard"
                                else -> "Speech recognition error ($error)"
                            }
                            _voiceStatus.value = errorMsg
                        }

                        override fun onResults(results: Bundle?) {
                            _isListening.value = false
                            _audioLevel.value = 0f
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val bestText = matches?.firstOrNull()?.trim() ?: ""
                            if (bestText.isNotBlank()) {
                                _spokenText.value = bestText
                                _voiceStatus.value = "Heard: \"$bestText\""
                                onSpeechResultCallback?.invoke(bestText)
                            } else {
                                _voiceStatus.value = "No clear words detected"
                            }
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val partial = matches?.firstOrNull() ?: ""
                            if (partial.isNotBlank()) {
                                _spokenText.value = partial
                            }
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })
                }

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                    putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                    // Support both English and Nepali / Roman recognition
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "en-US")
                }

                speechRecognizer?.startListening(intent)
                _isListening.value = true
                _voiceStatus.value = "Opening microphone..."
            } catch (e: Exception) {
                Log.e("VoiceManager", "Error starting speech recognition", e)
                _isListening.value = false
                _voiceStatus.value = "Speech recognition error: ${e.message}"
            }
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (e: Exception) {
            Log.e("VoiceManager", "Error stopping listening", e)
        }
        _isListening.value = false
        _audioLevel.value = 0f
    }

    fun shutdown() {
        try {
            speechRecognizer?.destroy()
            speechRecognizer = null
            textToSpeech?.stop()
            textToSpeech?.shutdown()
            textToSpeech = null
        } catch (e: Exception) {
            Log.e("VoiceManager", "Error during VoiceManager shutdown", e)
        }
    }
}
