package com.example.andproject

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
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
    val focus = LocalFocusManager.current
    val parsedQuantity = quantity.toIntOrNull()
    val validName = name.isNotBlank()
    val validQuantity = parsedQuantity != null && parsedQuantity >= 0

    val submit: () -> Unit = {
        attempted = true
        if (validName && parsedQuantity != null && parsedQuantity >= 0) {
            focus.clearFocus()
            onSave(name.trim(), parsedQuantity, category.trim())
        }
    }

    StockPage(if (product == null) "Add product" else "Edit product", onBack) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StockTextField(
                value = name, onValueChange = { name = it },
                label = "Product name",
                error = if (attempted && !validName) "Enter a product name." else null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )
            StockTextField(
                value = quantity, onValueChange = { quantity = it },
                label = "Quantity",
                error = if (attempted && !validQuantity) "Enter a whole number, 0 or more." else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )
            StockTextField(
                value = category, onValueChange = { category = it },
                label = "Category (optional)",
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth()
            )
        }
        // Pinned under the form so it never scrolls away behind the keyboard.
        Button(
            enabled = !busy, onClick = { submit() },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(bottom = 8.dp),
            shape = MaterialTheme.shapes.large
        ) {
            Text(
                when {
                    busy -> "Saving…"
                    product == null -> "Save product"
                    else -> "Save changes"
                }
            )
        }
    }
}
