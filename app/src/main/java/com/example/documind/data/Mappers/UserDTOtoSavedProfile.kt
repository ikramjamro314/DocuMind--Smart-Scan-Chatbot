package com.example.documind.data.Mappers

import com.example.documind.data.local.model.SavedProfileData
import com.example.documind.domain.Model.UserData
import javax.inject.Inject

class UserDTOtoSavedProfile @Inject constructor(): Mapper<UserData, SavedProfileData> {
    override fun map(from: UserData): SavedProfileData {
        return SavedProfileData(
            id = from.id,
            name = from.name,
            email = from.email,
            profileUrl = from.profilePic,
            isUserLogin = from.isUserLoggedIn
        )
    }
}