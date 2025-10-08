package com.bibble.app.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.bibble.app.data.models.Baby
import com.bibble.app.data.models.Post
import com.bibble.app.data.models.Appointment
import com.bibble.app.data.models.Story

@Database(
    entities = [Baby::class, Post::class, Appointment::class, Story::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class BabyDatabase : RoomDatabase() {
    
    abstract fun babyDao(): BabyDao
    abstract fun postDao(): PostDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun storyDao(): StoryDao
    
    companion object {
        @Volatile
        private var INSTANCE: BabyDatabase? = null
        
        fun getDatabase(context: Context): BabyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BabyDatabase::class.java,
                    "baby_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}