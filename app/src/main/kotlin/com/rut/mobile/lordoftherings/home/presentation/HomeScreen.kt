package com.rut.mobile.lordoftherings.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rut.mobile.lordoftherings.home.presentation.components.CharacterCard
import com.rut.mobile.lordoftherings.home.presentation.components.FiltersRow
import com.rut.mobile.lordoftherings.home.presentation.components.PlaceholderCard
import com.rut.mobile.lordoftherings.home.presentation.components.SearchField
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.viewState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    LaunchedEffect(viewModel) {
        viewModel.viewAction.collectLatest { action ->
            when (action) {
                is HomeUiAction.ShowToast -> snackbarHostState.showSnackbar(message = action.message)
            }
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo
                .lastOrNull()
                ?.index
        }.filterNotNull()
            .distinctUntilChanged()
            .collect { lastVisible ->
                val current = viewModel.viewState.value
                val total = current.characters.size
                if (total == 0) return@collect
                val shouldLoadMore =
                    lastVisible >= total - 3 &&
                        !current.endReached &&
                        !current.isPaginating &&
                        !current.isInitialLoading
                if (shouldLoadMore) {
                    viewModel.onEvent(HomeUiEvent.LoadNextPage)
                }
            }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Fellowship",
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.onEvent(HomeUiEvent.Refresh) }) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            tint = MaterialTheme.colorScheme.secondary,
                            contentDescription = null,
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            tint = MaterialTheme.colorScheme.secondary,
                            contentDescription = "Settings",
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { inner ->
        LazyColumn(
            modifier =
                Modifier
                    .padding(inner)
                    .fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                FiltersRow(filters = state.filters, selected = state.selectedRace) { race ->
                    viewModel.onEvent(HomeUiEvent.FilterSelected(race))
                }
            }
            item {
                SearchField(
                    query = state.query,
                    onQueryChange = { viewModel.onEvent(HomeUiEvent.Search(it)) },
                    onClear = { viewModel.onEvent(HomeUiEvent.Search("")) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            when {
                state.isInitialLoading -> {
                    item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    items(4) { PlaceholderCard() }
                }
                state.isEmpty -> {
                    item {
                        Text(
                            text = state.error?.message ?: "No characters found",
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(top = 48.dp),
                            color = MaterialTheme.colorScheme.secondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                    if (state.error != null) {
                        item {
                            Button(
                                onClick = { viewModel.onEvent(HomeUiEvent.Retry) },
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                            ) {
                                Text("Try again")
                            }
                        }
                    }
                }
                else -> {
                    items(
                        count = state.characters.size,
                        key = { index -> state.characters[index].id },
                    ) { index ->
                        CharacterCard(state.characters[index])
                    }
                }
            }

            if (state.isPaginating) {
                item {
                    LinearProgressIndicator(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                    )
                }
            }

            state.error?.takeIf { !state.isInitialLoading && state.characters.isNotEmpty() }?.let { error ->
                item {
                    Text(
                        text = error.message,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(120.dp)) }
        }
    }
}
