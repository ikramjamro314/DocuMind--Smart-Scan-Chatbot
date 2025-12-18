package com.example.documind.domain.Model

data class UserData(
    val id: String,
    val name: String,
    val email: String,
    val profilePic: String?= "",
    val isUserLoggedIn: Boolean = false
)
