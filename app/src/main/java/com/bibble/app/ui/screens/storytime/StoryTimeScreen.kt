package com.bibble.app.ui.screens.storytime

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibble.app.data.models.Story
import com.bibble.app.data.models.VoiceStyle
import com.bibble.app.ui.components.BubbleButton
import com.bibble.app.ui.components.BubbleTextField
import com.bibble.app.ui.components.StoryCard
import com.bibble.app.ui.theme.LocalBibbleColors
import com.bibble.app.viewmodels.StoryTimeViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryTimeScreen(
    viewModel: StoryTimeViewModel = koinViewModel()
) {
    val colors = LocalBibbleColors.current
    val stories by viewModel.stories.collectAsState()
    val currentStory by viewModel.currentStory.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val playbackProgress by viewModel.playbackProgress.collectAsState()
    
    var showCreateStoryDialog by remember { mutableStateOf(false) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Header
        StoryTimeHeader(
            onCreateStory = { showCreateStoryDialog = true }
        )
        
        // Current Story Player (if playing)
        currentStory?.let { story ->
            if (isPlaying) {
                StoryPlayer(
                    story = story,
                    isPlaying = isPlaying,
                    progress = playbackProgress,
                    onPlayPause = { viewModel.togglePlayback() },
                    onStop = { viewModel.stopPlayback() },
                    onSeek = { viewModel.seekTo(it) }
                )
            }
        }
        
        // Stories List
        if (stories.isEmpty()) {
            EmptyStoriesPrompt(
                onCreateStory = { showCreateStoryDialog = true }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(stories) { story ->
                    StoryCard(
                        story = story,
                        isPlaying = currentStory?.id == story.id && isPlaying,
                        onPlay = { viewModel.playStory(story) },
                        onPause = { viewModel.pausePlayback() },
                        onDelete = { viewModel.deleteStory(story) }
                    )
                }
            }
        }
    }
    
    // Create Story Dialog
    if (showCreateStoryDialog) {
        CreateStoryDialog(
            onDismiss = { showCreateStoryDialog = false },
            onStoryCreated = { story ->
                viewModel.createStory(story)
                showCreateStoryDialog = false
            }
        )
    }
}

@Composable
private fun StoryTimeHeader(
    onCreateStory: () -> Unit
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
                    text = "Story Time 📖",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Text(
                    text = "Turn any text into a magical story",
                    fontSize = 14.sp,
                    color = colors.onSurface.copy(alpha = 0.7f)
                )
            }
            
            BubbleButton(
                text = "New Story",
                onClick = onCreateStory,
                modifier = Modifier.height(40.dp)
            )
        }
    }
}

@Composable
private fun StoryPlayer(
    story: Story,
    isPlaying: Boolean,
    progress: Float,
    onPlayPause: () -> Unit,
    onStop: () -> Unit,
    onSeek: (Float) -> Unit
) {
    val colors = LocalBibbleColors.current
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.primary.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Now Playing",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = colors.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = story.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress bar
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = colors.primary,
                trackColor = colors.primary.copy(alpha = 0.2f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onStop,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop",
                        tint = colors.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                IconButton(
                    onClick = onPlayPause,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(colors.primary)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = colors.onPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyStoriesPrompt(
    onCreateStory: () -> Unit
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
                text = "📚",
                fontSize = 48.sp
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Create your first story",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Paste or type any text and turn it into an engaging narrated story with baby-friendly voices!",
            fontSize = 16.sp,
            color = colors.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        BubbleButton(
            text = "Create Story",
            onClick = onCreateStory,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateStoryDialog(
    onDismiss: () -> Unit,
    onStoryCreated: (Story) -> Unit
) {
    val colors = LocalBibbleColors.current
    
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedVoiceStyle by remember { mutableStateOf(VoiceStyle.GENTLE) }
    var hasSoundEffects by remember { mutableStateOf(true) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Create New Story",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Title input
                BubbleTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Story Title",
                    placeholder = "Enter a title for your story",
                    singleLine = true
                )
                
                // Content input
                BubbleTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = "Story Content",
                    placeholder = "Paste or type your story here...",
                    singleLine = false,
                    maxLines = 6
                )
                
                // Voice style selection
                Text(
                    text = "Voice Style",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VoiceStyle.values().forEach { style ->
                        FilterChip(
                            onClick = { selectedVoiceStyle = style },
                            label = { Text(style.displayName) },
                            selected = selectedVoiceStyle == style
                        )
                    }
                }
                
                // Sound effects toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sound Effects",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface
                    )
                    
                    Switch(
                        checked = hasSoundEffects,
                        onCheckedChange = { hasSoundEffects = it }
                    )
                }
            }
        },
        confirmButton = {
            BubbleButton(
                text = "Create & Play",
                onClick = {
                    val story = Story(
                        title = title,
                        content = content,
                        voiceStyle = selectedVoiceStyle,
                        hasSoundEffects = hasSoundEffects
                    )
                    onStoryCreated(story)
                },
                enabled = title.isNotBlank() && content.isNotBlank()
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