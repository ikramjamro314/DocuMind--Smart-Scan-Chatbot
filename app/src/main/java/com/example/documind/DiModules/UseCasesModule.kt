package com.example.documind.DiModules

import com.example.documind.domain.Model.AuthUseCases
import com.example.documind.domain.Model.HomeUseCases
import com.example.documind.domain.Model.UserUseCases
import com.example.documind.domain.Repository.AuthRepository
import com.example.documind.domain.Repository.HomeRepository
import com.example.documind.domain.Repository.UserRepository
import com.example.documind.domain.useCases.user.DeleteProfileUseCase
import com.example.documind.domain.useCases.auth.ForgetPasswordUseCase
import com.example.documind.domain.useCases.user.GetUserDataUserCase
import com.example.documind.domain.useCases.auth.GoogleSignInUseCase
import com.example.documind.domain.useCases.auth.LoginUseCase
import com.example.documind.domain.useCases.auth.GoogleSignInIntentUseCase
import com.example.documind.domain.useCases.user.SaveProfileUseCase
import com.example.documind.domain.useCases.auth.SignOutUseCase
import com.example.documind.domain.useCases.auth.SignUpUseCase
import com.example.documind.domain.useCases.home.ChatUseCase
import com.example.documind.domain.useCases.home.DeleteDocUseCase
import com.example.documind.domain.useCases.home.ExtractPagesUseCase
import com.example.documind.domain.useCases.home.ExtractTextUseCase
import com.example.documind.domain.useCases.home.GetAllDocUseCase
import com.example.documind.domain.useCases.home.GetDocCountUseCase
import com.example.documind.domain.useCases.home.ScanDocumentUseCase
import com.example.documind.domain.useCases.user.UpdateLoginStateUseCase
import com.example.documind.domain.useCases.user.UploadImageUseCase
import com.example.documind.presentation.ui.Screens.ScanDocumentScreen
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent


@Module
@InstallIn(ViewModelComponent::class)
object UseCasesModule {

    @Provides
    fun provideAuthUseCases(authRepository: AuthRepository): AuthUseCases {
        return AuthUseCases(
            login = LoginUseCase(authRepository),
            googleSignIn = GoogleSignInUseCase(authRepository),
            googleSignInIntent = GoogleSignInIntentUseCase(authRepository),
            signOut = SignOutUseCase(authRepository),
            forgetPassword = ForgetPasswordUseCase(authRepository),
            signUp = SignUpUseCase(authRepository)
        )
    }

    @Provides
    fun provideUserUseCases(userRepository: UserRepository): UserUseCases {
        return UserUseCases(
            saveProfile = SaveProfileUseCase(userRepository),
            getProfile = GetUserDataUserCase(userRepository),
            deleteProfile = DeleteProfileUseCase(userRepository),
            uploadImage = UploadImageUseCase(userRepository),
            updateLoginState = UpdateLoginStateUseCase(userRepository)
        )
    }

    @Provides
    fun provideHomeUseCase(homeRepository: HomeRepository): HomeUseCases{
        return HomeUseCases(
            ScanDocumentUseCase(homeRepository),
            ExtractTextUseCase(homeRepository),
            ChatUseCase(homeRepository),
            DeleteDocUseCase(homeRepository),
            GetAllDocUseCase(homeRepository),
            GetDocCountUseCase(homeRepository),
            ExtractPagesUseCase(homeRepository)
        )
    }
}

