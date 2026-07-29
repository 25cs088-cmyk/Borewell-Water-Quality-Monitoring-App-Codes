package com.example.borewellwaterqualityapp.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey
    val userId: String = "",
    val username: String = "",
    val ownerName: String = "",
    val email: String = "",
    val contactNumber: String = "",
    val alternateContactNumber: String = "",
    val borewellType: String = "",
    val motorHp: String = "",
    val boreholeDepth: Double? = null,
    val installationDate: String? = null,
    val lastCalibrationDate: String? = null,
    val location: String? = null,
    val profilePhotoUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    // Required empty constructor for Firebase
    constructor() : this("")
}
