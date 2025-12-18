package com.example.documind.domain.Repository

import android.content.Intent
import com.example.documind.domain.Model.UserData
import com.google.android.gms.auth.api.signin.GoogleSignInAccount

interface AuthRepository{
    suspend fun logIn(email: String, password:String) : Result<UserData>
    suspend fun googleSignIn(account: GoogleSignInAccount) : Result<UserData>
    suspend fun forgetPassword(email: String) : Result<Unit>
    suspend fun signUp(email: String, password:String) : Result<UserData>
     fun googleSignInIntent() : Intent
    suspend fun signOut(): Result<Unit>
}