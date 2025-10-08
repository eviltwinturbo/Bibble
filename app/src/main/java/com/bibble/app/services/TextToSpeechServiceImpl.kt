package com.bibble.app.services

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.bibble.app.data.models.VoiceStyle
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.util.*
import javax.inject.Inject

class TextToSpeechServiceImpl @Inject constructor(
    private val context: Context
) : TextToSpeechService {
    
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    
    private val _onProgress = MutableSharedFlow<Float>()
    override val onProgress: SharedFlow<Float> = _onProgress.asSharedFlow()
    
    private val _onComplete = MutableSharedFlow<Unit>()
    override val onComplete: SharedFlow<Unit> = _onComplete.asSharedFlow()
    
    private var currentText = ""
    private var currentPosition = 0
    private var isPaused = false
    
    init {
        initializeTTS()
    }
    
    private fun initializeTTS() {
        tts = TextToSpeech(context, this)
    }
    
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            setupTTS()
        }
    }
    
    private fun setupTTS() {
        tts?.let { tts ->
            // Set language to English
            val result = tts.setLanguage(Locale.US)
            
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Fallback to default language
                tts.setLanguage(Locale.getDefault())
            }
            
            // Set speech rate for baby-friendly voices
            tts.setSpeechRate(0.8f)
            
            // Set up utterance progress listener
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    // Speech started
                }
                
                override fun onDone(utteranceId: String?) {
                    // Speech completed
                    _onComplete.tryEmit(Unit)
                }
                
                override fun onError(utteranceId: String?) {
                    // Speech error
                    _onComplete.tryEmit(Unit)
                }
            })
        }
    }
    
    override fun speak(
        text: String,
        voiceStyle: VoiceStyle,
        hasSoundEffects: Boolean,
        onProgress: (Float) -> Unit,
        onComplete: () -> Unit
    ) {
        if (!isInitialized) return
        
        currentText = text
        currentPosition = 0
        isPaused = false
        
        // Configure voice style
        configureVoiceStyle(voiceStyle)
        
        // Add sound effects if enabled
        val processedText = if (hasSoundEffects) {
            addSoundEffects(text)
        } else {
            text
        }
        
        // Speak the text
        tts?.speak(processedText, TextToSpeech.QUEUE_FLUSH, null, "story_utterance")
        
        // Start progress tracking
        startProgressTracking(text.length, onProgress, onComplete)
    }
    
    private fun configureVoiceStyle(voiceStyle: VoiceStyle) {
        tts?.let { tts ->
            when (voiceStyle) {
                VoiceStyle.GENTLE -> {
                    tts.setSpeechRate(0.7f)
                    tts.setPitch(1.1f)
                }
                VoiceStyle.PLAYFUL -> {
                    tts.setSpeechRate(0.9f)
                    tts.setPitch(1.3f)
                }
                VoiceStyle.SILLY -> {
                    tts.setSpeechRate(1.1f)
                    tts.setPitch(1.5f)
                }
            }
        }
    }
    
    private fun addSoundEffects(text: String): String {
        // Add simple sound effects by inserting pauses and emphasis
        return text
            .replace(".", ". *pause* ")
            .replace("!", "! *pause* ")
            .replace("?", "? *pause* ")
            .replace("*pause*", "")
    }
    
    private fun startProgressTracking(
        textLength: Int,
        onProgress: (Float) -> Unit,
        onComplete: () -> Unit
    ) {
        // This is a simplified progress tracking
        // In a real implementation, you'd track actual TTS progress
        Thread {
            var progress = 0f
            while (progress < 1f && !isPaused) {
                Thread.sleep(100)
                progress += 0.01f
                if (progress > 1f) progress = 1f
                onProgress(progress)
            }
            if (progress >= 1f) {
                onComplete()
            }
        }.start()
    }
    
    override fun pause() {
        isPaused = true
        tts?.stop()
    }
    
    override fun resume() {
        if (isPaused && currentText.isNotEmpty()) {
            isPaused = false
            val remainingText = currentText.substring(currentPosition)
            tts?.speak(remainingText, TextToSpeech.QUEUE_FLUSH, null, "story_utterance")
        }
    }
    
    override fun stop() {
        isPaused = false
        currentText = ""
        currentPosition = 0
        tts?.stop()
    }
    
    override fun seekTo(progress: Float) {
        if (currentText.isNotEmpty()) {
            currentPosition = (currentText.length * progress).toInt()
            if (isPaused) {
                resume()
            }
        }
    }
    
    override fun cleanup() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }
}