package com.example.documind.data.Mappers

import com.example.documind.data.remote.model.FirebaseUserDTO
import com.example.documind.domain.Model.UserData
import javax.inject.Inject

class FirebaseUserDTOtoUserDataMapper @Inject constructor(): Mapper<FirebaseUserDTO, UserData> {
    override fun map(from: FirebaseUserDTO): UserData {
        return UserData(
            id = from.uid,
            name = from.displayName,
            email = from.email,
        )
    }

}