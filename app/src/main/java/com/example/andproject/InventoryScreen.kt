package com.example.andproject

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun ProductRow(product: Product, onOpen: (String) -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { onOpen(product.id) }) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (product.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = product.imageUrl, contentDescription = product.name,
                    modifier = Modifier.size(64.dp), contentScale = ContentScale.Fit
                )
            }
            Column(Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium)
                if (product.category.isNotBlank()) Text(product.category)
                Text("Units: ${product.quantity}")
                Text(product.stockLabel, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun InventoryScreen(products: List<Product>, onBack: () -> Unit, onOpen: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = products.filter { it.name.contains(query.trim(), ignoreCase = true) }
    StockPage("Inventory", onBack) {
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text("Search your products") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (filtered.isEmpty()) {
            Text(if (products.isEmpty()) "No products yet. Add one from Home." else "No matching products.")
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { ProductRow(it, onOpen) }
        }
    }
}