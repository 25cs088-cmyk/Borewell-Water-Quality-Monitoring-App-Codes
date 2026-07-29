package com.example.borewellwaterqualityapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.borewellwaterqualityapp.data.models.UserProfile
import com.example.borewellwaterqualityapp.data.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: UserRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val userId = auth.currentUser?.uid ?: ""

    val userProfile = repository.getLocalUserProfile(userId).asLiveData()

    init {
        if (userId.isNotEmpty()) {
            syncRemoteProfile()
        }
    }

    private fun syncRemoteProfile() {
        viewModelScope.launch {
            repository.getRemoteUserProfile(userId).collectLatest { profile ->
                profile?.let {
                    repository.saveUserProfile(it)
                }
            }
        }
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveUserProfile(profile)
            repository.updateRemoteUserProfile(profile)
        }
    }

    fun signOut() {
        auth.signOut()
    }
}
