package com.example.frontend.extrafunc

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.frontend.pretendard

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isPassword: Boolean = false,
    iconRes: Int // 아이콘 리소스
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .width(323.dp)
            .background(color = Color(0xFFBBDEFA), shape = RoundedCornerShape(10.dp)),
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = Color(0xFFBBDEFA),
            focusedContainerColor = Color(0xFFBBDEFA),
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
        shape = RoundedCornerShape(10.dp),
        placeholder = {
            Text(
                text = label,
                fontSize = 20.sp,
                fontFamily = pretendard,
                fontWeight = FontWeight(500),
                color = Color(0xFFEAF6FF)
            )
        },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        leadingIcon = {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = Color.White
            )
        }
    )
}