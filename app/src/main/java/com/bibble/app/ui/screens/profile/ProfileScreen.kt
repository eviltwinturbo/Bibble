package com.bibble.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.bibble.app.data.models.AppTheme
import com.bibble.app.data.models.Baby
import com.bibble.app.data.models.Gender
import com.bibble.app.ui.components.BubbleButton
import com.bibble.app.ui.components.BubbleTextField
import com.bibble.app.ui.components.ThemeSelector
import com.bibble.app.ui.theme.LocalBibbleColors
import com.bibble.app.viewmodels.ProfileViewModel
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = koinViewModel()
) {
    val colors = LocalBibbleColors.current
    val currentBaby by viewModel.currentBaby.collectAsState()
    val currentTheme by viewModel.currentTheme.collectAsState()
    val isSignedIn by viewModel.isSignedIn.collectAsState()
    
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        ProfileHeader(
            babyName = currentBaby?.name ?: "Your Little Star",
            onEditProfile = { showEditProfileDialog = true }
        )
        
        // Baby Info Card
        currentBaby?.let { baby ->
            BabyInfoCard(
                baby = baby,
                onEdit = { showEditProfileDialog = true }
            )
        }
        
        // Settings Sections
        SettingsSection(
            title = "Appearance",
            items = listOf(
                SettingsItem(
                    title = "Theme",
                    subtitle = currentTheme.name.replace("_", " "),
                    icon = Icons.Default.Palette,
                    onClick = { showThemeDialog = true }
                )
            )
        )
        
        SettingsSection(
            title = "Account",
            items = listOf(
                SettingsItem(
                    title = if (isSignedIn) "Sign Out" else "Sign In",
                    subtitle = if (isSignedIn) "Google Account" else "Sign in to sync data",
                    icon = if (isSignedIn) Icons.Default.ExitToApp else Icons.Default.Login,
                    onClick = { 
                        if (isSignedIn) {
                            viewModel.signOut()
                        } else {
                            viewModel.signIn()
                        }
                    }
                )
            )
        )
        
        SettingsSection(
            title = "Data & Privacy",
            items = listOf(
                SettingsItem(
                    title = "Export Data",
                    subtitle = "Download your baby's memories",
                    icon = Icons.Default.Download,
                    onClick = { /* TODO: Implement data export */ }
                ),
                SettingsItem(
                    title = "Delete Account",
                    subtitle = "Permanently delete all data",
                    icon = Icons.Default.DeleteForever,
                    onClick = { /* TODO: Implement account deletion */ },
                    isDestructive = true
                )
            )
        )
        
        SettingsSection(
            title = "About",
            items = listOf(
                SettingsItem(
                    title = "App Version",
                    subtitle = "1.0.0",
                    icon = Icons.Default.Info,
                    onClick = { }
                ),
                SettingsItem(
                    title = "Privacy Policy",
                    subtitle = "How we protect your data",
                    icon = Icons.Default.PrivacyTip,
                    onClick = { /* TODO: Open privacy policy */ }
                ),
                SettingsItem(
                    title = "Terms of Service",
                    subtitle = "Terms and conditions",
                    icon = Icons.Default.Description,
                    onClick = { /* TODO: Open terms of service */ }
                )
            )
        )
        
        Spacer(modifier = Modifier.height(32.dp))
    }
    
    // Edit Profile Dialog
    if (showEditProfileDialog && currentBaby != null) {
        EditProfileDialog(
            baby = currentBaby,
            onDismiss = { showEditProfileDialog = false },
            onSave = { updatedBaby ->
                viewModel.updateBaby(updatedBaby)
                showEditProfileDialog = false
            }
        )
    }
    
    // Theme Selection Dialog
    if (showThemeDialog) {
        ThemeSelectionDialog(
            currentTheme = currentTheme,
            onDismiss = { showThemeDialog = false },
            onThemeSelected = { theme ->
                viewModel.updateTheme(theme)
                showThemeDialog = false
            }
        )
    }
}

@Composable
private fun ProfileHeader(
    babyName: String,
    onEditProfile: () -> Unit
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
                    text = "Profile ⚙️",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Text(
                    text = "Manage your Bibble settings",
                    fontSize = 14.sp,
                    color = colors.onSurface.copy(alpha = 0.7f)
                )
            }
            
            BubbleButton(
                text = "Edit",
                onClick = onEditProfile,
                modifier = Modifier.height(40.dp)
            )
        }
    }
}

@Composable
private fun BabyInfoCard(
    baby: Baby,
    onEdit: () -> Unit
) {
    val colors = LocalBibbleColors.current
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.primary.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Baby avatar
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(colors.primary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "👶",
                    fontSize = 32.sp
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = baby.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                
                Text(
                    text = baby.ageDisplay,
                    fontSize = 16.sp,
                    color = colors.onSurface.copy(alpha = 0.7f)
                )
                
                baby.gender?.let { gender ->
                    Text(
                        text = gender.name.lowercase().replaceFirstChar { it.uppercase() },
                        fontSize = 14.sp,
                        color = colors.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    items: List<SettingsItem>
) {
    val colors = LocalBibbleColors.current
    
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = colors.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    SettingsItemRow(
                        item = item,
                        showDivider = index < items.size - 1
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsItemRow(
    item: SettingsItem,
    showDivider: Boolean
) {
    val colors = LocalBibbleColors.current
    
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = if (item.isDestructive) colors.error else colors.primary,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (item.isDestructive) colors.error else colors.onSurface
                )
                
                Text(
                    text = item.subtitle,
                    fontSize = 14.sp,
                    color = colors.onSurface.copy(alpha = 0.6f)
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Navigate",
                tint = colors.onSurface.copy(alpha = 0.4f),
                modifier = Modifier.size(20.dp)
            )
        }
        
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = colors.onSurface.copy(alpha = 0.1f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileDialog(
    baby: Baby,
    onDismiss: () -> Unit,
    onSave: (Baby) -> Unit
) {
    val colors = LocalBibbleColors.current
    
    var name by remember { mutableStateOf(baby.name) }
    var gender by remember { mutableStateOf(baby.gender) }
    var birthdate by remember { mutableStateOf(baby.birthdate) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Profile",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Name input
                BubbleTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Baby's Name",
                    placeholder = "Enter baby's name",
                    singleLine = true
                )
                
                // Gender selection
                Text(
                    text = "Gender (optional)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Gender.values().forEach { genderOption ->
                        FilterChip(
                            onClick = { gender = genderOption },
                            label = { Text(genderOption.name.lowercase().replaceFirstChar { it.uppercase() }) },
                            selected = gender == genderOption
                        )
                    }
                }
            }
        },
        confirmButton = {
            BubbleButton(
                text = "Save",
                onClick = {
                    val updatedBaby = baby.copy(
                        name = name,
                        gender = gender,
                        birthdate = birthdate
                    )
                    onSave(updatedBaby)
                },
                enabled = name.isNotBlank()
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeSelectionDialog(
    currentTheme: AppTheme,
    onDismiss: () -> Unit,
    onThemeSelected: (AppTheme) -> Unit
) {
    val colors = LocalBibbleColors.current
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Choose Theme",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ThemeSelector(
                    selectedTheme = currentTheme,
                    onThemeSelected = onThemeSelected
                )
            }
        },
        confirmButton = {
            BubbleButton(
                text = "Apply",
                onClick = onDismiss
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

data class SettingsItem(
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val onClick: () -> Unit,
    val isDestructive: Boolean = false
)