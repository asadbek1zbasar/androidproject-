package com.example.andproject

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
fun CatalogScreen(
    state: CatalogState, initialQuery: String, savedIds: Set<String>, busy: Boolean,
    onBack: () -> Unit, onSearch: (String) -> Unit,
    onRetry: () -> Unit, onImport: (ApiProduct) -> Unit
) {
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    StockPage("Online catalogue", onBack) {
        Text("Sample product catalogue from DummyJSON. Search by product name.")
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text("For example: phone") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onSearch(query) }) { Text("Search") }
            OutlinedButton(onClick = { query = ""; onSearch("") }) { Text("Show all") }
        }
        when (state) {
            CatalogState.Loading -> {
                CircularProgressIndicator()
                Text("Loading products...")
            }
            CatalogState.Empty -> Text("No products found. Try another search.")
            is CatalogState.Error -> {
                Text(state.message, color = MaterialTheme.colorScheme.error)
                Button(onClick = onRetry) { Text("Retry") }
            }
            is CatalogState.Success -> LazyColumn(
                modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.products, key = { it.id }) { product ->
                    val saved = "api-${product.id}" in savedIds
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AsyncImage(
                                model = product.thumbnail, contentDescription = product.title,
                                modifier = Modifier.fillMaxWidth().height(120.dp), contentScale = ContentScale.Fit
                            )
                            Text(product.title, style = MaterialTheme.typography.titleMedium)
                            Text(product.category)
                            Button(enabled = !busy && !saved, onClick = { onImport(product) }) {
                                Text(if (saved) "Already saved" else "Add to my inventory")
                            }
                        }
                    }
                }
            }
        }
    }
}