package com.example.frontend.new

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.frontend.R
import com.example.frontend.Routes
import com.example.frontend.api.RetrofitClient
import com.example.frontend.extrafunc.CustomAlertDialog
import com.example.frontend.extrafunc.CustomTextField
import com.example.frontend.model.LoginRequest
import com.example.frontend.pretendard
import com.example.frontend.utils.SecurePreferences
import okhttp3.ResponseBody
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun NewLoginScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val securePrefs = remember { SecurePreferences.getInstance(context) }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }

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

                            securePrefs.saveLoginInfo(userId, username, email)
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FBFF))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                Image(
                    painter = painterResource(R.drawable.fresh_food),
                    contentDescription = "Logo",
                    modifier = Modifier.size(64.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Fresh Check",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1045A1)
                )

                Text(
                    text = "당신의 스마트한 냉장고 관리 도우미",
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(24.dp))

                LoginTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "아이디를 입력해주세요",
                    label = "아이디"
                )

                Spacer(modifier = Modifier.height(12.dp))

                LoginTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "비밀번호를 입력해주세요",
                    isPassword = true,
                    label = "비밀번호"
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { loginUser() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF63B4F6)),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text("로그인", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "회원가입",
                    color = Color(0xFF1D85E6),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        navController.navigate(Routes.NewRegisterScreen)
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (showDialog) {
                    CustomAlertDialog(
                        title = "로그인 성공",
                        message = "환영합니다!",
                        onDismiss = { showDialog = false },
                        onConfirm = {
                            showDialog = false
                            navController.navigate(Routes.NewMainScreen)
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
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewLoginScreen() {
    NewLoginScreen(navController = rememberNavController())
}
