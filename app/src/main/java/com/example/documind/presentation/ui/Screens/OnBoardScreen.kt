package com.example.documind.presentation.ui.Screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.documind.R
import com.example.documind.presentation.navigateTo
import com.example.documind.presentation.navigations.Routes

@Composable
fun onBoardScreen(nv: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(30.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xffffffff),
                contentColor = Color.Black
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 10.dp
            )
        ) {
            Image(
                painter = painterResource(id = R.drawable.loginimage),
                contentDescription = null,
                modifier = Modifier
                    .width(380.dp)
                    .height(300.dp),
                contentScale = ContentScale.Crop,
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Smart-Scan ChatBot",
            modifier = Modifier.padding(8.dp),
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif
            ),
            color = Color(0xff2C2C2C),
        )

        Spacer(Modifier.height(10.dp))


        Text(
            text = "DocuMind - AI-powered document Analysis",
            style = TextStyle(
                fontWeight = FontWeight.Light,
                fontSize = 17.sp,
                fontFamily = FontFamily.SansSerif,
            ),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(80.dp))

        Button(
            onClick = {
                navigateTo(
                    nv,
                    route = Routes.SignUpScreen.route,
                    popUpRoute = Routes.OnBoardingScreen.route
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xff4A6CF7),
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Create Account ->",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(12.dp)
            )
        }

        Button(
            onClick = {
                navigateTo(
                    nv,
                    route = Routes.LoginScreen.route,
                    popUpRoute = Routes.OnBoardingScreen.route
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .padding(horizontal = 20.dp)
                .border(width = 1.dp, color = Color(0xff2C2C2C), shape = RoundedCornerShape(10.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color(0xff2C2C2C)
            )
        ) {
            Text(
                text = "Already have an account ->",
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .padding(12.dp)
                    .alpha(0.6f),
                color = Color(0xff2C2C2C),
                fontFamily = FontFamily.SansSerif
            )
        }

    }
}