package com.example.documind.data.Mappers

import com.example.documind.data.remote.model.FirebaseUserDTO
import com.google.firebase.auth.FirebaseUser
import javax.inject.Inject

class FirebaseUserToUserDTOMapper @Inject constructor(): Mapper<FirebaseUser, FirebaseUserDTO> {

    override fun map(from: FirebaseUser): FirebaseUserDTO {
        return FirebaseUserDTO(
            uid = from.uid,
            displayName = from.displayName.toString(),
            email = from.email.toString(),
        )
    }

}
