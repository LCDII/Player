package com.example.player.domain

data class UserProfile(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val screenName: String? = null,
    val photoUrl: String? = null,
    val city: String? = null,
    val isVerified: Boolean = false,
)
