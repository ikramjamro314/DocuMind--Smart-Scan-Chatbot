package com.example.documind.data.Repository

import com.example.documind.data.Mappers.FireStoreUserDTOtoUserDataMapper
import com.example.documind.data.local.Repository.ProfileRepository
import com.example.documind.data.Mappers.UserDTOtoSavedProfile
import com.example.documind.data.remote.model.FireStoreUserDTO
import com.example.documind.data.Mappers.SavedDataDTOtoUserData
import com.example.documind.data.Mappers.UserDataToFireStoreUserMapper
import com.example.documind.domain.Model.UserData
import com.example.documind.domain.Repository.UserRepository
import com.example.documind.presentation.USER_NODE
import com.google.firebase.firestore.FirebaseFirestore
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.tasks.await

class UserRepositoryImpl @Inject constructor(
    private val fireStore: FirebaseFirestore,
    private val fireStoreUserDTOtoProfileDataMapper: FireStoreUserDTOtoUserDataMapper,
    private val profileDTOtoSavedProfile: UserDTOtoSavedProfile,
    private val saveDataDTOtoUserData: SavedDataDTOtoUserData,
    private val userDataToFireStoreUserMapper: UserDataToFireStoreUserMapper,
    private val localRepo: ProfileRepository

) : UserRepository {
    override suspend fun saveProfile(user: UserData): Result<Unit> {
        return try {
            val fireStoreUser = userDataToFireStoreUserMapper.map(user)
            FirebaseFirestore.getInstance()
                .collection(USER_NODE)
                .document(user.id).set(fireStoreUser)

            val profile = profileDTOtoSavedProfile.map(user)
            localRepo.saveOrUpdateProfile(profile = profile)

                 Result.success(Unit)
        } catch (e: Exception) {
            return Result.failure(Exception("Data Failed to Save!: ${e.message}"))
        }
    }
    override suspend fun getDataFromFireStore(uid: String): Result<UserData> {
        return try {
            val snapshot = fireStore.collection(USER_NODE)
                .document(uid)
                .get()
                .await()

            if (snapshot.exists()) {
                val user = FireStoreUserDTO(
                    uid = snapshot.getString("uid") ?: "",
                    name = snapshot.getString("name") ?: "",
                    email = snapshot.getString("email") ?: "",
                    profileUrl = snapshot.getString("profilePicUrl") ?: ""
                )

                val profileData = fireStoreUserDTOtoProfileDataMapper.map(user)
                Result.success(profileData)
            } else {
                Result.failure(Exception("User not found in Firestore"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Failed to fetch user: ${e.message}"))
        }
    }
    override fun getLoggedInUser(): Flow<UserData?> {
        return localRepo.getLoggedInUser().map { entity ->
            entity?.let { saveDataDTOtoUserData.map(it) }
        }
    }
    override suspend fun deleteUser(profileId: String): Result<Unit> {
        try {
            fireStore.collection(USER_NODE)
                .document(profileId)
                .delete()
                .await()

            localRepo.clearUser(profileId)
            return Result.success(Unit)
        }catch (e: Exception){
            return Result.failure(Exception("Deleting User Failed!"))
        }
    }
    override suspend fun uploadImage(
        uid: String,
        url: String
    ): Result<Unit> {
        return try {
            fireStore.collection(USER_NODE)
                .document(uid)
                .update("profileUrl", url)
                .await()

            // 2️⃣ Update only this field in Room DB
            localRepo.updateProfileUrl(profileId = uid, url =  url)

            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(Exception("Profile failed to Upload! - ${e.message}"))
        }
    }

    override suspend fun login(isLogin: Boolean,profileId: String){
        localRepo.updateLoginState(state = isLogin , profileId = profileId)
    }
}