package com.example.documind.data.Mappers

import com.example.documind.data.local.model.SavedProfileData
import com.example.documind.domain.Model.UserData
import javax.inject.Inject

class SavedDataDTOtoUserData  @Inject constructor(): Mapper<SavedProfileData, UserData> {
    override fun map(from: SavedProfileData): UserData {
        return UserData(
            id = from.id,
            name = from.name,
            email = from.email,
            profilePic = from.profileUrl,
            isUserLoggedIn = from.isUserLogin ?: false
        )
    }
}