package com.bibble.app.data.repository

import com.bibble.app.data.database.BabyDao
import com.bibble.app.data.models.Baby
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BabyRepositoryImpl @Inject constructor(
    private val babyDao: BabyDao
) : BabyRepository {
    
    override fun getCurrentBaby(): Flow<Baby?> {
        return babyDao.getCurrentBaby()
    }
    
    override suspend fun getCurrentBabySync(): Baby? {
        return babyDao.getCurrentBaby().first()
    }
    
    override suspend fun saveBaby(baby: Baby) {
        babyDao.insertBaby(baby)
    }
    
    override suspend fun updateBaby(baby: Baby) {
        babyDao.updateBaby(baby)
    }
    
    override suspend fun deleteBaby(baby: Baby) {
        babyDao.deleteBaby(baby)
    }
}