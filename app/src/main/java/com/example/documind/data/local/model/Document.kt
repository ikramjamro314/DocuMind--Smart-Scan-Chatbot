package com.example.documind.data.local.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey


@Entity(
    tableName = "Documents",
    foreignKeys = [
        ForeignKey(
            entity = SavedProfileData::class,
            parentColumns = ["id"],
            childColumns = ["ownerProfileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("ownerProfileId")]
)
data class Document(
    @PrimaryKey(autoGenerate = true)
    val id: Int?=null,
    val ownerProfileId: String,
    val title: String,
    val txt: String,
    val createdAt: String
)
