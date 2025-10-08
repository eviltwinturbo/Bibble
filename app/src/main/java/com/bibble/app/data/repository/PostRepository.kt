package com.bibble.app.data.repository

import com.bibble.app.data.database.PostDao
import com.bibble.app.data.models.Post
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PostRepository @Inject constructor(
    private val postDao: PostDao
) {
    
    fun getPostsByBabyId(babyId: String): Flow<List<Post>> {
        return postDao.getPostsByBabyId(babyId)
    }
    
    suspend fun getPostById(babyId: String, postId: String): Post? {
        return postDao.getPostById(babyId, postId)
    }
    
    fun getPostsByHashtag(babyId: String, hashtag: String): Flow<List<Post>> {
        return postDao.getPostsByHashtag(babyId, hashtag)
    }
    
    suspend fun addPost(post: Post) {
        postDao.insertPost(post)
    }
    
    suspend fun updatePost(post: Post) {
        postDao.updatePost(post)
    }
    
    suspend fun deletePost(post: Post) {
        postDao.deletePost(post)
    }
    
    suspend fun deleteAllPostsForBaby(babyId: String) {
        postDao.deleteAllPostsForBaby(babyId)
    }
}