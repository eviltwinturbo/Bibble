package com.bibble.app.data.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class Appointment(
    val id: String = "",
    val babyId: String = "",
    val title: String = "",
    val notes: String = "",
    val type: AppointmentType = AppointmentType.OTHER,
    val dateTime: Date = Date(),
    val isAllDay: Boolean = false,
    val isGoogleCalendarSynced: Boolean = false,
    val googleCalendarEventId: String? = null,
    val reminderMinutes: Int = 15, // minutes before appointment
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) : Parcelable

enum class AppointmentType(val displayName: String, val icon: String) {
    DOCTOR("Doctor Visit", "stethoscope"),
    PLAYDATE("Playdate", "child"),
    MILESTONE("Milestone", "cake"),
    VACCINATION("Vaccination", "syringe"),
    SLEEP("Sleep", "bed"),
    FEEDING("Feeding", "bottle"),
    OTHER("Other", "calendar")
}