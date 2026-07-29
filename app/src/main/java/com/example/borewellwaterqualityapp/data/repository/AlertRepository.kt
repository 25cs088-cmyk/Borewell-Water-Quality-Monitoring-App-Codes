package com.example.borewellwaterqualityapp.data.repository

import android.util.Log
import com.example.borewellwaterqualityapp.data.db.AlertDao
import com.example.borewellwaterqualityapp.data.models.AlertNotification
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlertRepository @Inject constructor(
    private val alertDao: AlertDao,
    private val firebaseDatabase: FirebaseDatabase
) {
    private val alertsRef = firebaseDatabase.getReference("alerts")

    fun getLocalAlerts(userId: String): Flow<List<AlertNotification>> = alertDao.getAlerts(userId)

    fun getRemoteAlerts(userId: String): Flow<AlertNotification?> = callbackFlow {
        if (userId.isEmpty() || userId == "test_user") {
            close()
            return@callbackFlow
        }
        
        val query = alertsRef.child(userId).orderByChild("timestamp").limitToLast(1)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val latest = snapshot.children.lastOrNull()?.getValue(AlertNotification::class.java)
                latest?.let { trySend(it) }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("AlertRepository", "Firebase sync failed: ${error.message}")
            }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }

    suspend fun saveAlertLocally(alert: AlertNotification) {
        if (alert.id.isBlank()) return
        val existing = alertDao.getAlertById(alert.id)
        if (existing == null) {
            alertDao.insertAlert(alert)
        }
    }

    suspend fun triggerNewAlert(alert: AlertNotification) {
        // Use a strictly unique ID for every alert to prevent collisions on the page
        val finalId = if (alert.id.isBlank()) {
            UUID.randomUUID().toString()
        } else {
            alert.id
        }

        val finalAlert = alert.copy(id = finalId)

        // 1. Instant local persistence
        try {
            alertDao.insertAlert(finalAlert)
            Log.d("AlertRepository", "Alert saved to Room: ${finalAlert.id}")
        } catch (e: Exception) {
            Log.e("AlertRepository", "Failed to save alert locally", e)
        }
        
        // 2. Background Firebase Sync
        if (finalAlert.userId.isNotEmpty() && finalAlert.userId != "test_user") {
            alertsRef.child(finalAlert.userId).child(finalAlert.id).setValue(finalAlert)
        }
    }

    suspend fun markAsRead(alertId: String) {
        alertDao.markAsRead(alertId)
    }

    suspend fun clearAlerts(userId: String) {
        alertDao.deleteAlerts(userId)
    }
}
