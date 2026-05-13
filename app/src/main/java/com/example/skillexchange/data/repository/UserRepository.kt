package com.example.skillexchange.data.repository

import com.example.skillexchange.data.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository(private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()) {

    private val usersCollection = firestore.collection("users")

    suspend fun getUser(userId: String): User? {
        return usersCollection.document(userId).get().await().toObject(User::class.java)
    }

    suspend fun saveUser(user: User) {
        usersCollection.document(user.id).set(user).await()
    }

    suspend fun updatePointsAndTrust(userId: String, pointsDelta: Int, trustDelta: Int) {
        val user = getUser(userId) ?: return
        val updatedUser = user.copy(
            skillPoints = user.skillPoints + pointsDelta,
            trustScore = user.trustScore + trustDelta
        )
        saveUser(updatedUser)
    }
}
