package com.bibble.app.ui.screens.smarts

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibble.app.ui.components.BubbleButton
import com.bibble.app.ui.components.FloatingLetter
import com.bibble.app.ui.theme.LocalBibbleColors
import com.bibble.app.viewmodels.SmartsViewModel
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import kotlin.random.Random

@Composable
fun SmartsScreen(
    viewModel: SmartsViewModel = koinViewModel()
) {
    val colors = LocalBibbleColors.current
    val currentLetter by viewModel.currentLetter.collectAsState()
    val isListening by viewModel.isListening.collectAsState()
    val isCorrect by viewModel.isCorrect.collectAsState()
    val score by viewModel.score.collectAsState()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            SmartsHeader(
                score = score,
                onSettingsClick = { /* TODO: Open settings */ }
            )
            
            // Main game area
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                // Floating letters
                if (currentLetter != null) {
                    FloatingLetter(
                        letter = currentLetter!!,
                        isCorrect = isCorrect,
                        onAnimationComplete = {
                            viewModel.generateNextLetter()
                        }
                    )
                } else {
                    // Welcome state
                    WelcomeState(
                        onStart = { viewModel.startGame() }
                    )
                }
            }
            
            // Controls
            SmartsControls(
                isListening = isListening,
                onToggleListening = { viewModel.toggleListening() },
                onNextLetter = { viewModel.generateNextLetter() }
            )
        }
        
        // Success animation overlay
        if (isCorrect) {
            SuccessAnimation()
        }
    }
}

@Composable
private fun SmartsHeader(
    score: Int,
    onSettingsClick: () -> Unit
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
                    text = "Smarts 🔤",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Text(
                    text = "Learn letters with fun!",
                    fontSize = 14.sp,
                    color = colors.onSurface.copy(alpha = 0.7f)
                )
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Score
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.primary.copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Score: $score",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary
                    )
                }
                
                // Settings button
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.primary.copy(alpha = 0.1f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeState(
    onStart: () -> Unit
) {
    val colors = LocalBibbleColors.current
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Welcome illustration
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(60.dp))
                .background(colors.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🎓",
                fontSize = 48.sp
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Ready to learn letters?",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Watch the floating letters and repeat them out loud!",
            fontSize = 16.sp,
            color = colors.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        BubbleButton(
            text = "Start Learning",
            onClick = onStart,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SmartsControls(
    isListening: Boolean,
    onToggleListening: () -> Unit,
    onNextLetter: () -> Unit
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
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Microphone toggle
            IconButton(
                onClick = onToggleListening,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        if (isListening) colors.error else colors.primary
                    )
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Default.Mic else Icons.Default.MicOff,
                    contentDescription = if (isListening) "Stop Listening" else "Start Listening",
                    tint = colors.onPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }
            
            // Next letter button
            IconButton(
                onClick = onNextLetter,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(colors.secondary)
            ) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Next Letter",
                    tint = colors.onSecondary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        
        // Instructions
        Text(
            text = if (isListening) "Listening... Say the letter!" else "Tap the microphone to start listening",
            fontSize = 14.sp,
            color = colors.onSurface.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun SuccessAnimation() {
    val colors = LocalBibbleColors.current
    var isVisible by remember { mutableStateOf(true) }
    
    // Fade out animation
    LaunchedEffect(Unit) {
        delay(2000)
        isVisible = false
    }
    
    if (isVisible) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colors.success
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎉",
                        fontSize = 48.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "Great job!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimary
                    )
                    
                    Text(
                        text = "That's correct!",
                        fontSize = 16.sp,
                        color = colors.onPrimary.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}