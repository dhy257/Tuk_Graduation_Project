package com.example.frontend.extrafunc

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

// DEVELOP 쪽 새로운 패키지 구조 (예시)
// 필요한 Screen들은 모두 screen 패키지로 임포트:
import com.example.frontend.screen.AnalysisScreen
import com.example.frontend.screen.CalendarScreen
import com.example.frontend.screen.CameraScreen
import com.example.frontend.screen.FridgeScreen
import com.example.frontend.screen.IngredientScreen
import com.example.frontend.screen.LoadingScreen
import com.example.frontend.screen.LoginScreen
import com.example.frontend.screen.MainScreen
import com.example.frontend.screen.ReciptScreen
import com.example.frontend.screen.RegisterScreen
import com.example.frontend.screen.SettingScreen
import com.example.frontend.screen.UserRecommendScreen
// 만약 UsedFridgeScreen 필요하면
// import com.example.frontend.screen.UsedFridgeScreen

import com.example.frontend.Routes
import com.example.frontend.historyListState  // HEAD 측에서 사용 중이라면 import

@Composable
fun FreshCheckApp() {
    val navController = rememberNavController()
    // HEAD 측에서 context를 사용한다면 유지
    val context = LocalContext.current

    NavHost(
            navController = navController,
            // develop 쪽에서 추가된 LoadingScreen을 앱 첫 화면으로 사용
            startDestination = Routes.LoadingScreen
    ) {
        // 로딩 화면 (develop)
        composable(Routes.LoadingScreen) {
            LoadingScreen(navController)
        }

        // 로그인 화면
        composable(Routes.LoginScreen) {
            // HEAD 쪽이 context를 쓰는 LoginScreen을 호출한다면:
            LoginScreen(navController, context)
            // 만약 develop 쪽 LoginScreen 함수가 context를 안 받는다면:
            // LoginScreen(navController)
        }

        // 회원가입 화면
        composable(Routes.RegisterScreen) {
            // HEAD 쪽이 context를 쓰는 RegisterScreen을 호출한다면:
            RegisterScreen(navController, context)
            // 만약 develop 쪽 RegisterScreen 함수가 context를 안 받는다면:
            // RegisterScreen(navController)
        }

        // 메인화면
        composable(Routes.MainScreen) {
            MainScreen(navController)
        }

        // 캘린더 화면
        composable(Routes.CalendarScreen) {
            CalendarScreen(navController)
        }

        // 재료 추가 화면
        composable(Routes.IngredientScreen) {
            IngredientScreen(navController)
        }

        // 영수증 보기 화면
        composable(Routes.ReciptScreen) {
            ReciptScreen(navController)
        }

        // 카메라 화면
        composable(Routes.CameraScreen) {
            CameraScreen(navController)
        }

        // 냉장고 화면
        composable(Routes.FridgeScreen) {
            FridgeScreen(navController)
        }

        // 소비/낭비 내역 화면 (HEAD)
        composable(Routes.HistoryListScreen) {
            // HEAD 쪽이 사용하는 상태 객체가 있다면:
            HistoryListScreen(navController, historyListState)
            // or, develop에서 주석 처리한 방식이면 함수 시그니처 맞게 조정
        }

        // develop에 추가된 UsedFridgeScreen 필요하다면:
        // composable(Routes.UsedFridgeScreen) {
        //     UsedFridgeScreen(navController)
        // }

        // 분석 화면
        composable(Routes.AnalysisScreen) {
            AnalysisScreen(navController)
        }

        // 설정 화면
        composable(Routes.SettingScreen) {
            SettingScreen(navController)
        }

        // 추천 화면
        composable(Routes.UserRecommendScreen) {
            UserRecommendScreen(navController)
        }
    }
}
