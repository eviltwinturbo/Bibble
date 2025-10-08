package com.bibble.app.data.repository

import com.bibble.app.data.database.PostDao
import com.bibble.app.data.models.Post
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val postDao: PostDao
) : PostRepository {
    
    override fun getPostsByBabyId(babyId: String): Flow<List<Post>> {
        return postDao.getPostsByBabyId(babyId)
    }
    
    override suspend fun getPostById(babyId: String, postId: String): Post? {
        return postDao.getPostById(babyId, postId)
    }
    
    override fun getPostsByHashtag(babyId: String, hashtag: String): Flow<List<Post>> {
        return postDao.getPostsByHashtag(babyId, hashtag)
    }
    
    override suspend fun addPost(post: Post) {
        postDao.insertPost(post)
    }
    
    override suspend fun updatePost(post: Post) {
        postDao.updatePost(post)
    }
    
    override suspend fun deletePost(post: Post) {
        postDao.deletePost(post)
    }
    
    override suspend fun deleteAllPostsForBaby(babyId: String) {
        postDao.deleteAllPostsForBaby(babyId)
    }
}