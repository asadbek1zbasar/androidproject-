package com.example.andproject

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun ProductDetails(
    product: Product, busy: Boolean, onBack: () -> Unit,
    onSell: (String) -> Unit, onRestock: (String) -> Unit,
    onEdit: () -> Unit, onDelete: () -> Unit
) {
    var confirmDelete by rememberSaveable(product.id) { mutableStateOf(false) }
    StockPage("Product details", onBack) {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (product.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = product.imageUrl, contentDescription = product.name,
                    modifier = Modifier.fillMaxWidth().height(160.dp), contentScale = ContentScale.Fit
                )
            }
            Text(product.name, style = MaterialTheme.typography.titleLarge)
            if (product.category.isNotBlank()) Text(product.category)
            Text("Units: ${product.quantity}")
            Text(product.stockLabel, color = MaterialTheme.colorScheme.primary)
            Button(enabled = !busy && product.quantity > 0, onClick = { onSell(product.id) }) { Text("Record sale") }
            OutlinedButton(enabled = !busy && product.quantity < Int.MAX_VALUE,
                onClick = { onRestock(product.id) }) { Text("Restock one unit") }
            OutlinedButton(enabled = !busy, onClick = onEdit) { Text("Edit product") }
            TextButton(enabled = !busy, onClick = { confirmDelete = true }) {
                Text("Delete product", color = MaterialTheme.colorScheme.error)
            }
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete product?") },
            text = { Text("Remove ${product.name} from your inventory?") },
            confirmButton = {
                TextButton(enabled = !busy, onClick = { confirmDelete = false; onDelete() }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}