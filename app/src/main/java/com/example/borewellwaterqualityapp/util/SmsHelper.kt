package com.example.borewellwaterqualityapp.util

import android.content.Context
import android.os.Build
import android.telephony.SmsManager
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmsHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun sendAlertSms(phoneNumber: String, message: String) {
        if (phoneNumber.isBlank()) return
        
        try {
            val smsManager: SmsManager? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
            
            if (smsManager != null) {
                smsManager.sendTextMessage(phoneNumber, null, message, null, null)
                Log.d("SmsHelper", "SMS sent to $phoneNumber: $message")
            } else {
                Log.e("SmsHelper", "SmsManager is not available on this device")
            }
        } catch (e: Exception) {
            Log.e("SmsHelper", "Failed to send SMS to $phoneNumber", e)
        }
    }
}
