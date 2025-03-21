package com.example.frontend.screen

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.platform.LocalContext
import com.example.frontend.DynamicTopBar
import com.example.frontend.R
import com.example.frontend.Routes
import com.example.frontend.api.RetrofitClient
import com.example.frontend.extrafunc.BottomNavigationBar
import com.example.frontend.extrafunc.ingredientfunc.CartIngredientRow
import com.example.frontend.extrafunc.DatePickerModal
import com.example.frontend.extrafunc.ingredientfunc.IngredientRow
import com.example.frontend.model.CartAddRequest
import com.example.frontend.model.CartItem
import com.example.frontend.model.DirectAddItem
import com.example.frontend.model.DirectAddRequest
import com.example.frontend.pretendard
import com.example.frontend.utils.SecurePreferences
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// 냉장고 재료 리스트 (전역 변수)
var fridgeList = mutableStateListOf<Ingredient>()

//// 장바구니 리스트 (전역 변수로 변경하여 상태 유지)
//val cartList = mutableStateListOf<String>()

val ingredientList = mutableStateListOf<Ingredient>()
// 장바구니 아이템 리스트 (전역 변수)
val cartItems = mutableStateListOf<CartItem>()
@Composable
fun IngredientScreen(navController: NavController
) {
    var selectedTabIndex by remember { mutableStateOf(-1) }
    var selfIngredient by remember { mutableStateOf(TextFieldValue("")) }
    var isTextFieldFocused by remember { mutableStateOf(false) }

    // 유통기한 및 식품군 관련 상태
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }
    val foodCategories = listOf("가공식품", "간식", "신선식품", "어패류", "유제품", "육류", "음료", "조미식품", "즉석식품")
    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(foodCategories.first()) }

    val context = LocalContext.current
    val securePrefs = SecurePreferences.getInstance(context)
    val userId = securePrefs.getLoginInfo().first ?: -1  // 로그인된 유저 ID 가져오기
    // 장바구니 데이터 가져오기 (컴포넌트가 시작될 때 실행)
    LaunchedEffect(userId) {
        fetchCartItems(userId) { newCartItems ->
            cartItems.clear()
            cartItems.addAll(newCartItems)
        }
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
            DynamicTopBar(navController = navController, currentRoute = "IngredientScreen")

            // 내용물을 세로로 정렬하기 위한 박스1
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                //제목 위치
                Text(
                    text = "재료 추가",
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
//
//
//                        if (selectedTabIndex == -1) {
//                            Text(
//                                text = "어떤 재료가 새로 들어왔나요?",
//                                fontSize = 20.sp,
//                                fontWeight = FontWeight.Bold,
//                                fontFamily = pretendard,
//                                color = Color(0xFF1A72D3),
//                                modifier = Modifier
//                                    .fillMaxWidth(),
//                                textAlign = TextAlign.Center
//                            )
//                        }


                        TabRow(selectedTabIndex = if (selectedTabIndex >= 0) selectedTabIndex else 0,
                            modifier = Modifier
                                .padding(horizontal = 66.dp)
                                .background(Color.Transparent),
                            divider = {},
                            contentColor = Color.Transparent,
                            containerColor = Color.Transparent,
                            indicator = { tabPositions ->
                                if (selectedTabIndex >= 0) { // 선택된 탭이 있을 때만 인디케이터 적용
                                    SecondaryIndicator(
                                        modifier = Modifier
                                            .tabIndicatorOffset(tabPositions[selectedTabIndex])
                                            .background(Color.Transparent), color = Color(0xFFBBDEFA)
                                    )
                                }
                            }) {
                            Tab(
                                selected = selectedTabIndex == 0,
                                onClick = { selectedTabIndex = 0; isTextFieldFocused = true },
                                modifier = Modifier
                                    .height(47.dp)
                                    .background(
                                        color = if (selectedTabIndex == 0) Color(0xFFBBDEFA) else Color(0xFF90CAF8),
                                        shape = RoundedCornerShape(
                                            topStart = 10.dp, topEnd = 10.dp, bottomStart = 0.dp, bottomEnd = 0.dp
                                        )
                                    )
                            ) {
                                Text(
                                    text = "직접 추가하기",
                                    fontSize = 18.sp,
                                    fontFamily = pretendard,
                                    fontWeight = FontWeight(600),
                                    color = Color(0xFF1045A1)
                                )
                            }
                            Tab(
                                selected = selectedTabIndex == 1,
                                onClick = { selectedTabIndex = 1 },
                                modifier = Modifier
                                    .height(47.dp)
                                    .background(
                                        color = if (selectedTabIndex == 1) Color(0xFFBBDEFA) else Color(0xFF90CAF8),
                                        shape = RoundedCornerShape(
                                            topStart = 10.dp, topEnd = 10.dp, bottomStart = 0.dp, bottomEnd = 0.dp
                                        )
                                    )
                            ) {
                                Text(
                                    text = "장바구니",
                                    fontSize = 18.sp,
                                    fontFamily = pretendard,
                                    fontWeight = FontWeight(600),
                                    color = Color(0xFF1045A1)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 66.dp)
                                .fillMaxWidth()
                                .wrapContentHeight() // 고정 높이 제거하고 내용에 맞게 늘어나도록 설정
                                .background(
                                    color = Color(0xFFBBDEFA), shape = RoundedCornerShape(
                                        topStart = 0.dp, topEnd = 0.dp, bottomStart = 10.dp, bottomEnd = 10.dp
                                    )
                                )
                        ) {

                            Box(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .fillMaxWidth()
                                    .wrapContentHeight() // 내부 `Box`도 동적으로 크기 변경
                                    .background(
                                        color = Color(0xFFEAF6FF), shape = RoundedCornerShape(size = 5.dp)
                                    )
                            ) {
                                TextField(
                                    value = selfIngredient,
                                    onValueChange = { selfIngredient = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { isTextFieldFocused = it.isFocused },
                                    colors = TextFieldDefaults.colors(
                                        unfocusedContainerColor = Color(0xFFEAF6FF),
                                        focusedContainerColor = Color(0xFFEAF6FF),
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                        focusedTextColor = Color(0xFF1045A1),
                                        unfocusedTextColor = Color(0xFF1045A1)
                                    ),
                                    textStyle = TextStyle(
                                        fontSize = 20.sp,
                                        fontFamily = pretendard,
                                        fontWeight = FontWeight(500)
                                    ),
                                    shape = RoundedCornerShape(size = 5.dp),
                                    leadingIcon = {
                                        Icon(
                                            modifier = Modifier.size(24.dp),
                                            painter = painterResource(R.drawable.search_icon),
                                            contentDescription = "search icon",
                                            tint = Color(0xFF3FA4F4)
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            text = "재료 입력...",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight(500),
                                            fontFamily = pretendard,
                                            color = Color(0xFF1045A1)
                                        )
                                    },
                                    singleLine = true
                                )
                            }

                        }


                        Spacer(modifier = Modifier.height(20.dp))


                        if (selectedTabIndex == 0) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 66.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            color = Color(0xFFBBDEFA), shape = RoundedCornerShape(size = 10.dp)
                                        ), contentAlignment = Alignment.Center
                                ) {
                                    Column {
                                        // 재료 입력
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(55.dp)
                                                .background(Color(0xFFBBDEFA), RoundedCornerShape(10.dp))
                                                .padding(16.dp),
                                            contentAlignment = Alignment.Center // 가운데 정렬 적용
                                        ) {
                                            Text(
                                                text = selfIngredient.text.ifEmpty { "재료 입력..." },
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight(500),
                                                fontFamily = pretendard,
                                                color = Color(0xFF1045A1)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(5.dp))

                                        // 유통기한
                                        Column {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(0.9f)
                                                    .height(1.dp)
                                                    .background(Color.White)
                                                    .align(Alignment.CenterHorizontally)
                                            )
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(55.dp)
                                                    .background(Color.Transparent, RoundedCornerShape(10.dp)),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "유통기한",
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight(500),
                                                    fontFamily = pretendard,
                                                    color = Color(0xFF1045A1),
                                                    modifier = Modifier.padding(start = 16.dp)
                                                )
                                                Button(
                                                    onClick = { showDatePicker = true },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = Color(
                                                            0xFF90CAF8
                                                        )
                                                    ), // 색상 변경
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .wrapContentWidth()
                                                        .padding(end = 5.dp) //버튼 옆으로 5dp 이동
                                                ) {
                                                    Text(
                                                        text = selectedDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                                                        color = Color(0xFF1045A1) // 버튼 안의 글씨 색
                                                    )
                                                }
                                                // DatePickerDialog 표시 (showDatePicker가 true일 때)
                                                if (showDatePicker) {
                                                    DatePickerModal(
                                                        onDateSelected = { millis ->
                                                            millis?.let {
                                                                selectedDate = Instant.ofEpochMilli(it)
                                                                    .atZone(ZoneId.systemDefault())
                                                                    .toLocalDate()
                                                            }
                                                            showDatePicker = false
                                                        },
                                                        onDismiss = { showDatePicker = false }
                                                    )
                                                }

                                            }
                                        }
                                        Spacer(modifier = Modifier.height(5.dp))

                                        // 식품군
                                        Column {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(0.9f)
                                                    .height(1.dp)
                                                    .background(Color.White)
                                                    .align(Alignment.CenterHorizontally)
                                            )

                                            Box(
                                                modifier = Modifier.fillMaxWidth(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Button(
                                                    onClick = { expanded = true },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = Color(
                                                            0xFFBBDEFA
                                                        )
                                                    )
                                                ) {
                                                    Text(
                                                        selectedCategory,
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight(500),
                                                        fontFamily = pretendard,
                                                        color = Color(0xFF1045A1)
                                                    )
                                                }

                                                DropdownMenu(
                                                    expanded = expanded,
                                                    onDismissRequest = { expanded = false },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(Color.White)
                                                ) {
                                                    foodCategories.forEach { category ->
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text(
                                                                    text = category,
                                                                    color = Color(0xFF1045A1),
                                                                    fontSize = 18.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontFamily = pretendard
                                                                )
                                                            },
                                                            onClick = {
                                                                selectedCategory = category
                                                                expanded = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }


                                        Spacer(modifier = Modifier.height(10.dp))


                                        // 담기 버튼
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp)
                                                .background(
                                                    color = Color(0xFF90CAF8), shape = RoundedCornerShape(
                                                        bottomStart = 10.dp, bottomEnd = 10.dp
                                                    )
                                                )
                                                .clickable {
                                                    if (selfIngredient.text.isNotEmpty()) {
                                                        val newIngredient = Ingredient(
                                                            name = selfIngredient.text,
                                                            addedDate = LocalDate.now(), // 현재 날짜를 추가일로 저장
                                                            expiryDate = selectedDate,    // 선택한 유통기한 저장
                                                            category = selectedCategory
                                                        )
                                                        ingredientList.add(newIngredient)

                                                        // 콘솔에 로그 출력
                                                        Log.d("IngredientLog", "추가된 재료: $newIngredient")

                                                        // 입력 필드 초기화
                                                        selfIngredient = TextFieldValue("")

                                                        //선택 후 오늘 날짜로 다시 설정
                                                        selectedDate = LocalDate.now()

                                                    }
                                                }, contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "담기",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight(600),
                                                fontFamily = pretendard,
                                                textAlign = TextAlign.Center,
                                                color = Color(0xFF1045A1)
                                            )
                                        }

                                    }

                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                //재료 담기는 칸 (3개 이상부터 스크롤 가능)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            color = Color(0xFFEAF6FF), shape = RoundedCornerShape(size = 10.dp)
                                        )
                                        .wrapContentHeight()
                                ) {
                                    Column {
                                        if (ingredientList.isNotEmpty()) {
                                            if (ingredientList.size > 3) {
                                                LazyColumn(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(180.dp) // 최대 높이 설정 (스크롤 가능)
                                                ) {
                                                    items(ingredientList) { ingredient ->
                                                        IngredientRow(ingredient, ingredientList)
                                                    }
                                                }
                                            } else {
                                                ingredientList.forEach { ingredient ->
                                                    IngredientRow(ingredient, ingredientList)
                                                }
                                            }
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(55.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "담긴 재료가 없습니다.",
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight(500),
                                                    fontFamily = pretendard,
                                                    textAlign = TextAlign.Center,
                                                    color = Color(0xFF1045A1)
                                                )
                                            }
                                        }

                                        // 추가하기 버튼
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp)
                                                .background(
                                                    color = Color(0xFF90CAF8), shape = RoundedCornerShape(
                                                        bottomStart = 10.dp, bottomEnd = 10.dp
                                                    )
                                                )
                                                .clickable {
                                                    if (userId != -1 && ingredientList.isNotEmpty()) { // 유저가 로그인 상태여야 추가 가능

                                                        sendDirectAddRequest(context, userId, ingredientList) //백엔드로 API 요청
                                                    } else {
                                                        Log.e("IngredientScreen", "유저 정보 없음 또는 추가할 재료가 없음")
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "추가하기",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight(600),
                                                fontFamily = pretendard,
                                                textAlign = TextAlign.Center,
                                                color = Color(0xFF1045A1)
                                            )
                                        }


                                    }
                                }


                            }


                        }

                        // **장바구니 탭 UI**
                        if (selectedTabIndex == 1) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 66.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            color = Color(0xFFBBDEFA), shape = RoundedCornerShape(size = 10.dp)
                                        ), contentAlignment = Alignment.Center
                                ) {
                                    Column {
                                        // 재료 입력
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(55.dp)
                                                .background(Color(0xFFBBDEFA), RoundedCornerShape(10.dp))
                                                .padding(16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = selfIngredient.text.ifEmpty { "재료 입력..." },
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight(500),
                                                fontFamily = pretendard,
                                                color = Color(0xFF1045A1)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(5.dp))

                                        // 담기 버튼
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp)
                                                .background(
                                                    color = Color(0xFF90CAF8), shape = RoundedCornerShape(
                                                        bottomStart = 10.dp, bottomEnd = 10.dp
                                                    )
                                                )
                                                .clickable {
                                                    if (selfIngredient.text.isNotEmpty()) {
                                                        sendCartAddRequest(context, userId, selfIngredient.text) {
                                                            // 성공하면 장바구니 목록 새로고침
                                                            fetchCartItems(userId) { newCartItems ->
                                                                cartItems.clear()
                                                                cartItems.addAll(newCartItems)
                                                            }
                                                        }
                                                        selfIngredient = TextFieldValue("") // 입력 초기화
                                                    }
                                                }, contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "담기",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight(600),
                                                fontFamily = pretendard,
                                                textAlign = TextAlign.Center,
                                                color = Color(0xFF1045A1)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // 장바구니 담기는 칸 (3개 이상부터 스크롤 가능)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            color = Color(0xFFEAF6FF), shape = RoundedCornerShape(size = 10.dp)
                                        )
                                        .wrapContentHeight()
                                ) {
                                    Column {
                                        if (cartItems.isNotEmpty()) {
                                            if (cartItems.size > 3) {
                                                LazyColumn(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(180.dp) // 3개 이상이면 스크롤 가능
                                                ) {
                                                    items(cartItems) { cartItem ->
                                                        CartIngredientRow(cartItem, userId) {
                                                            fetchCartItems(userId) { newCartItems ->
                                                                cartItems.clear()
                                                                cartItems.addAll(newCartItems)
                                                            }
                                                        }
                                                    }
                                                }
                                            } else {
                                                cartItems.forEach { cartItem ->
                                                    CartIngredientRow(cartItem, userId) {
                                                        fetchCartItems(userId) { newCartItems ->
                                                            cartItems.clear()
                                                            cartItems.addAll(newCartItems)
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(55.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "장바구니가 비어있습니다",
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight(500),
                                                    fontFamily = pretendard,
                                                    textAlign = TextAlign.Center,
                                                    color = Color(0xFF1045A1)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // 구매완료 버튼
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp)
                                                .background(
                                                    color = Color(0xFF90CAF8), shape = RoundedCornerShape(
                                                        bottomStart = 10.dp, bottomEnd = 10.dp
                                                    )
                                                )
                                                .clickable {
                                                    if (cartItems.isNotEmpty()) {
                                                        clearCart(context, userId) {
                                                            fetchCartItems(userId) { newCartItems ->
                                                                cartItems.clear()
                                                                cartItems.addAll(newCartItems)  // 장바구니 전체 삭제 후 목록 갱신
                                                            }
                                                        }
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "구매완료",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight(600),
                                                fontFamily = pretendard,
                                                textAlign = TextAlign.Center,
                                                color = Color(0xFF1045A1)
                                            )
                                        }
                                    }
                                }
                            }
                        }




                        if (!isTextFieldFocused && selectedTabIndex == -1) {

                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier.paint(painter = painterResource(R.drawable.select_camera)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        modifier = Modifier.clickable {
                                            navController.navigate(Routes.CameraScreen)
                                        },
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            modifier = Modifier.size(200.dp),
                                            painter = painterResource(R.drawable.camera_icon),
                                            contentDescription = "camera icon",
                                            tint = Color.White
                                        )

                                        Text(
                                            text = "영수증 찍기",
                                            fontSize = 25.sp,
                                            fontFamily = pretendard,
                                            fontWeight = FontWeight(700),
                                            color = Color(0xFF1045A1)
                                        )

                                    }

                                }



                                Spacer(modifier = Modifier.height(20.dp))
                                Button(
                                    onClick = {
                                        navController.navigate(Routes.ReciptScreen)
                                    }, modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 60.dp)
                                        .background(
                                            color = Color(0xFF90CAF8), shape = RoundedCornerShape(size = 10.dp)
                                        ), colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF90CAF8)
                                    )
                                ) {
                                    Text(
                                        text = "영수증 보기",
                                        fontSize = 25.sp,
                                        fontFamily = pretendard,
                                        fontWeight = FontWeight(700),
                                        color = Color.White
                                    )
                                }

                            }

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
                    selectedTab = "Ingredient",
                    onTabSelected = { },
                    navController = navController
                )
            }
        }
    }

}

