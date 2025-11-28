package com.rut.mobile.lordoftherings.domain.usecase

import com.rut.mobile.lordoftherings.domain.model.Character
import kotlinx.coroutines.flow.Flow

interface ObserveCharactersUseCase {
    operator fun invoke(params: Params): Flow<List<Character>>

    data class Params(
        val name: String? = null,
        val race: String? = null,
    )
}
