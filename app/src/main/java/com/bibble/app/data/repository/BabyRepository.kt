package com.bibble.app.data.repository

import com.bibble.app.data.database.BabyDao
import com.bibble.app.data.models.Baby
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BabyRepository @Inject constructor(
    private val babyDao: BabyDao
) {
    
    fun getCurrentBaby(): Flow<Baby?> {
        return babyDao.getCurrentBaby()
    }
    
    suspend fun getCurrentBabySync(): Baby? {
        return babyDao.getCurrentBaby().first()
    }
    
    suspend fun saveBaby(baby: Baby) {
        babyDao.insertBaby(baby)
    }
    
    suspend fun updateBaby(baby: Baby) {
        babyDao.updateBaby(baby)
    }
    
    suspend fun deleteBaby(baby: Baby) {
        babyDao.deleteBaby(baby)
    }
}