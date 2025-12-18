package com.example.documind.presentation.ui.Screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.error
import coil3.request.placeholder
import com.example.documind.R
import com.example.documind.presentation.EmptyDocumentCard
import com.example.documind.presentation.Model.DocumentDetails
import com.example.documind.presentation.UiEvents.HomeUiEvents
import com.example.documind.presentation.documentCard
import com.example.documind.presentation.navigateTo
import com.example.documind.presentation.navigations.Routes
import com.example.documind.presentation.ui.theme.LocalAppGradients
import com.example.documind.presentation.viewModels.ScanViewModel
import com.example.documind.presentation.viewModels.UserViewModel
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import kotlinx.coroutines.launch

@SuppressLint("CoroutineCreationDuringComposition")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(userVm: UserViewModel, navController: NavController, scanVm: ScanViewModel) {
    val userProfile = userVm.userState.collectAsState().value
    val scannedDocuments = userVm.docs.collectAsState().value

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        userVm.homeUiEvents.collect { event ->
            if (event is HomeUiEvents.ShowToast) {
                Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val pdfPickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            uri?.let {
                // Persist permission so app can read later
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                navigateTo(
                    navController,
                      Routes.ScanPdfScreen.createRoute(uri = it, profileId = userProfile?.id?:""),
                    Routes.ScanPdfScreen.route
                )
            }
        }

    val scanIntentSender by scanVm.scanIntentSender.collectAsState()

    val scannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        try {
            Log.e("TAG_SCAN", "Launcher returned, resultCode = ${result.resultCode}")
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val scanResult = try {
                    GmsDocumentScanningResult.fromActivityResultIntent(result.data)
                } catch (e: Exception) {
                    Log.e("TAG_SCAN", "Failed to parse scan result", e)
                    null
                }
                Log.e("TAG_SCAN", "Scan result: $scanResult")
                if (scanResult == null) {
                    Toast.makeText(context, "Scan result was null", Toast.LENGTH_SHORT).show()
                    scanVm.clearScanIntentSender()
                    return@rememberLauncherForActivityResult
                }
                val imageUris = scanResult?.pages?.map { it.imageUri } ?: emptyList()
                Log.e("TAG_SCAN", "Pages => ${imageUris.size}")
                scanVm.saveScannedImages(imageUris) {
                    navigateTo(
                        navController,
                        Routes.ScannerScreen.createRoute(profileId = userProfile?.id?:""),
                        Routes.ScannerScreen.route
                    )
                    scanVm.clearScanIntentSender()
                }
            } else {
                Log.e("TAG_SCAN", "Launcher returned, resultCode = ${result.resultCode}")
                scanVm.clearScanIntentSender()
            }
        } catch (e: Exception) {
            Log.e("TAG_SCAN", "Exception => ${e.message}", e)
        }
    }

    scanIntentSender?.let { sender ->
        LaunchedEffect(sender) {
            scannerLauncher.launch(IntentSenderRequest.Builder(sender).build())
        }
    }


    val bottomBarItems = listOf(
        bottomBarItemDetail(
            title = "Scan",
            icon = Icons.Default.DocumentScanner
        ),
        bottomBarItemDetail(
            title = "Search",
            icon = Icons.Default.Search
        ),
        bottomBarItemDetail(
            title = "Profile",
            icon = Icons.Default.PersonOutline
        ),


        )
    val quickActionsCardItems = listOf(
        bottomBarItemDetail(
            title = "Scan Document",
            icon = Icons.Default.DocumentScanner
        ),
        bottomBarItemDetail(
            title = "Upload File",
            icon = Icons.Default.FileUpload
        ),
    )

    var selected by remember { mutableStateOf(bottomBarItems.first()) }

    if (userProfile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    "Hello, ${userProfile?.name ?: ""}", style = TextStyle(
                                        fontSize = 18.sp,
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    "Ready to Scan and Chat?",
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Light
                                    ),
                                    modifier = Modifier.padding(2.dp),
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                            AsyncImage(
                                ImageRequest.Builder(context)
                                    .data(userProfile?.profilePic)
                                    .crossfade(true)
                                    .placeholder(R.drawable.profile)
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
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    tonalElevation = 25.dp
                ) {
                    bottomBarItems.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selected == item,
                            onClick = {
                                selected = item
                                when (selected.title) {
                                    "Profile" -> {
                                        navigateTo(
                                            navController,
                                            Routes.ProfileScreen.route,
                                            Routes.ProfileScreen.route
                                        )
                                    }

                                    "Scan" -> {
                                        navigateTo(
                                            navController,
                                            Routes.HomeScreen.route,
                                            Routes.HomeScreen.route
                                        )
                                    }

                                    "Search" -> {
                                        navigateTo(
                                            navController,
                                            Routes.SearchDocScreen.route,
                                            Routes.SearchDocScreen.route
                                        )
                                    }
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = {
                                Text(
                                    text = item.title,
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.W400,
                                    ),
                                )
                            },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.background,
                                unselectedIconColor = MaterialTheme.colorScheme.onBackground.copy(
                                    alpha = 0.5f
                                ),
                                unselectedTextColor = MaterialTheme.colorScheme.onBackground,
                                disabledIconColor = MaterialTheme.colorScheme.onBackground,
                                disabledTextColor = MaterialTheme.colorScheme.onBackground,
                            )
                        )
                    }
                }
            }
        ) {
            coroutineScope.launch {
                userVm.homeUiEvents.collect { event ->
                    if (event is HomeUiEvents.ShowToast) {
                        snackbarHostState.showSnackbar(event.message)
                    }
                }
            }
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
                    .padding(it),
            ) {
                Spacer(Modifier.height(10.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .padding(horizontal = 4.dp)
                        .background(
                            brush = LocalAppGradients.current.primaryGradient,
                            RoundedCornerShape(24.dp)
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
                    ) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Quick Actions", style = TextStyle(
                                fontSize = 19.sp,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.W500,
                            )
                        )
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            items(quickActionsCardItems) { card ->
                                quickActionCard(card) {
                                    if (card.title.equals("Scan Document")) {
                                        scanVm.prepareScanDocument(context as Activity)
                                    }else{
                                        pdfPickerLauncher.launch(
                                            arrayOf("application/pdf")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Recent Documents", style = TextStyle(
                            fontSize = 18.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.W400,
                        )
                    )
                    if (scannedDocuments != null) {
                        if (scannedDocuments.isNotEmpty()) {
                            Text(
                                "View All", style = TextStyle(
                                    fontSize = 16.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .clickable {
                                        navigateTo(
                                            navController,
                                            Routes.SearchDocScreen.route,
                                            Routes.SearchDocScreen.route
                                        )
                                    }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (scannedDocuments.isNullOrEmpty()) {
                        item {
                            EmptyDocumentCard(
                                text = "No Documents Yet",
                                subText = "Start by scanning or uploading your first document to unlock AI-powered insights",
                                wannaBtn = false,
                                nav = navController
                            )
                        }
                    } else {
                        items(scannedDocuments.reversed()) { doc ->
                            documentCard(
                                DocumentDetails(
                                    id = doc.id!!,
                                    title = doc.title,
                                    desc = doc.txt,
                                    createdAt = doc.createdAt
                                ),
                                onDelete = { userVm.deleteDoc(doc.id) },
                                onClick = {
                                    navController.currentBackStackEntry
                                        ?.savedStateHandle
                                        ?.set("scan_result_text", doc.txt)

                                        navigateTo(
                                            navController,
                                            Routes.ScanResultScreen.createRoute(doc.title),
                                            Routes.ScanResultScreen.route
                                        )
                                }
                            )
                        }
                        item { Spacer(Modifier.height(20.dp)) }
                    }
                }
                    Spacer(Modifier.height(30.dp))
                }
            }
        }
    }

    @Composable
    fun quickActionCard(cardDetail: bottomBarItemDetail, onClick: () -> Unit) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onClick.invoke()
                }
                .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.3f),
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(20.dp))
                IconButton(
                    onClick = {
                        onClick.invoke()
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier
                        .clip(shape = RoundedCornerShape(24.dp))
                        .size(50.dp),
                ) {
                    Icon(cardDetail.icon, contentDescription = null)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    cardDetail.title, style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Spacer(Modifier.height(20.dp))
            }

        }

    }

    data class bottomBarItemDetail(
        val title: String,
        val icon: ImageVector
    )


