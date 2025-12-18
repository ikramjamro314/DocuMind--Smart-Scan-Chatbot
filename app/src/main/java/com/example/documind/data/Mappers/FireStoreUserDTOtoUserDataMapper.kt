package com.example.documind.data.Mappers

import com.example.documind.data.remote.model.FireStoreUserDTO
import com.example.documind.domain.Model.UserData
import javax.inject.Inject

class FireStoreUserDTOtoUserDataMapper @Inject constructor(): Mapper<FireStoreUserDTO, UserData> {
    override fun map(from: FireStoreUserDTO): UserData {
        return UserData(
            id = from.uid,
            name = from.name,
            email = from.email,
            profilePic = from.profileUrl,
            isUserLoggedIn = false
        )
    }
}