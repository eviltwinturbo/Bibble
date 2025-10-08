package com.bibble.app.data.database

import androidx.room.*
import com.bibble.app.data.models.Appointment
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface AppointmentDao {
    
    @Query("SELECT * FROM appointment WHERE babyId = :babyId ORDER BY dateTime ASC")
    fun getAppointmentsByBabyId(babyId: String): Flow<List<Appointment>>
    
    @Query("SELECT * FROM appointment WHERE babyId = :babyId AND dateTime >= :startDate ORDER BY dateTime ASC")
    fun getUpcomingAppointments(babyId: String, startDate: Date): Flow<List<Appointment>>
    
    @Query("SELECT * FROM appointment WHERE babyId = :babyId AND id = :appointmentId")
    suspend fun getAppointmentById(babyId: String, appointmentId: String): Appointment?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: Appointment)
    
    @Update
    suspend fun updateAppointment(appointment: Appointment)
    
    @Delete
    suspend fun deleteAppointment(appointment: Appointment)
    
    @Query("DELETE FROM appointment WHERE babyId = :babyId")
    suspend fun deleteAllAppointmentsForBaby(babyId: String)
}