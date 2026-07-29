package com.example.borewellwaterqualityapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.borewellwaterqualityapp.util.PreferenceManager
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    val preferenceManager: PreferenceManager
) : ViewModel() {

    fun toggleDarkMode(enabled: Boolean) {
        preferenceManager.isDarkMode = enabled
        preferenceManager.applySettings()
    }

    fun toggleSound(enabled: Boolean) {
        preferenceManager.soundEnabled = enabled
    }

    fun toggleVibration(enabled: Boolean) {
        preferenceManager.vibrationEnabled = enabled
    }

    fun setLanguage(lang: String) {
        preferenceManager.language = lang
        preferenceManager.applySettings()
    }

    fun signOut() {
        auth.signOut()
    }
}
