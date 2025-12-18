package com.example.documind.domain.Model

import com.example.documind.domain.useCases.user.DeleteProfileUseCase
import com.example.documind.domain.useCases.user.GetUserDataUserCase
import com.example.documind.domain.useCases.user.SaveProfileUseCase
import com.example.documind.domain.useCases.user.UpdateLoginStateUseCase
import com.example.documind.domain.useCases.user.UploadImageUseCase

data class UserUseCases(
    val saveProfile: SaveProfileUseCase,
    val getProfile: GetUserDataUserCase,
    val deleteProfile: DeleteProfileUseCase,
    val updateLoginState: UpdateLoginStateUseCase,
    val uploadImage: UploadImageUseCase,
)
