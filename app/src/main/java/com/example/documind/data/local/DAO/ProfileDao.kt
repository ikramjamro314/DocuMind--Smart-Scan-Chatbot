package com.example.documind.data.local.DAO

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.documind.data.local.model.SavedProfileData
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Upsert
    suspend fun saveProfileData(profile: SavedProfileData)
    @Query("UPDATE profile SET isUserLogin = :state WHERE id = :profileId")
    suspend fun updateLoginState(profileId: String, state: Boolean)
    @Query("SELECT * FROM profile WHERE isUserLogin = 1 LIMIT 1")
     fun getLoggedInProfile(): Flow<SavedProfileData?>

    @Query("DELETE FROM profile WHERE id = :id")
    suspend fun deleteProfile(id:String)

    @Query("UPDATE profile SET profileUrl = :url WHERE id = :profileId")
    suspend fun updateProfileUrl(profileId: String, url: String)
}