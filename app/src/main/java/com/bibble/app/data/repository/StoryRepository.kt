package com.bibble.app.data.repository

import com.bibble.app.data.database.StoryDao
import com.bibble.app.data.models.Story
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StoryRepository @Inject constructor(
    private val storyDao: StoryDao
) {
    
    fun getStoriesByBabyId(babyId: String): Flow<List<Story>> {
        return storyDao.getStoriesByBabyId(babyId)
    }
    
    suspend fun getStoryById(babyId: String, storyId: String): Story? {
        return storyDao.getStoryById(babyId, storyId)
    }
    
    suspend fun addStory(story: Story) {
        storyDao.insertStory(story)
    }
    
    suspend fun updateStory(story: Story) {
        storyDao.updateStory(story)
    }
    
    suspend fun deleteStory(story: Story) {
        storyDao.deleteStory(story)
    }
    
    suspend fun deleteAllStoriesForBaby(babyId: String) {
        storyDao.deleteAllStoriesForBaby(babyId)
    }
}