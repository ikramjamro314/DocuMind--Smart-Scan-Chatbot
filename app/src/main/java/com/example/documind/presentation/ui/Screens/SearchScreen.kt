package com.example.documind.presentation.ui.Screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.documind.presentation.EmptyDocumentCard
import com.example.documind.presentation.Model.DocumentDetails
import com.example.documind.presentation.documentCard
import com.example.documind.presentation.navigateTo
import com.example.documind.presentation.navigations.Routes
import com.example.documind.presentation.viewModels.SearchDocViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController: NavController, searchVm: SearchDocViewModel) {
    val context = LocalContext.current
    val query by searchVm.searchQuery.collectAsState()
    val docs by searchVm.filteredDocs.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Search Documents", style = TextStyle(
                            fontSize = 18.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 4.dp)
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
                                navController.popBackStack()
                            }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                )
            )
        },
    ) {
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

        Spacer(Modifier.height(12.dp))

        Column(
            Modifier
                .fillMaxSize()
                .padding(it),
        ) {
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { searchVm.searchQuery.value = it },
                modifier = Modifier.fillMaxWidth()
                    .padding(4.dp)
                    .padding(horizontal = 12.dp),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null
                    )
                },
                placeholder = { Text("Search by name or content...", fontSize = 14.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedPlaceholderColor = Color.Black.copy(alpha = 0.6f),
                    unfocusedPlaceholderColor = Color.Black.copy(alpha = 0.6f),
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.LightGray,
                    focusedLeadingIconColor = Color.Black,
                    unfocusedLeadingIconColor = Color.Black
                ),
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(Modifier.height(10.dp))

            Text(
                "All Documents", style = TextStyle(
                    fontSize = 18.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                ),
                color = Color.Black,
                modifier = Modifier.padding(8.dp).padding(horizontal = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (docs.isNullOrEmpty()) {
                    item {
                        EmptyDocumentCard(
                            text = "No Documents to Search",
                            subText = "Scan or upload documents to start searching through them",
                            wannaBtn = true,
                            nav = navController
                        )
                    }
                } else {
                    items(docs.reversed()) { doc ->
                        documentCard(
                            DocumentDetails(
                                id= doc.id!!,
                                title = doc.title,
                                desc = doc.txt,
                                createdAt = doc.createdAt
                            ),
                            onDelete = { searchVm.deleteDoc(doc.id) },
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
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}
