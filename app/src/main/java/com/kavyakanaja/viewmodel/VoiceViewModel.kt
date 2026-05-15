package com.kavyakanaja.viewmodel

import android.Manifest
import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.kavyakanaja.R
import java.util.Locale

class VoiceViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null

    init {
        // Explicitly try to use Google TTS engine for better Kannada support
        tts = TextToSpeech(application, this, "com.google.android.tts")
    }

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _speechResult = MutableStateFlow("")
    val speechResult: StateFlow<String> = _speechResult.asStateFlow()

    private val _partialResult = MutableStateFlow("")
    val partialResult: StateFlow<String> = _partialResult.asStateFlow()

    private val _status = MutableStateFlow("")
    val status: StateFlow<String> = _status.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isTtsReady = MutableStateFlow(false)

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val recognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _status.value = application.getString(R.string.voice_ready)
        }

        override fun onBeginningOfSpeech() {
            _status.value = application.getString(R.string.voice_listening)
        }

        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {
            _status.value = application.getString(R.string.voice_thinking)
        }

        override fun onError(error: Int) {
            val message = when (error) {
                SpeechRecognizer.ERROR_AUDIO -> application.getString(R.string.error_audio)
                SpeechRecognizer.ERROR_CLIENT -> application.getString(R.string.error_client)
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> application.getString(R.string.error_permission)
                SpeechRecognizer.ERROR_NETWORK -> application.getString(R.string.error_network)
                SpeechRecognizer.ERROR_NO_MATCH -> application.getString(R.string.error_no_match)
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> application.getString(R.string.error_busy)
                else -> application.getString(R.string.error_unknown, error)
            }
            _error.value = message
            _isListening.value = false
            destroyRecognizer()
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            if (!matches.isNullOrEmpty()) {
                _speechResult.value = matches[0]
            } else {
                _error.value = application.getString(R.string.error_not_understood)
            }
            _isListening.value = false
            destroyRecognizer()
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            if (!matches.isNullOrEmpty()) {
                _partialResult.value = matches[0]
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    private fun destroyRecognizer() {
        speechRecognizer?.let {
            try {
                it.stopListening()
                it.cancel()
                it.destroy()
            } catch (e: Exception) {
                Log.e("VoiceAssistant", "Error destroying", e)
            }
        }
        speechRecognizer = null
    }

    fun startListening() {
        if (ContextCompat.checkSelfPermission(getApplication(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            _error.value = getApplication<Application>().getString(R.string.error_permission)
            return
        }

        _isListening.value = true
        _status.value = getApplication<Application>().getString(R.string.voice_ready)

        Handler(Looper.getMainLooper()).post {
            try {
                destroyRecognizer()
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(getApplication())
                speechRecognizer?.setRecognitionListener(recognitionListener)

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "kn-IN")
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    setPackage("com.google.android.googlequicksearchbox")
                }
                speechRecognizer?.startListening(intent)
            } catch (e: Exception) {
                _error.value = "ದೋಷ: ${e.message}"
                _isListening.value = false
            }
        }
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        _isListening.value = false
    }

    fun speak(text: String) {
        if (_isTtsReady.value) {
            Log.d("VoiceAssistant", "Speaking: $text")
            val params = Bundle()
            params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "PoemText")
            // Ensure we use the music stream which is usually controlled by the volume rocker
            params.putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, android.media.AudioManager.STREAM_MUSIC)
            
            _isSpeaking.value = true
            val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "PoemText")
            if (result == TextToSpeech.ERROR) {
                _error.value = getApplication<Application>().getString(R.string.error_tts_playback)
                _isSpeaking.value = false
            }
        } else {
            _error.value = getApplication<Application>().getString(R.string.error_tts_not_ready)
        }
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun clearError() {
        _error.value = null
    }

    fun clearResult() {
        _speechResult.value = ""
        _partialResult.value = ""
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("kn", "IN"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("VoiceAssistant", "Kannada not supported, attempting fallback")
                _error.value = getApplication<Application>().getString(R.string.error_tts_missing_data)
            } else {
                _isTtsReady.value = true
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
                        Log.e("VoiceAssistant", "TTS Error code: $errorCode")
                        _isSpeaking.value = false
                    }
                })
            }
        } else {
            Log.e("VoiceAssistant", "TTS Init Failed")
            _error.value = getApplication<Application>().getString(R.string.error_tts_init_failed)
        }
    }

    override fun onCleared() {
        destroyRecognizer()
        tts?.shutdown()
        super.onCleared()
    }
}
