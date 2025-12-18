package com.example.documind.data.local.Repository

import com.example.documind.data.local.DAO.ProfileDao
import com.example.documind.data.local.model.SavedProfileData
import javax.inject.Inject

class ProfileRepository @Inject constructor(
    val dao: ProfileDao
) {
    suspend fun saveOrUpdateProfile(profile: SavedProfileData) = dao.saveProfileData(profile)
    suspend fun updateLoginState(profileId: String, state: Boolean) {
        dao.updateLoginState(profileId, state)
    }

    suspend fun updateProfileUrl(profileId: String, url: String) {
        dao.updateProfileUrl(profileId = profileId, url =  url)
    }

     fun getLoggedInUser() = dao.getLoggedInProfile()
    suspend fun clearUser(id:String) = dao.deleteProfile(id)

}