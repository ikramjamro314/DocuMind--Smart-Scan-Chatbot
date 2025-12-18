package com.example.documind.domain.Repository

import com.example.documind.data.remote.model.FireStoreUserDTO
import com.example.documind.domain.Model.UserData
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun saveProfile(user: UserData) : Result<Unit>
    suspend fun getDataFromFireStore(uid: String): Result<UserData>
     fun getLoggedInUser(): Flow<UserData?>
    suspend fun uploadImage(uid: String,url: String): Result<Unit>
    suspend fun login(isLogin: Boolean,profileId: String)
    suspend fun deleteUser(profileId: String): Result<Unit>
}