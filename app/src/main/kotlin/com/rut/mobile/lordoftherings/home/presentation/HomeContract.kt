package com.rut.mobile.lordoftherings.home.presentation

import com.rut.mobile.lordoftherings.common.mvi.UiAction
import com.rut.mobile.lordoftherings.common.mvi.UiEvent
import com.rut.mobile.lordoftherings.common.mvi.UiState
import com.rut.mobile.lordoftherings.home.presentation.model.CharacterUiModel

data class HomeUiState(
    val characters: List<CharacterUiModel> = emptyList(),
    val isInitialLoading: Boolean = false,
    val isPaginating: Boolean = false,
    val query: String = "",
    val selectedRace: String? = null,
    val filters: List<String> = emptyList(),
    val endReached: Boolean = false,
    val error: HomeErrorUi? = null,
) : UiState {
    val isEmpty: Boolean get() = !isInitialLoading && characters.isEmpty()
}

data class HomeErrorUi(
    val message: String,
)

sealed interface HomeUiEvent : UiEvent {
    data object LoadInitial : HomeUiEvent

    data object Refresh : HomeUiEvent

    data class Search(
        val query: String,
    ) : HomeUiEvent

    data class FilterSelected(
        val race: String?,
    ) : HomeUiEvent

    data object LoadNextPage : HomeUiEvent

    data object Retry : HomeUiEvent

    data object ErrorConsumed : HomeUiEvent
}

sealed interface HomeUiAction : UiAction {
    data class ShowToast(
        val message: String,
    ) : HomeUiAction
}
