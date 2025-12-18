package com.example.documind.data.Mappers

import com.example.documind.data.remote.model.FireStoreUserDTO
import com.example.documind.domain.Model.UserData
import javax.inject.Inject

class UserDataToFireStoreUserMapper @Inject constructor(): Mapper<UserData, FireStoreUserDTO> {
    override fun map(from: UserData): FireStoreUserDTO {
        return FireStoreUserDTO(
            uid = from.id,
            name = from.name,
            email = from.email,
            profileUrl = from.profilePic
        )
    }
}