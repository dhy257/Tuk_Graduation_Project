package com.example.frontend.extrafunc.receiptfunc

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp

@Composable
fun EditableDropdown(
    index: Int,
    selected: String,
    items: List<String>,
    onUpdateItem: (Int, String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Text(selected, fontSize = 14.sp, modifier = Modifier.clickable { expanded = true })

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            items.forEach { item ->
                DropdownMenuItem(onClick = {
                    onUpdateItem(index, item)  // 변경점을 리스트에 반영
                    expanded = false
                }, text = { Text(item) })
            }
        }
    }
}