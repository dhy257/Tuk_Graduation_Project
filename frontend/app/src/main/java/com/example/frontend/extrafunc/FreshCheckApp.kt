package com.example.frontend.extrafunc

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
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
import com.example.frontend.screen.UserRecommendScreen
import com.example.frontend.Routes
import com.example.frontend.api.RetrofitClient
import com.example.frontend.extrafunc.firebase.getExpiringItemsSoon
import com.example.frontend.extrafunc.firebase.showLocalNotification
import com.example.frontend.model.FridgeItem
import com.example.frontend.new.NewCalendarScreen
import com.example.frontend.new.NewCameraScreen
import com.example.frontend.new.NewDetailScreen
import com.example.frontend.new.NewFridgeScreen
import com.example.frontend.new.NewIngredientScreen
import com.example.frontend.new.NewLoginScreen
import com.example.frontend.new.NewMainScreen
import com.example.frontend.new.NewPurchasedAnalysisScreen
import com.example.frontend.new.NewReceiptScreen
import com.example.frontend.new.NewRecommendScreen
import com.example.frontend.new.NewRegisterScreen
import com.example.frontend.new.NewScoreScreen
import com.example.frontend.new.NewSettingScreen
import com.example.frontend.new.NewWastedAnalysisScreen
import com.example.frontend.screen.AnalysisDetailScreen
import com.example.frontend.screen.SettingScreen
import com.example.frontend.util.SecurePreferences
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

//import com.example.frontend.UsedFridgeScreen

//import com.example.frontend.historyListState


@Composable
fun FreshCheckApp() {
    val context = LocalContext.current

//    LaunchedEffect(Unit) {
//        val userId = SecurePreferences.getInstance(context).getLoginInfo().first ?: -1
//        if (userId != -1) {
//            RetrofitClient.instance.getFridgeItems(userId).enqueue(object :
//                Callback<List<FridgeItem>> {
//                override fun onResponse(call: Call<List<FridgeItem>>, response: Response<List<FridgeItem>>) {
//                    if (response.isSuccessful) {
//                        val items = response.body() ?: emptyList()
//                        val soonItems = getExpiringItemsSoon(items)
//                        soonItems.forEach {
//                            context.showLocalNotification(
//                                title = "유통기한 임박!",
//                                body = "${it.name} 재료가 ${it.expirationDate}까지입니다!"
//                            )
//                        }
//                    }
//                }
//
//                override fun onFailure(call: Call<List<FridgeItem>>, t: Throwable) {
//                    Log.e("NotificationCheck", "재료 목록 불러오기 실패: ${t.message}")
//                }
//            })
//        }
//    }
    LaunchedEffect(Unit) {
        val securePrefs = SecurePreferences.getInstance(context)
        val userId = securePrefs.getLoginInfo().first ?: -1

        // 1. 알림 설정 확인
        val isNotificationEnabled = securePrefs.getBoolean("notification_enabled", true)
        if (!isNotificationEnabled) {
            Log.d("FreshCheckApp", "알림 꺼짐 설정되어 있어 알림 전송 생략")
            return@LaunchedEffect
        }

        if (userId != -1) {
            RetrofitClient.instance.getFridgeItems(userId).enqueue(object :
                Callback<List<FridgeItem>> {
                override fun onResponse(call: Call<List<FridgeItem>>, response: Response<List<FridgeItem>>) {
                    if (response.isSuccessful) {
                        val items = response.body() ?: emptyList()
                        val soonItems = getExpiringItemsSoon(items)

                        soonItems.forEach {
                            context.showLocalNotification(
                                title = "유통기한 임박!",
                                body = "${it.name} 재료가 ${it.expirationDate}까지입니다!"
                            )
                        }
                    }
                }

                override fun onFailure(call: Call<List<FridgeItem>>, t: Throwable) {
                    Log.e("NotificationCheck", "재료 목록 불러오기 실패: ${t.message}")
                }
            })
        }
    }
    val navController = rememberNavController()
    NavHost(navController = navController,
        startDestination = Routes.LoadingScreen,
        builder = {
            //로그인 화면
            composable(Routes.LoadingScreen) {
                LoadingScreen(navController)
            }

            //로그인 화면
            composable(Routes.LoginScreen) {
                LoginScreen(navController)
            }
            //회원가입 화면
            composable(Routes.RegisterScreen) {
                RegisterScreen(navController)
            }

            //메인화면
            composable(Routes.MainScreen) {
                MainScreen(navController)
            }

            //캘린더 화면
            composable(Routes.CalendarScreen) {
                CalendarScreen(navController)
            }

            //재료추가 화면
            composable(Routes.IngredientScreen) {
                IngredientScreen(navController)
            }

            //영수증 보기 화면
            composable(Routes.ReciptScreen) {
                ReciptScreen(navController)
            }

            //카메라 화면
            composable(Routes.CameraScreen) {
                CameraScreen(navController)
            }

            //냉장고 화면
            composable(Routes.FridgeScreen) {
                FridgeScreen(navController)
            }

            //소비/낭비 내역 추가
            composable(Routes.HistoryListScreen) {
            }

            //소비/낭비 내역 추가
            composable(Routes.UsedFridgeScreen) {
                //UsedFridgeScreen(navController)
            }

            // 분석화면 추가
            composable(Routes.AnalysisScreen) {
                AnalysisScreen(navController)
            }

            // 분석 상세 화면 추가 (category 파라미터 포함)
            composable("analysis_detail/{category}") {
                AnalysisDetailScreen(navController)
            }

            // 설정 추가
            composable(Routes.SettingScreen) {
                SettingScreen(navController)
            }

            // 설정 추가
            composable(Routes.UserRecommendScreen) {
                UserRecommendScreen(navController)
            }



            composable(Routes.NewMainScreen) {
                NewMainScreen(navController)
            }

            composable(Routes.NewLoginScreen) {
                NewLoginScreen(navController)
            }

            composable(Routes.NewRegisterScreen) {
                NewRegisterScreen(navController)
            }

            composable(Routes.NewIngredientScreen) {
                NewIngredientScreen(navController)
            }

            composable(Routes.NewCameraScreen) {
                NewCameraScreen(navController)
            }

            composable(Routes.NewReceiptScreen) {
                NewReceiptScreen(navController)
            }

            composable(Routes.NewFridgeScreen) {
                NewFridgeScreen(navController)
            }

            composable(Routes.NewRecommendScreen) {
                NewRecommendScreen(navController)
            }

            composable(Routes.NewSettingScreen) {
                NewSettingScreen(navController)
            }

            composable(Routes.NewWastedAnalysisScreen) {
                NewWastedAnalysisScreen(navController)
            }

            composable(Routes.NewPurchasedAnalysisScreen) {
                NewPurchasedAnalysisScreen(navController)
            }

            composable(Routes.NewScoreScreen) {
                NewScoreScreen(navController)
            }

            composable(Routes.NewDetailScreen) {
                NewDetailScreen(navController)
            }

            composable("NewDetailScreen/{category}") {
                NewDetailScreen(navController)
            }

            composable(Routes.NewCalendarScreen) {
                NewCalendarScreen(navController)
            }

        })
}
