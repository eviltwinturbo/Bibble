package com.bibble.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibble.app.data.models.Appointment
import com.bibble.app.data.models.Baby
import com.bibble.app.data.repository.AppointmentRepository
import com.bibble.app.data.repository.BabyRepository
import com.bibble.app.services.GoogleCalendarService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

class AppointmentsViewModel(
    private val appointmentRepository: AppointmentRepository,
    private val babyRepository: BabyRepository,
    private val googleCalendarService: GoogleCalendarService
) : ViewModel() {
    
    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
    val appointments: StateFlow<List<Appointment>> = _appointments.asStateFlow()
    
    private val _upcomingAppointments = MutableStateFlow<List<Appointment>>(emptyList())
    val upcomingAppointments: StateFlow<List<Appointment>> = _upcomingAppointments.asStateFlow()
    
    private val _currentBaby = MutableStateFlow<Baby?>(null)
    val currentBaby: StateFlow<Baby?> = _currentBaby.asStateFlow()
    
    init {
        loadCurrentBaby()
    }
    
    private fun loadCurrentBaby() {
        viewModelScope.launch {
            babyRepository.getCurrentBaby().collect { baby ->
                _currentBaby.value = baby
                if (baby != null) {
                    loadAppointments(baby.id)
                    loadUpcomingAppointments(baby.id)
                }
            }
        }
    }
    
    private fun loadAppointments(babyId: String) {
        viewModelScope.launch {
            appointmentRepository.getAppointmentsByBabyId(babyId).collect { appointments ->
                _appointments.value = appointments.sortedBy { it.dateTime }
            }
        }
    }
    
    private fun loadUpcomingAppointments(babyId: String) {
        viewModelScope.launch {
            val now = Date()
            appointmentRepository.getUpcomingAppointments(babyId, now).collect { appointments ->
                _upcomingAppointments.value = appointments.take(3) // Show only next 3
            }
        }
    }
    
    fun addAppointment(appointment: Appointment) {
        viewModelScope.launch {
            val currentBaby = _currentBaby.value
            if (currentBaby != null) {
                val newAppointment = appointment.copy(babyId = currentBaby.id)
                
                // Save to local database
                appointmentRepository.addAppointment(newAppointment)
                
                // Sync with Google Calendar if enabled
                if (newAppointment.isGoogleCalendarSynced) {
                    try {
                        val googleEventId = googleCalendarService.createEvent(newAppointment)
                        val syncedAppointment = newAppointment.copy(googleCalendarEventId = googleEventId)
                        appointmentRepository.updateAppointment(syncedAppointment)
                    } catch (e: Exception) {
                        // Handle Google Calendar sync error
                        // Could show a toast or notification to user
                    }
                }
            }
        }
    }
    
    fun updateAppointment(appointment: Appointment) {
        viewModelScope.launch {
            // Update local database
            appointmentRepository.updateAppointment(appointment)
            
            // Update Google Calendar if synced
            if (appointment.isGoogleCalendarSynced && !appointment.googleCalendarEventId.isNullOrBlank()) {
                try {
                    googleCalendarService.updateEvent(appointment)
                } catch (e: Exception) {
                    // Handle Google Calendar sync error
                }
            }
        }
    }
    
    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch {
            // Delete from Google Calendar if synced
            if (appointment.isGoogleCalendarSynced && !appointment.googleCalendarEventId.isNullOrBlank()) {
                try {
                    googleCalendarService.deleteEvent(appointment.googleCalendarEventId!!)
                } catch (e: Exception) {
                    // Handle Google Calendar sync error
                }
            }
            
            // Delete from local database
            appointmentRepository.deleteAppointment(appointment)
        }
    }
    
    fun syncWithGoogleCalendar() {
        viewModelScope.launch {
            try {
                googleCalendarService.authenticate()
                // Refresh appointments to show sync status
                _currentBaby.value?.let { baby ->
                    loadAppointments(baby.id)
                }
            } catch (e: Exception) {
                // Handle authentication error
            }
        }
    }
    
    fun getAppointmentsByType(type: com.bibble.app.data.models.AppointmentType) {
        viewModelScope.launch {
            val currentBaby = _currentBaby.value
            if (currentBaby != null) {
                // Filter appointments by type
                val allAppointments = _appointments.value
                _appointments.value = allAppointments.filter { it.type == type }
            }
        }
    }
    
    fun clearFilters() {
        viewModelScope.launch {
            _currentBaby.value?.let { baby ->
                loadAppointments(baby.id)
            }
        }
    }
}