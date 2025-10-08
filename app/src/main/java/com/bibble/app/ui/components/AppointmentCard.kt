package com.bibble.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibble.app.data.models.Appointment
import com.bibble.app.data.models.AppointmentType
import com.bibble.app.ui.theme.LocalBibbleColors
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AppointmentCard(
    appointment: Appointment,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBibbleColors.current
    
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header with type and actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Type and title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Type icon
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(getTypeColor(appointment.type).copy(alpha = 0.1f)),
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
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        
                        Text(
                            text = appointment.type.displayName,
                            fontSize = 12.sp,
                            color = colors.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
                
                // Action buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Google Calendar sync indicator
                    if (appointment.isGoogleCalendarSynced) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Synced with Google Calendar",
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    
                    // Edit button
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = colors.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    
                    // Delete button
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = colors.error.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Date and time
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "Date and Time",
                    tint = colors.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = formatAppointmentDateTime(appointment),
                    fontSize = 14.sp,
                    color = colors.onSurface.copy(alpha = 0.8f)
                )
                
                if (appointment.isAllDay) {
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.primary.copy(alpha = 0.1f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "All Day",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.primary
                        )
                    }
                }
            }
            
            // Notes
            if (appointment.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = appointment.notes,
                    fontSize = 14.sp,
                    color = colors.onSurface.copy(alpha = 0.7f),
                    lineHeight = 20.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            // Reminder info
            if (appointment.reminderMinutes > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Reminder",
                        tint = colors.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = "Reminder ${appointment.reminderMinutes} minutes before",
                        fontSize = 12.sp,
                        color = colors.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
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

private fun getTypeColor(type: AppointmentType): Color {
    return when (type) {
        AppointmentType.DOCTOR -> Color(0xFFE91E63) // Pink
        AppointmentType.PLAYDATE -> Color(0xFF2196F3) // Blue
        AppointmentType.MILESTONE -> Color(0xFFFF9800) // Orange
        AppointmentType.VACCINATION -> Color(0xFF4CAF50) // Green
        AppointmentType.SLEEP -> Color(0xFF9C27B0) // Purple
        AppointmentType.FEEDING -> Color(0xFFFFC107) // Amber
        AppointmentType.OTHER -> Color(0xFF607D8B) // Blue Grey
    }
}

private fun formatAppointmentDateTime(appointment: Appointment): String {
    return if (appointment.isAllDay) {
        val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        formatter.format(appointment.dateTime)
    } else {
        val formatter = SimpleDateFormat("MMM dd, yyyy 'at' h:mm a", Locale.getDefault())
        formatter.format(appointment.dateTime)
    }
}