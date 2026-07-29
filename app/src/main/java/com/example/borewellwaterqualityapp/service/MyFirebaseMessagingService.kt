package com.example.borewellwaterqualityapp.service

import android.util.Log
import com.example.borewellwaterqualityapp.data.models.AlertNotification
import com.example.borewellwaterqualityapp.data.repository.AlertRepository
import com.example.borewellwaterqualityapp.util.NotificationHelper
import com.example.borewellwaterqualityapp.util.PreferenceManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var notificationHelper: NotificationHelper
    
    @Inject
    lateinit var alertRepository: AlertRepository

    @Inject
    lateinit var preferenceManager: PreferenceManager

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    // 10 minutes cooldown in milliseconds
    private val ALERT_COOLDOWN = 600000L 

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val currentTime = System.currentTimeMillis()
        val lastTime = preferenceManager.lastAlertTimestamp
        
        // Only process the alert if the 10-minute cooldown has passed
        if (currentTime - lastTime < ALERT_COOLDOWN) {
            Log.d("FCM", "Alert suppressed due to cooldown logic.")
            return
        }

        val title = remoteMessage.notification?.title ?: remoteMessage.data["title"] ?: "Water Quality Alert"
        val message = remoteMessage.notification?.body ?: remoteMessage.data["message"] ?: "Urgent update on water status"
        val riskLevel = remoteMessage.data["riskLevel"] ?: "WARNING"

        Log.d("FCM", "Message Received: $title - $message")

        // Update timestamp to start new cooldown
        preferenceManager.lastAlertTimestamp = currentTime

        // 1. Show the notification (with Automatic Voice Alert support)
        notificationHelper.sendAlert(title, message)

        // 2. Save the alert to local database
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "test_user"
        val alertId = remoteMessage.messageId ?: "fcm_${System.currentTimeMillis()}"
        
        val alert = AlertNotification(
            id = alertId,
            userId = userId,
            title = title,
            message = message,
            riskLevel = riskLevel,
            timestamp = currentTime
        )

        scope.launch {
            try {
                alertRepository.saveAlertLocally(alert)
                Log.d("FCM", "Alert saved to local database")
            } catch (e: Exception) {
                Log.e("FCM", "Failed to save remote alert", e)
            }
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "New Token: $token")
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }
}
