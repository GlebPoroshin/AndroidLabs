package com.rut.mobile.lordoftherings.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
                title = {
                    Text(
                        text = "Fellowship",
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    IconButton(onClick = { /* search click */ }) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            tint = MaterialTheme.colorScheme.secondary,
                            contentDescription = null,
                        )
                    }
                    IconButton(onClick = { /* favorites click */ }) {
                        Icon(
                            imageVector = Icons.Outlined.Favorite,
                            tint = MaterialTheme.colorScheme.secondary,
                            contentDescription = null,)
                    }
                }
            )
        },
    ) { inner ->
        LazyColumn(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FiltersRow(
                    filters = filters,
                    selected = selectedFilter,
                    onSelect = { selectedFilter = it }
                )
            }
            item {
                SearchField(
                    query = query,
                    onQueryChange = { query = it },
                    onClear = { query = "" },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (loading) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                items(4) { PlaceholderCard() }
            } else if (displayed.isEmpty()) {
                item { Text("No characters found") }
            } else {
                items(displayed, key = { it.name }) { c -> CharacterCard(c) }
                item {
                    Spacer(Modifier.height(120.dp))
                }
            }
        }
    }
}


