package com.example.borewellwaterqualityapp.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.borewellwaterqualityapp.data.models.AlertNotification
import com.example.borewellwaterqualityapp.data.models.SensorData
import com.example.borewellwaterqualityapp.data.models.UserProfile

@Database(
    entities = [SensorData::class, UserProfile::class, AlertNotification::class],
    version = 10,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sensorDao(): SensorDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun alertDao(): AlertDao
}
