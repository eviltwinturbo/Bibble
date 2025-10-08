package com.bibble.app.data.database

import androidx.room.*
import com.bibble.app.data.models.Baby
import kotlinx.coroutines.flow.Flow

@Dao
interface BabyDao {
    
    @Query("SELECT * FROM baby LIMIT 1")
    fun getCurrentBaby(): Flow<Baby?>
    
    @Query("SELECT * FROM baby WHERE id = :babyId")
    suspend fun getBabyById(babyId: String): Baby?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBaby(baby: Baby)
    
    @Update
    suspend fun updateBaby(baby: Baby)
    
    @Delete
    suspend fun deleteBaby(baby: Baby)
    
    @Query("DELETE FROM baby")
    suspend fun deleteAllBabies()
}