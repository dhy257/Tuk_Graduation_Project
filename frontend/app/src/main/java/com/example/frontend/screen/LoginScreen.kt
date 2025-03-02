package com.example.frontend.screen

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.frontend.extrafunc.CustomAlertDialog
import androidx.compose.foundation.layout.*
import androidx.compose.ui.platform.LocalContext
import com.example.frontend.R
import com.example.frontend.Routes
import com.example.frontend.api.RetrofitClient
import com.example.frontend.model.LoginRequest
import com.example.frontend.extrafunc.CustomTextField
import com.example.frontend.pretendard
import com.example.frontend.utils.SecurePreferences
import okhttp3.ResponseBody
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun LoginScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val securePrefs = remember { SecurePreferences.getInstance(context) }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) } // 로그인 성공 팝업
    var showErrorDialog by remember { mutableStateOf(false) } // 로그인 실패 팝업


    val loginUser = {
        RetrofitClient.instance.loginUser(LoginRequest(email, password))
            .enqueue(object : Callback<ResponseBody> {
                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                    if (response.isSuccessful) {
                        val responseBody = response.body()?.string()
                        Log.d("Login", "로그인 성공: $responseBody")

                        try {
                            val jsonObject = JSONObject(responseBody)
                            val userId = jsonObject.getInt("id")
                            val username = jsonObject.getString("username")
                            val email = jsonObject.getString("email")

                            Log.d("Login", "유저 ID: $userId, 유저이름: $username, 이메일: $email")

                            // 로그인 정보 저장 (ID, 유저이름, 이메일)
                            securePrefs.saveLoginInfo(userId, username, email)

                            // 로그인 성공 후 메인 화면 이동
                            showDialog = true
                        } catch (e: JSONException) {
                            Log.e("Login", "JSON 파싱 오류: ${e.message}")
                            showErrorDialog = true
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e("Login", "로그인 실패: HTTP ${response.code()}, 메시지: $errorBody")
                        showErrorDialog = true
                    }
                }

                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                    Log.e("Login", "네트워크 오류: ${t.message}")
                    showErrorDialog = true
                }
            })
    }


    // 가장 외부 배경색 맞추기 박스
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFF90CAF8))
    ) {
        // 배경 이미지 박스
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding(),
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                )
        ) {
            // 배경 이미지
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = painterResource(R.drawable.login),
                contentDescription = null,
                contentScale = ContentScale.FillBounds
            )

            // 내용물을 세로로 정렬하기 위한 박스1
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 자연스러움을 위한 박스
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // 실제 내용물이 담기는 컬럼
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                top = WindowInsets.statusBars.asPaddingValues()
                                    .calculateTopPadding(),
                                bottom = WindowInsets.navigationBars.asPaddingValues()
                                    .calculateBottomPadding()
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "환영합니다!",
                            fontSize = 40.sp,
                            fontFamily = pretendard,
                            fontWeight = FontWeight(900),
                            color = Color(0xFF1045A1)
                        )

                        Spacer(modifier = Modifier.height(35.dp))

                        CustomTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = "Email",
                            iconRes = R.drawable.email_icon
                        )

                        Spacer(modifier = Modifier.height(17.dp))

                        CustomTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = "Password",
                            isPassword = true,
                            iconRes = R.drawable.password_icon
                        )

                        Spacer(modifier = Modifier.height(35.dp))

                        Button(
                            onClick = { loginUser() },
                            modifier = Modifier
                                .shadow(
                                    elevation = 4.dp,
                                    spotColor = Color(0x40000000),
                                    ambientColor = Color(0x40000000)
                                )
                                .width(323.dp)
                                .background(
                                    color = Color(0xFF63B4F6),
                                    shape = RoundedCornerShape(size = 10.dp)
                                ),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF63B4F6)
                            )
                        ) {
                            Text(
                                text = "로그인",
                                fontSize = 20.sp,
                                fontWeight = FontWeight(500),
                                color = Color(0xFFEAF6FF)
                            )
                        }

                        if (showDialog) {
                            CustomAlertDialog(
                                title = "로그인 성공",
                                message = "환영합니다!",
                                onDismiss = { showDialog = false },
                                onConfirm = {
                                    showDialog = false
                                    navController.navigate(Routes.MainScreen) // 로그인 후 메인 화면으로 이동
                                }
                            )
                        }

                        if (showErrorDialog) {
                            CustomAlertDialog(
                                title = "로그인 실패",
                                message = "잘못된 이메일 또는 비밀번호입니다.",
                                onDismiss = { showErrorDialog = false },
                                onConfirm = { showErrorDialog = false }
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row {
                            Text(
                                text = "계정이 없나요?",
                                fontSize = 15.sp,
                                fontWeight = FontWeight(300),
                                color = Color(0xFF63B4F6)
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = "회원가입",
                                modifier = Modifier.clickable { navController.navigate(Routes.RegisterScreen) },
                                fontSize = 15.sp,
                                fontWeight = FontWeight(900),
                                color = Color(0xFF1D85E6)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewLoginScreen() {
    LoginScreen(navController = rememberNavController())
}