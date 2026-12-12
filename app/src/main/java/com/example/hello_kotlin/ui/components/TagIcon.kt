package com.example.hello_kotlin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.hello_kotlin.ui.theme.*

// Preserve the values used by existing tags and database defaults.
private data class Symbol(val key: String, val label: String, val icon: ImageVector)

private val symbols =
    with(Icons.Outlined) {
        listOf(
            Symbol("🏷️", "General", LocalOffer),
            Symbol("🍔", "Food", Restaurant),
            Symbol("🏠", "Housing", Home),
            Symbol("🚗", "Transport", DirectionsCar),
            Symbol("🛍️", "Shopping", ShoppingBag),
            Symbol("🍿", "Cinema", Movie),
            Symbol("🏥", "Health", LocalHospital),
            Symbol("💡", "Bills", Lightbulb),
            Symbol("✈️", "Travel", Flight),
            Symbol("💰", "Money", Payments),
            Symbol("🎓", "Education", School),
            Symbol("🎁", "Gifts", CardGiftcard),
            Symbol("🎮", "Games", SportsEsports),
            Symbol("📱", "Phone", Smartphone),
            Symbol("📦", "Other", Inventory2),
            Symbol("🛒", "Groceries", ShoppingCart),
            Symbol("💊", "Medicine", Medication),
        )
    }

@Composable
fun TagIcon(key: String?) {
    val symbol = symbols.find { it.key == key } ?: symbols.first()
    Icon(symbol.icon, null, Modifier.size(21.dp), tint = StitchOnSurfaceVariant)
}

@Composable
fun TagIconPicker(selected: String, onSelect: (String) -> Unit) {
    ChoiceRows(4.dp, 4.dp) {
        symbols.forEach { symbol ->
            val active = symbol.key == selected
            Icon(
                symbol.icon,
                symbol.label,
                Modifier.size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) StitchPrimary else Color.Transparent)
                    .selectable(active, role = Role.RadioButton, onClick = { onSelect(symbol.key) })
                    .padding(13.dp),
                tint = if (active) StitchOnPrimary else StitchOnSurfaceVariant,
            )
        }
    }
}
