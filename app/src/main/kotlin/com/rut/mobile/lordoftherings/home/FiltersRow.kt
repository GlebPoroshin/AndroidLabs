package com.rut.mobile.lordoftherings.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
fun FiltersRow(
    filters: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(filters, key = { it }) { f ->
            val isSelected = selected == f
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(f) },
                label = { Text(f) }
            )
        }
    }
}


