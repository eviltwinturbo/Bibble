package com.bibble.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibble.app.data.models.AppTheme
import com.bibble.app.data.models.Baby
import com.bibble.app.data.repository.BabyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val babyRepository: BabyRepository
) : ViewModel() {
    
    private val _currentBaby = MutableStateFlow<Baby?>(null)
    val currentBaby: StateFlow<Baby?> = _currentBaby.asStateFlow()
    
    private val _currentTheme = MutableStateFlow(AppTheme.POWDER_BLUE)
    val currentTheme: StateFlow<AppTheme> = _currentTheme.asStateFlow()
    
    private val _isOnboardingComplete = MutableStateFlow(false)
    val isOnboardingComplete: StateFlow<Boolean> = _isOnboardingComplete.asStateFlow()
    
    init {
        loadBabyData()
        checkOnboardingStatus()
    }
    
    private fun loadBabyData() {
        viewModelScope.launch {
            babyRepository.getCurrentBaby().collect { baby ->
                _currentBaby.value = baby
                baby?.let {
                    _currentTheme.value = it.theme
                }
            }
        }
    }
    
    private fun checkOnboardingStatus() {
        viewModelScope.launch {
            val baby = babyRepository.getCurrentBabySync()
            _isOnboardingComplete.value = baby != null
        }
    }
    
    fun updateTheme(theme: AppTheme) {
        _currentTheme.value = theme
        _currentBaby.value?.let { baby ->
            viewModelScope.launch {
                babyRepository.updateBaby(baby.copy(theme = theme))
            }
        }
    }
    
    fun completeOnboarding() {
        _isOnboardingComplete.value = true
    }
    
    fun setCurrentBaby(baby: Baby) {
        _currentBaby.value = baby
        _currentTheme.value = baby.theme
        viewModelScope.launch {
            babyRepository.saveBaby(baby)
        }
    }
}