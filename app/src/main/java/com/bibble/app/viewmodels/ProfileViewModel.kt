package com.bibble.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibble.app.data.models.AppTheme
import com.bibble.app.data.models.Baby
import com.bibble.app.data.repository.BabyRepository
import com.bibble.app.services.AuthenticationService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val babyRepository: BabyRepository,
    private val authenticationService: AuthenticationService
) : ViewModel() {
    
    private val _currentBaby = MutableStateFlow<Baby?>(null)
    val currentBaby: StateFlow<Baby?> = _currentBaby.asStateFlow()
    
    private val _currentTheme = MutableStateFlow(AppTheme.POWDER_BLUE)
    val currentTheme: StateFlow<AppTheme> = _currentTheme.asStateFlow()
    
    private val _isSignedIn = MutableStateFlow(false)
    val isSignedIn: StateFlow<Boolean> = _isSignedIn.asStateFlow()
    
    init {
        loadBabyData()
        checkAuthenticationStatus()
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
    
    private fun checkAuthenticationStatus() {
        viewModelScope.launch {
            _isSignedIn.value = authenticationService.isSignedIn()
        }
    }
    
    fun updateBaby(baby: Baby) {
        viewModelScope.launch {
            babyRepository.updateBaby(baby)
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
    
    fun signIn() {
        viewModelScope.launch {
            try {
                authenticationService.signIn()
                _isSignedIn.value = true
            } catch (e: Exception) {
                // Handle sign in error
            }
        }
    }
    
    fun signOut() {
        viewModelScope.launch {
            try {
                authenticationService.signOut()
                _isSignedIn.value = false
            } catch (e: Exception) {
                // Handle sign out error
            }
        }
    }
    
    fun exportData() {
        viewModelScope.launch {
            try {
                // TODO: Implement data export functionality
                // This could export all baby data, posts, stories, appointments to a file
            } catch (e: Exception) {
                // Handle export error
            }
        }
    }
    
    fun deleteAccount() {
        viewModelScope.launch {
            try {
                // TODO: Implement account deletion
                // This should delete all data and sign out the user
                authenticationService.signOut()
                _isSignedIn.value = false
            } catch (e: Exception) {
                // Handle deletion error
            }
        }
    }
}