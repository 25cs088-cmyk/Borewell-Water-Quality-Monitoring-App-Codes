package com.example.borewellwaterqualityapp

import android.app.Application
import com.example.borewellwaterqualityapp.util.AiEngine
import com.example.borewellwaterqualityapp.util.PreferenceManager
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class BorewellApplication : Application() {

    @Inject
    lateinit var preferenceManager: PreferenceManager

    override fun onCreate() {
        super.onCreate()
        
        // Initialize Firebase
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        // Apply saved settings (Theme, Language)
        preferenceManager.applySettings()

        // Initialize AI Engine
        MainScope().launch {
            AiEngine.initialize(this@BorewellApplication)
        }
    }
}
