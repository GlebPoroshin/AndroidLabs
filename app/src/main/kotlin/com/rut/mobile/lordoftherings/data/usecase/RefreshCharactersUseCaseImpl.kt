package com.rut.mobile.lordoftherings.data.usecase

import com.rut.mobile.lordoftherings.domain.model.CharacterPage
import com.rut.mobile.lordoftherings.domain.model.CharacterQuery
import com.rut.mobile.lordoftherings.domain.model.CharacterResult
import com.rut.mobile.lordoftherings.domain.repository.CharacterRepository
import com.rut.mobile.lordoftherings.domain.usecase.RefreshCharactersUseCase

class RefreshCharactersUseCaseImpl(
    private val repository: CharacterRepository,
) : RefreshCharactersUseCase {
    override suspend fun invoke(params: RefreshCharactersUseCase.Params): CharacterResult<CharacterPage> {
        val query =
            CharacterQuery(
                page = params.page,
                limit = params.limit,
                name = params.name,
                race = params.race,
            )
        return repository.refreshCharacters(query)
    }
}
