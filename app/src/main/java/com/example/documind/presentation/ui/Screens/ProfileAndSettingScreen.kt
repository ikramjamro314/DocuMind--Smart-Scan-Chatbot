package com.example.documind.presentation.ui.Screens

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FilePresent
import androidx.compose.material.icons.filled.ModeEditOutline
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material.icons.filled.SubdirectoryArrowRight
import androidx.compose.material.icons.outlined.CancelPresentation
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.error
import coil3.request.placeholder
import com.example.documind.R
import com.example.documind.domain.Model.UserData
import com.example.documind.presentation.UiEvents.ProfileUiEvents
import com.example.documind.presentation.navigateTo
import com.example.documind.presentation.navigations.Routes
import com.example.documind.presentation.ui.theme.LocalAppGradients
import com.example.documind.presentation.viewModels.ProfileUiStates
import com.example.documind.presentation.viewModels.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun profileAndSettingScreen(nv: NavController, profileVm: ProfileViewModel) {

    val userProfile = profileVm.userState.collectAsState().value
    val docCount = profileVm.docs.collectAsState().value

    val profileUiState by profileVm.profileUiStates.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        profileVm.profileUiEvents.collect { event ->
            if(event is ProfileUiEvents.ShowToast){
                Toast.makeText(context,event.message,Toast.LENGTH_SHORT).show()
            }
        }
    }

    var isEditClicked by remember { mutableStateOf(false) }

    val profileOptionCards = listOf(
        OptionCardDetails(
            Icons.Default.FilePresent,
            "My Documents",
            MaterialTheme.colorScheme.primary
        ),
        OptionCardDetails(
            Icons.Default.StarRate,
            "Ratings",
            Color.Yellow
        )
    )


    if(userProfile == null || profileUiState.isLoading){
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
        var showDialog by remember { mutableStateOf(false) }
        Log.e("Profileid",userProfile.id)

        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent(),
            onResult = { uri ->
                uri?.let { imageUri->
                    imageUri?.let {
                        profileVm.setTempImage(imageUri)
                    }
                }
            }
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Profile", style = TextStyle(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = FontFamily.SansSerif,
                            ),
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    },
                    navigationIcon = {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .padding(start = 8.dp)
                                .clickable {
                                    nv.popBackStack()
                                }
                        )
                    },
                    actions = {
                        AnimatedEditButtons(
                            isEditClicked = isEditClicked,
                            onEditClick = {
                                isEditClicked = true
                            },
                            onSaveClick = {
                                isEditClicked = false
                                if(profileUiState.tempImage!=null){
                                    profileVm.uploadProfileImage(
                                        context,
                                        imageUri = profileUiState.tempImage!!,
                                        profileId = userProfile.id?:""
                                    )
                                }
                                profileVm.updateUserProfile()
                                profileVm.setTempImage(null)
                            },
                            onCancelClick = {
                                isEditClicked = false
                                profileVm.setTempImage(null)
                            }
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            }) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it), contentAlignment = Alignment.TopCenter
            ) {
                Divider(
                    thickness = 0.4.dp,
                    color = Color.LightGray
                )
            }

            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .padding(it)
            ) {
                item { Spacer(Modifier.height(12.dp)) }
                item {
                    ProfileCard(
                        modifier = Modifier,
                        isEditClicked = isEditClicked,
                        uiStates = profileUiState,
                        userProfile = userProfile,
                        docCount = docCount,
                        onNameChange = { profileVm.onNameChange(it) },
                        onEmailChange = { profileVm.onEmailChange(it) },
                        onImageChange = {
                            launcher.launch("image/*")
                        }
                    )
                }
                item {
                    Spacer(Modifier.height(12.dp))
                }
                items(profileOptionCards) { card ->
                    profileOptionCard(card){
                        if(card.title.contains("My Documents")) {
                            navigateTo(
                                nv,
                                Routes.SearchDocScreen.route,
                                Routes.ProfileScreen.route
                            )
                        }else{
                            Toast.makeText(context,"Feature Coming Soon!",Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
                item {
                    Button(
                        onClick = {
                            profileVm.signOut(userProfile?.id?:"",nv)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .padding(horizontal = 12.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentColor = Color.Red.copy(alpha = 0.8f),
                        ),
                        border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.3f))
                    ) {
                        Icon(
                            Icons.Default.SubdirectoryArrowRight,
                            contentDescription = null,
                            modifier = Modifier.padding(4.dp)
                        )
                        Text(
                            "Logout", style = TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = FontFamily.SansSerif,
                            ),
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                }
                item { Spacer(Modifier.height(8.dp)) }
                item {
                    Button(
                        onClick = {
                            showDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .padding(horizontal = 12.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentColor = Color.Red.copy(alpha = 0.8f),
                        ),
                        border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.3f))
                    ) {
                        Text(
                            "Delete User", style = TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = FontFamily.SansSerif,
                            ),
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
                item {
                    Column(
                        Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "DocuMind - SmartScan Chatbot v1.0.0", style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.W400,
                                    fontFamily = FontFamily.SansSerif,
                                ),
                                color = Color.Gray
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "@ 2025 All rights reserved", style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.W400,
                                    fontFamily = FontFamily.SansSerif,
                                ),
                                color = Color.Gray
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
        if(showDialog){
            DeleteUserDialog(
                showDialog = showDialog,
                onConfirm = {
                    showDialog = false
                    profileVm.deleteUser(userProfile?.id?:"", nav = nv)
                },
                onDismiss = {showDialog = false}
            )
        }
    }

@Composable
fun DeleteUserDialog(
    showDialog: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = "Delete Account",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.Black
                )
            },
            text = {
                FlowRow(
                    Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                        .padding(horizontal = 8.dp)
                        .border(
                            width = 1.dp,
                            color = Color.Red.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(4.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Are you sure you want to delete your account permanently? This action cannot be undone.",
                        fontSize = 16.sp,
                        color = Color.Red.copy(alpha = 0.5f),
                        modifier = Modifier.padding(8.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text("Delete", color = Color.Red, fontSize = 18.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancel",fontSize = 18.sp)
                }
            },
            containerColor = Color.White,
            tonalElevation = 8.dp,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}


@Composable
fun ProfileCard(
    modifier: Modifier,
    isEditClicked: Boolean,
    uiStates: ProfileUiStates,
    userProfile: UserData?,
    docCount: Int?,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onImageChange: () -> Unit
) {

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .padding(horizontal = 4.dp)
            .background(
                brush = LocalAppGradients.current.primaryGradient,
                RoundedCornerShape(24.dp)
            )
            .animateContentSize( // 👈 smooth height change
                animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
            ),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfileImageWithEditButton(
                    modifier = Modifier,
                    imageUrl = uiStates.tempImage?.toString()?: userProfile?.profilePic ?:"",
                    onImageChange,
                    isClicked = isEditClicked
                )
            Spacer(Modifier.height(10.dp))
            AnimatedVisibility(
                visible = isEditClicked,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    OutlinedTextField(
                        value = uiStates.name,
                        onValueChange = { onNameChange(it) },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.3f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.3f),
                            focusedBorderColor = Color.White.copy(alpha = 0.5f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                            focusedTextColor = MaterialTheme.colorScheme.onPrimary,
                            unfocusedTextColor = MaterialTheme.colorScheme.onPrimary,
                            cursorColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        textStyle = TextStyle(
                            textAlign = TextAlign.Center
                        ),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = uiStates.email,
                        onValueChange = { onEmailChange(it) },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        textStyle = TextStyle(
                            textAlign = TextAlign.Center
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.3f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.3f),
                            focusedBorderColor = Color.White.copy(alpha = 0.5f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                            focusedTextColor = MaterialTheme.colorScheme.onPrimary,
                            unfocusedTextColor = MaterialTheme.colorScheme.onPrimary,
                            cursorColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }
            AnimatedVisibility(
                visible = !isEditClicked,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = userProfile?.name?: "---", style = TextStyle(
                            fontSize = 20.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.W500,
                        ),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = userProfile?.email?:"---",
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.W300,
                        )
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.7f),
                        RoundedCornerShape(16.dp)
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.3f),
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Column(
                    Modifier
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(20.dp))
                    Text(
                        "Scanned Documents",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.W300,
                            fontFamily = FontFamily.SansSerif,
                        ),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${docCount?:0} documents",
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.SansSerif,
                        ),
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

}

@Composable
fun AnimatedEditButtons(
    isEditClicked: Boolean,
    onEditClick: () -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit,
) {
    AnimatedContent(
        targetState = isEditClicked,
        transitionSpec = {
            fadeIn(tween(300)) togetherWith fadeOut(tween(300))
        },
        label = "EditButtonTransition"
    ) { editMode ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!editMode) {
                IconButton(
                    onClick = { onEditClick() },
                    enabled = true,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .size(40.dp)
                        .background(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.07f),
                        contentColor = MaterialTheme.colorScheme.primary,
                        disabledContainerColor = MaterialTheme.colorScheme.surface.copy(
                            alpha = 0.1f
                        ),
                        disabledContentColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Icon(
                        Icons.Default.ModeEditOutline,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                IconButton(
                    onClick = { onCancelClick() },
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(40.dp)
                        .background(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onBackground,
                        disabledContainerColor = MaterialTheme.colorScheme.surface.copy(
                            alpha = 0.1f
                        ),
                        disabledContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
                ) {
                    Icon(
                        Icons.Outlined.CancelPresentation,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(
                    onClick = { onSaveClick() },
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .size(40.dp),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        disabledContainerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContentColor =MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(
                        Icons.Outlined.Save,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileImageWithEditButton(
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
    onChangeClick: () -> Unit,
    isClicked: Boolean = false
) {
    val context = LocalContext.current
    Box(
        modifier = modifier.size(120.dp), // profile image size
        contentAlignment = Alignment.BottomEnd // position the icon at bottom-right
    ) {
        AsyncImage(
            ImageRequest.Builder(context)
                .data(imageUrl)
                .crossfade(true)
                .placeholder(R.drawable.profile)
                .error(R.drawable.profile)
                .build(),
            contentDescription = "Profile Picture",
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 8.dp)
                .size(100.dp)
                .clip(CircleShape)
                .border(width = 1.dp, color = Color.White.copy(alpha = 0.5f), shape = CircleShape),
            alignment = Alignment.Center,
            contentScale = ContentScale.Crop
        )
        if(isClicked) {
            IconButton(
                onClick = onChangeClick,
                modifier = Modifier
                    .offset((-16).dp, (-12).dp) // lift a bit from the corner
                    .size(20.dp)
                    .background(
                        color = Color(0xff00C4FF),
                        shape = CircleShape
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.7f),
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Change Image",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}


@Composable
fun profileOptionCard(detail: OptionCardDetails,onClick:()->Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp).clickable{
                onClick.invoke()
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background,
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    )
    {
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {},
                enabled = false,
                modifier = Modifier
                    .size(40.dp)
                    .weight(1f)
                    .background(color = Color.Transparent, shape = RoundedCornerShape(12.dp)),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                    contentColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.05f),
                    disabledContentColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                Icon(
                    detail.icon,
                    contentDescription = detail.title,
                    tint = detail.tint,
                )
            }
            Spacer(Modifier.width(16.dp))
            Text(
                detail.title, style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.SansSerif
                ),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                modifier = Modifier.weight(5f)
            )
            IconButton(
                onClick = {},
                enabled = false,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier
                    .weight(1f)
                    .size(20.dp)
            ) {
                Icon(
                    Icons.Default.ArrowForwardIos,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }
    Spacer(Modifier.height(12.dp))
}

data class OptionCardDetails(
    val icon: ImageVector,
    val title: String,
    val tint: Color
)

