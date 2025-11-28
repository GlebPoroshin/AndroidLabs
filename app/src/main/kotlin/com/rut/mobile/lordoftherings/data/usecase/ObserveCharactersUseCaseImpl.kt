package com.rut.mobile.lordoftherings.data.usecase

import com.rut.mobile.lordoftherings.domain.model.Character
import com.rut.mobile.lordoftherings.domain.model.CharacterQuery
import com.rut.mobile.lordoftherings.domain.repository.CharacterRepository
import com.rut.mobile.lordoftherings.domain.usecase.ObserveCharactersUseCase
import kotlinx.coroutines.flow.Flow

class ObserveCharactersUseCaseImpl(
    private val repository: CharacterRepository,
) : ObserveCharactersUseCase {
    override fun invoke(params: ObserveCharactersUseCase.Params): Flow<List<Character>> {
        val query =
            CharacterQuery(
                page = 1,
                limit = Int.MAX_VALUE,
                name = params.name,
                race = params.race,
            )
        return repository.observeCharacters(query)
    }
}
