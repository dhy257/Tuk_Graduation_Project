package com.example.frontend.new

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction

@Composable
fun EditableFieldOutlined(
    index: Int,
    value: String,
    onUpdateItem: (Int, String) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    if (isEditing) {
        OutlinedTextField(
            value = value,
            onValueChange = { onUpdateItem(index, it) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = {
                isEditing = false
                focusManager.clearFocus()
            }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF2F6FD),
                unfocusedContainerColor = Color(0xFFF2F6FD),
                focusedBorderColor = Color(0xFF90CAF9),
                unfocusedBorderColor = Color.LightGray,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            )
        )
    } else {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isEditing = true },
            enabled = false,
            colors = OutlinedTextFieldDefaults.colors(
                disabledContainerColor = Color(0xFFF2F6FD),
                disabledTextColor = Color.Black,
                disabledBorderColor = Color.LightGray
            )
        )
    }
}