package com.bibble.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibble.app.data.models.Post
import com.bibble.app.ui.theme.LocalBibbleColors
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PostCard(
    post: Post,
    onLike: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBibbleColors.current
    var isLiked by remember { mutableStateOf(false) }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Media placeholder
            MediaPlaceholder(
                mediaType = post.mediaType,
                mediaUrl = post.mediaUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Caption
            if (post.caption.isNotBlank()) {
                Text(
                    text = post.caption,
                    fontSize = 16.sp,
                    color = colors.onSurface,
                    lineHeight = 24.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Hashtags
            if (post.hashtags.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    post.hashtags.forEach { hashtag ->
                        HashtagChip(
                            text = hashtag,
                            onClick = { /* TODO: Filter by hashtag */ }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            // Actions and timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Action buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    IconButton(
                        onClick = {
                            isLiked = !isLiked
                            onLike()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (isLiked) colors.error else colors.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = colors.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                
                // Timestamp
                Text(
                    text = formatTimestamp(post.createdAt),
                    fontSize = 12.sp,
                    color = colors.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
private fun MediaPlaceholder(
    mediaType: com.bibble.app.data.models.MediaType,
    mediaUrl: String?,
    modifier: Modifier = Modifier
) {
    val colors = LocalBibbleColors.current
    
    Box(
        modifier = modifier
            .background(colors.primary.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center
    ) {
        when (mediaType) {
            com.bibble.app.data.models.MediaType.PHOTO -> {
                Text(
                    text = "📸",
                    fontSize = 48.sp
                )
            }
            com.bibble.app.data.models.MediaType.VIDEO -> {
                Text(
                    text = "🎥",
                    fontSize = 48.sp
                )
            }
            com.bibble.app.data.models.MediaType.GIF -> {
                Text(
                    text = "🎬",
                    fontSize = 48.sp
                )
            }
            com.bibble.app.data.models.MediaType.LINK -> {
                Text(
                    text = "🔗",
                    fontSize = 48.sp
                )
            }
        }
    }
}

@Composable
private fun HashtagChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBibbleColors.current
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.primary.copy(alpha = 0.1f))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = colors.primary
        )
    }
}

private fun formatTimestamp(date: Date): String {
    val now = Date()
    val diffInMillis = now.time - date.time
    val diffInMinutes = diffInMillis / (1000 * 60)
    val diffInHours = diffInMinutes / 60
    val diffInDays = diffInHours / 24
    
    return when {
        diffInMinutes < 1 -> "Just now"
        diffInMinutes < 60 -> "${diffInMinutes}m ago"
        diffInHours < 24 -> "${diffInHours}h ago"
        diffInDays < 7 -> "${diffInDays}d ago"
        else -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(date)
    }
}