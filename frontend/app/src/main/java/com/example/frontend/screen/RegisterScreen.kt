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
import com.example.frontend.api.RetrofitClient
import com.example.frontend.extrafunc.CustomAlertDialog
import com.example.frontend.model.RegisterRequest
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import com.example.frontend.R
import com.example.frontend.Routes
import com.example.frontend.extrafunc.CustomTextField
import com.example.frontend.pretendard
import org.json.JSONException
import org.json.JSONObject

@Composable
fun RegisterScreen(
    navController: NavController
) {

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) } // 회원가입 성공 팝업
    var showErrorDialog by remember { mutableStateOf(false) } // 중복 이메일 팝업
    var serverErrorDialog by remember { mutableStateOf(false) } // 서버 오류 팝업

//    val registerUser = {
//        val request = RegisterRequest(name, email, password)
//
//        RetrofitClient.instance.registerUser(request).enqueue(object : Callback<ResponseBody> {
//            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
//                if (response.isSuccessful) {
//                    val responseBody = response.body()?.string()
//                    Log.d("Register", "회원가입 성공: $responseBody")
//                    showDialog = true
//                } else if (response.code() == 400) { // 중복 이메일
//                    Log.d("Register", "회원가입 실패: 이메일 중복")
//                    showErrorDialog = true
//                } else {
//                    Log.e("Register", "서버 오류 발생: HTTP ${response.code()}")
//                    serverErrorDialog = true
//                }
//            }
//
//            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
//                Log.e("Register", "네트워크 오류: ${t.message}")
//                serverErrorDialog = true
//            }
//        })
//    }
    val registerUser = {
        val request = RegisterRequest(name, email, password)

        RetrofitClient.instance.registerUser(request).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                if (response.isSuccessful) {
                    val responseBody = response.body()?.string()
                    Log.d("Register", "회원가입 성공: $responseBody")

                    try {
                        val jsonObject = JSONObject(responseBody)
                        val userId = jsonObject.getInt("id")
                        val username = jsonObject.getString("username")
                        val email = jsonObject.getString("email")

                        Log.d("Register", "유저 ID: $userId, 유저이름: $username, 이메일: $email")

                        // 성공 다이얼로그 표시
                        showDialog = true
                    } catch (e: JSONException) {
                        Log.e("Register", "JSON 파싱 오류: ${e.message}")
                        showErrorDialog = true
                    }
                } else if (response.code() == 400) { // 중복 이메일
                    val errorBody = response.errorBody()?.string()
                    Log.d("Register", "회원가입 실패: 이메일 중복. 메시지: $errorBody")
                    showErrorDialog = true
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("Register", "서버 오류 발생: HTTP ${response.code()}, 메시지: $errorBody")
                    serverErrorDialog = true
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                Log.e("Register", "네트워크 오류: ${t.message}")
                serverErrorDialog = true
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
                    top = WindowInsets.statusBars.asPaddingValues()
                        .calculateTopPadding(), // 상단바만큼 패딩
                    bottom = WindowInsets.navigationBars.asPaddingValues()
                        .calculateBottomPadding() // 하단바만큼 패딩
                )
        ) {
            // 배경 이미지 (꽉 채우기)
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = painterResource(R.drawable.register),
                contentDescription = null,
                contentScale = ContentScale.FillBounds
            )

            // 탑바 추가
            //DynamicTopBar(navController = navController, currentRoute = "userRecommendScreen")

            // 내용물을 세로로 정렬하기 위한 박스1
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
//                //제목 위치
//                Text(
//                    text = "제목",
//                    fontSize = 30.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = Color(0xFF1A72D3),
//                    modifier = Modifier
//                        .fillMaxWidth(),
//                    textAlign = TextAlign.Center
//                )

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
                        verticalArrangement = Arrangement.Center // 세로 중앙
                    ) {
                        Text(
                            text = "시작하기",
                            fontSize = 40.sp,
                            fontFamily = pretendard,
                            fontWeight = FontWeight(900),
                            color = Color(0xFF1045A1)
                        )

                        Spacer(modifier = Modifier.height(35.dp))

                        CustomTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = "Name",
                            iconRes = R.drawable.name_icon
                        )

                        Spacer(modifier = Modifier.height(17.dp))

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
                            isPassword = true, // 비밀번호 필드는 비밀번호 형식 적용
                            iconRes = R.drawable.password_icon
                        )

                        Spacer(modifier = Modifier.height(35.dp))

                        Button(
                            onClick = {
                                registerUser()
                            },
                            modifier = Modifier
                                .shadow(
                                    elevation = 4.dp,
                                    spotColor = Color(0x40000000),
                                    ambientColor = Color(0x40000000)
                                )
                                .width(323.dp)
                                .background(color = Color(0xFF63B4F6), shape = RoundedCornerShape(size = 10.dp)),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF63B4F6)
                            )
                        ) {
                            Text(
                                text = "회원가입",
                                fontSize = 20.sp,
                                fontFamily = pretendard,
                                fontWeight = FontWeight(500),
                                color = Color(0xFFEAF6FF)
                            )
                        }

                        if (showDialog) {
                            CustomAlertDialog(
                                title = "회원가입 완료",
                                message = "회원가입이 성공적으로 완료되었습니다!",
                                onDismiss = { showDialog = false },
                                onConfirm = { showDialog = false }
                            )
                        }

                        if (showErrorDialog) {
                            CustomAlertDialog(
                                title = "회원가입 실패",
                                message = "이미 사용 중인 이메일입니다.",
                                onDismiss = { showErrorDialog = false },
                                onConfirm = { showErrorDialog = false }
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row {
                            Text(
                                text = "계정을 가지고 있나요?",
                                fontSize = 15.sp,
                                fontFamily = pretendard,
                                fontWeight = FontWeight(300),
                                color = Color(0xFF63B4F6)
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = "로그인",
                                modifier = Modifier.clickable { navController.navigate(Routes.LoginScreen) },
                                fontSize = 15.sp,
                                fontFamily = pretendard,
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
fun PreviewRegisterScreen() {
    RegisterScreen(navController = rememberNavController())
}