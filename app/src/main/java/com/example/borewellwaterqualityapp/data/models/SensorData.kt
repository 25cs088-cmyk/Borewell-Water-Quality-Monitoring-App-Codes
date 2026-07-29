package com.example.borewellwaterqualityapp.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sensor_data")
data class SensorData(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String = "",
    val pH: Double = 0.0,
    val turbidity: Double = 0.0,
    val tds: Double = 0.0,
    val orp: Double = 0.0,
    val biosensor: Double = 0.0,
    val lead: Double = 0.0,
    val arsenic: Double = 0.0,
    val mercury: Double = 0.0,
    val copper: Double = 0.0,
    val iron: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val wifiConnected: Boolean = true
) {
    // Required empty constructor for Firebase
    constructor() : this(0, "", 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, System.currentTimeMillis(), true)
}

object WHOLimits {
    const val PH_MIN = 6.5
    const val PH_MAX = 8.5
    const val TURBIDITY_MAX = 5.0
    const val TDS_MAX = 1000.0 // Aligned with UI and common WHO acceptability standards
    const val BIOSENSOR_MAX = 1.0
    const val LEAD_MAX = 0.01
    const val ARSENIC_MAX = 0.01
    const val MERCURY_MAX = 0.001
    const val COPPER_MAX = 2.0
    const val IRON_MAX = 0.3
    const val ORP_MIN = 200.0
}
