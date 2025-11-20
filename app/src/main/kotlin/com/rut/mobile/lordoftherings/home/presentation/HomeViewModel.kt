package com.rut.mobile.lordoftherings.home.presentation

import androidx.lifecycle.viewModelScope
import com.rut.mobile.lordoftherings.common.mvi.SharedViewModel
import com.rut.mobile.lordoftherings.domain.model.CharacterError
import com.rut.mobile.lordoftherings.domain.model.CharacterPage
import com.rut.mobile.lordoftherings.domain.model.CharacterResult
import com.rut.mobile.lordoftherings.domain.usecase.GetCharactersUseCase
import com.rut.mobile.lordoftherings.home.presentation.model.CharacterUiModel
import com.rut.mobile.lordoftherings.home.presentation.model.toUiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getCharactersUseCase: GetCharactersUseCase,
) : SharedViewModel<HomeUiState, HomeUiEvent, HomeUiAction>(HomeUiState()) {
    companion object {
        private const val PAGE_SIZE = 20
        private const val SEARCH_DEBOUNCE_MS = 350L
    }

    private var nextPage = 1
    private var isRequestInFlight = false
    private var fetchJob: Job? = null
    private var searchJob: Job? = null

    init {
        requestCharacters(reset = true)
    }

    override suspend fun handleEvent(event: HomeUiEvent) {
        when (event) {
            HomeUiEvent.LoadInitial -> requestCharacters(reset = true)
            is HomeUiEvent.Search -> onSearchChanged(event.query)
            is HomeUiEvent.FilterSelected -> onFilterSelected(event.race)
            HomeUiEvent.LoadNextPage -> onLoadNextPage()
            HomeUiEvent.Retry -> requestCharacters(reset = currentState.characters.isEmpty())
            HomeUiEvent.ErrorConsumed -> updateState { copy(error = null) }
        }
    }

    private fun onSearchChanged(query: String) {
        updateState { copy(query = query) }
        searchJob?.cancel()
        searchJob =
            viewModelScope.launch {
                delay(SEARCH_DEBOUNCE_MS)
                requestCharacters(reset = true)
            }
    }

    private fun onFilterSelected(race: String?) {
        if (currentState.selectedRace == race) return
        updateState { copy(selectedRace = race) }
        requestCharacters(reset = true)
    }

    private fun onLoadNextPage() {
        if (currentState.endReached) return
        requestCharacters(reset = false)
    }

    private fun requestCharacters(reset: Boolean) {
        if (reset) {
            fetchJob?.cancel()
            isRequestInFlight = false
        } else if (isRequestInFlight) {
            return
        }

        fetchJob =
            viewModelScope.launch {
                performLoad(reset)
            }
    }

    private suspend fun performLoad(reset: Boolean) {
        if (reset) {
            nextPage = 1
            updateState {
                copy(
                    isInitialLoading = true,
                    isPaginating = false,
                    error = null,
                    endReached = false,
                    characters = emptyList(),
                )
            }
        } else {
            updateState { copy(isPaginating = true, error = null) }
        }

        if (isRequestInFlight) return

        val stateSnapshot = currentState
        val params =
            GetCharactersUseCase.Params(
                page = nextPage,
                limit = PAGE_SIZE,
                name = stateSnapshot.query.takeIf { it.isNotBlank() },
                race = stateSnapshot.selectedRace,
            )

        isRequestInFlight = true
        try {
            when (val result = getCharactersUseCase(params)) {
                is CharacterResult.Success -> handleSuccess(result.data, reset)
                is CharacterResult.Failure -> handleError(result.error, reset)
            }
        } finally {
            isRequestInFlight = false
        }
    }

    private fun handleSuccess(
        page: CharacterPage,
        reset: Boolean,
    ) {
        val incoming = page.items.map { it.toUiModel() }
        val merged = if (reset) incoming else currentState.characters + incoming
        val filters = buildFilters(merged)
        val selected = currentState.selectedRace?.takeIf { filters.contains(it) }
        nextPage = page.page + 1

        updateState {
            copy(
                characters = merged,
                filters = filters,
                isInitialLoading = false,
                isPaginating = false,
                endReached = page.isLastPage || incoming.isEmpty(),
                error = null,
                selectedRace = selected,
            )
        }
    }

    private fun handleError(
        error: CharacterError,
        reset: Boolean,
    ) {
        val message = error.toMessage()
        updateState {
            copy(
                isInitialLoading = if (reset) false else isInitialLoading,
                isPaginating = false,
                endReached = if (reset) true else endReached,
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
