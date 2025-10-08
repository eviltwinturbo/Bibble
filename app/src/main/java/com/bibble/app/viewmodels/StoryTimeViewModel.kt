package com.bibble.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibble.app.data.models.Baby
import com.bibble.app.data.models.Story
import com.bibble.app.data.repository.BabyRepository
import com.bibble.app.data.repository.StoryRepository
import com.bibble.app.services.TextToSpeechService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StoryTimeViewModel(
    private val babyRepository: BabyRepository,
    private val storyRepository: StoryRepository,
    private val textToSpeechService: TextToSpeechService
) : ViewModel() {
    
    private val _stories = MutableStateFlow<List<Story>>(emptyList())
    val stories: StateFlow<List<Story>> = _stories.asStateFlow()
    
    private val _currentStory = MutableStateFlow<Story?>(null)
    val currentStory: StateFlow<Story?> = _currentStory.asStateFlow()
    
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()
    
    private val _playbackProgress = MutableStateFlow(0f)
    val playbackProgress: StateFlow<Float> = _playbackProgress.asStateFlow()
    
    init {
        loadStories()
    }
    
    private fun loadStories() {
        viewModelScope.launch {
            val baby = babyRepository.getCurrentBabySync()
            if (baby != null) {
                storyRepository.getStoriesByBabyId(baby.id).collect { stories ->
                    _stories.value = stories
                }
            }
        }
    }
    
    fun createStory(story: Story) {
        viewModelScope.launch {
            val baby = babyRepository.getCurrentBabySync()
            if (baby != null) {
                val newStory = story.copy(babyId = baby.id)
                storyRepository.addStory(newStory)
                
                // Auto-play the newly created story
                playStory(newStory)
            }
        }
    }
    
    fun playStory(story: Story) {
        viewModelScope.launch {
            _currentStory.value = story
            _isPlaying.value = true
            
            // Start TTS playback
            textToSpeechService.speak(
                text = story.content,
                voiceStyle = story.voiceStyle,
                hasSoundEffects = story.hasSoundEffects,
                onProgress = { progress ->
                    _playbackProgress.value = progress
                },
                onComplete = {
                    _isPlaying.value = false
                    _playbackProgress.value = 0f
                }
            )
        }
    }
    
    fun pausePlayback() {
        viewModelScope.launch {
            textToSpeechService.pause()
            _isPlaying.value = false
        }
    }
    
    fun resumePlayback() {
        viewModelScope.launch {
            textToSpeechService.resume()
            _isPlaying.value = true
        }
    }
    
    fun togglePlayback() {
        if (_isPlaying.value) {
            pausePlayback()
        } else {
            resumePlayback()
        }
    }
    
    fun stopPlayback() {
        viewModelScope.launch {
            textToSpeechService.stop()
            _isPlaying.value = false
            _playbackProgress.value = 0f
            _currentStory.value = null
        }
    }
    
    fun seekTo(progress: Float) {
        viewModelScope.launch {
            textToSpeechService.seekTo(progress)
            _playbackProgress.value = progress
        }
    }
    
    fun deleteStory(story: Story) {
        viewModelScope.launch {
            storyRepository.deleteStory(story)
            
            // Stop playback if this story is currently playing
            if (_currentStory.value?.id == story.id) {
                stopPlayback()
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        textToSpeechService.cleanup()
    }
}