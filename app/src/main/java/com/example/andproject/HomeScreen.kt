package com.example.andproject

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.andproject.ui.theme.numeral
import com.example.andproject.ui.theme.stock

@Composable
fun HomeScreen(
    summary: InventorySummary,
    outOfStock: Int,
    onInventory: () -> Unit,
    onAdd: () -> Unit,
    onCatalog: () -> Unit,
    onSettings: () -> Unit
) {
    StockPage(
        "Qoymaapp",
        actions = {
            IconButton(onClick = onSettings) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings and export")
            }
        }
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StockHero(
                summary = summary,
                outOfStock = outOfStock,
                // With nothing to look at, tapping the card should start the first product.
                onClick = if (summary.totalProducts == 0) onAdd else onInventory
            )
            Button(
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Add product")
            }
            NavRow(
                icon = Icons.AutoMirrored.Filled.List,
                title = "Inventory",
                supporting = if (summary.totalProducts == 1) "1 product" else "${summary.totalProducts} products",
                onClick = onInventory
            )
            NavRow(
                icon = Icons.Filled.ShoppingCart,
                title = "Online catalogue",
                supporting = "Browse sample products and add them",
                onClick = onCatalog
            )
        }
    }
}

/**
 * The memorable part of the app: one dark "shelf" card that answers "is my stock healthy?"
 * at a glance. A segmented bar splits the products into in stock, low and out.
 */
@Composable
private fun StockHero(summary: InventorySummary, outOfStock: Int, onClick: () -> Unit) {
    val colors = MaterialTheme.stock
    val total = summary.totalProducts
    // lowStockProducts counts everything at or under the limit, including zero.
    val out = outOfStock.coerceIn(0, summary.lowStockProducts)
    val low = (summary.lowStockProducts - out).coerceAtLeast(0)
    val healthy = (total - summary.lowStockProducts).coerceAtLeast(0)
    val soft = colors.heroContent.copy(alpha = 0.78f)

    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(colors.heroBackground)
            .clickable(
                onClickLabel = if (total == 0) "Add your first product" else "Open inventory",
                onClick = onClick
            )
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        if (total == 0) {
            Text("No products yet", style = MaterialTheme.typography.headlineMedium, color = colors.heroContent)
            Text("Add your first product to start tracking stock.", style = MaterialTheme.typography.bodyLarge, color = soft)
        } else {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("$total", style = numeral(72.sp, letterSpacing = (-1).sp), color = colors.heroContent)
                Text(
                    if (total == 1) "product" else "products",
                    style = MaterialTheme.typography.titleMedium,
                    color = soft,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
            StockBar(healthy, low, out)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LegendItem(colors.heroInStock, healthy, "In stock", Modifier.weight(1f))
                LegendItem(colors.heroLow, low, "Low stock", Modifier.weight(1f))
                LegendItem(colors.heroOut, out, "Out of stock", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StockBar(healthy: Int, low: Int, out: Int) {
    val colors = MaterialTheme.stock
    // The only motion on this screen that nobody asked for: the bar fills in once.
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "stockBar"
    )
    Box(
        Modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(colors.heroContent.copy(alpha = 0.14f))
    ) {
        Row(
            Modifier.fillMaxHeight().fillMaxWidth(progress),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (healthy > 0) Box(Modifier.weight(healthy.toFloat()).fillMaxHeight().background(colors.heroInStock))
            if (low > 0) Box(Modifier.weight(low.toFloat()).fillMaxHeight().background(colors.heroLow))
            if (out > 0) Box(Modifier.weight(out.toFloat()).fillMaxHeight().background(colors.heroOut))
        }
    }
}

@Composable
private fun LegendItem(color: Color, count: Int, label: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(color))
            Text("$count", style = numeral(28.sp), color = MaterialTheme.stock.heroContent)
        }
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.stock.heroContent.copy(alpha = 0.78f)
        )
    }
}

@Composable
private fun NavRow(icon: ImageVector, title: String, supporting: String, onClick: () -> Unit) {
    StockCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    supporting,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
