package com.bibble.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibble.app.services.SpeechRecognitionService
import com.bibble.app.services.TextToSpeechService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class SmartsViewModel(
    private val speechRecognitionService: SpeechRecognitionService,
    private val textToSpeechService: TextToSpeechService
) : ViewModel() {
    
    private val _currentLetter = MutableStateFlow<Char?>(null)
    val currentLetter: StateFlow<Char?> = _currentLetter.asStateFlow()
    
    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()
    
    private val _isCorrect = MutableStateFlow(false)
    val isCorrect: StateFlow<Boolean> = _isCorrect.asStateFlow()
    
    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()
    
    private val alphabet = ('A'..'Z').toList()
    private var gameStarted = false
    
    init {
        setupSpeechRecognition()
    }
    
    private fun setupSpeechRecognition() {
        speechRecognitionService.setOnResultListener { result ->
            checkAnswer(result)
        }
        
        speechRecognitionService.setOnErrorListener { error ->
            // Handle speech recognition error
            _isListening.value = false
        }
    }
    
    fun startGame() {
        gameStarted = true
        generateNextLetter()
    }
    
    fun generateNextLetter() {
        if (!gameStarted) return
        
        val randomLetter = alphabet[Random.nextInt(alphabet.size)]
        _currentLetter.value = randomLetter
        _isCorrect.value = false
        
        // Announce the letter
        announceLetter(randomLetter)
    }
    
    private fun announceLetter(letter: Char) {
        viewModelScope.launch {
            textToSpeechService.speak(
                text = "This is the letter $letter",
                voiceStyle = com.bibble.app.data.models.VoiceStyle.PLAYFUL,
                hasSoundEffects = true,
                onProgress = { },
                onComplete = { }
            )
        }
    }
    
    fun toggleListening() {
        if (_isListening.value) {
            stopListening()
        } else {
            startListening()
        }
    }
    
    private fun startListening() {
        _isListening.value = true
        speechRecognitionService.startListening()
    }
    
    private fun stopListening() {
        _isListening.value = false
        speechRecognitionService.stopListening()
    }
    
    private fun checkAnswer(recognizedText: String) {
        val currentLetterValue = _currentLetter.value
        if (currentLetterValue == null) return
        
        val isAnswerCorrect = recognizedText.uppercase().contains(currentLetterValue.toString())
        
        if (isAnswerCorrect) {
            _isCorrect.value = true
            _score.value = _score.value + 1
            
            // Play success sound
            playSuccessFeedback()
        } else {
            // Play try again feedback
            playTryAgainFeedback()
        }
        
        _isListening.value = false
    }
    
    private fun playSuccessFeedback() {
        viewModelScope.launch {
            textToSpeechService.speak(
                text = "Yay! That's ${_currentLetter.value}! Great job!",
                voiceStyle = com.bibble.app.data.models.VoiceStyle.PLAYFUL,
                hasSoundEffects = true,
                onProgress = { },
                onComplete = { }
            )
        }
    }
    
    private fun playTryAgainFeedback() {
        viewModelScope.launch {
            textToSpeechService.speak(
                text = "Try again! The letter is ${_currentLetter.value}",
                voiceStyle = com.bibble.app.data.models.VoiceStyle.GENTLE,
                hasSoundEffects = false,
                onProgress = { },
                onComplete = { }
            )
        }
    }
    
    fun resetScore() {
        _score.value = 0
    }
    
    override fun onCleared() {
        super.onCleared()
        speechRecognitionService.cleanup()
        textToSpeechService.cleanup()
    }
}