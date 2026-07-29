package com.example.borewellwaterqualityapp.data.models

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "alerts",
    indices = [Index(value = ["userId", "timestamp"])]
)
data class AlertNotification(
    @PrimaryKey
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val riskLevel: String = "",
    val affectedParameter: String = "",
    val parameterValue: Double = 0.0,
    val whoLimit: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val isSentViaSMS: Boolean = false
) {
    // Required empty constructor for Firebase
    constructor() : this("")
}
