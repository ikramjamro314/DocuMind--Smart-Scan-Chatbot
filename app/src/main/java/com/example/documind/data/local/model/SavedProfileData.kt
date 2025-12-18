package com.example.documind.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Profile")
data class SavedProfileData(
    @PrimaryKey val id : String,
    val name: String,
    val email: String,
    val profileUrl: String? = "",
    val isUserLogin: Boolean? = false
)