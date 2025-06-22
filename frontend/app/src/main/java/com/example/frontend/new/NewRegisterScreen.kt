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
import com.example.frontend.model.RegisterRequest
import com.example.frontend.pretendard
import okhttp3.ResponseBody
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun NewRegisterScreen(navController: NavController) {
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var serverErrorDialog by remember { mutableStateOf(false) }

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
                        showDialog = true
                    } catch (e: JSONException) {
                        Log.e("Register", "JSON 파싱 오류: ${e.message}")
                        showErrorDialog = true
                    }
                } else if (response.code() == 400) {
                    showErrorDialog = true
                } else {
                    serverErrorDialog = true
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                serverErrorDialog = true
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
                    text = "회원가입",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1045A1)
                )

                Text(
                    text = "간편하게 시작해보세요!",
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(24.dp))

                LoginTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "이름을 입력해주세요",
                    label = "이름"
                )

                Spacer(modifier = Modifier.height(16.dp))

                LoginTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "이메일을 입력해주세요",
                    label = "이메일"
                )

                Spacer(modifier = Modifier.height(16.dp))

                LoginTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "비밀번호를 입력해주세요",
                    isPassword = true,
                    label = "비밀번호"
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { registerUser() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF63B4F6)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("회원가입", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "이미 계정이 있으신가요?",
                    color = Color(0xFF1D85E6),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        navController.navigate(Routes.NewLoginScreen)
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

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

                if (serverErrorDialog) {
                    CustomAlertDialog(
                        title = "서버 오류",
                        message = "잠시 후 다시 시도해주세요.",
                        onDismiss = { serverErrorDialog = false },
                        onConfirm = { serverErrorDialog = false }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewNewRegisterScreen() {
    NewRegisterScreen(navController = rememberNavController())
}