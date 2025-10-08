package com.bibble.app.data.repository

import com.bibble.app.data.database.StoryDao
import com.bibble.app.data.models.Story
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StoryRepositoryImpl @Inject constructor(
    private val storyDao: StoryDao
) : StoryRepository {
    
    override fun getStoriesByBabyId(babyId: String): Flow<List<Story>> {
        return storyDao.getStoriesByBabyId(babyId)
    }
    
    override suspend fun getStoryById(babyId: String, storyId: String): Story? {
        return storyDao.getStoryById(babyId, storyId)
    }
    
    override suspend fun addStory(story: Story) {
        storyDao.insertStory(story)
    }
    
    override suspend fun updateStory(story: Story) {
        storyDao.updateStory(story)
    }
    
    override suspend fun deleteStory(story: Story) {
        storyDao.deleteStory(story)
    }
    
    override suspend fun deleteAllStoriesForBaby(babyId: String) {
        storyDao.deleteAllStoriesForBaby(babyId)
    }
}