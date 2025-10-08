package com.bibble.app.data.repository

import com.bibble.app.data.database.AppointmentDao
import com.bibble.app.data.models.Appointment
import kotlinx.coroutines.flow.Flow
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppointmentRepository @Inject constructor(
    private val appointmentDao: AppointmentDao
) {
    
    fun getAppointmentsByBabyId(babyId: String): Flow<List<Appointment>> {
        return appointmentDao.getAppointmentsByBabyId(babyId)
    }
    
    fun getUpcomingAppointments(babyId: String, startDate: Date): Flow<List<Appointment>> {
        return appointmentDao.getUpcomingAppointments(babyId, startDate)
    }
    
    suspend fun getAppointmentById(babyId: String, appointmentId: String): Appointment? {
        return appointmentDao.getAppointmentById(babyId, appointmentId)
    }
    
    suspend fun addAppointment(appointment: Appointment) {
        appointmentDao.insertAppointment(appointment)
    }
    
    suspend fun updateAppointment(appointment: Appointment) {
        appointmentDao.updateAppointment(appointment)
    }
    
    suspend fun deleteAppointment(appointment: Appointment) {
        appointmentDao.deleteAppointment(appointment)
    }
    
    suspend fun deleteAllAppointmentsForBaby(babyId: String) {
        appointmentDao.deleteAllAppointmentsForBaby(babyId)
    }
}