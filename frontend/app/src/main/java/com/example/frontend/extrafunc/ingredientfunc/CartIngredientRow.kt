package com.example.frontend.extrafunc.ingredientfunc

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.frontend.api.RetrofitClient
import com.example.frontend.model.CartItem
import com.example.frontend.pretendard
import com.example.frontend.screen.deleteCartItem
import com.example.frontend.screen.fetchCartItems
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun CartIngredientRow(cartItem: CartItem, userId: Int, onCartUpdated: (List<CartItem>) -> Unit) {
    val context = LocalContext.current

    Log.d("CartIngredientRow", "장바구니 아이템: ${cartItem.itemName}, ID: ${cartItem.cartItemId}")  // 로그 추가

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 장바구니 아이템 이름 표시
        Text(
            text = cartItem.itemName,
            fontSize = 18.sp,
            fontWeight = FontWeight(500),
            fontFamily = pretendard,
            color = Color(0xFF1045A1),
            modifier = Modifier
                .weight(1f)
                .padding(8.dp)
        )

        // 삭제 버튼 (아이템 ID를 deleteCartItem에 전달)
        IconButton(
            onClick = {
                Log.d("CartIngredientRow", "삭제 요청: ID=${cartItem.cartItemId}")  // 삭제 요청 로그 추가
                deleteCartItem(context, cartItem.cartItemId, userId, onCartUpdated)  // 올바른 타입 전달
            },
            modifier = Modifier.size(30.dp)
        ) {
            Icon(
                painter = painterResource(id = android.R.drawable.ic_delete),
                contentDescription = "삭제",
                tint = Color.Red
            )
        }
    }
}
