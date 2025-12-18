package com.example.documind.presentation.navigations

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil3.Uri
import com.example.documind.presentation.ui.Screens.ChatScreen
import com.example.documind.presentation.ui.Screens.HomeScreen
import com.example.documind.presentation.ui.Screens.ScanDocumentScreen
import com.example.documind.presentation.ui.Screens.ScanPdfScreen
import com.example.documind.presentation.ui.Screens.ScanResultScreen
import com.example.documind.presentation.ui.Screens.SearchScreen
import com.example.documind.presentation.ui.Screens.logInScreen
import com.example.documind.presentation.ui.Screens.onBoardScreen
import com.example.documind.presentation.ui.Screens.profileAndSettingScreen
import com.example.documind.presentation.ui.Screens.signUpScreen
import com.example.documind.presentation.ui.Screens.splashScreen
import com.example.documind.presentation.viewModels.ChatViewModel
import com.example.documind.presentation.viewModels.LoginViewModel
import com.example.documind.presentation.viewModels.ProfileViewModel
import com.example.documind.presentation.viewModels.ScanPdfViewModel
import com.example.documind.presentation.viewModels.ScanResultViewModel
import com.example.documind.presentation.viewModels.ScanViewModel
import com.example.documind.presentation.viewModels.SearchDocViewModel
import com.example.documind.presentation.viewModels.SignupViewModel
import com.example.documind.presentation.viewModels.SplashViewModel
import com.example.documind.presentation.viewModels.UserViewModel
import com.google.accompanist.navigation.animation.AnimatedNavHost
import java.net.URLDecoder
import java.nio.charset.StandardCharsets


@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AppNavGraph() {

    val navController = rememberNavController()
    val loginVm: LoginViewModel = hiltViewModel()
    val signupVm: SignupViewModel = hiltViewModel()
    val userVm: UserViewModel = hiltViewModel()
    val profileVm: ProfileViewModel = hiltViewModel()
    val splashVm: SplashViewModel = hiltViewModel()
    val scanVm: ScanViewModel = hiltViewModel()
    val scanResultVm: ScanResultViewModel = hiltViewModel()
    val chatVm: ChatViewModel = hiltViewModel()
    val searchVm: SearchDocViewModel = hiltViewModel()
    val scanPdfVm: ScanPdfViewModel = hiltViewModel()

    AnimatedNavHost(
        navController = navController,
        startDestination = Routes.SplashScreen.route
    ) {

        composable(
            route = Routes.SplashScreen.route,
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(500)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(500)
                )
            }
        ) {
            splashScreen(navController, splashVm)
        }

        composable(
            route = Routes.OnBoardingScreen.route,
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(500)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(500)
                )
            }
        ) {
            onBoardScreen(navController)
        }

        composable(
            route = Routes.LoginScreen.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(500)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(500)
                )
            }
        ) {
            logInScreen(navController, loginVm, userVm)
        }

        composable(
            route = Routes.SignUpScreen.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(500)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(500)
                )
            }
        ) {
            signUpScreen(navController, signupVm, userVm)
        }

        composable(
            route = Routes.HomeScreen.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = tween(600)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Down,
                    animationSpec = tween(600)
                )
            }
        ) {
            HomeScreen(userVm = userVm, navController = navController, scanVm = scanVm)
        }

        composable(
            route = Routes.ProfileScreen.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(600)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(600)
                )
            }
        ) {
            profileAndSettingScreen(navController, profileVm)
        }

        composable(
            route = Routes.ScannerScreen.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = tween(500)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Down,
                    animationSpec = tween(500)
                )
            },
            arguments = listOf(navArgument("profileId") { type = NavType.StringType })
        ) {
            val profileId = it.arguments?.getString("profileId") ?: ""
            ScanDocumentScreen(navController, scanVm, profileId)
        }

        composable(
            route = Routes.ScanResultScreen.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = tween(500)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Down,
                    animationSpec = tween(500)
                )
            },
            arguments = listOf(navArgument("display_name") { type = NavType.StringType })
        ) {
            val docName = it.arguments?.getString("display_name") ?: ""

            ScanResultScreen(
                nav = navController,
                scanResultVm = scanResultVm,
                docName = docName
            )
        }

        composable(
            route = Routes.ChatsScreen.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = tween(500)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Down,
                    animationSpec = tween(500)
                )
            },
            arguments = listOf(navArgument("display_name") { type = NavType.StringType })
        ) {
            val docName = it.arguments?.getString("display_name") ?: ""

            ChatScreen(
                nav = navController,
                chatVm = chatVm,
                docName = docName,
                userVm = userVm
            )
        }
        composable(
            route = Routes.ScanPdfScreen.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = tween(500)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Down,
                    animationSpec = tween(500)
                )
            },
            arguments = listOf(
                navArgument("uri") { type = NavType.StringType },
                navArgument("profileId") { type = NavType.StringType },
            )
        ) {
            val encoded = it.arguments?.getString("uri") ?: ""
            val uri = android.net.Uri.parse(encoded)
            val profileId = it.arguments?.getString("profileId")?:""
            ScanPdfScreen(nav = navController, scanPdfVm = scanPdfVm, fileUri = uri,profileId)
        }
        composable(
            route = Routes.SearchDocScreen.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(600)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(600)
                )
            }
        ) {
            SearchScreen(navController, searchVm)
        }
    }
}
