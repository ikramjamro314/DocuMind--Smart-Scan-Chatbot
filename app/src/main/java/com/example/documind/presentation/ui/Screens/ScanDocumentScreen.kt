package com.example.documind.presentation.ui.Screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.FilePresent
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.error
import coil3.request.placeholder
import com.example.documind.R
import com.example.documind.presentation.UiEvents.HomeUiEvents
import com.example.documind.presentation.UiEvents.ScanUiEvents
import com.example.documind.presentation.viewModels.ScanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanDocumentScreen(nav: NavController, scanVm: ScanViewModel,profileId:String) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        scanVm.scanUiEvents.collect { event ->
            if (event is ScanUiEvents.ShowToast) {
                Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val scanUiStates by scanVm.scanUiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Document Preview", style = TextStyle(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = FontFamily.SansSerif,
                            ),
                            modifier = Modifier.padding(start = 8.dp)
                        )
                        Text(
                            "Review and extract text",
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
                actions = {
                    if (scanUiStates.imageUris.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .padding(8.dp)
                                .background(
                                    color = Color(0xff00C4FF),
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Icon(
                                Icons.Outlined.Image, contentDescription = null,
                                modifier = Modifier
                                    .padding(4.dp).padding(start = 4.dp)
                                    .size(16.dp), tint = Color.White
                            )
                            Text(
                                "Image",
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                modifier =Modifier
                                .padding(4.dp).padding(end = 4.dp)
                            )
                        }
                    }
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
            Modifier
                .fillMaxSize()
                .padding(it)
        ) {
            Spacer(Modifier.height(20.dp))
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
                Column {
                    AsyncImage(
                        ImageRequest.Builder(context)
                            .data(scanUiStates.imageUris.first())
                            .crossfade(true)
                            .placeholder(R.drawable.image)
                            .error(R.drawable.profile)
                            .build(),
                        contentDescription = "Profile Picture",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                        alignment = Alignment.Center,
                        contentScale = ContentScale.FillBounds
                    )
                    Spacer(Modifier.height(30.dp))

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(12.dp).padding(horizontal = 4.dp),
                    ) {
                        IconButton(
                            onClick = {},
                            enabled = false,
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    color = Color.Transparent,
                                    shape = CircleShape
                                ),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.primary,
                                disabledContainerColor = MaterialTheme.colorScheme.surface.copy(
                                    alpha = 0.1f
                                ),
                                disabledContentColor = MaterialTheme.colorScheme.surface,
                            ),
                        ) {
                            Icon(
                                Icons.Outlined.InsertDriveFile,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(4.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                "Scanned Document.jpg", style = TextStyle(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Normal,
                                    fontFamily = FontFamily.SansSerif
                                ),
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Image Document", style = TextStyle(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Light,
                                    fontFamily = FontFamily.SansSerif
                                ),
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1
                            )
                        }
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .padding(horizontal = 8.dp)
                            .clickable {
                                scanVm.extractText(nav = nav, docName = "Scanned Document.jpg",profileId)
                            }
                            .background(
                                color = Color(0xff00C4FF),
                                RoundedCornerShape(24.dp)
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (scanUiStates.isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.padding(6.dp).size(18.dp)
                            )
                        } else {
                            Icon(
                                Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.padding(6.dp).size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (scanUiStates.isLoading) "Extracting text... ${scanUiStates.progress}" else "Extract text with AI",
                            style = TextStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = FontFamily.SansSerif
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(6.dp)
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    AnimatedVisibility(visible = scanUiStates.isLoading) {
                        // ProgressBar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.LightGray.copy(alpha = 0.7f))
                        ) {
                            LinearProgressIndicator(
                                progress = scanUiStates.progress / 100f,
                                color = Color(0xff00C4FF),
                                trackColor = Color.Transparent, // important
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(16.dp))
            FlowRow(
                Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
                    .padding(horizontal = 12.dp)
                    .border(
                        width = 1.dp,
                        color = Color.Green.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(4.dp),
                verticalArrangement = Arrangement.Center,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    "Our AI will extract all text from your document for easy searching and chatting",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Light
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(8.dp),
                    color = Color.Black.copy(alpha = 0.7f)
                )
            }
        }
        }
        }