package com.bibble.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibble.app.ui.theme.LocalBibbleColors
import kotlin.random.Random

@Composable
fun FloatingLetter(
    letter: Char,
    isCorrect: Boolean,
    onAnimationComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBibbleColors.current
    
    // Animation states
    val infiniteTransition = rememberInfiniteTransition(label = "floating")
    
    // Floating animation
    val floatY by infiniteTransition.animateFloat(
        initialValue = -20f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )
    
    // Rotation animation
    val rotation by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )
    
    // Scale animation for correct answer
    val scale by animateFloatAsState(
        targetValue = if (isCorrect) 1.2f else 1f,
        animationSpec = tween(500),
        label = "scale"
    )
    
    // Color animation for correct answer
    val backgroundColor by animateColorAsState(
        targetValue = if (isCorrect) colors.success else getRandomColor(),
        animationSpec = tween(500),
        label = "backgroundColor"
    )
    
    // Trigger animation complete after showing correct state
    LaunchedEffect(isCorrect) {
        if (isCorrect) {
            kotlinx.coroutines.delay(1500)
            onAnimationComplete()
        }
    }
    
    Box(
        modifier = modifier
            .size(200.dp)
            .offset(y = floatY.dp)
            .rotate(rotation)
            .scale(scale),
        contentAlignment = Alignment.Center
    ) {
        // Main letter circle
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = letter.toString(),
                fontSize = 80.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        
        // Floating particles around the letter
        repeat(6) { index ->
            FloatingParticle(
                index = index,
                isActive = isCorrect
            )
        }
    }
}

@Composable
private fun FloatingParticle(
    index: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalBibbleColors.current
    
    val infiniteTransition = rememberInfiniteTransition(label = "particle_$index")
    
    // Particle position animation
    val angle = (index * 60f) + if (isActive) 180f else 0f
    val radius by infiniteTransition.animateFloat(
        initialValue = 100f,
        targetValue = if (isActive) 150f else 120f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000 + index * 200, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radius"
    )
    
    val x = (kotlin.math.cos(Math.toRadians(angle.toDouble())) * radius).toFloat()
    val y = (kotlin.math.sin(Math.toRadians(angle.toDouble())) * radius).toFloat()
    
    // Particle scale animation
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500 + index * 100, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    Box(
        modifier = modifier
            .offset(x = x.dp, y = y.dp)
            .size(16.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(
                if (isActive) colors.success else colors.primary.copy(alpha = 0.6f)
            )
    )
}

private fun getRandomColor(): Color {
    val colors = listOf(
        Color(0xFFE91E63), // Pink
        Color(0xFF9C27B0), // Purple
        Color(0xFF673AB7), // Deep Purple
        Color(0xFF3F51B5), // Indigo
        Color(0xFF2196F3), // Blue
        Color(0xFF03A9F4), // Light Blue
        Color(0xFF00BCD4), // Cyan
        Color(0xFF009688), // Teal
        Color(0xFF4CAF50), // Green
        Color(0xFF8BC34A), // Light Green
        Color(0xFFCDDC39), // Lime
        Color(0xFFFFEB3B), // Yellow
        Color(0xFFFFC107), // Amber
        Color(0xFFFF9800), // Orange
        Color(0xFFFF5722), // Deep Orange
        Color(0xFF795548), // Brown
        Color(0xFF607D8B)  // Blue Grey
    )
    return colors[Random.nextInt(colors.size)]
}