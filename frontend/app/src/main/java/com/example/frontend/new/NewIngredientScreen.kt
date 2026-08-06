package com.example.frontend.new

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.frontend.extrafunc.DatePickerModal
import com.example.frontend.model.CartItem
import com.example.frontend.screen.Ingredient
import com.example.frontend.screen.clearCart
import com.example.frontend.screen.fetchCartItems
import com.example.frontend.screen.sendCartAddRequest
import com.example.frontend.screen.sendDirectAddRequest
import com.example.frontend.utils.SecurePreferences
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.frontend.extrafunc.ingredientfunc.CartIngredientRow
import com.example.frontend.extrafunc.ingredientfunc.IngredientRow
import java.time.format.DateTimeFormatter

val ingredientList = mutableStateListOf<Ingredient>()
val cartItems = mutableStateListOf<CartItem>()

@Composable
fun NewIngredientScreenTabs(selectedTabIndex: Int, onTabSelected: (Int) -> Unit) {
    TabRow(
        selectedTabIndex = selectedTabIndex,
        containerColor = Color.White,
        contentColor = Color(0xFF1045A1),
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                color = Color(0xFF90CAF8)
            )
        }
    ) {
        Tab(
            selected = selectedTabIndex == 0,
            onClick = { onTabSelected(0) },
            text = { Text("직접 추가") }
        )
        Tab(
            selected = selectedTabIndex == 1,
            onClick = { onTabSelected(1) },
            text = { Text("장바구니") }
        )
    }
}

@Composable
fun DirectAddTabContent(
    selfIngredient: TextFieldValue,
    onIngredientChange: (TextFieldValue) -> Unit,
    selectedDate: LocalDate,
    onDateClick: () -> Unit,
    selectedCategory: String,
    foodCategories: List<String>,
    onCategorySelected: (String) -> Unit,
    onAddIngredient: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "제품명",
                    color = Color.DarkGray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                EditableFieldOutlined(index = 0, value = selfIngredient.text) { _, newValue ->
                    onIngredientChange(TextFieldValue(newValue))
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "카테고리",
                    color = Color.DarkGray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                EditableOutlinedDropdown(
                    index = 0,
                    selected = selectedCategory,
                    items = foodCategories
                ) { _, selected ->
                    onCategorySelected(selected)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "유통기한",
                    color = Color.DarkGray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                OutlinedTextField(
                    value = selectedDate.toString(),
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = onDateClick) {
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = "날짜 선택",
                                tint = Color.DarkGray
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.DarkGray,
                        unfocusedTextColor = Color.DarkGray,
                        focusedBorderColor = Color(0xFF90CAF9),
                        unfocusedBorderColor = Color.LightGray,
                        focusedContainerColor = Color(0xFFF2F6FD),
                        unfocusedContainerColor = Color(0xFFF2F6FD),
                        focusedLabelColor = Color.Transparent,
                        unfocusedLabelColor = Color.Transparent
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onAddIngredient,
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF63B4F6))
                ) {
                    Text("+ 이 재료 목록에 추가", color = Color.White)
                }
            }
        }
    }
}


@Composable
fun CartTabContent(
    selfIngredient: TextFieldValue,
    onIngredientChange: (TextFieldValue) -> Unit,
    onAddToCart: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "제품명",
                    color = Color.DarkGray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                EditableFieldOutlined(index = 0, value = selfIngredient.text) { _, newValue ->
                    onIngredientChange(TextFieldValue(newValue))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onAddToCart,
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF63B4F6))
                ) {
                    Text("+ 장바구니에 담기", color = Color.White)
                }
            }
        }

    }
}

