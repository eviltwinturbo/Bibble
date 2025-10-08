package com.bibble.app.data.database

import androidx.room.*
import com.bibble.app.data.models.Post
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {
    
    @Query("SELECT * FROM post WHERE babyId = :babyId ORDER BY createdAt DESC")
    fun getPostsByBabyId(babyId: String): Flow<List<Post>>
    
    @Query("SELECT * FROM post WHERE babyId = :babyId AND id = :postId")
    suspend fun getPostById(babyId: String, postId: String): Post?
    
    @Query("SELECT * FROM post WHERE babyId = :babyId AND hashtags LIKE '%' || :hashtag || '%' ORDER BY createdAt DESC")
    fun getPostsByHashtag(babyId: String, hashtag: String): Flow<List<Post>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: Post)
    
    @Update
    suspend fun updatePost(post: Post)
    
    @Delete
    suspend fun deletePost(post: Post)
    
    @Query("DELETE FROM post WHERE babyId = :babyId")
    suspend fun deleteAllPostsForBaby(babyId: String)
}