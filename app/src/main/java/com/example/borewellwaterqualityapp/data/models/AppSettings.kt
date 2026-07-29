package com.example.borewellwaterqualityapp.data.models

data class AppSettings(
    val userId: String = "",
    val darkMode: Boolean = false,
    val soundAlerts: Boolean = true,
    val vibrationAlerts: Boolean = true,
    val language: String = "en",
    val autoRefreshInterval: Long = 5000L
)
