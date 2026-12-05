package com.example.andproject

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.andproject.ui.theme.numeral

private enum class StockFilter(val label: String) {
    All("All"), Low("Low stock"), Out("Out of stock");

    fun matches(product: Product) = when (this) {
        All -> true
        Low -> product.status == StockStatus.Low
        Out -> product.status == StockStatus.Out
    }
}

@Composable
fun ProductRow(product: Product, onOpen: (String) -> Unit, modifier: Modifier = Modifier) {
    StockCard(modifier.fillMaxWidth(), onClick = { onOpen(product.id) }) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ProductThumb(product.imageUrl, product.name, Modifier.size(56.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (product.category.isNotBlank()) {
                    Text(
                        product.category, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                StatusPill(product)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${product.quantity}", style = numeral(30.sp))
                Text(
                    if (product.quantity == 1) "unit" else "units",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun InventoryScreen(
    products: List<Product>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onOpen: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filterIndex by rememberSaveable { mutableIntStateOf(0) }
    val filter = StockFilter.entries[filterIndex]
    val focus = LocalFocusManager.current
    val filtered = products.filter { it.name.contains(query.trim(), ignoreCase = true) && filter.matches(it) }

    StockPage(
        "Inventory", onBack,
        floatingAction = {
            if (products.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = onAdd,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Add product") }
                )
            }
        }
    ) {
        if (products.isEmpty()) {
            EmptyState(
                title = "No products yet",
                message = "Add your first product to start tracking stock.",
                actionLabel = "Add product",
                onAction = onAdd
            )
            return@StockPage
        }

        StockTextField(
            value = query, onValueChange = { query = it },
            label = "Search your products",
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                    }
                }
            } else null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() })
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StockFilter.entries.forEach { option ->
                val count = products.count { option.matches(it) }
                FilterChip(
                    selected = option == filter,
                    onClick = { filterIndex = option.ordinal },
                    label = { Text("${option.label} $count") }
                )
            }
        }
        if (filtered.isEmpty()) {
            EmptyState(
                title = "No matching products",
                message = "Try a different name, or clear the filter.",
                actionLabel = "Clear search and filter",
                onAction = { query = ""; filterIndex = 0 }
            )
        } else {
            LazyColumn(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                // Leaves room so the last row can scroll clear of the add button.
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                items(filtered, key = { it.id }) { ProductRow(it, onOpen, Modifier.animateItem()) }
            }
        }
    }
}

@Composable
fun ColumnScope.EmptyState(title: String, message: String, actionLabel: String, onAction: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Text(
            message, style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        FilledTonalButton(onClick = onAction) { Text(actionLabel) }
    }
}
