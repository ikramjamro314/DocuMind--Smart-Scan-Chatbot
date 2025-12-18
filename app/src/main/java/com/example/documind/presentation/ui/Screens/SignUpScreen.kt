package com.example.documind.presentation.ui.Screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.documind.presentation.UiEvents.SignupUiEvents
import com.example.documind.presentation.navigateTo
import com.example.documind.presentation.navigations.Routes
import com.example.documind.presentation.viewModels.SignupViewModel
import com.example.documind.presentation.viewModels.UserViewModel

@Composable
fun signUpScreen(nv: NavController,signupVm: SignupViewModel,userVm: UserViewModel) {

    var isVisible by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val signupUiStates by signupVm.signupUiStates.collectAsState()

    LaunchedEffect(Unit) {
        signupVm.signupUiEvents.collect { event ->
           if(event is SignupUiEvents.ShowToast){
               Toast.makeText(context,event.message,Toast.LENGTH_SHORT).show()
           }
        }
    }

    if (signupUiStates.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }


    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(40.dp))

        Text(
            text = "Create Account",
            modifier = Modifier
                .padding(top = 8.dp)
                .padding(horizontal = 16.dp),
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif
            ),
            color = Color(0xff2C2C2C),
        )
        Text(
            text = "Start your smart scanning journey",
            style = TextStyle(
                fontWeight = FontWeight.Light,
                fontSize = 16.sp,
                fontFamily = FontFamily.SansSerif,
            ),
            modifier = Modifier
                .padding(4.dp)
                .padding(horizontal = 12.dp),
        )

        Spacer(Modifier.height(60.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .padding(horizontal = 12.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xffffffff),
                contentColor = Color.Black
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 10.dp
            )
        ) {

            Column(
                Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Sign Up",
                    modifier = Modifier
                        .padding(4.dp)
                        .padding(horizontal = 4.dp),
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.SansSerif
                    ),
                    color = Color(0xff2C2C2C),
                )
                Text(
                    text = "Fill in your details to get started",
                    modifier = Modifier
                        .padding(4.dp)
                        .padding(horizontal = 4.dp),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Light,
                        fontFamily = FontFamily.SansSerif
                    ),
                    color = Color(0xff2C2C2C),
                )

                Spacer(Modifier.height(20.dp))

                OutlinedTextField(
                    value = signupUiStates.name,
                    onValueChange = { signupVm.onNameChange(it)},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                        .padding(horizontal = 12.dp),
                    placeholder = {
                        Text(
                            text = "Full Name",
                            style = TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                fontFamily = FontFamily.SansSerif
                            ),
                            color = MaterialTheme.colorScheme.onSecondary,
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    leadingIcon = { Icon(Icons.Default.PersonOutline, contentDescription = null) },
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = Color.LightGray,
                        disabledIndicatorColor = Color.LightGray,
                        focusedLeadingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        disabledLeadingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        focusedTrailingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSecondary.copy(
                            alpha = 0.8f
                        ),
                        disabledTrailingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        focusedPlaceholderColor = MaterialTheme.colorScheme.onSecondary,
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSecondary,
                        cursorColor = Color.Black,
                        focusedContainerColor = Color(0xffffffff),
                        unfocusedContainerColor = Color(0xffffffff),
                        disabledContainerColor = Color(0xffffffff),
                        focusedTextColor = MaterialTheme.colorScheme.onSecondary,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                    singleLine = true,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = signupUiStates.email,
                    onValueChange = { signupVm.onEmailChange(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                        .padding(horizontal = 12.dp),
                    placeholder = {
                        Text(
                            text = "Email Address",
                            style = TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                fontFamily = FontFamily.SansSerif
                            ),
                            color = MaterialTheme.colorScheme.onSecondary,
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    leadingIcon = { Icon(Icons.Default.MailOutline, contentDescription = null) },
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = Color.LightGray,
                        disabledIndicatorColor = Color.LightGray,
                        focusedLeadingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        disabledLeadingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        focusedTrailingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSecondary.copy(
                            alpha = 0.8f
                        ),
                        disabledTrailingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        focusedPlaceholderColor = MaterialTheme.colorScheme.onSecondary,
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSecondary,
                        cursorColor = Color.Black,
                        focusedContainerColor = Color(0xffffffff),
                        unfocusedContainerColor = Color(0xffffffff),
                        disabledContainerColor = Color(0xffffffff),
                        focusedTextColor = MaterialTheme.colorScheme.onSecondary,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                    singleLine = true,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = signupUiStates.password,
                    onValueChange = { signupVm.onPasswordChange(it)},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                        .padding(horizontal = 12.dp),
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    placeholder = {
                        Text(
                            text = "Create password",
                            style = TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                fontFamily = FontFamily.SansSerif
                            ),
                            color = MaterialTheme.colorScheme.onSecondary,
                        )
                    },
                    visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = Color.LightGray,
                        disabledIndicatorColor = Color.LightGray,
                        focusedLeadingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        disabledLeadingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        focusedTrailingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        disabledTrailingIconColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f),
                        focusedPlaceholderColor = MaterialTheme.colorScheme.onSecondary,
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSecondary,
                        cursorColor = Color.Black,
                        focusedContainerColor = Color(0xffffffff),
                        unfocusedContainerColor = Color(0xffffffff),
                        disabledContainerColor = Color(0xffffffff),
                        focusedTextColor = MaterialTheme.colorScheme.onSecondary,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    trailingIcon = {
                        Icon(
                            if (isVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            Modifier.clickable{
                                isVisible = !isVisible
                            }
                        )
                    },
                    singleLine = true,
                )

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = { signupVm.signUp(nv = nv) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .padding(horizontal = 12.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "Create Account ->",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Already have an account? ",
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Light,
                            fontFamily = FontFamily.SansSerif
                        ),
                        color = Color(0xff2C2C2C),
                    )

                    Text(
                        text = "Login",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = FontFamily.SansSerif
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable {
                            navigateTo(
                                nv,
                                route = Routes.LoginScreen.route,
                                popUpRoute = Routes.SignUpScreen.route
                            )
                            signupVm.resetSignupForm()
                        }
                    )
                }

                Spacer(Modifier.height(10.dp))


            }
        }
    }
}