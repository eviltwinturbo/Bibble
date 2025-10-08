package com.bibble.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibble.app.data.models.Baby
import com.bibble.app.data.models.Post
import com.bibble.app.data.repository.BabyRepository
import com.bibble.app.data.repository.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TimelineViewModel(
    private val babyRepository: BabyRepository,
    private val postRepository: PostRepository
) : ViewModel() {
    
    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()
    
    private val _currentBaby = MutableStateFlow<Baby?>(null)
    val currentBaby: StateFlow<Baby?> = _currentBaby.asStateFlow()
    
    init {
        loadCurrentBaby()
        loadPosts()
    }
    
    private fun loadCurrentBaby() {
        viewModelScope.launch {
            babyRepository.getCurrentBaby().collect { baby ->
                _currentBaby.value = baby
                if (baby != null) {
                    loadPostsForBaby(baby.id)
                }
            }
        }
    }
    
    private fun loadPosts() {
        viewModelScope.launch {
            val baby = babyRepository.getCurrentBabySync()
            if (baby != null) {
                loadPostsForBaby(baby.id)
            }
        }
    }
    
    private fun loadPostsForBaby(babyId: String) {
        viewModelScope.launch {
            postRepository.getPostsByBabyId(babyId).collect { posts ->
                _posts.value = posts
            }
        }
    }
    
    fun addPost(post: Post) {
        viewModelScope.launch {
            val currentBaby = _currentBaby.value
            if (currentBaby != null) {
                val newPost = post.copy(babyId = currentBaby.id)
                postRepository.addPost(newPost)
            }
        }
    }
    
    fun deletePost(post: Post) {
        viewModelScope.launch {
            postRepository.deletePost(post)
        }
    }
    
    fun getPostsByHashtag(hashtag: String) {
        viewModelScope.launch {
            val currentBaby = _currentBaby.value
            if (currentBaby != null) {
                postRepository.getPostsByHashtag(currentBaby.id, hashtag).collect { posts ->
                    _posts.value = posts
                }
            }
        }
    }
}