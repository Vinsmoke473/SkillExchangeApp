package com.example.skillexchange.data.model

import com.google.firebase.Timestamp

data class Post(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val title: String = "",
    val description: String = "",
    val skillRequired: String = "",
    val offering: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val status: String = "OPEN" // OPEN, IN_PROGRESS, COMPLETED
)
