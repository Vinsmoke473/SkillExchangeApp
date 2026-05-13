package com.example.skillexchange.data.repository

import com.example.skillexchange.data.model.SwapRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class SwapRequestRepository(private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()) {

    private val swapRequestsCollection = firestore.collection("swap_requests")

    fun getSwapRequestsForPost(postId: String): Flow<List<SwapRequest>> = callbackFlow {
        val subscription = swapRequestsCollection
            .whereEqualTo("postId", postId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val requests = snapshot?.toObjects(SwapRequest::class.java) ?: emptyList()
                trySend(requests)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun createSwapRequest(request: SwapRequest) {
        val docRef = swapRequestsCollection.document()
        val requestWithId = request.copy(id = docRef.id)
        docRef.set(requestWithId).await()
    }

    suspend fun updateSwapRequestStatus(requestId: String, status: String) {
        swapRequestsCollection.document(requestId).update("status", status).await()
    }

    suspend fun confirmSwap(requestId: String, isRequester: Boolean) {
        val field = if (isRequester) "requesterConfirmed" else "providerConfirmed"
        swapRequestsCollection.document(requestId).update(field, true).await()
    }
}
