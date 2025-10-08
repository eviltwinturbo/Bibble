package com.bibble.app.services

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject

class SpeechRecognitionServiceImpl @Inject constructor(
    private val context: Context
) : SpeechRecognitionService {
    
    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening = false
    
    private val _onResult = MutableSharedFlow<String>()
    override val onResult: SharedFlow<String> = _onResult.asSharedFlow()
    
    private val _onError = MutableSharedFlow<String>()
    override val onError: SharedFlow<String> = _onError.asSharedFlow()
    
    private var onResultListener: ((String) -> Unit)? = null
    private var onErrorListener: ((String) -> Unit)? = null
    
    init {
        initializeSpeechRecognizer()
    }
    
    private fun initializeSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer?.setRecognitionListener(createRecognitionListener())
        }
    }
    
    private fun createRecognitionListener(): RecognitionListener {
        return object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                // Ready to start listening
            }
            
            override fun onBeginningOfSpeech() {
                // Speech started
            }
            
            override fun onRmsChanged(rmsdB: Float) {
                // Volume level changed
            }
            
            override fun onBufferReceived(buffer: ByteArray?) {
                // Audio buffer received
            }
            
            override fun onEndOfSpeech() {
                // Speech ended
            }
            
            override fun onError(error: Int) {
                isListening = false
                val errorMessage = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                    SpeechRecognizer.ERROR_CLIENT -> "Client side error"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
                    SpeechRecognizer.ERROR_NETWORK -> "Network error"
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech input matched"
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognition service busy"
                    SpeechRecognizer.ERROR_SERVER -> "Server sends error status"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
                    else -> "Unknown error occurred"
                }
                
                _onError.tryEmit(errorMessage)
                onErrorListener?.invoke(errorMessage)
            }
            
            override fun onResults(results: Bundle?) {
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val result = matches[0]
                    _onResult.tryEmit(result)
                    onResultListener?.invoke(result)
                }
            }
            
            override fun onPartialResults(partialResults: Bundle?) {
                // Partial results received
            }
            
            override fun onEvent(eventType: Int, params: Bundle?) {
                // Other events
            }
        }
    }
    
    override fun startListening() {
        if (speechRecognizer == null || isListening) return
        
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Say the letter!")
        }
        
        try {
            speechRecognizer?.startListening(intent)
            isListening = true
        } catch (e: Exception) {
            _onError.tryEmit("Failed to start listening: ${e.message}")
            onErrorListener?.invoke("Failed to start listening: ${e.message}")
        }
    }
    
    override fun stopListening() {
        if (speechRecognizer != null && isListening) {
            speechRecognizer?.stopListening()
            isListening = false
        }
    }
    
    override fun cancelListening() {
        if (speechRecognizer != null && isListening) {
            speechRecognizer?.cancel()
            isListening = false
        }
    }
    
    override fun setOnResultListener(listener: (String) -> Unit) {
        onResultListener = listener
    }
    
    override fun setOnErrorListener(listener: (String) -> Unit) {
        onErrorListener = listener
    }
    
    override fun isListening(): Boolean = isListening
    
    override fun isAvailable(): Boolean = speechRecognizer != null
    
    override fun cleanup() {
        if (isListening) {
            cancelListening()
        }
        speechRecognizer?.destroy()
        speechRecognizer = null
        onResultListener = null
        onErrorListener = null
    }
}