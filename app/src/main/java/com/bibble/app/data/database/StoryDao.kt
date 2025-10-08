package com.bibble.app.data.database

import androidx.room.*
import com.bibble.app.data.models.Story
import kotlinx.coroutines.flow.Flow

@Dao
interface StoryDao {
    
    @Query("SELECT * FROM story WHERE babyId = :babyId ORDER BY createdAt DESC")
    fun getStoriesByBabyId(babyId: String): Flow<List<Story>>
    
    @Query("SELECT * FROM story WHERE babyId = :babyId AND id = :storyId")
    suspend fun getStoryById(babyId: String, storyId: String): Story?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: Story)
    
    @Update
    suspend fun updateStory(story: Story)
    
    @Delete
    suspend fun deleteStory(story: Story)
    
    @Query("DELETE FROM story WHERE babyId = :babyId")
    suspend fun deleteAllStoriesForBaby(babyId: String)
}