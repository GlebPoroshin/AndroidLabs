package com.rut.mobile.lordoftherings.data.usecase

import com.rut.mobile.lordoftherings.domain.model.CharacterQuery
import com.rut.mobile.lordoftherings.domain.repository.CharacterRepository
import com.rut.mobile.lordoftherings.domain.usecase.GetMaxStoredPageUseCase

class GetMaxStoredPageUseCaseImpl(
    private val repository: CharacterRepository,
) : GetMaxStoredPageUseCase {
    override suspend fun invoke(params: GetMaxStoredPageUseCase.Params): Int {
        val query =
            CharacterQuery(
                page = 1,
                limit = 1,
                name = params.name,
                race = params.race,
            )
        val max = repository.maxStoredPage(query)
        return if (max <= 0) 1 else max
    }
}
