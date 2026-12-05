package com.example.andproject

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun CatalogScreen(
    state: CatalogState, initialQuery: String, savedIds: Set<String>, busy: Boolean,
    onBack: () -> Unit, onSearch: (String) -> Unit,
    onRetry: () -> Unit, onImport: (ApiProduct) -> Unit
) {
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    val focus = LocalFocusManager.current
    val search = { focus.clearFocus(); onSearch(query) }

    StockPage("Online catalogue", onBack) {
        Text(
            "Sample products from DummyJSON. Search by product name.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        StockTextField(
            value = query, onValueChange = { query = it },
            label = "For example: phone",
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    // Clearing also shows the full catalogue again, replacing the old "Show all" button.
                    IconButton(onClick = { query = ""; onSearch("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search and show all")
                    }
                }
            } else null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { search() })
        )
        when (state) {
            CatalogState.Loading -> LoadingList(Modifier.weight(1f))
            CatalogState.Empty -> EmptyState(
                title = "No products found",
                message = "Try another name, or show the whole catalogue.",
                actionLabel = "Show all",
                onAction = { query = ""; onSearch("") }
            )
            is CatalogState.Error -> StockCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(state.message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
                    FilledTonalButton(onClick = onRetry) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Try again")
                    }
                }
            }
            is CatalogState.Success -> LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(state.products, key = { it.id }) { product ->
                    val saved = "api-${product.id}" in savedIds
                    StockCard(Modifier.fillMaxWidth().animateItem()) {
                        Row(
                            Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ProductThumb(product.thumbnail, product.title, Modifier.size(72.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    product.title, style = MaterialTheme.typography.titleMedium,
                                    maxLines = 2, overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    product.category, style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (saved) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Check, contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text("Saved", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                }
                            } else {
                                FilledTonalButton(
                                    enabled = !busy, onClick = { onImport(product) },
                                    modifier = Modifier.semantics {
                                        contentDescription = "Add ${product.title} to my inventory"
                                    }
                                ) { Text("Add") }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Placeholder rows shaped like the real ones, so the page doesn't jump when data arrives. */
@Composable
private fun LoadingList(modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "loading").animateFloat(
        initialValue = 0.4f, targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Reverse),
        label = "loadingPulse"
    )
    Column(
        modifier.semantics { contentDescription = "Loading products" },
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repeat(5) {
            StockCard(Modifier.fillMaxWidth().alpha(pulse)) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(Modifier.size(72.dp).clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surfaceContainer))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.fillMaxWidth(0.7f).height(16.dp).clip(MaterialTheme.shapes.extraSmall).background(MaterialTheme.colorScheme.surfaceContainer))
                        Box(Modifier.fillMaxWidth(0.4f).height(12.dp).clip(MaterialTheme.shapes.extraSmall).background(MaterialTheme.colorScheme.surfaceContainer))
                    }
                }
            }
        }
    }
}
