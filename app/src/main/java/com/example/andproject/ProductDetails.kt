package com.example.andproject

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.andproject.ui.theme.numeral

@Composable
fun ProductDetails(
    product: Product, busy: Boolean, onBack: () -> Unit,
    onSell: (String) -> Unit, onRestock: (String) -> Unit,
    onEdit: () -> Unit, onDelete: () -> Unit
) {
    var confirmDelete by rememberSaveable(product.id) { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    StockPage("Product details", onBack) {
        Column(
            Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProductThumb(
                product.imageUrl, product.name,
                Modifier.fillMaxWidth().height(200.dp), letterSize = 96.sp
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(product.name, style = MaterialTheme.typography.headlineMedium)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatusPill(product)
                    if (product.category.isNotBlank()) {
                        Text(
                            product.category,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            StockCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StepButton(
                        glyph = "−",
                        caption = "Record sale",
                        description = "Record a sale. Removes one unit.",
                        enabled = !busy && product.quantity > 0
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSell(product.id)
                    }
                    QuantityReadout(product.quantity)
                    StepButton(
                        glyph = "+",
                        caption = "Restock one",
                        description = "Restock one unit. Adds one unit.",
                        enabled = !busy && product.quantity < Int.MAX_VALUE
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRestock(product.id)
                    }
                }
            }

            OutlinedButton(
                enabled = !busy, onClick = onEdit,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Icon(Icons.Filled.Edit, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Edit product")
            }
            TextButton(
                enabled = !busy, onClick = { confirmDelete = true },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Delete product")
            }
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete product?") },
            text = { Text("Remove ${product.name} from your inventory?") },
            confirmButton = {
                TextButton(
                    enabled = !busy,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    onClick = { confirmDelete = false; onDelete() }
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}

/** Big round control with its action written underneath, so the glyph never has to be guessed. */
@Composable
private fun StepButton(
    glyph: String, caption: String, description: String,
    enabled: Boolean, onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalIconButton(
            onClick = onClick, enabled = enabled,
            modifier = Modifier.size(64.dp).semantics { contentDescription = description }
        ) {
            Text(glyph, style = numeral(36.sp), modifier = Modifier.clearAndSetSemantics { })
        }
        Text(
            caption, style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clearAndSetSemantics { }
        )
    }
}

/** The number rolls up when stock goes up and down when it goes down, so the change is visible. */
@Composable
private fun QuantityReadout(quantity: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedContent(
            targetState = quantity,
            transitionSpec = {
                val up = targetState > initialState
                (slideInVertically(tween(180)) { if (up) it / 2 else -it / 2 } + fadeIn(tween(180))) togetherWith
                    (slideOutVertically(tween(180)) { if (up) -it / 2 else it / 2 } + fadeOut(tween(120)))
            },
            label = "quantity"
        ) { value ->
            Text(
                "$value", style = numeral(64.sp, letterSpacing = (-1).sp),
                textAlign = TextAlign.Center
            )
        }
        Text(
            if (quantity == 1) "unit in stock" else "units in stock",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
