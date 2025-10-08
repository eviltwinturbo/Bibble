package com.bibble.app.data.database

import androidx.room.TypeConverter
import com.bibble.app.data.models.AppTheme
import com.bibble.app.data.models.Gender
import com.bibble.app.data.models.MediaType
import com.bibble.app.data.models.AppointmentType
import com.bibble.app.data.models.VoiceStyle
import java.util.Date

class Converters {
    
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }
    
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
    
    @TypeConverter
    fun fromAppTheme(theme: AppTheme): String {
        return theme.name
    }
    
    @TypeConverter
    fun toAppTheme(theme: String): AppTheme {
        return AppTheme.valueOf(theme)
    }
    
    @TypeConverter
    fun fromGender(gender: Gender?): String? {
        return gender?.name
    }
    
    @TypeConverter
    fun toGender(gender: String?): Gender? {
        return gender?.let { Gender.valueOf(it) }
    }
    
    @TypeConverter
    fun fromMediaType(mediaType: MediaType): String {
        return mediaType.name
    }
    
    @TypeConverter
    fun toMediaType(mediaType: String): MediaType {
        return MediaType.valueOf(mediaType)
    }
    
    @TypeConverter
    fun fromAppointmentType(type: AppointmentType): String {
        return type.name
    }
    
    @TypeConverter
    fun toAppointmentType(type: String): AppointmentType {
        return AppointmentType.valueOf(type)
    }
    
    @TypeConverter
    fun fromVoiceStyle(style: VoiceStyle): String {
        return style.name
    }
    
    @TypeConverter
    fun toVoiceStyle(style: String): VoiceStyle {
        return VoiceStyle.valueOf(style)
    }
    
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return value.joinToString(",")
    }
    
    @TypeConverter
    fun toStringList(value: String): List<String> {
        return if (value.isEmpty()) emptyList() else value.split(",")
    }
}