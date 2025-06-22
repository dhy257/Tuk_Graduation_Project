//package com.example.frontend.screen
//
//import android.app.AlarmManager
//import android.app.PendingIntent
//import android.content.Context
//import android.content.Intent
//import android.content.pm.PackageManager
//import android.os.Build
//import android.widget.Toast
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.input.KeyboardType
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.core.content.ContextCompat
//import androidx.navigation.NavController
//import androidx.navigation.compose.rememberNavController
//import com.example.frontend.AlarmReceiver
//import com.example.frontend.DynamicTopBar
//import com.example.frontend.PriorityAlarmReceiver
//import com.example.frontend.R
//import com.example.frontend.Routes
//import com.example.frontend.extrafunc.BottomNavigationBar
//import com.example.frontend.extrafunc.navigateSafely
//import com.example.frontend.pretendard
//import com.example.frontend.utils.SecurePreferences
//import java.time.LocalDate
//import java.time.temporal.ChronoUnit
//
//@Composable
//fun SettingScreen(navController: NavController) {
//    val context = LocalContext.current
//    val sharedPreferences = context.getSharedPreferences("AlarmSettings", Context.MODE_PRIVATE)
//
//    var daysBeforeAlarm by remember {
//        mutableIntStateOf(
//            sharedPreferences.getInt(
//                "daysBeforeAlarm",
//                3
//            )
//        )
//    }
//    var alarmType by remember {
//        mutableStateOf(
//            sharedPreferences.getString("alarmType", "single") ?: "single"
//        )
//    }
//    var priorityAlarmType by remember {
//        mutableStateOf(
//            sharedPreferences.getString(
//                "priority_alarm",
//                "single"
//            ) ?: "single"
//        )
//    }
//    var priorityConsumptionEnabled by remember {
//        mutableStateOf(
//            sharedPreferences.getBoolean(
//                "priority_consumption",
//                false
//            )
//        )
//    }
//
//    var isPermissionGranted by remember { mutableStateOf(checkNotificationPermission(context)) }
//
//    val notificationPermissionLauncher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.RequestPermission()
//    ) { isGranted ->
//        isPermissionGranted = isGranted
//        if (isGranted) {
//            Toast.makeText(context, "알람 권한이 허용되었습니다.", Toast.LENGTH_SHORT).show()
//        } else {
//            Toast.makeText(context, "알람 권한이 거부되었습니다.", Toast.LENGTH_SHORT).show()
//        }
//    }
//
//    // 가장 외부 배경색 맞추기 박스
//    Box(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(color = Color(0xFF90CAF8))
//    ) {
//        // 배경 이미지 박스
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(
//                    top = WindowInsets.statusBars.asPaddingValues()
//                        .calculateTopPadding(), // 상단바만큼 패딩
//                    bottom = WindowInsets.navigationBars.asPaddingValues()
//                        .calculateBottomPadding() // 하단바만큼 패딩
//                )
//        ) {
//            // 배경 이미지 (꽉 채우기)
//            Image(
//                modifier = Modifier.fillMaxSize(),
//                painter = painterResource(R.drawable.main_screen),
//                contentDescription = null,
//                contentScale = ContentScale.FillBounds
//            )
//            // 탑바 추가
//            DynamicTopBar(navController = navController, currentRoute = "SettingScreen")
//
//            // 내용물을 세로로 정렬하기 위한 박스1
//            Column(
//                modifier = Modifier.fillMaxSize(),
//                verticalArrangement = Arrangement.Center,
//                horizontalAlignment = Alignment.CenterHorizontally
//            ) {
//
//                //제목 위치
//                Text(
//                    text = "사용자 알림 설정",
//                    fontSize = 30.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = Color(0xFF1A72D3),
//                    modifier = Modifier
//                        .fillMaxWidth(),
//                    textAlign = TextAlign.Center
//                )
//
//                // 자연스러움을 위한 박스
//                Box(
//                    modifier = Modifier
//                        .fillMaxSize()
//                        .padding(16.dp),
//                    contentAlignment = Alignment.Center
//                ) {
//                    // 실제 내용물이 담기는 컬럼
//                    Column(
//                        modifier = Modifier
//                            .fillMaxSize()
//                            .padding(
//                                top = WindowInsets.statusBars.asPaddingValues()
//                                    .calculateTopPadding(),
//                                bottom = WindowInsets.navigationBars.asPaddingValues()
//                                    .calculateBottomPadding()
//                            ),
//                        horizontalAlignment = Alignment.CenterHorizontally,
//                        verticalArrangement = Arrangement.Center // 세로 중앙
//                    ) {
//                        Text(
//                            text = "원하는 알림 방식을 선택해주세요",
//                            fontSize = 25.sp,
//                            fontWeight = FontWeight.Bold,
//                            fontFamily = pretendard,
//                            color = Color(0xFF1A72D3),
//                            textAlign = TextAlign.Center,
//                            modifier = Modifier
//                                .fillMaxWidth()
//                        )
//
//                        // 유통기한 알림 일수 설정
//                        SettingInputField(
//                            label = "유통기한 며칠 전에 알림을 받을까요?",
//                            value = daysBeforeAlarm,
//                            onValueChange = {
//                                daysBeforeAlarm = it
//                                sharedPreferences.edit().putInt("daysBeforeAlarm", it).apply()
//                                Toast.makeText(
//                                    context,
//                                    "유통기한 알림이 ${it}일 전에 설정되었습니다.",
//                                    Toast.LENGTH_SHORT
//                                )
//                                    .show()
//                            }
//                        )
//
//                        Spacer(modifier = Modifier.height(12.dp))
//
//                        // 일반 알람 방식 선택 (단일 or 개별)
//                        Text("알람 방식을 선택하세요:", fontSize = 18.sp, fontWeight = FontWeight.Bold)
//                        Row(
//                            modifier = Modifier.padding(8.dp),
//                            horizontalArrangement = Arrangement.SpaceEvenly
//                        ) {
//                            RadioButtonWithLabel(
//                                label = "단순하게",
//                                selected = alarmType == "single",
//                                onSelect = {
//                                    alarmType = "single"
//                                    sharedPreferences.edit().putString("alarmType", "single")
//                                        .apply()
//                                    Toast.makeText(context, "알람 방식이 단순하게 바뀝니다.", Toast.LENGTH_SHORT)
//                                        .show()
//                                }
//                            )
//                            RadioButtonWithLabel(
//                                label = "자세하게",
//                                selected = alarmType == "multiple",
//                                onSelect = {
//                                    alarmType = "multiple"
//                                    sharedPreferences.edit().putString("alarmType", "multiple")
//                                        .apply()
//                                    Toast.makeText(
//                                        context,
//                                        "알람 방식이 자세하게 바뀝니다.",
//                                        Toast.LENGTH_SHORT
//                                    )
//                                        .show()
//                                }
//                            )
//                        }
//
//                        // 우선 소비 사용 여부 (On/Off 스위치)
//                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                            Text("우선 소비 기능", fontSize = 18.sp, fontWeight = FontWeight.Bold)
//                            Switch(checked = priorityConsumptionEnabled, onCheckedChange = {
//                                priorityConsumptionEnabled = it
//                                sharedPreferences.edit().putBoolean("priority_consumption", it)
//                                    .apply()
//                                Toast.makeText(
//                                    context,
//                                    "우선 소비 기능이 ${if (it) "켜졌습니다" else "꺼졌습니다"}.",
//                                    Toast.LENGTH_SHORT
//                                ).show()
//                            })
//                        }
//
//                        // 우선 소비 기능이 켜져 있을 때만 알림 방식 선택 보이기
//                        if (priorityConsumptionEnabled) {
//                            Text(
//                                "우선 소비 알림 방식을 선택하세요:",
//                                fontSize = 18.sp,
//                                fontWeight = FontWeight.Bold
//                            )
//                            Row(
//                                modifier = Modifier.fillMaxWidth(),
//                                horizontalArrangement = Arrangement.Center
//                            ) {
//                                RadioButtonWithLabel(
//                                    label = "단순하게",
//                                    selected = priorityAlarmType == "single",
//                                    onSelect = {
//                                        priorityAlarmType = "single"
//                                        sharedPreferences.edit()
//                                            .putString("priority_alarm", "single")
//                                            .apply()
//                                        Toast.makeText(
//                                            context,
//                                            "우선 소비 알림이 단순하게 바뀝니다.",
//                                            Toast.LENGTH_SHORT
//                                        )
//                                            .show()
//                                    }
//                                )
//                                RadioButtonWithLabel(
//                                    label = "자세하게",
//                                    selected = priorityAlarmType == "multiple",
//                                    onSelect = {
//                                        priorityAlarmType = "multiple"
//                                        sharedPreferences.edit()
//                                            .putString("priority_alarm", "multiple")
//                                            .apply()
//                                        Toast.makeText(
//                                            context,
//                                            "우선 소비 알림이 자세하게 바뀝니다.",
//                                            Toast.LENGTH_SHORT
//                                        )
//                                            .show()
//                                    }
//                                )
//                            }
//                        }
//
//                        Spacer(modifier = Modifier.height(16.dp))
//
//                        // 테스트 버튼 두 개를 가로 정렬
//                        Row(
//                            modifier = Modifier.fillMaxWidth(),
//                            horizontalArrangement = Arrangement.SpaceEvenly
//                        ) {
//                            Button(
//                                onClick = {
//                                    if (isPermissionGranted) {
//                                        val savedAlarmType =
//                                            sharedPreferences.getString("alarmType", "single")
//                                                ?: "single"
//                                        if (savedAlarmType == "single") {
//                                            testAlarmWithFridgeItemsSingle(
//                                                context,
//                                                fridgeList,
//                                                daysBeforeAlarm
//                                            )
//                                        } else {
//                                            testAlarmWithFridgeItemsMultiple(
//                                                context,
//                                                fridgeList,
//                                                daysBeforeAlarm
//                                            )
//                                        }
//                                    } else {
//                                        notificationPermissionLauncher.launch("android.permission.POST_NOTIFICATIONS")
//                                    }
//                                }
//                            ) {
//                                Text("테스트 알람")
//                            }
//
//                            Button(
//                                onClick = {
//                                    if (isPermissionGranted) {
//                                        if (priorityConsumptionEnabled) {
//                                            if (priorityAlarmType == "single") {
//                                                testPriorityAlarmSingle(
//                                                    context,
//                                                    fridgeList,
//                                                    daysBeforeAlarm
//                                                )
//                                            } else {
//                                                testPriorityAlarmMultiple(
//                                                    context,
//                                                    fridgeList,
//                                                    daysBeforeAlarm
//                                                )
//                                            }
//                                            Toast.makeText(
//                                                context,
//                                                "테스트 우선 소비 알람이 예약되었습니다!",
//                                                Toast.LENGTH_SHORT
//                                            ).show()
//                                        } else {
//                                            Toast.makeText(
//                                                context,
//                                                "우선 소비 기능이 꺼져 있습니다!",
//                                                Toast.LENGTH_SHORT
//                                            )
//                                                .show()
//                                        }
//                                    } else {
//                                        notificationPermissionLauncher.launch("android.permission.POST_NOTIFICATIONS")
//                                    }
//                                }
//                            ) {
//                                Text("테스트 우선")
//                            }
//                        }
//                        //
//                        Spacer(modifier = Modifier.height(15.dp))
//                        Button(
//                            onClick = {
//                                logoutUser(navController, context)
//                                navController.navigate("LoginScreen")
//                            }
//                        ){
//                            Text("로그아웃")
//                        }
//                        //
//                    }
//
//
//                }
//
//
//            }
//            Column(
//                modifier = Modifier.fillMaxSize(),
//                verticalArrangement = Arrangement.Bottom
//            ) {
//                BottomNavigationBar(
//                    selectedTab = "Profile",
//                    onTabSelected = { navigateSafely(navController, it) },
//                    navController = navController
//                )
//            }
//
//        }
//    }
//}
//
//
////알람 방식 선택을 위한 RadioButton
//@Composable
//fun RadioButtonWithLabel(label: String, selected: Boolean, onSelect: () -> Unit) {
//    Row(verticalAlignment = Alignment.CenterVertically) {
//        RadioButton(selected = selected, onClick = onSelect)
//        Text(text = label, fontSize = 16.sp, fontWeight = FontWeight.Medium)
//    }
//}
//
//// 알람 설정 입력 필드 (숫자 입력)
//@Composable
//fun SettingInputField(label: String, value: Int, onValueChange: (Int) -> Unit) {
//    var inputText by remember { mutableStateOf(value.toString()) }
//
//    Column(horizontalAlignment = Alignment.CenterHorizontally) {
//        Text(
//            text = label,
//            fontSize = 18.sp,
//            fontWeight = FontWeight.Bold,
//            color = Color.Black
//        )
//        OutlinedTextField(
//            value = inputText,
//            onValueChange = { newValue ->
//                if (newValue.trim().isEmpty()) {
//                    inputText = ""
//                    onValueChange(0)
//                } else if (newValue.all { it.isDigit() }) {
//                    val intValue = newValue.toIntOrNull() ?: 0
//                    inputText = intValue.toString()
//                    onValueChange(intValue)
//                }
//            },
//            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
//            modifier = Modifier
//                .fillMaxWidth(0.8f)
//                .padding(8.dp),
//            textStyle = LocalTextStyle.current.copy(
//                fontSize = 18.sp,
//                fontWeight = FontWeight.Bold,
//                color = Color.Black,
//                textAlign = TextAlign.Center
//            )
//        )
//    }
//}
//
//// 알람 권한 체크 함수
//fun checkNotificationPermission(context: Context): Boolean {
//    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//        ContextCompat.checkSelfPermission(
//            context,
//            "android.permission.POST_NOTIFICATIONS"
//        ) == PackageManager.PERMISSION_GRANTED
//    } else {
//        true
//    }
//}
//
//fun testAlarmWithFridgeItemsSingle(
//    context: Context,
//    fridgeList: List<Ingredient>,
//    daysBeforeAlarm: Int
//) {
//    val today = LocalDate.now()
//    val soonExpiringItems = fridgeList.filter {
//        val dDay = ChronoUnit.DAYS.between(today, it.expiryDate).toInt()
//        dDay in 0..daysBeforeAlarm
//    }
//
//    if (soonExpiringItems.isEmpty()) {
//        Toast.makeText(context, "유통기한이 임박한 재료가 없습니다!", Toast.LENGTH_SHORT).show()
//        return
//    }
//
//    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
//    val intent = Intent(context, AlarmReceiver::class.java).apply {
//        putExtra("ingredientName", "⚠️ 유통기한 임박한 재료가 있습니다")
//        putExtra("expiryDate", "확인하세요!")
//    }
//
//    val pendingIntent = PendingIntent.getBroadcast(
//        context, 1000, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
//    )
//
//    alarmManager.set(
//        AlarmManager.RTC_WAKEUP,
//        System.currentTimeMillis() + 5000,
//        pendingIntent
//    )
//
//    Toast.makeText(context, "테스트 알람이 예약되었습니다!", Toast.LENGTH_SHORT).show()
//}
//
//fun testAlarmWithFridgeItemsMultiple(
//    context: Context,
//    fridgeList: List<Ingredient>,
//    daysBeforeAlarm: Int
//) {
//    val today = LocalDate.now()
//    val soonExpiringItems = fridgeList.filter {
//        val dDay = ChronoUnit.DAYS.between(today, it.expiryDate).toInt()
//        dDay in 0..daysBeforeAlarm
//    }
//
//    if (soonExpiringItems.isEmpty()) {
//        Toast.makeText(context, "유통기한이 임박한 재료가 없습니다!", Toast.LENGTH_SHORT).show()
//        return
//    }
//
//    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
//
//    soonExpiringItems.forEachIndexed { index, ingredient ->
//        val notificationId = 2000 + index
//
//        val intent = Intent(context, AlarmReceiver::class.java).apply {
//            putExtra("ingredientName", ingredient.name)
//            putExtra("expiryDate", "유통기한: ${ingredient.expiryDate}")
//            putExtra("notificationId", notificationId)
//        }
//
//        val pendingIntent = PendingIntent.getBroadcast(
//            context,
//            3000 + index,
//            intent,
//            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
//        )
//
//        alarmManager.set(
//            AlarmManager.RTC_WAKEUP,
//            System.currentTimeMillis() + (5000 + index * 1000),
//            pendingIntent
//        )
//    }
//    Toast.makeText(context, "테스트 알람이 예약되었습니다!", Toast.LENGTH_SHORT).show()
//}
//
//
//fun testPriorityAlarmSingle(
//    context: Context,
//    fridgeList: List<Ingredient>,
//    daysBeforeAlarm: Int
//) {
//    val today = LocalDate.now()
//    val soonExpiringItems = fridgeList.filter {
//        val dDay = ChronoUnit.DAYS.between(today, it.expiryDate).toInt()
//        dDay in 0..daysBeforeAlarm && it.state == IngredientState.FRESH  // ✅ 신선한(FRESH) 재료만 필터링
//    }
//
//    if (soonExpiringItems.isEmpty()) {
//        Toast.makeText(context, "우선 소비 대상 신선한 재료가 없습니다!", Toast.LENGTH_SHORT).show()
//        return
//    }
//
//    val nearestExpiryItem =
//        soonExpiringItems.minByOrNull { ChronoUnit.DAYS.between(today, it.expiryDate).toInt() }
//
//    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
//    val intent = Intent(context, PriorityAlarmReceiver::class.java).apply {
//        putExtra("title", "⚠️ 우선 소비 알림")
//        putExtra(
//            "message",
//            "${nearestExpiryItem?.name}의 유통기한이 ${nearestExpiryItem?.expiryDate}까지입니다."
//        )
//    }
//
//    val pendingIntent = PendingIntent.getBroadcast(
//        context, 5001, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
//    )
//
//    alarmManager.set(
//        AlarmManager.RTC_WAKEUP,
//        System.currentTimeMillis() + 5000,
//        pendingIntent
//    )
//}
//
//fun testPriorityAlarmMultiple(
//    context: Context,
//    fridgeList: List<Ingredient>,
//    daysBeforeAlarm: Int
//) {
//    val today = LocalDate.now()
//    val soonExpiringItems = fridgeList.filter {
//        val dDay = ChronoUnit.DAYS.between(today, it.expiryDate).toInt()
//        dDay in 0..daysBeforeAlarm && it.state == IngredientState.FRESH  // ✅ 신선한(FRESH) 재료만 필터링
//    }
//
//    if (soonExpiringItems.isEmpty()) {
//        Toast.makeText(context, "우선 소비 대상 신선한 재료가 없습니다!", Toast.LENGTH_SHORT).show()
//        return
//    }
//
//    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
//    val expiryDateSet = soonExpiringItems.groupBy { it.expiryDate }
//
//    expiryDateSet.forEach { (date, items) ->
//        val intent = Intent(context, PriorityAlarmReceiver::class.java).apply {
//            putExtra("title", "⚠️ 우선 소비 알림")
//            putExtra("message", "${items.size}개의 신선한 재료가 ${date}까지 소비해야 합니다.")
//        }
//
//        val pendingIntent = PendingIntent.getBroadcast(
//            context,
//            6000 + date.hashCode(),
//            intent,
//            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
//        )
//
//        alarmManager.set(
//            AlarmManager.RTC_WAKEUP,
//            System.currentTimeMillis() + 5000,
//            pendingIntent
//        )
//    }
//}
//
//
//@Preview(showBackground = true)
//@Composable
//fun PreviewSettingScreen() {
//    SettingScreen(navController = rememberNavController())
//}
//
//fun logoutUser(navController: NavController, context: Context) {
//    SecurePreferences.getInstance(context).clearLoginInfo() // 로그인 정보 삭제
//    navController.navigate(Routes.LoginScreen) {
//        popUpTo(Routes.MainScreen) { inclusive = true } // 스택에서 메인 화면 제거
//    }
//}

package com.example.frontend.screen

import android.content.Context
import android.os.Build
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.frontend.DynamicTopBar
import com.example.frontend.R
import com.example.frontend.Routes
import com.example.frontend.extrafunc.BottomNavigationBar
import com.example.frontend.extrafunc.navigateSafely
import com.example.frontend.utils.SecurePreferences

@Composable
fun SettingScreen(navController: NavController) {
    val context = LocalContext.current
    val sharedPreferences = context.getSharedPreferences("AlarmSettings", Context.MODE_PRIVATE)

    var daysBeforeAlarm by remember {
        mutableIntStateOf(sharedPreferences.getInt("daysBeforeAlarm", 3))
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
                painter = painterResource(R.drawable.main_screen),
                contentDescription = null,
                contentScale = ContentScale.FillBounds
            )

            // 탑바 추가
            DynamicTopBar(navController = navController, currentRoute = "userRecommendScreen")

            // 내용물을 세로로 정렬하기 위한 박스1
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                //제목 위치
                Text(
                    text = "제목",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A72D3),
                    modifier = Modifier
                        .fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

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
                        SettingInputField(
                            label = "유통기한 며칠 전에 알림을 받을까요?",
                            value = daysBeforeAlarm,
                            onValueChange = {
                                daysBeforeAlarm = it
                                sharedPreferences.edit().putInt("daysBeforeAlarm", it).apply()
                                Toast.makeText(
                                    context,
                                    "유통기한 알림이 ${it}일 전에 설정되었습니다.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )

                        Spacer(modifier = Modifier.height(15.dp))

                        Button(
                            onClick = {
                                logoutUser(navController, context)
                                navController.navigate("LoginScreen")
                            }
                        ) {
                            Text("로그아웃")
                        }
                    }
                }
            }

            // 하단 바 추가
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Bottom
            ) {
                BottomNavigationBar(
                    selectedTab = "Main",
                    onTabSelected = { },
                    navController = navController
                )
            }
        }
    }
}

@Composable
fun SettingInputField(label: String, value: Int, onValueChange: (Int) -> Unit) {
    var inputText by remember { mutableStateOf(value.toString()) }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        OutlinedTextField(
            value = inputText,
            onValueChange = { newValue ->
                if (newValue.trim().isEmpty()) {
                    inputText = ""
                    onValueChange(0)
                } else if (newValue.all { it.isDigit() }) {
                    val intValue = newValue.toIntOrNull() ?: 0
                    inputText = intValue.toString()
                    onValueChange(intValue)
                }
            },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .padding(8.dp),
            textStyle = LocalTextStyle.current.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
        )
    }
}

fun logoutUser(navController: NavController, context: Context) {
    SecurePreferences.getInstance(context).clearLoginInfo()
    navController.navigate(Routes.LoginScreen) {
        popUpTo(Routes.MainScreen) { inclusive = true }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewSettingScreen() {
    SettingScreen(navController = rememberNavController())
}