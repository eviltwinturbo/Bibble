package com.bibble.app.data.repository

import com.bibble.app.data.database.AppointmentDao
import com.bibble.app.data.models.Appointment
import kotlinx.coroutines.flow.Flow
import java.util.Date
import javax.inject.Inject

class AppointmentRepositoryImpl @Inject constructor(
    private val appointmentDao: AppointmentDao
) : AppointmentRepository {
    
    override fun getAppointmentsByBabyId(babyId: String): Flow<List<Appointment>> {
        return appointmentDao.getAppointmentsByBabyId(babyId)
    }
    
    override fun getUpcomingAppointments(babyId: String, startDate: Date): Flow<List<Appointment>> {
        return appointmentDao.getUpcomingAppointments(babyId, startDate)
    }
    
    override suspend fun getAppointmentById(babyId: String, appointmentId: String): Appointment? {
        return appointmentDao.getAppointmentById(babyId, appointmentId)
    }
    
    override suspend fun addAppointment(appointment: Appointment) {
        appointmentDao.insertAppointment(appointment)
    }
    
    override suspend fun updateAppointment(appointment: Appointment) {
        appointmentDao.updateAppointment(appointment)
    }
    
    override suspend fun deleteAppointment(appointment: Appointment) {
        appointmentDao.deleteAppointment(appointment)
    }
    
    override suspend fun deleteAllAppointmentsForBaby(babyId: String) {
        appointmentDao.deleteAllAppointmentsForBaby(babyId)
    }
}