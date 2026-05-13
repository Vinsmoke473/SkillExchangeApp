package com.example.skillexchange.data.model

import com.google.firebase.Timestamp

data class SwapRequest(
    val id: String = "",
    val postId: String = "",
    val requesterId: String = "",
    val requesterName: String = "",
    val providerId: String = "",
    val providerName: String = "",
    val offeredSkill: String = "",
    val message: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, REJECTED, COMPLETED
    val timestamp: Timestamp = Timestamp.now(),
    val requesterConfirmed: Boolean = false,
    val providerConfirmed: Boolean = false
)
