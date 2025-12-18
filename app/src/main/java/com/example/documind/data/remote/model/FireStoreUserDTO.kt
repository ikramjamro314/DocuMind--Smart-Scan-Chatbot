package com.example.documind.data.remote.model

data class FireStoreUserDTO(
    val uid: String,
    val name: String,
    val email: String,
    val profileUrl: String? =null,
)