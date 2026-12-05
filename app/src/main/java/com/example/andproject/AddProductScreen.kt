package com.example.andproject

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun AddProductScreen(
    product: Product? = null,
    busy: Boolean,
    onBack: () -> Unit,
    onSave: (String, Int, String) -> Unit
) {
    var name by rememberSaveable(product?.id) { mutableStateOf(product?.name.orEmpty()) }
    var quantity by rememberSaveable(product?.id) { mutableStateOf(product?.quantity?.toString() ?: "0") }
    var category by rememberSaveable(product?.id) { mutableStateOf(product?.category.orEmpty()) }
    var attempted by rememberSaveable { mutableStateOf(false) }
    val parsedQuantity = quantity.toIntOrNull()
    val validName = name.isNotBlank()
    val validQuantity = parsedQuantity != null && parsedQuantity >= 0

    StockPage(if (product == null) "Add product" else "Edit product", onBack) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Product name") }, singleLine = true,
                isError = attempted && !validName, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = quantity, onValueChange = { quantity = it },
                label = { Text("Quantity") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = attempted && !validQuantity, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = category, onValueChange = { category = it },
                label = { Text("Category (optional)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (attempted && (!validName || !validQuantity)) {
                Text("Enter a name and a whole quantity from 0 to 2147483647.",
                    color = MaterialTheme.colorScheme.error)
            }
            Button(enabled = !busy, onClick = {
                attempted = true
                if (validName && parsedQuantity != null && parsedQuantity >= 0) {
                    onSave(name.trim(), parsedQuantity, category.trim())
                }
            }) { Text(if (busy) "Saving..." else "Save product") }
        }
    }
}