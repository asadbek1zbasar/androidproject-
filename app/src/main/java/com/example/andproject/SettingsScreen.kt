package com.example.andproject

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    darkTheme: Boolean, busy: Boolean, productCount: Int,
    onBack: () -> Unit, onThemeChange: (Boolean) -> Unit, onExport: () -> Unit
) {
    StockPage("Settings and export", onBack) {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Dark theme", modifier = Modifier.weight(1f))
                Switch(checked = darkTheme, enabled = !busy, onCheckedChange = onThemeChange)
            }
            Text("Your theme choice is saved for the next time you open the app.")
            HorizontalDivider()
            Text("Inventory backup", style = MaterialTheme.typography.titleMedium)
            Text("Export all $productCount products to a CSV file you can open in a spreadsheet.")
            Button(enabled = !busy, onClick = onExport) { Text("Export inventory to CSV") }
        }
    }
}