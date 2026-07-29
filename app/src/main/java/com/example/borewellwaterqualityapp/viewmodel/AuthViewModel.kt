package com.example.borewellwaterqualityapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.borewellwaterqualityapp.data.models.UserProfile
import com.example.borewellwaterqualityapp.data.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _user = MutableLiveData<FirebaseUser?>()
    val user: LiveData<FirebaseUser?> = _user

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    init {
        _user.value = auth.currentUser
    }

    fun signIn(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _error.value = "Credentials cannot be empty"
            return
        }
        _loading.value = true
        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                _loading.value = false
                if (task.isSuccessful) {
                    _user.value = auth.currentUser
                } else {
                    val exception = task.exception
                    when (exception) {
                        is FirebaseAuthInvalidUserException -> {
                            _error.value = "User not found. Please Sign Up instead."
                        }
                        is FirebaseAuthInvalidCredentialsException -> {
                            _error.value = "Password is incorrect."
                        }
                        else -> {
                            _error.value = exception?.message ?: "Authentication failed"
                        }
                    }
                }
            }
    }

    fun signUp(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _error.value = "Credentials cannot be empty"
            return
        }
        _loading.value = true
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser
                    if (firebaseUser != null) {
                        createInitialProfile(firebaseUser)
                    } else {
                        _loading.value = false
                        _user.value = null
                    }
                } else {
                    _loading.value = false
                    _error.value = task.exception?.message ?: "Registration failed"
                }
            }
    }

    private fun createInitialProfile(user: FirebaseUser) {
        viewModelScope.launch {
            try {
                val profile = UserProfile(
                    userId = user.uid,
                    email = user.email ?: "",
                    username = user.email?.substringBefore("@") ?: "User"
                )
                userRepository.saveUserProfile(profile)
                userRepository.updateRemoteUserProfile(profile)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _loading.value = false
                _user.value = user
            }
        }
    }
}
