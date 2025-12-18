package com.example.documind.presentation.viewModels

import android.annotation.SuppressLint
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.documind.domain.useCases.auth.ForgetPasswordUseCase
import com.example.documind.domain.useCases.auth.GoogleSignInIntentUseCase
import com.example.documind.domain.useCases.auth.GoogleSignInUseCase
import com.example.documind.domain.useCases.auth.LoginUseCase
import com.example.documind.domain.useCases.user.SaveProfileUseCase
import com.example.documind.domain.useCases.user.UpdateLoginStateUseCase
import com.example.documind.presentation.UiEvents.LoginUiEvents
import com.example.documind.presentation.navigateTo
import com.example.documind.presentation.navigations.Routes
import com.google.android.gms.auth.api.signin.GoogleSignIn
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val googleSignInUseCase : GoogleSignInUseCase,
    private val googleSignInIntentUseCase : GoogleSignInIntentUseCase,
    private val forgetPasswordUseCase: ForgetPasswordUseCase,
    private val saveProfileUseCase: SaveProfileUseCase,
    private val updateLoginStateUseCase: UpdateLoginStateUseCase,
) : ViewModel() {
    private val _loginUiStates = MutableStateFlow(LoginUiStates())
    val loginUiStates = _loginUiStates.asStateFlow()

    private val _loginUiEvents = MutableSharedFlow<LoginUiEvents>(replay =0)
    val loginUiEvent = _loginUiEvents.asSharedFlow()
    fun showToast(message: String) {
        viewModelScope.launch {
            _loginUiEvents.emit(LoginUiEvents.ShowToast(message))
        }
    }

    fun onEmailChange(email: String) {
        _loginUiStates.value = _loginUiStates.value.copy(email = email)
    }

    fun onPasswordChange(password: String) {
        _loginUiStates.value = _loginUiStates.value.copy(password = password)
    }

    fun resetLoginForm() {
        _loginUiStates.value = LoginUiStates()
    }

    fun googleSignInIntent(): Intent{
         return googleSignInIntentUseCase.invoke()
    }


    @SuppressLint("SuspiciousIndentation")
    fun signInWithGoogle(
        result: Intent?,
        nv: NavController
    ) {
        viewModelScope.launch {
            _loginUiStates.value = _loginUiStates.value.copy(isLoading = true)
                if (result == null) {
                    showToast("Sign-in cancelled or failed")
                    _loginUiStates.value = _loginUiStates.value.copy(isLoading = false)
                    return@launch
                }

                val task = GoogleSignIn.getSignedInAccountFromIntent(result)
                if (!task.isSuccessful) {
                    showToast("Sign-in cancelled or failed")
                    _loginUiStates.value = _loginUiStates.value.copy(isLoading = false)
                    return@launch
                }

                val account = task.result
                val user = googleSignInUseCase.invoke(account).onSuccess {
                            saveProfileUseCase.invoke(user = it).onSuccess {
                             showToast("Profile Saved!")
                            }.onFailure {
                                showToast(it.message?:"unknown error")
                            }
                            showToast("Logged In Successfully!")
                           updateLoginStateUseCase.invoke(isLogin = true, id = it.id)
                            navigateTo(
                                nv,
                                route = Routes.HomeScreen.route,
                                popUpRoute = Routes.LoginScreen.route
                            )
                            _loginUiStates.value= _loginUiStates.value.copy(isLoading = false)
                        }.onFailure { e->
                        showToast(e.message.toString())
                        _loginUiStates.value= _loginUiStates.value.copy(isLoading = false)
                    }
                }
        }

    fun login(nv: NavController,userVm: UserViewModel) {
        val email = _loginUiStates.value.email
        val password = _loginUiStates.value.password

        if (email.isEmpty() or password.isEmpty()) {
         showToast("All Fields are Required!")
            return
        }

        if (!email.contains("@")) {
            showToast("Please enter a valid Email!")
            return
        }

        if (password.length < 6) {
             showToast("Password must be greater than 6!")
            return
        }
        _loginUiStates.value = _loginUiStates.value.copy(isLoading = true)
        viewModelScope.launch {
              loginUseCase.invoke(email,password).onSuccess {
                    updateLoginStateUseCase.invoke(isLogin = true, id = it.id)
                        showToast("Logged In SuccessFully!")
                    navigateTo(
                        nv,
                        route = Routes.HomeScreen.route,
                        popUpRoute = Routes.LoginScreen.route
                    )
                    resetLoginForm()
                        _loginUiStates.value = _loginUiStates.value.copy(isLoading = false)
                    }.onFailure { message ->
                    _loginUiStates.value = _loginUiStates.value.copy(isLoading = false)
                    showToast(message.message ?: "Unknow Error")
                    }
        }
    }

    fun forgetPassword() {
        val email = _loginUiStates.value.email
        if (email.isEmpty()) {
            showToast("Please enter the accurate email for forget password!")
            return
        }
        if (!email.contains("@")) {
            showToast("Please enter a valid Email!")
            return
        }

        _loginUiStates.value = _loginUiStates.value.copy(isLoading = true)
        viewModelScope.launch {
            forgetPasswordUseCase.invoke(email).onSuccess {
                showToast("Forget Password link sent to your email!")
                _loginUiStates.value = _loginUiStates.value.copy(isLoading = false)
                resetLoginForm()
            }.onFailure {
                showToast("Error occurred!")
                _loginUiStates.value = _loginUiStates.value.copy(isLoading = false)
            }
        }
        }
}

data class LoginUiStates(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
)