package com.example.documind.presentation.ui.Screens

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Send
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
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.error
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.documind.R
import com.example.documind.data.remote.model.ChatMessage
import com.example.documind.domain.useCases.user.SaveProfileUseCase
import com.example.documind.presentation.UiEvents.ChatUiEvents
import com.example.documind.presentation.UiEvents.ScanResultUiEvents
import com.example.documind.presentation.viewModels.ChatViewModel
import com.example.documind.presentation.viewModels.UserViewModel
import com.google.ai.client.generativeai.type.content
import com.google.gson.annotations.Until
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    chatVm: ChatViewModel,
    nav: NavController,
    userVm: UserViewModel,
    docName: String
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        chatVm.chatUiEvents.collect { event ->
            if (event is ChatUiEvents.ShowToast) {
                Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val handle = nav
        .previousBackStackEntry
        ?.savedStateHandle

    val documentText = handle
        ?.get<String>("scan_result_text")
        .orEmpty()

    val chatUiStates by chatVm.chatUiState.collectAsStateWithLifecycle()
    val profile by userVm.userState.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        chatVm.clearMessages()
    }

    // Auto-scroll when new message arrives
    LaunchedEffect(chatUiStates.messages.size) {
        if (chatUiStates.messages.isNotEmpty()) {
            listState.animateScrollToItem(chatUiStates.messages.size - 1)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            docName, style = TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                        Text(
                            "AI Assistant Active",
                            style = TextStyle(
                                fontWeight = FontWeight.Light,
                                fontSize = 14.sp,
                                fontFamily = FontFamily.SansSerif,
                            ),
                            modifier = Modifier
                                .padding(4.dp)
                                .padding(horizontal = 8.dp),
                        )
                    }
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
                                nav.popBackStack()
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(it)
                .imePadding()
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                state = listState,
                reverseLayout = false // newest at bottom
            ) {
                item {
                    ChatBubble(
                        message = ChatMessage(
                            text = "Hi! I've analyzed your document. Feel free to ask me anything about the business agreement.",
                            isUser = false
                        ),
                        isLoading = false
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                items(chatUiStates.messages) { message ->
                    ChatBubble(
                        message,
                        profilePic = profile?.profilePic,
                        isLoading = message.isLoading
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            ChatInput(
                onSend = { msg ->
                    chatVm.sendMessage(documentText, msg)
                }
            )
        }
    }
}

@Composable
fun LoadingAnimation(
    modifier: Modifier,
) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.Asset("Loading.json")
    )

    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever,
        isPlaying = true
    )
    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier,
    )
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatBubble(message: ChatMessage, profilePic: String? = "", isLoading: Boolean) {

    val formatter = DateTimeFormatter.ofPattern("HH:mm")
    val time = LocalTime.now().format(formatter)

    val context = LocalContext.current
    val bubbleColor = if (message.isUser) Color(0xFF007AFF) else Color(0xFFEAEAEA)
    val textColor = if (message.isUser) Color.White else Color.Black
    val arrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    val alignment = if (message.isUser) Alignment.End else Alignment.Start

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = arrangement
    ) {

        if (!message.isUser) {
            // Assistant Icon
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = "Bot",
                modifier = Modifier
                    .padding(4.dp)
                    .size(32.dp)
                    .padding(end = 6.dp),
                tint = Color(0xFF10A37F) // ChatGPT color
            )
        } else {
            AsyncImage(
                ImageRequest.Builder(context)
                    .data(profilePic)
                    .crossfade(true)
                    .error(R.drawable.profile)
                    .build(),
                contentDescription = "Profile Picture",
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 8.dp)
                    .size(45.dp)
                    .border(
                        width = 1.dp,
                        color = Color(0xff00C4FF),
                        shape = CircleShape
                    )
                    .clip(CircleShape),
                alignment = Alignment.Center,
                contentScale = ContentScale.Fit
            )
        }
        Spacer(Modifier.width(8.dp))

        Column(
            horizontalAlignment = alignment,
            modifier = Modifier.padding(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(
                        bubbleColor,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!message.isUser && isLoading) {
                    LoadingAnimation(
                        modifier = Modifier
                            .width(72.dp)
                            .height(30.dp)
                    )
                } else {
                    Text(
                        text = message.text,
                        color = textColor,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
            Text(
                text = time,
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
fun ChatInput(onSend: (String) -> Unit) {
    var text by remember { mutableStateOf("") }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier
                .weight(1f)
                .padding(4.dp),
            placeholder = { Text("Ask anything about the document…", fontSize = 12.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(alpha = 0.5f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.5f),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedPlaceholderColor = Color.Black.copy(alpha = 0.6f),
                unfocusedPlaceholderColor = Color.Black.copy(alpha = 0.6f),
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.LightGray
            ),
            shape = RoundedCornerShape(16.dp)
        )

        IconButton(
            onClick = {
                if (text.isNotBlank()) {
                    onSend(text)
                    text = ""
                }
            },
            modifier = Modifier.padding(vertical = 4.dp),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = if (text.isBlank()) MaterialTheme.colorScheme.primary.copy(0.5f)
                else MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ),
        ) {
            Icon(
                Icons.Outlined.Send,
                contentDescription = "Send",
                tint = Color.White,
                modifier = Modifier.padding(4.dp)
            )
        }
    }
}