@Composable
fun NewIngredientScreen(navController: NavController) {
    val context = LocalContext.current
    val securePrefs = SecurePreferences.getInstance(context)
    val userId = securePrefs.getLoginInfo().first ?: -1

    var selectedTabIndex by remember { mutableStateOf(0) }
    var selfIngredient by remember { mutableStateOf(TextFieldValue("")) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }
    val foodCategories = listOf("가공식품", "간식", "신선식품", "어패류", "유제품", "육류", "음료", "조미식품", "즉석식품")
    var selectedCategory by remember { mutableStateOf(foodCategories.first()) }

    LaunchedEffect(userId) {
        fetchCartItems(userId) { newCartItems ->
            cartItems.clear()
            cartItems.addAll(newCartItems)
        }
    }

    Scaffold(
        topBar = { NewTopBar(title = "재료 추가", navController = navController) },
        bottomBar = { NewBottomNav(navController) },
        containerColor = Color.White
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // 항상 위에 고정될 탭
                NewIngredientScreenTabs(
                    selectedTabIndex = selectedTabIndex,
                    onTabSelected = { selectedTabIndex = it }
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f) // 나머지 공간 차지
                        .padding(bottom = 80.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))

                        if (selectedTabIndex == 0) {
                            DirectAddTabContent(
                                selfIngredient,
                                onIngredientChange = { selfIngredient = it },
                                selectedDate,
                                { showDatePicker = true },
                                selectedCategory,
                                foodCategories,
                                onCategorySelected = { selectedCategory = it },
                                onAddIngredient = {
                                    if (selfIngredient.text.isNotBlank()) {
                                        val newIngredient = Ingredient(
                                            name = selfIngredient.text,
                                            addedDate = LocalDate.now(),
                                            expiryDate = selectedDate,
                                            category = selectedCategory
                                        )
                                        ingredientList.add(newIngredient)
                                        selfIngredient = TextFieldValue("")
                                        selectedDate = LocalDate.now()
                                    }
                                }
                            )
                        } else {
                            CartTabContent(
                                selfIngredient,
                                onIngredientChange = { selfIngredient = it },
                                onAddToCart = {
                                    if (selfIngredient.text.isNotBlank()) {
                                        sendCartAddRequest(context, userId, selfIngredient.text) {
                                            fetchCartItems(userId) { newCartItems ->
                                                cartItems.clear()
                                                cartItems.addAll(newCartItems)
                                            }
                                        }
                                        selfIngredient = TextFieldValue("")
                                    }
                                }
                            )
                        }
                    }

                    if (selectedTabIndex == 0 && ingredientList.isNotEmpty()) {
                        items(ingredientList) { ingredient ->
                            IngredientRow(ingredient, ingredientList)
                        }
                    } else if (selectedTabIndex == 1 && cartItems.isNotEmpty()) {
                        items(cartItems) { item ->
                            CartIngredientRow(cartItem = item, userId = userId) { updated ->
                                cartItems.clear()
                                cartItems.addAll(updated)
                            }
                        }
                    }
                }
            }

            // 하단 고정 버튼
            if ((selectedTabIndex == 0 && ingredientList.isNotEmpty()) ||
                (selectedTabIndex == 1 && cartItems.isNotEmpty())
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(60.dp)
                        .background(
                            color = Color(0xFF90CAF8),
                            shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
                        )
                        .clickable {
                            if (selectedTabIndex == 0) {
                                sendDirectAddRequest(context, userId, ingredientList)
                                ingredientList.clear()
                            } else {
                                clearCart(context, userId) {
                                    fetchCartItems(userId) { newCartItems ->
                                        cartItems.clear()
                                        cartItems.addAll(newCartItems)
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedTabIndex == 0) "선택된 재료 모두 냉장고에 넣기" else "구매완료",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // DatePicker
            if (showDatePicker) {
                DatePickerModal(
                    onDateSelected = { millis ->
                        millis?.let {
                            selectedDate = Instant.ofEpochMilli(it)
                                .atZone(ZoneId.systemDefault()).toLocalDate()
                        }
                        showDatePicker = false
                    },
                    onDismiss = { showDatePicker = false }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewNewIngredientScreen() {
    NewIngredientScreen(navController = rememberNavController())
}