fun sendDirectAddRequest(context: Context, userId: Int, ingredients: List<Ingredient>) {
    if (ingredients.isEmpty()) return // 추가할 재료가 없으면 실행 안 함

    val items = ingredients.map { ingredient ->
        DirectAddItem(
            productName = ingredient.name,
            category = ingredient.category,
            expirationDate = ingredient.expiryDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        )
    }

    val request = DirectAddRequest(userId, items)

    RetrofitClient.instance.directAddItems(request).enqueue(object : Callback<Void> {
        override fun onResponse(call: Call<Void>, response: Response<Void>) {
            if (response.isSuccessful) {
                Toast.makeText(context, "재료 추가 성공!", Toast.LENGTH_SHORT).show()
                Log.d("IngredientScreen", "재료 추가 성공")

                // 추가 후 리스트 초기화
                ingredientList.clear()
            } else {
                val errorMessage = "재료 추가 실패: ${response.code()}"
                Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                Log.e("IngredientScreen", errorMessage)
            }
        }

        override fun onFailure(call: Call<Void>, t: Throwable) {
            val errorMessage = "네트워크 오류: ${t.message}"
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
            Log.e("IngredientScreen", errorMessage)
        }
    })
}

fun sendCartAddRequest(context: Context, userId: Int, itemName: String, onSuccess: () -> Unit) {
    if (itemName.isEmpty()) return

    val request = CartAddRequest(userId, itemName)

    RetrofitClient.instance.addCartItem(request).enqueue(object : Callback<Void> {
        override fun onResponse(call: Call<Void>, response: Response<Void>) {
            if (response.isSuccessful) {
                Toast.makeText(context, "장바구니 추가 성공!", Toast.LENGTH_SHORT).show()
                Log.d("IngredientScreen", "장바구니 추가 성공")
                onSuccess() // 성공 후 UI 업데이트
            } else {
                val errorMessage = "장바구니 추가 실패: ${response.code()}"
                Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                Log.e("IngredientScreen", errorMessage)
            }
        }

        override fun onFailure(call: Call<Void>, t: Throwable) {
            val errorMessage = "네트워크 오류: ${t.message}"
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
            Log.e("IngredientScreen", errorMessage)
        }
    })
}

