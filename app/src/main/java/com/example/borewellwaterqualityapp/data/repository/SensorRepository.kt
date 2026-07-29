package com.example.borewellwaterqualityapp.data.repository

import android.util.Log
import com.example.borewellwaterqualityapp.data.db.SensorDao
import com.example.borewellwaterqualityapp.data.models.SensorData
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SensorRepository @Inject constructor(
    private val sensorDao: SensorDao,
    private val firebaseDatabase: FirebaseDatabase
) {
    private val sensorRef = firebaseDatabase.getReference("sensor_readings")

    // Optimized: Only fetch recent history for UI performance
    fun getAllLocalSensorData(): Flow<List<SensorData>> = sensorDao.getRecentHistory()

    fun getLatestLocalSensorData(): Flow<SensorData?> = sensorDao.getLatestSensorData()

    fun getRemoteSensorData(): Flow<SensorData?> = callbackFlow {
        val query = sensorRef.limitToLast(1)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val data = snapshot.children.firstOrNull()?.getValue(SensorData::class.java)
                trySend(data)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("SensorRepository", "Firebase Error: ${error.message}")
                trySend(null)
            }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }

    suspend fun saveSensorData(data: SensorData) {
        sensorDao.insertSensorData(data)
    }
}
