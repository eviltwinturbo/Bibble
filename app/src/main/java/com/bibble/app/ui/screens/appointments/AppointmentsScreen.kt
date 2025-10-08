package com.bibble.app.ui.screens.appointments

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
import com.bibble.app.data.models.Appointment
import com.bibble.app.data.models.AppointmentType
import com.bibble.app.ui.components.AppointmentCard
import com.bibble.app.ui.components.BubbleButton
import com.bibble.app.ui.components.BubbleFloatingActionButton
import com.bibble.app.ui.theme.LocalBibbleColors
import com.bibble.app.viewmodels.AppointmentsViewModel
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentsScreen(
    viewModel: AppointmentsViewModel = koinViewModel()
) {
    val colors = LocalBibbleColors.current
    val appointments by viewModel.appointments.collectAsState()
    val upcomingAppointments by viewModel.upcomingAppointments.collectAsState()
    
    var showAddAppointmentDialog by remember { mutableStateOf(false) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Header
        AppointmentsHeader(
            onAddAppointment = { showAddAppointmentDialog = true }
        )
        
        // Upcoming appointments section
        if (upcomingAppointments.isNotEmpty()) {
            UpcomingAppointmentsSection(
                appointments = upcomingAppointments,
                onAppointmentClick = { /* TODO: Show appointment details */ }
            )
        }
        
        // All appointments
        if (appointments.isEmpty()) {
            EmptyAppointmentsPrompt(
                onAddAppointment = { showAddAppointmentDialog = true }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(appointments) { appointment ->
                    AppointmentCard(
                        appointment = appointment,
                        onClick = { /* TODO: Show appointment details */ },
                        onEdit = { /* TODO: Edit appointment */ },
                        onDelete = { viewModel.deleteAppointment(appointment) }
                    )
                }
            }
        }
    }
    
    // Floating Action Button
    BubbleFloatingActionButton(
        onClick = { showAddAppointmentDialog = true },
        modifier = Modifier
            .padding(16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Add Appointment",
            modifier = Modifier.size(24.dp)
        )
    }
    
    // Add Appointment Dialog
    if (showAddAppointmentDialog) {
        AddAppointmentDialog(
            onDismiss = { showAddAppointmentDialog = false },
            onAppointmentAdded = { appointment ->
                viewModel.addAppointment(appointment)
                showAddAppointmentDialog = false
            }
        )
    }
}

@Composable
private fun AppointmentsHeader(
    onAddAppointment: () -> Unit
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
                    text = "Appointments 📅",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Text(
                    text = "Keep track of important dates",
                    fontSize = 14.sp,
                    color = colors.onSurface.copy(alpha = 0.7f)
                )
            }
            
            BubbleButton(
                text = "Add",
                onClick = onAddAppointment,
                modifier = Modifier.height(40.dp)
            )
        }
    }
}

@Composable
private fun UpcomingAppointmentsSection(
    appointments: List<Appointment>,
    onAppointmentClick: (Appointment) -> Unit
) {
    val colors = LocalBibbleColors.current
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.primary.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Upcoming",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            appointments.take(3).forEach { appointment ->
                UpcomingAppointmentItem(
                    appointment = appointment,
                    onClick = { onAppointmentClick(appointment) }
                )
                
                if (appointment != appointments.take(3).last()) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun UpcomingAppointmentItem(
    appointment: Appointment,
    onClick: () -> Unit
) {
    val colors = LocalBibbleColors.current
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.background)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Appointment type icon
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colors.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = getAppointmentIcon(appointment.type),
                fontSize = 20.sp
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = appointment.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface
            )
            Text(
                text = formatAppointmentTime(appointment.dateTime),
                fontSize = 12.sp,
                color = colors.onSurface.copy(alpha = 0.7f)
            )
        }
        
        // Google Calendar sync indicator
        if (appointment.isGoogleCalendarSynced) {
            Icon(
                imageVector = Icons.Default.Sync,
                contentDescription = "Synced with Google Calendar",
                tint = colors.primary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun EmptyAppointmentsPrompt(
    onAddAppointment: () -> Unit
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
                text = "📅",
                fontSize = 48.sp
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "No appointments yet",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Add doctor visits, playdates, and important milestones to keep track of your baby's schedule.",
            fontSize = 16.sp,
            color = colors.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        BubbleButton(
            text = "Add First Appointment",
            onClick = onAddAppointment,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAppointmentDialog(
    onDismiss: () -> Unit,
    onAppointmentAdded: (Appointment) -> Unit
) {
    val colors = LocalBibbleColors.current
    
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(AppointmentType.OTHER) }
    var selectedDate by remember { mutableStateOf(Date()) }
    var isAllDay by remember { mutableStateOf(false) }
    var syncWithGoogle by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add Appointment",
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
                com.bibble.app.ui.components.BubbleTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Title",
                    placeholder = "Enter appointment title",
                    singleLine = true
                )
                
                // Type selection
                Text(
                    text = "Type",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppointmentType.values().take(4).forEach { type ->
                        FilterChip(
                            onClick = { selectedType = type },
                            label = { Text(type.displayName) },
                            selected = selectedType == type
                        )
                    }
                }
                
                // Notes input
                com.bibble.app.ui.components.BubbleTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Notes (optional)",
                    placeholder = "Add any additional notes...",
                    singleLine = false,
                    maxLines = 3
                )
                
                // All day toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "All Day",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface
                    )
                    
                    Switch(
                        checked = isAllDay,
                        onCheckedChange = { isAllDay = it }
                    )
                }
                
                // Google Calendar sync toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sync with Google Calendar",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface
                    )
                    
                    Switch(
                        checked = syncWithGoogle,
                        onCheckedChange = { syncWithGoogle = it }
                    )
                }
            }
        },
        confirmButton = {
            BubbleButton(
                text = "Add Appointment",
                onClick = {
                    val appointment = Appointment(
                        title = title,
                        notes = notes,
                        type = selectedType,
                        dateTime = selectedDate,
                        isAllDay = isAllDay,
                        isGoogleCalendarSynced = syncWithGoogle
                    )
                    onAppointmentAdded(appointment)
                },
                enabled = title.isNotBlank()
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

private fun getAppointmentIcon(type: AppointmentType): String {
    return when (type) {
        AppointmentType.DOCTOR -> "🩺"
        AppointmentType.PLAYDATE -> "👶"
        AppointmentType.MILESTONE -> "🎂"
        AppointmentType.VACCINATION -> "💉"
        AppointmentType.SLEEP -> "😴"
        AppointmentType.FEEDING -> "🍼"
        AppointmentType.OTHER -> "📅"
    }
}

private fun formatAppointmentTime(dateTime: Date): String {
    val formatter = SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault())
    return formatter.format(dateTime)
}