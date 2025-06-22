//package com.example.frontend.extrafunc.ingredientfunc
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.wrapContentHeight
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.Icon
//import androidx.compose.material3.IconButton
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import com.example.frontend.screen.Ingredient
//import com.example.frontend.pretendard
//
//// 재료 항목 UI 및 삭제 기능
//@Composable
//fun IngredientRow(ingredient: Ingredient, list: MutableList<Ingredient>) {
//    Row(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(8.dp),
//        verticalAlignment = Alignment.CenterVertically
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .wrapContentHeight()
//                .background(
//                    Color.Transparent, RoundedCornerShape(10.dp)
//                ),
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.SpaceBetween
//        ) {
//            Text(
//                text = "${ingredient.name} / D-${ingredient.getDday()} / ${ingredient.category}",
//                fontSize = 18.sp,
//                fontWeight = FontWeight(500),
//                fontFamily = pretendard,
//                color = Color(0xFF1045A1),
//                modifier = Modifier
//                    .weight(1f)
//                    .padding(8.dp)
//            )
//
//            IconButton(
//                onClick = {
//                    // 동일한 요소가 여러 개 있을 경우 하나만 삭제하도록 변경
//                    val index = list.indexOfFirst { it.name == ingredient.name && it.expiryDate == ingredient.expiryDate && it.category == ingredient.category }
//                    if (index != -1) {
//                        list.removeAt(index)
//                    }
//                }, modifier = Modifier.size(30.dp)
//            ) {
//                Icon(
//                    painter = painterResource(id = android.R.drawable.ic_delete),
//                    contentDescription = "삭제",
//                    tint = Color.Red
//                )
//            }
//        }
//    }
//}

package com.example.frontend.extrafunc.ingredientfunc

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.frontend.R
import com.example.frontend.getImageForCategory
import com.example.frontend.pretendard
import com.example.frontend.screen.Ingredient

@Composable
fun IngredientRow(ingredient: Ingredient, list: MutableList<Ingredient>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 왼쪽: 아이콘 + 정보 텍스트
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = getImageForCategory(ingredient.category)),
                    contentDescription = "카테고리 아이콘",
                    modifier = Modifier.size(36.dp),
                    tint = Color.Unspecified
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = ingredient.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        fontFamily = pretendard
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "유통기한: D-${ingredient.getDday()} / ${ingredient.category}",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        fontFamily = pretendard
                    )
                }
            }

            // 오른쪽: 삭제 버튼
            IconButton(
                onClick = {
                    val index = list.indexOfFirst {
                        it.name == ingredient.name &&
                                it.expiryDate == ingredient.expiryDate &&
                                it.category == ingredient.category
                    }
                    if (index != -1) list.removeAt(index)
                }
            ) {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_delete),
                    contentDescription = "삭제",
                    tint = Color.Red
                )
            }
        }
    }
}