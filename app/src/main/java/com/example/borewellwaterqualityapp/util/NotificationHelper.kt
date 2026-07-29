package com.example.borewellwaterqualityapp.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.borewellwaterqualityapp.R
import com.example.borewellwaterqualityapp.ui.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    // Atomic counter ensures each stimulation gets a UNIQUE ID so they STACK
    private val notificationIdCounter = AtomicInteger(50000)
    
    private val GROUP_KEY = "com.example.borewell.STIMULATOR_NOTIFICATIONS"
    private val CHANNEL_ID = "borewell_sentinel_alerts_final_v1"

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Borewell Sentinel Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical alerts and simulation notifications"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 250, 500)
                setBypassDnd(true)
                enableLights(true)
                lightColor = Color.RED
                setShowBadge(true)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun sendAlert(title: String, message: String) {
        val notificationId = notificationIdCounter.incrementAndGet()
        val timestamp = System.currentTimeMillis()

        // Use SINGLE_TOP and CLEAR_TOP for seamless multiple navigations
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to", "alerts")
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context, notificationId, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_alerts)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setSound(soundUri)
            .setVibrate(longArrayOf(0, 500, 250, 500))
            .setGroup(GROUP_KEY)
            .setWhen(timestamp)
            .setShowWhen(true) 
            .setOnlyAlertOnce(false) 
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_ALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        val summaryBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_alerts)
            .setStyle(NotificationCompat.InboxStyle()
                .setSummaryText("System Safety History"))
            .setGroup(GROUP_KEY)
            .setGroupSummary(true)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setAutoCancel(true)

        try {
            notificationManager.notify(notificationId, builder.build())
            notificationManager.notify(0, summaryBuilder.build())
        } catch (e: Exception) {
            Log.e("NotificationHelper", "Failed to post stacked notification", e)
        }
    }
}
