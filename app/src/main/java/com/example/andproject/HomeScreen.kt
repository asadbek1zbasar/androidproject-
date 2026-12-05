package com.example.andproject

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    summary: InventorySummary,
    onInventory: () -> Unit,
    onAdd: () -> Unit,
    onCatalog: () -> Unit,
    onSettings: () -> Unit
) {
    StockPage("Qoymaapp") {
        Column(
            Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Your inventory at a glance", style = MaterialTheme.typography.titleMedium)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("${summary.totalProducts} products", style = MaterialTheme.typography.headlineSmall)
                    Text("${summary.lowStockProducts} need restocking")
                }
            }
            Button(onClick = onInventory, modifier = Modifier.fillMaxWidth()) { Text("View inventory") }
            OutlinedButton(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text("Add product") }
            OutlinedButton(onClick = onCatalog, modifier = Modifier.fillMaxWidth()) { Text("Online catalogue") }
            OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth()) { Text("Settings and export") }
        }
    }
}