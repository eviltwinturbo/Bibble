package com.bibble.app.data.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class Post(
    val id: String = "",
    val babyId: String = "",
    val caption: String = "",
    val mediaType: MediaType = MediaType.PHOTO,
    val mediaUrl: String? = null,
    val hashtags: List<String> = emptyList(),
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) : Parcelable

enum class MediaType {
    PHOTO, VIDEO, GIF, LINK
}

@Parcelize
data class Hashtag(
    val name: String,
    val postCount: Int = 0
) : Parcelable