package com.rut.mobile.lordoftherings.data.usecase

import com.rut.mobile.lordoftherings.domain.model.CharacterPage
import com.rut.mobile.lordoftherings.domain.model.CharacterQuery
import com.rut.mobile.lordoftherings.domain.model.CharacterResult
import com.rut.mobile.lordoftherings.domain.repository.CharacterRepository
import com.rut.mobile.lordoftherings.domain.usecase.GetCharactersUseCase

class GetCharactersUseCaseImpl(
    private val repository: CharacterRepository,
) : GetCharactersUseCase {
    override suspend fun invoke(params: GetCharactersUseCase.Params): CharacterResult<CharacterPage> {
        val query =
            CharacterQuery(
                page = params.page,
                limit = params.limit,
                name = params.name,
                race = params.race,
            )
        return repository.getCharacters(query)
    }
}
