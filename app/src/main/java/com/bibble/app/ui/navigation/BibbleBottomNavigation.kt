package com.bibble.app.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.bibble.app.ui.screens.appointments.AppointmentsScreen
import com.bibble.app.ui.screens.profile.ProfileScreen
import com.bibble.app.ui.screens.smarts.SmartsScreen
import com.bibble.app.ui.screens.storytime.StoryTimeScreen
import com.bibble.app.ui.screens.timeline.TimelineScreen
import com.bibble.app.ui.theme.LocalBibbleColors

@Composable
fun BibbleBottomNavigation(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val colors = LocalBibbleColors.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        bottomBar = {
            BibbleBottomBar(
                currentRoute = currentRoute,
                onNavigate = { route ->
                    navController.navigate(route) {
                        // Pop up to the start destination to avoid building up a large stack
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        // Avoid multiple copies of the same destination
                        launchSingleTop = true
                        // Restore state when reselecting a previously selected item
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "timeline",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("timeline") {
                TimelineScreen()
            }
            composable("storytime") {
                StoryTimeScreen()
            }
            composable("smarts") {
                SmartsScreen()
            }
            composable("appointments") {
                AppointmentsScreen()
            }
            composable("profile") {
                ProfileScreen()
            }
        }
    }
}

@Composable
private fun BibbleBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val colors = LocalBibbleColors.current
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                icon = Icons.Default.Home,
                label = "Timeline",
                route = "timeline",
                isSelected = currentRoute == "timeline",
                onClick = { onNavigate("timeline") }
            )
            
            BottomNavItem(
                icon = Icons.Default.MenuBook,
                label = "Stories",
                route = "storytime",
                isSelected = currentRoute == "storytime",
                onClick = { onNavigate("storytime") }
            )
            
            BottomNavItem(
                icon = Icons.Default.School,
                label = "Smarts",
                route = "smarts",
                isSelected = currentRoute == "smarts",
                onClick = { onNavigate("smarts") }
            )
            
            BottomNavItem(
                icon = Icons.Default.CalendarToday,
                label = "Calendar",
                route = "appointments",
                isSelected = currentRoute == "appointments",
                onClick = { onNavigate("appointments") }
            )
            
            BottomNavItem(
                icon = Icons.Default.Person,
                label = "Profile",
                route = "profile",
                isSelected = currentRoute == "profile",
                onClick = { onNavigate("profile") }
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    route: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalBibbleColors.current
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) colors.primary.copy(alpha = 0.1f) else Color.Transparent
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) colors.primary else colors.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp)
            )
        }
        
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) colors.primary else colors.onSurface.copy(alpha = 0.6f)
        )
    }
}