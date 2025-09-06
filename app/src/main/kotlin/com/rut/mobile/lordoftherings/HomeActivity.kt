package com.rut.mobile.lordoftherings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme

data class Character(
    val name: String,
    val subtitle: String,
    val supporting: String?
)

class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LordOfTheRingsTheme {
                HomeScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen() {
    var loading by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filters = listOf("All", "Elves", "Dwarves", "Humans", "Hobbits", "Maiar")
    val allCharacters = remember {
        listOf(
            Character("Aragorn", "Human • Male", "2931 — 120 TA"),
            Character("Legolas", "Elf • Male", null),
            Character("Gimli", "Dwarf • Male", null),
            Character("Gandalf", "Maiar", null),
            Character("Arwen", "Elf • Female", null)
        )
    }

    val displayed = allCharacters.filter { c ->
        (selectedFilter == "All" || c.subtitle.startsWith(selectedFilter.dropLast(1))) &&
                (query.isBlank() || c.name.contains(query, ignoreCase = true))
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Fellowship", style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(onClick = { /* search click */ }) {
                        Icon(Icons.Outlined.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = { /* favorites click */ }) {
                        Icon(Icons.Outlined.Favorite, contentDescription = "Favorites")
                    }
                }
            )
        },
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    val selected = selectedFilter == f
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = f },
                        label = { Text(f) }
                    )
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search by name") },
                modifier = Modifier.fillMaxWidth()
            )

            if (loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                repeat(4) { PlaceholderCard() }
            } else if (displayed.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No characters found")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(displayed) { c -> CharacterCard(c) }
                }
            }
        }
    }
}

@Composable
private fun CharacterCard(c: Character) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(c.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text(c.subtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            c.supporting?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(onClick = { /* add */ }) { Text("Add to Fellowship") }
                TextButton(onClick = { /* profile */ }) { Text("Profile") }
            }
        }
    }
}

@Composable
private fun PlaceholderCard() {
    ElevatedCard(modifier = Modifier
        .fillMaxWidth()
        .height(120.dp)) {}
}


