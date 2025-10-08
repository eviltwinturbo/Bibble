package com.bibble.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibble.app.data.models.Baby
import com.bibble.app.data.repository.BabyRepository
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val babyRepository: BabyRepository
) : ViewModel() {
    
    fun saveBaby(baby: Baby) {
        viewModelScope.launch {
            babyRepository.saveBaby(baby)
        }
    }
}