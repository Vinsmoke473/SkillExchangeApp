package com.example.skillexchange.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillexchange.data.model.Post
import com.example.skillexchange.data.model.SwapRequest
import com.example.skillexchange.data.repository.PostRepository
import com.example.skillexchange.data.repository.SwapRequestRepository
import com.example.skillexchange.data.repository.UserRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class SwapViewModel(
    private val swapRepository: SwapRequestRepository = SwapRequestRepository(),
    private val userRepository: UserRepository = UserRepository(),
    private val postRepository: PostRepository = PostRepository(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ViewModel() {

    private val _swapRequests = MutableStateFlow<List<SwapRequest>>(emptyList())
    val swapRequests: StateFlow<List<SwapRequest>> = _swapRequests

    fun loadSwapRequests(postId: String) {
        viewModelScope.launch {
            swapRepository.getSwapRequestsForPost(postId).collect {
                _swapRequests.value = it
            }
        }
    }

    fun initiateSwap(post: Post, requesterId: String, requesterName: String, offeredSkill: String, message: String) {
        viewModelScope.launch {
            val request = SwapRequest(
                postId = post.id,
                requesterId = requesterId,
                requesterName = requesterName,
                providerId = post.userId,
                providerName = post.userName,
                offeredSkill = offeredSkill,
                message = message
            )
            swapRepository.createSwapRequest(request)
        }
    }

    fun confirmSwap(request: SwapRequest, isRequester: Boolean) {
        viewModelScope.launch {
            // 1. Mark this user's confirmation in Firestore
            swapRepository.confirmSwap(request.id, isRequester)
            
            // 2. Fetch the LATEST version of the request from Firestore to check the OTHER party
            val latestRequestDoc = firestore.collection("swap_requests").document(request.id).get().await()
            val latestRequest = latestRequestDoc.toObject(SwapRequest::class.java)
            
            if (latestRequest != null && latestRequest.requesterConfirmed && latestRequest.providerConfirmed && latestRequest.status != "COMPLETED") {
                // 3. Both have confirmed! Update Trust Scores
                userRepository.updatePointsAndTrust(latestRequest.requesterId, 0, 1)
                userRepository.updatePointsAndTrust(latestRequest.providerId, 0, 1)
                
                // 4. Update Skill Points (Requester -1, Provider +1)
                userRepository.updatePointsAndTrust(latestRequest.requesterId, -1, 0)
                userRepository.updatePointsAndTrust(latestRequest.providerId, 1, 0)
                
                // 5. Mark as COMPLETED
                swapRepository.updateSwapRequestStatus(latestRequest.id, "COMPLETED")
            }
        }
    }
}
