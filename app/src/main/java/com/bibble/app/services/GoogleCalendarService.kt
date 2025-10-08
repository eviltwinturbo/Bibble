package com.bibble.app.services

import android.content.Context
import com.bibble.app.data.models.Appointment
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.util.DateTime
import com.google.api.services.calendar.Calendar
import com.google.api.services.calendar.model.Event
import com.google.api.services.calendar.model.EventDateTime
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleCalendarService @Inject constructor(
    private val context: Context
) {
    
    private var calendarService: Calendar? = null
    private var credential: GoogleAccountCredential? = null
    
    fun authenticate() {
        credential = GoogleAccountCredential.usingOAuth2(
            context,
            listOf("https://www.googleapis.com/auth/calendar")
        )
        
        calendarService = Calendar.Builder(
            com.google.api.client.http.javanet.NetHttpTransport(),
            com.google.api.client.json.gson.GsonFactory(),
            credential
        )
            .setApplicationName("Bibble")
            .build()
    }
    
    fun createEvent(appointment: Appointment): String {
        val calendarService = this.calendarService ?: throw IllegalStateException("Calendar service not initialized")
        
        val event = Event().apply {
            summary = appointment.title
            description = appointment.notes
            
            if (appointment.isAllDay) {
                val date = DateTime(appointment.dateTime)
                start = EventDateTime().setDate(date)
                end = EventDateTime().setDate(date)
            } else {
                val dateTime = DateTime(appointment.dateTime)
                start = EventDateTime().setDateTime(dateTime)
                
                // Set end time to 1 hour after start time (default duration)
                val endTime = Date(appointment.dateTime.time + 60 * 60 * 1000)
                end = EventDateTime().setDateTime(DateTime(endTime))
            }
            
            // Add reminder
            if (appointment.reminderMinutes > 0) {
                reminders = Event.Reminders().apply {
                    useDefault = false
                    overrides = listOf(
                        Event.Reminder().apply {
                            method = "popup"
                            minutes = appointment.reminderMinutes
                        }
                    )
                }
            }
        }
        
        val createdEvent = calendarService.events()
            .insert("primary", event)
            .execute()
        
        return createdEvent.id
    }
    
    fun updateEvent(appointment: Appointment) {
        val calendarService = this.calendarService ?: throw IllegalStateException("Calendar service not initialized")
        val eventId = appointment.googleCalendarEventId ?: throw IllegalArgumentException("Event ID is null")
        
        val event = Event().apply {
            summary = appointment.title
            description = appointment.notes
            
            if (appointment.isAllDay) {
                val date = DateTime(appointment.dateTime)
                start = EventDateTime().setDate(date)
                end = EventDateTime().setDate(date)
            } else {
                val dateTime = DateTime(appointment.dateTime)
                start = EventDateTime().setDateTime(dateTime)
                
                // Set end time to 1 hour after start time (default duration)
                val endTime = Date(appointment.dateTime.time + 60 * 60 * 1000)
                end = EventDateTime().setDateTime(DateTime(endTime))
            }
            
            // Add reminder
            if (appointment.reminderMinutes > 0) {
                reminders = Event.Reminders().apply {
                    useDefault = false
                    overrides = listOf(
                        Event.Reminder().apply {
                            method = "popup"
                            minutes = appointment.reminderMinutes
                        }
                    )
                }
            }
        }
        
        calendarService.events()
            .update("primary", eventId, event)
            .execute()
    }
    
    fun deleteEvent(eventId: String) {
        val calendarService = this.calendarService ?: throw IllegalStateException("Calendar service not initialized")
        
        calendarService.events()
            .delete("primary", eventId)
            .execute()
    }
    
    fun isAuthenticated(): Boolean {
        return calendarService != null && credential?.selectedAccountName != null
    }
    
    fun getAccountName(): String? {
        return credential?.selectedAccountName
    }
    
    fun setAccountName(accountName: String) {
        credential?.selectedAccountName = accountName
    }
}