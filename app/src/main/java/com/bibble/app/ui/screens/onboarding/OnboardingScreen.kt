package com.bibble.app.ui.screens.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibble.app.R
import com.bibble.app.data.models.AppTheme
import com.bibble.app.data.models.Baby
import com.bibble.app.data.models.Gender
import com.bibble.app.ui.components.BubbleButton
import com.bibble.app.ui.components.BubbleTextField
import com.bibble.app.ui.components.ThemeSelector
import com.bibble.app.ui.theme.LocalBibbleColors
import com.bibble.app.viewmodels.OnboardingViewModel
import org.koin.androidx.compose.koinViewModel
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onOnboardingComplete: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel()
) {
    val colors = LocalBibbleColors.current
    val scrollState = rememberScrollState()
    
    var currentStep by remember { mutableStateOf(0) }
    val totalSteps = 3
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        
        // Logo and Welcome
        WelcomeSection()
        
        Spacer(modifier = Modifier.height(40.dp))
        
        // Progress indicator
        LinearProgressIndicator(
            progress = (currentStep + 1).toFloat() / totalSteps.toFloat(),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = colors.primary,
            trackColor = colors.primary.copy(alpha = 0.2f)
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        when (currentStep) {
            0 -> WelcomeStep(
                onNext = { currentStep = 1 }
            )
            1 -> SignInStep(
                onNext = { currentStep = 2 },
                onSkip = { currentStep = 2 }
            )
            2 -> BabyProfileStep(
                onComplete = onOnboardingComplete
            )
        }
    }
}

@Composable
private fun WelcomeSection() {
    val colors = LocalBibbleColors.current
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo placeholder - in a real app, this would be the actual logo
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(
                    colors.primary.copy(alpha = 0.1f),
                    RoundedCornerShape(60.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "😊",
                fontSize = 48.sp
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Bibble",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = colors.primary
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Baby's first digital playground",
            fontSize = 16.sp,
            color = colors.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun WelcomeStep(
    onNext: () -> Unit
) {
    val colors = LocalBibbleColors.current
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome to Bibble!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Create beautiful memories and stories for your little one. Let's get started!",
            fontSize = 16.sp,
            color = colors.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
        
        Spacer(modifier = Modifier.height(40.dp))
        
        BubbleButton(
            text = "Get Started",
            onClick = onNext,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SignInStep(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    val colors = LocalBibbleColors.current
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Sign In (Optional)",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Sign in to sync your data across devices and access all features.",
            fontSize = 16.sp,
            color = colors.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Google Sign In Button
        BubbleButton(
            text = "Continue with Google",
            onClick = { /* TODO: Implement Google Sign In */ },
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.primary
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Facebook Sign In Button
        BubbleButton(
            text = "Continue with Facebook",
            onClick = { /* TODO: Implement Facebook Sign In */ },
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.secondary
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        TextButton(
            onClick = onSkip,
            colors = ButtonDefaults.textButtonColors(
                contentColor = colors.onBackground.copy(alpha = 0.6f)
            )
        ) {
            Text("Skip for now")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        BubbleButton(
            text = "Continue",
            onClick = onNext,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun BabyProfileStep(
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel()
) {
    val colors = LocalBibbleColors.current
    
    var babyName by remember { mutableStateOf("") }
    var selectedTheme by remember { mutableStateOf(AppTheme.POWDER_BLUE) }
    var selectedGender by remember { mutableStateOf<Gender?>(null) }
    var birthdate by remember { mutableStateOf<Date?>(null) }
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Tell us about your little star",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "This helps us personalize Bibble for your family.",
            fontSize = 16.sp,
            color = colors.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Baby Name Input
        BubbleTextField(
            value = babyName,
            onValueChange = { babyName = it },
            label = "Baby's Name",
            placeholder = "Enter your baby's name",
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Theme Selection
        Text(
            text = "Choose a theme",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.onBackground,
            modifier = Modifier.align(Alignment.Start)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        ThemeSelector(
            selectedTheme = selectedTheme,
            onThemeSelected = { selectedTheme = it },
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(40.dp))
        
        BubbleButton(
            text = "Create My Bibble",
            onClick = {
                if (babyName.isNotBlank()) {
                    val baby = Baby(
                        name = babyName,
                        gender = selectedGender,
                        birthdate = birthdate,
                        theme = selectedTheme
                    )
                    viewModel.saveBaby(baby)
                    onComplete()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = babyName.isNotBlank()
        )
    }
}