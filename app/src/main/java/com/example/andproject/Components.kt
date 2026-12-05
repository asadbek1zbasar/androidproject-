package com.example.andproject

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.andproject.ui.theme.numeral
import com.example.andproject.ui.theme.stock

enum class StockStatus { InStock, Low, Out }

/** Same thresholds as [stockLabel] and [isLowStock], expressed as a type the UI can colour. */
val Product.status: StockStatus
    get() = when {
        quantity == 0 -> StockStatus.Out
        isLowStock -> StockStatus.Low
        else -> StockStatus.InStock
    }

@Composable
fun statusColor(status: StockStatus): Color = with(MaterialTheme.stock) {
    when (status) {
        StockStatus.InStock -> inStock
        StockStatus.Low -> low
        StockStatus.Out -> out
    }
}

/** Dot + words. The colour is a hint; the label always carries the meaning. */
@Composable
fun StatusPill(product: Product, modifier: Modifier = Modifier) {
    val color = statusColor(product.status)
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(product.stockLabel, style = MaterialTheme.typography.labelMedium)
    }
}

/** The one card style in the app: white on concrete, hairline border, large radius. */
@Composable
fun StockCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    if (onClick != null) {
        Card(
            onClick = onClick, modifier = modifier, shape = MaterialTheme.shapes.large,
            colors = colors, border = border, content = content
        )
    } else {
        Card(
            modifier = modifier, shape = MaterialTheme.shapes.large,
            colors = colors, border = border, content = content
        )
    }
}

/** Product photo, or the product's first letter when there is none. Size comes from [modifier]. */
@Composable
fun ProductThumb(
    imageUrl: String,
    name: String,
    modifier: Modifier = Modifier,
    letterSize: TextUnit = 24.sp
) {
    Box(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainer),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl.isNotBlank()) {
            // Decorative: the name is always written next to it.
            AsyncImage(
                model = imageUrl, contentDescription = null,
                modifier = Modifier.fillMaxSize().padding(6.dp), contentScale = ContentScale.Fit
            )
        } else {
            Text(
                name.trim().take(1).uppercase(),
                style = numeral(letterSize),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Outlined field with the error written under it, where the eye already is. */
@Composable
fun StockTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error) }
        } else null,
        keyboardOptions = keyboardOptions, keyboardActions = keyboardActions,
        leadingIcon = leadingIcon, trailingIcon = trailingIcon,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    )
}
