package com.example.borewellwaterqualityapp.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.borewellwaterqualityapp.data.models.AlertNotification
import kotlinx.coroutines.flow.Flow

@Dao
interface AlertDao {
    @Query("SELECT * FROM alerts WHERE userId = :userId ORDER BY timestamp DESC LIMIT 50")
    fun getAlerts(userId: String): Flow<List<AlertNotification>>

    @Query("SELECT * FROM alerts WHERE id = :id LIMIT 1")
    suspend fun getAlertById(id: String): AlertNotification?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertNotification)

    @Query("UPDATE alerts SET isRead = 1 WHERE id = :alertId")
    suspend fun markAsRead(alertId: String)

    @Query("DELETE FROM alerts WHERE userId = :userId")
    suspend fun deleteAlerts(userId: String)

    @Query("DELETE FROM alerts")
    suspend fun deleteAllAlerts()
    
    @Query("SELECT COUNT(*) FROM alerts")
    suspend fun getAlertCount(): Int
}
