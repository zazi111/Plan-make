package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class VoiceInteractionManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var speechRecognizer: SpeechRecognizer? = null

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _fallbackNotice = MutableStateFlow<String?>(null)
    val fallbackNotice: StateFlow<String?> = _fallbackNotice.asStateFlow()

    private var onFinalResultCallback: ((String) -> Unit)? = null
    private var onSpeechEndedCallback: (() -> Unit)? = null

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                }
            })
        } else {
            ttsReady = false
        }
    }

    fun clearNotice() {
        _fallbackNotice.value = null
    }

    fun startListening(
        localeTag: String,
        onFinalResult: (String) -> Unit,
        onSpeechEnded: () -> Unit = {}
    ) {
        val normalizedTag = normalizeLocaleTag(localeTag)
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _fallbackNotice.value = when {
                normalizedTag.startsWith("ka") -> "ამ მოწყობილობაზე ხმოვანი ამოცნობა მიუწვდომელია. გთხოვთ გამოიყენოთ ტექსტური ველი."
                normalizedTag.startsWith("ru") -> "Распознавание речи недоступно на этом устройстве. Используйте текстовый ввод."
                else -> "Speech recognition is unavailable on this device. Please type your message."
            }
            onSpeechEnded()
            return
        }

        stopSpeaking()
        clearNotice()
        onFinalResultCallback = onFinalResult
        onSpeechEndedCallback = onSpeechEnded

        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context.applicationContext).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _isListening.value = true
                    _partialTranscript.value = ""
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    _isListening.value = false
                }

                override fun onError(error: Int) {
                    _isListening.value = false
                    _partialTranscript.value = ""
                    if (error != SpeechRecognizer.ERROR_CLIENT) {
                        _fallbackNotice.value = when {
                            normalizedTag.startsWith("ka") -> "მიკროფონის შეცდომა ($error). შეგიძლიათ ტექსტურად მოგვწეროთ."
                            normalizedTag.startsWith("ru") -> "Ошибка микрофона ($error). Пожалуйста, введите текст."
                            else -> "Microphone recognition error ($error). Please try again or type below."
                        }
                    }
                    onSpeechEndedCallback?.invoke()
                }

                override fun onResults(results: Bundle?) {
                    _isListening.value = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull().orEmpty().trim()
                    _partialTranscript.value = ""
                    if (text.isNotEmpty()) {
                        onFinalResultCallback?.invoke(text)
                    } else {
                        onSpeechEndedCallback?.invoke()
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val partial = matches?.firstOrNull().orEmpty()
                    if (partial.isNotEmpty()) {
                        _partialTranscript.value = partial
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, normalizedTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, normalizedTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        _isListening.value = true
        speechRecognizer?.startListening(intent)
    }

    fun stopListening() {
        _isListening.value = false
        speechRecognizer?.stopListening()
        onSpeechEndedCallback?.invoke()
    }

    fun speak(text: String, localeTag: String) {
        val normalizedTag = normalizeLocaleTag(localeTag)
        val engine = tts
        if (engine == null || !ttsReady) {
            _fallbackNotice.value = missingVoiceNotice(normalizedTag)
            return
        }

        val locale = Locale.forLanguageTag(normalizedTag)
        val availability = engine.isLanguageAvailable(locale)
        if (availability == TextToSpeech.LANG_MISSING_DATA || availability == TextToSpeech.LANG_NOT_SUPPORTED) {
            _fallbackNotice.value = missingVoiceNotice(normalizedTag)
            return
        }

        engine.language = locale
        val cleanText = text
            .replace(Regex("\\[.*?]"), "")
            .replace("•", "")
            .replace("→", "to")
            .trim()

        if (cleanText.isNotEmpty()) {
            _isSpeaking.value = true
            engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
        }
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun release() {
        speechRecognizer?.destroy()
        speechRecognizer = null
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    private fun normalizeLocaleTag(tag: String): String = when {
        tag.startsWith("ka", ignoreCase = true) -> "ka-GE"
        tag.startsWith("ru", ignoreCase = true) -> "ru-RU"
        else -> "en-US"
    }

    private fun missingVoiceNotice(localeTag: String): String = when {
        localeTag.startsWith("ka") -> "მოწყობილობაში ქართული (ka-GE) ხმოვანი სინთეზის პაკეტი არ არის — პასუხი ნაჩვენებია ტექსტურად."
        localeTag.startsWith("ru") -> "На устройстве отсутствует голосовой пакет (ru-RU) — ответ показан в текстовом виде."
        else -> "No native TTS voice pack available for $localeTag — reply delivered as text."
    }
}
