package com.example.borewellwaterqualityapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.borewellwaterqualityapp.data.repository.AlertRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AlertViewModel @Inject constructor(
    private val repository: AlertRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    // Reactive userId to handle login/logout without restarting the app
    @OptIn(ExperimentalCoroutinesApi::class)
    private val userIdFlow = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { 
            trySend(it.currentUser?.uid ?: "test_user") 
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), auth.currentUser?.uid ?: "test_user")

    @OptIn(ExperimentalCoroutinesApi::class)
    val alerts = userIdFlow.flatMapLatest { userId ->
        repository.getLocalAlerts(userId)
    }.asLiveData()

    init {
        syncRemoteAlerts()
    }

    private fun syncRemoteAlerts() {
        viewModelScope.launch {
            userIdFlow.collectLatest { userId ->
                repository.getRemoteAlerts(userId).collectLatest { alert ->
                    alert?.let {
                        repository.saveAlertLocally(it)
                    }
                }
            }
        }
    }

    fun markAsRead(alertId: String) {
        viewModelScope.launch {
            repository.markAsRead(alertId)
        }
    }

    fun clearAllAlerts() {
        viewModelScope.launch {
            repository.clearAlerts(userIdFlow.value)
        }
    }
}
