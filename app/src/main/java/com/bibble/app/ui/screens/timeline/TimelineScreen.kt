package com.bibble.app.ui.screens.timeline

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibble.app.data.models.Post
import com.bibble.app.ui.components.BubbleButton
import com.bibble.app.ui.components.BubbleFloatingActionButton
import com.bibble.app.ui.components.PostCard
import com.bibble.app.ui.theme.LocalBibbleColors
import com.bibble.app.viewmodels.TimelineViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineScreen(
    viewModel: TimelineViewModel = koinViewModel()
) {
    val colors = LocalBibbleColors.current
    val posts by viewModel.posts.collectAsState()
    val currentBaby by viewModel.currentBaby.collectAsState()
    
    var showAddPostDialog by remember { mutableStateOf(false) }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            TimelineHeader(
                babyName = currentBaby?.name ?: "Your Little Star",
                onFilterClick = { /* TODO: Implement hashtag filtering */ }
            )
            
            // Posts Feed
            if (posts.isEmpty()) {
                EmptyTimelinePrompt(
                    onAddFirstPost = { showAddPostDialog = true }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(posts) { post ->
                        PostCard(
                            post = post,
                            onLike = { /* TODO: Implement like functionality */ },
                            onShare = { /* TODO: Implement share functionality */ }
                        )
                    }
                }
            }
        }
        
        // Floating Action Button
        BubbleFloatingActionButton(
            onClick = { showAddPostDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Post",
                modifier = Modifier.size(24.dp)
            )
        }
    }
    
    // Add Post Dialog
    if (showAddPostDialog) {
        AddPostDialog(
            onDismiss = { showAddPostDialog = false },
            onPostAdded = { post ->
                viewModel.addPost(post)
                showAddPostDialog = false
            }
        )
    }
}

@Composable
private fun TimelineHeader(
    babyName: String,
    onFilterClick: () -> Unit
) {
    val colors = LocalBibbleColors.current
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Hello, $babyName! 👋",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Text(
                    text = "Share a new memory",
                    fontSize = 14.sp,
                    color = colors.onSurface.copy(alpha = 0.7f)
                )
            }
            
            IconButton(
                onClick = onFilterClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.primary.copy(alpha = 0.1f))
            ) {
                Text(
                    text = "#",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary
                )
            }
        }
    }
}

@Composable
private fun EmptyTimelinePrompt(
    onAddFirstPost: () -> Unit
) {
    val colors = LocalBibbleColors.current
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Empty state illustration
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(60.dp))
                .background(colors.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "📸",
                fontSize = 48.sp
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Upload your first photo",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "and write something brief about the star of your Bibble!",
            fontSize = 16.sp,
            color = colors.onBackground.copy(alpha = 0.7f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 24.sp
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        BubbleButton(
            text = "Add Your First Memory",
            onClick = onAddFirstPost,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPostDialog(
    onDismiss: () -> Unit,
    onPostAdded: (Post) -> Unit
) {
    val colors = LocalBibbleColors.current
    
    var caption by remember { mutableStateOf("") }
    var hashtags by remember { mutableStateOf("") }
    var selectedMediaType by remember { mutableStateOf(com.bibble.app.data.models.MediaType.PHOTO) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Share a Memory",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Media type selection
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MediaTypeButton(
                        type = com.bibble.app.data.models.MediaType.PHOTO,
                        icon = Icons.Default.Image,
                        isSelected = selectedMediaType == com.bibble.app.data.models.MediaType.PHOTO,
                        onClick = { selectedMediaType = com.bibble.app.data.models.MediaType.PHOTO }
                    )
                    MediaTypeButton(
                        type = com.bibble.app.data.models.MediaType.VIDEO,
                        icon = Icons.Default.VideoLibrary,
                        isSelected = selectedMediaType == com.bibble.app.data.models.MediaType.VIDEO,
                        onClick = { selectedMediaType = com.bibble.app.data.models.MediaType.VIDEO }
                    )
                    MediaTypeButton(
                        type = com.bibble.app.data.models.MediaType.PHOTO,
                        icon = Icons.Default.CameraAlt,
                        isSelected = false,
                        onClick = { /* TODO: Open camera */ }
                    )
                }
                
                // Caption input
                com.bibble.app.ui.components.BubbleTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = "What's happening?",
                    placeholder = "Share a moment with your little one...",
                    singleLine = false,
                    maxLines = 4
                )
                
                // Hashtags input
                com.bibble.app.ui.components.BubbleTextField(
                    value = hashtags,
                    onValueChange = { hashtags = it },
                    label = "Hashtags (optional)",
                    placeholder = "#firststeps #milestone #fun",
                    singleLine = true
                )
            }
        },
        confirmButton = {
            BubbleButton(
                text = "Share",
                onClick = {
                    val post = Post(
                        caption = caption,
                        mediaType = selectedMediaType,
                        hashtags = hashtags.split(" ").filter { it.startsWith("#") }
                    )
                    onPostAdded(post)
                },
                enabled = caption.isNotBlank()
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        containerColor = colors.surface,
        titleContentColor = colors.onSurface,
        textContentColor = colors.onSurface
    )
}

@Composable
private fun MediaTypeButton(
    type: com.bibble.app.data.models.MediaType,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalBibbleColors.current
    
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (isSelected) colors.primary else colors.primary.copy(alpha = 0.1f)
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = type.name,
            tint = if (isSelected) colors.onPrimary else colors.primary,
            modifier = Modifier.size(24.dp)
        )
    }
}