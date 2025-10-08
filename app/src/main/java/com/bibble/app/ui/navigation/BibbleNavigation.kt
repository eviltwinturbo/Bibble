package com.bibble.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.bibble.app.ui.screens.onboarding.OnboardingScreen
import com.bibble.app.ui.screens.timeline.TimelineScreen
import com.bibble.app.ui.screens.storytime.StoryTimeScreen
import com.bibble.app.ui.screens.smarts.SmartsScreen
import com.bibble.app.ui.screens.appointments.AppointmentsScreen
import com.bibble.app.ui.screens.profile.ProfileScreen
import com.bibble.app.viewmodels.MainViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun BibbleNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel = koinViewModel()
) {
    val isOnboardingComplete = mainViewModel.isOnboardingComplete.value
    
    NavHost(
        navController = navController,
        startDestination = if (isOnboardingComplete) "main" else "onboarding",
        modifier = modifier
    ) {
        composable("onboarding") {
            OnboardingScreen(
                onOnboardingComplete = {
                    mainViewModel.completeOnboarding()
                    navController.navigate("main") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }
        
        composable("main") {
            MainScreen(navController = navController)
        }
    }
}

@Composable
fun MainScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val mainViewModel: MainViewModel = koinViewModel()
    val currentTheme = mainViewModel.currentTheme.value
    
    BibbleBottomNavigation(
        navController = navController,
        modifier = modifier
    )
}