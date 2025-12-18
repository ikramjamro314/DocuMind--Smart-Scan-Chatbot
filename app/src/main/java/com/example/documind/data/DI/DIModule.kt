package com.example.documind.data.DI

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.documind.data.Mappers.FirebaseUserDTOtoUserDataMapper
import com.example.documind.data.Mappers.FirebaseUserToUserDTOMapper
import com.example.documind.data.Repository.AuthRepositoryImpl
import com.example.documind.data.local.AppDatabase
import com.example.documind.data.local.AppDatabase.Companion.MIGRATION_1_2
import com.example.documind.data.local.Repository.DocumentRepository
import com.example.documind.data.local.Repository.ProfileRepository
import com.example.documind.domain.Repository.AuthRepository
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val roomCallback = object : RoomDatabase.Callback() {
    override fun onOpen(db: SupportSQLiteDatabase) {
        super.onOpen(db)
        db.execSQL("PRAGMA foreign_keys=ON")
    }
}


@Module
@InstallIn(SingletonComponent::class)
object DIModule {

    @Provides
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    @Provides
    fun provideFirebaseFireStore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideClientId(): String {
        return "602491116009-tbahguguukl0afofu82p0ko6r0sconv5.apps.googleusercontent.com"
    }

    @Provides
    @Singleton
    fun provideGoogleSignInOptions(clientId: String): GoogleSignInOptions {
        return GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(clientId)
            .requestEmail()
            .build()
    }

    @Provides
    @Singleton
    fun provideGoogleSignInClient(
        @ApplicationContext context: Context,
        gso: GoogleSignInOptions
    ): GoogleSignInClient {
        return GoogleSignIn.getClient(context, gso)
    }

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "docuMind_database"
        ).addCallback(roomCallback)
            .build()
    }

    @Provides
    @Singleton
    fun provideProfileRepo(db: AppDatabase): ProfileRepository {
        return ProfileRepository(db.profileDao())
    }

    @Provides
    @Singleton
    fun provideDocRepo(db: AppDatabase): DocumentRepository {
        return DocumentRepository(db.docDao())
    }

}