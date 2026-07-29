package com.example.borewellwaterqualityapp.data.repository

import com.example.borewellwaterqualityapp.data.db.UserProfileDao
import com.example.borewellwaterqualityapp.data.models.UserProfile
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userProfileDao: UserProfileDao,
    private val firebaseDatabase: FirebaseDatabase
) {
    private val usersRef = firebaseDatabase.getReference("users")

    fun getLocalUserProfile(userId: String): Flow<UserProfile?> = userProfileDao.getUserProfile(userId)

    fun getRemoteUserProfile(userId: String): Flow<UserProfile?> = callbackFlow {
        val userRef = usersRef.child(userId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val profile = snapshot.getValue(UserProfile::class.java)
                trySend(profile)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        userRef.addValueEventListener(listener)
        awaitClose { userRef.removeEventListener(listener) }
    }

    suspend fun saveUserProfile(userProfile: UserProfile) {
        userProfileDao.insertUserProfile(userProfile)
        // Also save to remote if needed, but usually we sync remote -> local
    }

    suspend fun updateRemoteUserProfile(userProfile: UserProfile) {
        usersRef.child(userProfile.userId).setValue(userProfile)
    }
}
