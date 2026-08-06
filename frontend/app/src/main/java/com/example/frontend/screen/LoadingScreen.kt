package com.example.frontend.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.example.frontend.R
import com.example.frontend.Routes
import com.example.frontend.utils.SecurePreferences
import kotlinx.coroutines.delay

@Composable
fun LoadingScreen(navController: NavController) {
    val context = LocalContext.current //Context 가져오기
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(1500))
        delay(2000)

        //SharedPreferences에서 로그인 여부 확인
        val sharedPreferences = SecurePreferences.getInstance(context)
        val isLoggedIn = sharedPreferences.isLoggedIn()

//        if (isLoggedIn) {
//            navController.navigate(Routes.MainScreen) {
//                popUpTo(Routes.LoadingScreen) { inclusive = true }
//            }
//        } else {
//            navController.navigate(Routes.LoginScreen) {
//                popUpTo(Routes.LoadingScreen) { inclusive = true }
//            }
//        }

        if (isLoggedIn) {
            navController.navigate(Routes.NewMainScreen) {
                popUpTo(Routes.LoadingScreen) { inclusive = true }
            }
        } else {
            navController.navigate(Routes.NewLoginScreen) {
                popUpTo(Routes.LoadingScreen) { inclusive = true }
            }
        }

    }

    Image(
        modifier = Modifier
            .alpha(alpha.value)
            .fillMaxSize(),
        painter = painterResource(R.drawable.loading),
        contentDescription = "로딩 화면",
        contentScale = ContentScale.Crop
    )
}