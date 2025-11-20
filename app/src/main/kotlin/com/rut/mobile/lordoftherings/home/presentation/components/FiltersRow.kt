package com.rut.mobile.lordoftherings.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private const val DEFAULT_FILTER = "All"

@Composable
fun FiltersRow(
    filters: List<String>,
    selected: String?,
    onSelect: (String?) -> Unit,
) {
    val current = selected ?: DEFAULT_FILTER
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val source = if (filters.isEmpty()) listOf(DEFAULT_FILTER) else filters
        items(source, key = { it }) { filter ->
            val isSelected = current == filter
            FilterChip(
                selected = isSelected,
                onClick = {
                    val value = if (filter == DEFAULT_FILTER) null else filter
                    onSelect(value)
                },
                label = { Text(filter) },
                colors =
                    FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                        containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f),
                        labelColor = MaterialTheme.colorScheme.onSecondary,
                    ),
            )
        }
    }
}