// 장바구니 데이터 가져오기
fun fetchCartItems(userId: Int, updateCartState: (List<CartItem>) -> Unit) {
    RetrofitClient.instance.getCartItems(userId).enqueue(object : Callback<List<CartItem>> {
        override fun onResponse(call: Call<List<CartItem>>, response: Response<List<CartItem>>) {
            if (response.isSuccessful) {
                response.body()?.let { items ->
                    Log.d("fetchCartItems", "장바구니 불러오기 성공: ${items.size}개")

                    // 각 아이템의 ID 로그 찍기
                    items.forEach { item ->
                        Log.d("fetchCartItems", "아이템: ${item.itemName}, ID: ${item.cartItemId}")
                    }

                    updateCartState(items)  // UI 갱신
                }
            } else {
                Log.e("fetchCartItems", "장바구니 불러오기 실패: ${response.code()}")
            }
        }

        override fun onFailure(call: Call<List<CartItem>>, t: Throwable) {
            Log.e("fetchCartItems", "네트워크 오류: ${t.message}")
        }
    })
}
// 장바구니 아이템 삭제 API 호출
fun deleteCartItem(context: Context, itemId: Int, userId: Int, onCartUpdated: (List<CartItem>) -> Unit) {
    Log.d("CartIngredientRow", "삭제 요청 - 아이템 ID: $itemId")  // 삭제 요청 로그 추가

    RetrofitClient.instance.deleteCartItem(itemId).enqueue(object : Callback<Void> {
        override fun onResponse(call: Call<Void>, response: Response<Void>) {
            if (response.isSuccessful) {
                Log.d("CartIngredientRow", "장바구니 아이템 삭제 성공 (ID: $itemId)")
                Toast.makeText(context, "장바구니에서 삭제되었습니다!", Toast.LENGTH_SHORT).show()

                // 삭제 후 장바구니 최신 목록 가져오기
                fetchCartItems(userId, onCartUpdated)  // UI 갱신 함수 호출
            } else {
                Log.e("CartIngredientRow", "장바구니 아이템 삭제 실패: ${response.code()} - ${response.errorBody()?.string()}")
            }
        }

        override fun onFailure(call: Call<Void>, t: Throwable) {
            Log.e("CartIngredientRow", "네트워크 오류: ${t.message}")
        }
    })
}
// 장바구니 전체 삭제 API 호출
fun clearCart(context: Context, userId: Int, onCartCleared: () -> Unit) {
    Log.d("clearCart", "장바구니 전체 삭제 요청 (User ID: $userId)")

    RetrofitClient.instance.clearCart(userId).enqueue(object : Callback<Void> {
        override fun onResponse(call: Call<Void>, response: Response<Void>) {
            if (response.isSuccessful) {
                Log.d("clearCart", "🛒 장바구니 전체 삭제 성공")
                Toast.makeText(context, "장바구니를 비웠습니다!", Toast.LENGTH_SHORT).show()

                // 장바구니 비운 후 UI 갱신
                onCartCleared()
            } else {
                Log.e("clearCart", "장바구니 전체 삭제 실패: ${response.code()} - ${response.errorBody()?.string()}")
            }
        }

        override fun onFailure(call: Call<Void>, t: Throwable) {
            Log.e("clearCart", "네트워크 오류: ${t.message}")
        }
    })
}

@Preview(showBackground = true)
@Composable
fun PreviewIngredientScreen() {
    IngredientScreen(navController = rememberNavController())
}