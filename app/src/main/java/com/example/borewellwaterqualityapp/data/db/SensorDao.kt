package com.example.borewellwaterqualityapp.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.borewellwaterqualityapp.data.models.SensorData
import kotlinx.coroutines.flow.Flow

@Dao
interface SensorDao {
    @Query("SELECT * FROM sensor_data ORDER BY timestamp DESC")
    fun getAllSensorData(): Flow<List<SensorData>>

    // Optimization for UI performance
    @Query("SELECT * FROM sensor_data ORDER BY timestamp DESC LIMIT 200")
    fun getRecentHistory(): Flow<List<SensorData>>

    @Query("SELECT * FROM sensor_data ORDER BY timestamp DESC LIMIT 1")
    fun getLatestSensorData(): Flow<SensorData?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSensorData(sensorData: SensorData)

    @Query("DELETE FROM sensor_data")
    suspend fun deleteAll(): Int
}
