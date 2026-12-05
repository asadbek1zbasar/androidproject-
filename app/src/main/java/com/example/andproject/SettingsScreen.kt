package com.example.andproject

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    darkTheme: Boolean, busy: Boolean, productCount: Int,
    onBack: () -> Unit, onThemeChange: (Boolean) -> Unit, onExport: () -> Unit
) {
    StockPage("Settings and export", onBack) {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Section("Appearance") {
                // The whole row is the target, not just the small switch.
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 72.dp)
                        .toggleable(
                            value = darkTheme, enabled = !busy, role = Role.Switch,
                            onValueChange = onThemeChange
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Dark theme", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Saved for the next time you open the app.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = darkTheme, enabled = !busy, onCheckedChange = null)
                }
            }
            Section("Backup") {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        if (productCount == 1) {
                            "Export your 1 product to a CSV file you can open in a spreadsheet."
                        } else {
                            "Export all $productCount products to a CSV file you can open in a spreadsheet."
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(
                        enabled = !busy, onClick = onExport,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        shape = MaterialTheme.shapes.large
                    ) { Text("Export inventory to CSV") }
                }
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title, style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp)
        )
        StockCard(Modifier.fillMaxWidth(), content = content)
    }
}
