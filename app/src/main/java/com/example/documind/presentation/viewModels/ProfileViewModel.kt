package com.example.documind.presentation.viewModels

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.documind.CHANNEL_ID
import com.example.documind.R
import com.example.documind.domain.useCases.auth.SignOutUseCase
import com.example.documind.domain.useCases.home.GetDocCountUseCase
import com.example.documind.domain.useCases.user.DeleteProfileUseCase
import com.example.documind.domain.useCases.user.GetUserDataUserCase
import com.example.documind.domain.useCases.user.SaveProfileUseCase
import com.example.documind.domain.useCases.user.UpdateLoginStateUseCase
import com.example.documind.domain.useCases.user.UploadImageUseCase
import com.example.documind.presentation.UiEvents.ProfileUiEvents
import com.example.documind.presentation.navigateTo
import com.example.documind.presentation.navigations.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserDataUserCase: GetUserDataUserCase,
    private val signOutUseCase: SignOutUseCase,
    private val updateLoginStateUseCase: UpdateLoginStateUseCase,
    private val saveProfileUseCase: SaveProfileUseCase,
    private val deleteProfileUseCase: DeleteProfileUseCase,
    private val uploadImageUseCase: UploadImageUseCase,
    private val getDocCountUseCase: GetDocCountUseCase,
) : ViewModel() {
    val userState = getUserDataUserCase.invoke()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    val docs = userState
        .filterNotNull()
        .flatMapLatest { user ->
            getDocCountUseCase(user.id)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            0
        )

    private val _profileUiStates = MutableStateFlow(ProfileUiStates())
    val profileUiStates = _profileUiStates.asStateFlow()

    init {
        viewModelScope.launch {
            userState.collect { user ->
                if (user != null) {
                    _profileUiStates.value = _profileUiStates.value.copy(
                        name = user.name,
                        email = user.email
                    )
                }
            }
        }
    }


    fun onNameChange(name: String) {
        _profileUiStates.value = _profileUiStates.value.copy(name = name)
    }

    fun onEmailChange(email: String) {
        _profileUiStates.value = _profileUiStates.value.copy(email = email)
    }

    private val _profileUiEvents = MutableSharedFlow<ProfileUiEvents>(replay = 0)
    val profileUiEvents = _profileUiEvents.asSharedFlow()

    fun showToast(message: String) {
        viewModelScope.launch {
            _profileUiEvents.emit(ProfileUiEvents.ShowToast(message))
        }
    }

    fun signOut(id:String,nav: NavController) {
        if(id.isNotEmpty()) {
            viewModelScope.launch {
                signOutUseCase.invoke().onSuccess {
                    updateLoginStateUseCase.invoke(isLogin = false, id = id)
                    showToast("Logged Out Successfully!")
                    navigateTo(
                        nav = nav,
                        route = Routes.LoginScreen.route,
                        popUpRoute = Routes.HomeScreen.route
                    )
                }.onFailure {
                    showToast(it.message ?: "Unknown Error")
                }
            }
        }else{
            showToast("Logging Out Failed!")
        }
    }

    fun showProfileUploadNotification(context: Context, title: String, message: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.logo)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .build()

        val manager = NotificationManagerCompat.from(context)
        if ((Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) && ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            manager.notify(1, notification)
        }
    }

    fun uploadProfileImage(
        context: Context,
        imageUri: Uri,
        profileId: String?
    ) {
        Log.e("Profileid",profileId.toString())
        if(imageUri == null || profileId==null){
            showToast("Image is not recognized!")
            return
        }
        _profileUiStates.value = _profileUiStates.value.copy(isLoading = true)
        viewModelScope.launch {
            try {
                MediaManager.get().upload(imageUri)
                    .option("upload_preset", "DocuMind_Upload")
                    .option("folder", "user_uploads")
                    .callback(object : UploadCallback {
                        override fun onStart(requestId: String?) {
                            showProfileUploadNotification(
                                context,
                                "Uploading Profile Image",
                                "Uploading..."
                            )
                        }
                        override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
                            val progress = (bytes.toDouble() / totalBytes * 100).toInt()
                            val progressNotification =
                                NotificationCompat.Builder(context, CHANNEL_ID)
                                    .setSmallIcon(R.drawable.logo)
                                    .setContentTitle("Uploading...")
                                    .setContentText("Progress: $progress%")
                                    .setProgress(100, progress, false)
                                    .build()

                            val manager = NotificationManagerCompat.from(context)
                            if ((Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) && ActivityCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                manager.notify(2, progressNotification)
                            }
                        }

                        override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                            val imageUrl = resultData?.get("secure_url").toString()
                            Log.e("image", imageUrl)

                            if (imageUrl.isNullOrBlank()) {
                                showToast("Image URL not found")
                                _profileUiStates.value = _profileUiStates.value.copy(isLoading = false)
                                return
                            }
                                viewModelScope.launch(Dispatchers.IO) {
                                    uploadImageUseCase.invoke(
                                        url = imageUrl,
                                        uid =profileId
                                    )
                                        .onSuccess {
                                            showProfileUploadNotification(
                                                context,
                                                "Profile Image Uploaded",
                                                "Your profile image has been uploaded successfully!"
                                            )
                                            showToast("Profile Image Uploaded")
                                            _profileUiStates.value = _profileUiStates.value.copy(isLoading = false)
                                        }.onFailure {
                                            showProfileUploadNotification(
                                                context,
                                                "Profile Image Uploaded",
                                                "Your profile image has been uploaded successfully!"
                                            )
                                            showToast(it.message.toString())
                                            _profileUiStates.value = _profileUiStates.value.copy(isLoading = false)
                                        }
                                }
                            _profileUiStates.value = _profileUiStates.value.copy(isLoading = false)
                            }

                        override fun onError(
                            requestId: String?,
                            error: ErrorInfo?
                        ) {
                            showProfileUploadNotification(
                                context,
                                "Upload Failed",
                                error?.description ?: "Unknown error"
                            )
                            showToast("Upload Failed")
                            _profileUiStates.value =
                                _profileUiStates.value.copy(isLoading = false)
                        }

                        override fun onReschedule(
                            requestId: String?,
                            error: ErrorInfo?
                        ) {
                        }
                    }
                    ).dispatch()
            } catch (e: Exception) {
                showToast("Error Uploading Profile Image")
                _profileUiStates.value =
                    _profileUiStates.value.copy(isLoading = false)
            }
        }
    }

    fun setTempImage(imageUri: Uri?){
        _profileUiStates.value = _profileUiStates.value.copy(tempImage = imageUri)
    }

    fun updateUserProfile() {
        _profileUiStates.value = _profileUiStates.value.copy(isLoading = true)
        viewModelScope.launch {
            try {
                val updatedUser = userState.value!!.copy(
                    name = _profileUiStates.value.name,
                    email = _profileUiStates.value.email
                )
                saveProfileUseCase.invoke(updatedUser).onSuccess {
                    showToast("Profile Updated SuccessFully!")
                    _profileUiStates.value = _profileUiStates.value.copy(isLoading = false)
                }.onFailure {
                    showToast("Profile failed to Update!")
                    _profileUiStates.value = _profileUiStates.value.copy(isLoading = false)
                }

            } catch (e: Exception) {
                showToast("Error Updating Profile: ${e.message}")
                _profileUiStates.value = _profileUiStates.value.copy(isLoading = false)
            }
        }
    }
    fun deleteUser(id:String,nav: NavController){
        if(id==null || id.isEmpty()) {
            showToast("User can't deleted!")
            return
        }
            _profileUiStates.value = _profileUiStates.value.copy(isLoading = true)
            viewModelScope.launch {
                try {
                    deleteProfileUseCase.invoke(id = id).onSuccess {
                        _profileUiStates.value = _profileUiStates.value.copy(isLoading = false)
                        showToast("User Deleted SuccessFully!")
                        signOut(id,nav)
                    }
                } catch (e: Exception) {
                    showToast("Unknown Error: ${e.message}")
                    _profileUiStates.value = _profileUiStates.value.copy(isLoading = false)
                }
            }

    }

}

data class ProfileUiStates(
    val isLoading: Boolean = false,
    val name: String = "",
    val email: String = "",
    val tempImage: Uri? = null
)
