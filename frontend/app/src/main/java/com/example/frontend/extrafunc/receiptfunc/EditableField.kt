package com.example.frontend.extrafunc.receiptfunc

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.sp

@Composable
fun EditableField(
    index: Int,
    value: String,
    onUpdateItem: (Int, String) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    if (isEditing) {
        TextField(
            value = value,
            onValueChange = { onUpdateItem(index, it) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(0.3f),
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    isEditing = false
                    focusManager.clearFocus()
                }
            ),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,   // 포커스 상태 배경 투명
                unfocusedContainerColor = Color.Transparent, // 비포커스 상태 배경 투명
                focusedIndicatorColor = Color.Transparent,   // 포커스 상태 밑줄 제거
                unfocusedIndicatorColor = Color.Transparent, // 비포커스 상태 밑줄 제거
                disabledIndicatorColor = Color.Transparent,  // 비활성화 상태 밑줄 제거
                errorIndicatorColor = Color.Transparent,     // 에러 상태 밑줄 제거
                focusedTextColor = Color.Black,               // 포커스 상태 텍스트 색
                unfocusedTextColor = Color.Black              // 비포커스 상태 텍스트 색
            )
        )
    } else {
        Text(
            text = value,
            fontSize = 16.sp,
            modifier = Modifier
                .fillMaxWidth(0.3f)
                .clickable { isEditing = true }
        )
    }
}