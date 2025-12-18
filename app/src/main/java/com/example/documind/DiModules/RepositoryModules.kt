package com.example.documind.DiModules

import android.content.Context
import com.example.documind.data.Mappers.FireStoreUserDTOtoUserDataMapper
import com.example.documind.data.Mappers.FirebaseUserDTOtoUserDataMapper
import com.example.documind.data.Mappers.FirebaseUserToUserDTOMapper
import com.example.documind.data.Mappers.UserDTOtoSavedProfile
import com.example.documind.data.Repository.AuthRepositoryImpl
import com.example.documind.data.Repository.UserRepositoryImpl
import com.example.documind.data.local.Repository.ProfileRepository
import com.example.documind.data.Mappers.SavedDataDTOtoUserData
import com.example.documind.data.Mappers.UserDataToFireStoreUserMapper
import com.example.documind.data.Repository.HomeRepositoryImpl
import com.example.documind.data.local.Repository.DocumentRepository
import com.example.documind.domain.Repository.AuthRepository
import com.example.documind.domain.Repository.HomeRepository
import com.example.documind.domain.Repository.UserRepository
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModules {
    @Provides
    fun provideAuthRepository(
        auth: FirebaseAuth,
        fireStore: FirebaseFirestore,
        googleSignInClient: GoogleSignInClient,
        userDataMapper: FirebaseUserDTOtoUserDataMapper,
        firebaseUserDTOMapper: FirebaseUserToUserDTOMapper
    ): AuthRepository {
        return AuthRepositoryImpl(
            auth,
            fireStore,
            googleSignInClient,
            firebaseUserDTOMapper,
            userDataMapper
        )
    }

    @Provides
    fun provideUserRepository(
        fireStore: FirebaseFirestore,
        fireStoreUserDTOtoProfileDataMapper: FireStoreUserDTOtoUserDataMapper,
        profileDTOtoSavedProfile: UserDTOtoSavedProfile,
        saveDataDTOtoUserData: SavedDataDTOtoUserData,
        localRepo: ProfileRepository,
        userDataToFireStoreUserMapper: UserDataToFireStoreUserMapper,
    ): UserRepository {
        return UserRepositoryImpl(
            fireStore,
            fireStoreUserDTOtoProfileDataMapper,
            profileDTOtoSavedProfile,
            saveDataDTOtoUserData,
            localRepo = localRepo,
            userDataToFireStoreUserMapper = userDataToFireStoreUserMapper
        )
    }
    @Provides
    fun provideHomeRepository(
        @ApplicationContext context: Context,
        docRepo: DocumentRepository
    ): HomeRepository{
        return HomeRepositoryImpl(context,docRepo)
    }
}