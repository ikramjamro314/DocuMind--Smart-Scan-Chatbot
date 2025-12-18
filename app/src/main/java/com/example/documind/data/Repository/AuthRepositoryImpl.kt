package com.example.documind.data.Repository

import android.content.Intent
import com.example.documind.data.Mappers.FirebaseUserDTOtoUserDataMapper
import com.example.documind.data.Mappers.FirebaseUserToUserDTOMapper
import com.example.documind.domain.Model.UserData
import com.example.documind.domain.Repository.AuthRepository
import com.example.documind.presentation.USER_NODE
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import jakarta.inject.Inject
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val fireStore: FirebaseFirestore,
    private val googleSignInClient: GoogleSignInClient,
    private val firebaseUserDTOMapper: FirebaseUserToUserDTOMapper,
    private val userDataMapper: FirebaseUserDTOtoUserDataMapper,
) : AuthRepository {
    override suspend fun logIn(
        email: String,
        password: String
    ): Result<UserData> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            if (result.user != null) {
                val firebaseUser = firebaseUserDTOMapper.map(result.user!!)
                if (firebaseUser != null) {
                    val userDTO = userDataMapper.map(firebaseUser)
                    Result.success(userDTO)
                } else {
                    Result.failure(Exception("User is null"))
                }
            } else {
                Result.failure(Exception("Internet Error!"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("User is null"))
        }
    }

    override suspend fun googleSignIn(account: GoogleSignInAccount): Result<UserData> {
        return try {
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            val result = auth.signInWithCredential(credential).await()
            if (result.user != null) {
                val firebaseUser = firebaseUserDTOMapper.map(result.user!!)
                if (firebaseUser != null) {
                    val userDTO = userDataMapper.map(firebaseUser)
                    Result.success(userDTO)
                } else {
                    Result.failure(Exception("Google Sign in Failed!"))
                }
            } else {
                Result.failure(Exception("Google Sign in Failed!"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message))
        }
    }

    override suspend fun forgetPassword(email: String): Result<Unit> {
        return try {
            val user = fireStore.collection(USER_NODE).whereEqualTo("email", email).get().await()
            if (user.isEmpty) {
                Result.failure(Exception("User Not Found!"))
            } else {
                auth.sendPasswordResetEmail(email)
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error Occurred!"))
        }
    }

    override suspend fun signUp(
        email: String,
        password: String
    ): Result<UserData> {
        return try {
            val existingUser =
                fireStore.collection(USER_NODE).whereEqualTo("email", email).get().await()
            if (!existingUser.isEmpty) {
                return Result.failure(Exception("Sign Up Failed! Email already exists!"))
            }
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val createdUser = result.user
            if (createdUser != null) {
                val firebaseUser = firebaseUserDTOMapper.map(createdUser)
                if (firebaseUser != null) {
                    val user = userDataMapper.map(firebaseUser)
                    Result.success(user)
                } else {
                    Result.failure(Exception("Sign up Failed!"))
                }
            } else {
                Result.failure(Exception("Sign up Failed! Due to some Internet Issue"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sign Up Failed, ${e.message}"))
        }
    }

    override fun googleSignInIntent(): Intent {
        return googleSignInClient.signInIntent
    }

    override suspend fun signOut(): Result<Unit> {
        try {
            googleSignInClient.signOut()
            auth.signOut()
            return Result.success(Unit)
        } catch (e: Exception) {
            return Result.failure(Exception("Signing Out Failed!"))
        }
    }

}