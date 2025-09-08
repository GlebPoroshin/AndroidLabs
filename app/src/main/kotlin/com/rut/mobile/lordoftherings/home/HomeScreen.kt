package com.rut.mobile.lordoftherings.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

data class Character(
    val name: String,
    val race: String,
    val subtitle: String,
    val supporting: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    var loading by remember { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf("All") }

    val allCharacters = remember {
        listOf(
            Character("Aragorn", "Human", "Human • Male", "2931 — 120 TA"),
            Character("Legolas", "Elf", "Elf • Male"),
            Character("Gimli", "Dwarf", "Dwarf • Male"),
            Character("Gandalf", "Maiar", "Maiar"),
            Character("Arwen", "Elf", "Elf • Female")
        )
    }
    val filters = remember(allCharacters) {
        listOf("All") + allCharacters.map { it.race }.distinct()
    }
    val displayed by remember(query, selectedFilter, allCharacters) {
        derivedStateOf {
            allCharacters
                .asSequence()
                .filter { selectedFilter == "All" || it.race == selectedFilter }
                .filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }
                .toList()
        }
    }

    LaunchedEffect(query) {
        loading = true
        delay(500)
        loading = false
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Fellowship") },
                actions = {
                    IconButton(onClick = { /* search click */ }) {
                        Icon(Icons.Outlined.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = { /* favorites click */ }) {
                        Icon(Icons.Outlined.Favorite, contentDescription = "Favorites")
                    }
                }
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FiltersRow(
                filters = filters,
                selected = selectedFilter,
                onSelect = { selectedFilter = it }
            )

            SearchField(
                query = query,
                onQueryChange = { query = it },
                onClear = { query = "" }
            )

            ContentSection(
                loading = loading,
                characters = displayed
            )
        }
    }
}


