package com.example.documind.presentation.navigations

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

sealed class Routes(val route: String) {
    object SplashScreen: Routes("splash_screen")
    object OnBoardingScreen: Routes("onboard_screen")
    object LoginScreen: Routes("login_screen")
    object SignUpScreen: Routes("signup_screen")
    object HomeScreen: Routes("home_screen")
    object ProfileScreen: Routes("profile_screen")
    object ScannerScreen: Routes("scanner_screen/{profileId}"){
        fun createRoute(profileId:String): String {
            return "scanner_screen/$profileId"
        }
    }
    object ChatsScreen: Routes("chats_screen/{display_name}"){
        fun createRoute(display_name: String): String {
            return "chats_screen/$display_name"
        }
    }
    object ScanResultScreen: Routes("result_screen/{display_name}"){
        fun createRoute(display_name: String): String {
            return "result_screen/$display_name"
        }
    }
    object ScanPdfScreen: Routes("scan_pdf_screen/{profileId}/{uri}"){
        fun createRoute(uri: android.net.Uri,profileId:String): String {
            return "scan_pdf_screen/$profileId/${android.net.Uri.encode(uri.toString())}"
        }
    }
    object SearchDocScreen: Routes("search_document_screen")
}
