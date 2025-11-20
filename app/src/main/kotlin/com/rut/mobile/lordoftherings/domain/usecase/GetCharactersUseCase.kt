package com.rut.mobile.lordoftherings.domain.usecase

import com.rut.mobile.lordoftherings.domain.model.CharacterPage
import com.rut.mobile.lordoftherings.domain.model.CharacterResult

interface GetCharactersUseCase {
    suspend operator fun invoke(params: Params): CharacterResult<CharacterPage>

    data class Params(
        val page: Int,
        val limit: Int,
        val name: String? = null,
        val race: String? = null,
    )
}

@Suppress("FunctionName")
fun GetCharactersParams(
    page: Int,
    limit: Int,
    name: String? = null,
    race: String? = null,
) = GetCharactersUseCase.Params(page, limit, name, race)
