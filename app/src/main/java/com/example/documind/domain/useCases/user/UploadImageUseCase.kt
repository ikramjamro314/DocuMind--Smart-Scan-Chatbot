package com.example.documind.domain.useCases.user

import com.example.documind.domain.Repository.UserRepository
import jakarta.inject.Inject

class UploadImageUseCase @Inject constructor(
    private val repository: UserRepository
) {
    suspend operator fun invoke(uid: String, url:String) = repository.uploadImage(uid = uid, url = url)
}