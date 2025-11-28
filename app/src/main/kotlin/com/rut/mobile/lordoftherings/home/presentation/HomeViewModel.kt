package com.rut.mobile.lordoftherings.home.presentation

import androidx.lifecycle.viewModelScope
import com.rut.mobile.lordoftherings.common.mvi.SharedViewModel
import com.rut.mobile.lordoftherings.domain.model.CharacterError
import com.rut.mobile.lordoftherings.domain.model.CharacterPage
import com.rut.mobile.lordoftherings.domain.model.CharacterResult
import com.rut.mobile.lordoftherings.domain.usecase.GetMaxStoredPageUseCase
import com.rut.mobile.lordoftherings.domain.usecase.ObserveCharactersUseCase
import com.rut.mobile.lordoftherings.domain.usecase.RefreshCharactersUseCase
import com.rut.mobile.lordoftherings.home.presentation.model.CharacterUiModel
import com.rut.mobile.lordoftherings.home.presentation.model.toUiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeViewModel(
    private val observeCharactersUseCase: ObserveCharactersUseCase,
    private val refreshCharactersUseCase: RefreshCharactersUseCase,
    private val getMaxStoredPageUseCase: GetMaxStoredPageUseCase,
) : SharedViewModel<HomeUiState, HomeUiEvent, HomeUiAction>(HomeUiState()) {
    companion object {
        private const val PAGE_SIZE = 20
        private const val SEARCH_DEBOUNCE_MS = 350L
    }

    private var nextPage = 1
    private var isRequestInFlight = false
    private var observeJob: Job? = null
    private var searchJob: Job? = null
    private var initialRefreshRequested = false

    init {
        startObserving()
    }

    override suspend fun handleEvent(event: HomeUiEvent) {
        when (event) {
            HomeUiEvent.LoadInitial -> startObserving()
            HomeUiEvent.Refresh -> refresh(page = 1, reset = true)
            is HomeUiEvent.Search -> onSearchChanged(event.query)
            is HomeUiEvent.FilterSelected -> onFilterSelected(event.race)
            HomeUiEvent.LoadNextPage -> onLoadNextPage()
            HomeUiEvent.Retry -> refresh(page = 1, reset = true)
            HomeUiEvent.ErrorConsumed -> updateState { copy(error = null) }
        }
    }

    private fun onSearchChanged(query: String) {
        updateState { copy(query = query) }
        searchJob?.cancel()
        searchJob =
            viewModelScope.launch {
                delay(SEARCH_DEBOUNCE_MS)
                restartObservationForCurrentFilter()
            }
    }

    private fun onFilterSelected(race: String?) {
        if (currentState.selectedRace == race) return
        updateState { copy(selectedRace = race) }
        restartObservationForCurrentFilter()
    }

    private fun onLoadNextPage() {
        if (currentState.endReached || currentState.isPaginating || currentState.isInitialLoading) return
        refresh(page = nextPage, reset = false)
    }

    private fun startObserving() {
        restartObservationForCurrentFilter(resetPage = true)
    }

    private fun restartObservationForCurrentFilter(resetPage: Boolean = true) {
        observeJob?.cancel()
        if (resetPage) {
            nextPage = 1
            initialRefreshRequested = false
            updateState {
                copy(
                    isInitialLoading = true,
                    isPaginating = false,
                    endReached = false,
                    error = null,
                    characters = emptyList(),
                )
            }
        }

        val params =
            ObserveCharactersUseCase.Params(
                name = currentState.query.takeIf { it.isNotBlank() },
                race = currentState.selectedRace,
            )
        observeJob =
            viewModelScope.launch {
                observeCharactersUseCase(params).collectLatest { list ->
                    val uiItems = list.map { it.toUiModel() }
                    val filters = buildFilters(uiItems)
                    val selected = currentState.selectedRace?.takeIf { filters.contains(it) }
                    updateState {
                        copy(
                            characters = uiItems,
                            filters = filters,
                            isInitialLoading = false,
                            isPaginating = false,
                            error = null,
                            selectedRace = selected,
                        )
                    }

                    if (uiItems.isNotEmpty()) {
                        val maxStored =
                            getMaxStoredPageUseCase(
                                GetMaxStoredPageUseCase.Params(
                                    name = currentState.query.takeIf { it.isNotBlank() },
                                    race = currentState.selectedRace,
                                ),
                            )
                        nextPage = maxOf(nextPage, maxStored + 1)
                    }

                    if (uiItems.isEmpty() && !initialRefreshRequested) {
                        initialRefreshRequested = true
                        refresh(page = 1, reset = true)
                    }
                }
            }
    }

    private fun refresh(page: Int, reset: Boolean) {
        if (isRequestInFlight) return
        if (reset) {
            nextPage = 1
            updateState {
                copy(
                    isInitialLoading = true,
                    isPaginating = false,
                    error = null,
                    endReached = false,
                )
            }
        } else {
            updateState { copy(isPaginating = true, error = null) }
        }

        val params =
            RefreshCharactersUseCase.Params(
                page = page,
                limit = PAGE_SIZE,
                name = currentState.query.takeIf { it.isNotBlank() },
                race = currentState.selectedRace,
            )

        isRequestInFlight = true
        viewModelScope.launch {
            try {
                when (val result = refreshCharactersUseCase(params)) {
                    is CharacterResult.Success -> handleSuccess(result.data, reset)
                    is CharacterResult.Failure -> handleError(result.error, reset)
                }
            } finally {
                isRequestInFlight = false
            }
        }
    }

    private fun handleSuccess(page: CharacterPage, reset: Boolean) {
        val filters = buildFilters(currentState.characters)
        val selected = currentState.selectedRace?.takeIf { filters.contains(it) }
        nextPage = page.page + 1

        updateState {
            copy(
                filters = filters,
                isInitialLoading = false,
                isPaginating = false,
                endReached = page.isLastPage || page.items.isEmpty(),
                error = null,
                selectedRace = selected,
            )
        }
    }

    private fun handleError(error: CharacterError, reset: Boolean) {
        val message = error.toMessage()
        updateState {
            copy(
                isInitialLoading = if (reset) false else isInitialLoading,
                isPaginating = false,
                endReached = if (reset) endReached else endReached,
                error = HomeErrorUi(message),
            )
        }
        sendAction(HomeUiAction.ShowToast(message))
    }

    private fun buildFilters(items: List<CharacterUiModel>): List<String> {
        val races =
            items
                .mapNotNull { it.race }
                .map(String::trim)
                .filter { it.isNotEmpty() }
                .distinct()
                .sorted()
        return if (races.isEmpty()) listOf("All") else listOf("All") + races
    }

    private fun CharacterError.toMessage(): String =
        when (this) {
            CharacterError.Network -> "No internet connection"
            CharacterError.Unauthorized -> "Authorization failed. Check API token"
            CharacterError.RateLimited -> "Too many requests. Please wait"
            CharacterError.Empty -> "No characters match your filters"
            is CharacterError.Unexpected -> message ?: "Unexpected error"
        }
}
