package com.bibble.app.data.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class Story(
    val id: String = "",
    val babyId: String = "",
    val title: String = "",
    val content: String = "",
    val voiceStyle: VoiceStyle = VoiceStyle.GENTLE,
    val hasSoundEffects: Boolean = true,
    val duration: Long = 0L, // in milliseconds
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) : Parcelable

enum class VoiceStyle(val displayName: String) {
    GENTLE("Gentle"),
    PLAYFUL("Playful"),
    SILLY("Silly")
}

@Parcelize
data class StoryPlayback(
    val storyId: String,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val isPaused: Boolean = false
) : Parcelable