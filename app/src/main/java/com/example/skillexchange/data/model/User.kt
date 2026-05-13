package com.example.skillexchange.data.model

data class User(
    val id: String = "",
    val name: String = "",
    val skills: List<String> = emptyList(),
    val skillPoints: Int = 0,
    val trustScore: Int = 0,
    val profileImageUrl: String = "",
    val experience: String = "",
    val village: String = "",
    val bio: String = ""
)
